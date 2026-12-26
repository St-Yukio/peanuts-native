#!/usr/bin/env python3
"""Scans added Chinese string literals in a diff for places that must stay ASCII (or unchanged), for the fork's
localization work (references/i18n-rules.md).

  scan_literals.py --staged        the staged changes (pre-commit style review)
  scan_literals.py --range A..B    every change in a range (e.g. cd676cc..HEAD)
  scan_literals.py --working       the unstaged working tree

Rules (ERROR fails, WARN asks for a look; a line may be accepted with the comment "fork-i18n-ok"):
  ERROR  a CJK literal in a Log.* call (logs stay English: packer/log_digest.py reads them)
  ERROR  a CJK literal next to reflection (Class.forName, getDeclaredMethod, getMethod, getDeclaredField)
  WARN   a CJK literal in a comparison or search (equals, startsWith, endsWith, indexOf, contains, switch case)
  WARN   a CJK literal in an Intent/prefs/key/authority position (putExtra, putString, putBoolean, putInt,
         getStringExtra, setAction, action, authority, KEY_, ACTION_)
  WARN   a CJK literal that looks like a path, URL or file name (contains "://", starts with "/", ends with .xml/.json/.tsv/.png/.so)
  WARN   a CJK literal with a different number or order of format placeholders than its removed counterpart on the same line

Only added lines of Java/XML files are scanned; fork/, third_party/, tests and plain data files (*.tsv, *.md) are skipped.
Exit 0 clean, 1 when ERROR or WARN findings exist (0 with --errors-only).
"""
import argparse
import re
import subprocess
import sys

ROOT = subprocess.run(['git', 'rev-parse', '--show-toplevel'], capture_output=True, text=True, check=True).stdout.strip()
CJK = re.compile(r'[\u4e00-\u9fff]')
STR = re.compile(r'"(?:[^"\\]|\\.)*"')
PLACEHOLDER = re.compile(r'%(?:\d+\$)?[sd]|%1\$[sd]')

ERROR_RULES = [
    (re.compile(r'\bLog\.[vdiew]\s*\('), 'CJK string in a Log call (logs stay English)'),
    (re.compile(r'Class\.forName|getDeclaredMethod|getDeclaredField|\.getMethod\(|\.getField\('), 'CJK string next to reflection'),
]
WARN_RULES = [
    (re.compile(r'\.equals(?:IgnoreCase)?\(|\.startsWith\(|\.endsWith\(|\.indexOf\(|\.contains\(|\bcase\s+"'), 'CJK string in a comparison (check it is a display label, not a stored or parsed value)'),
    (re.compile(r'putExtra|putString|putBoolean|putInt|getStringExtra|getBooleanExtra|setAction|\.action\b|authority|KEY_|ACTION_'), 'CJK string in an Intent/prefs/key/authority position'),
    (re.compile(r'://'), 'URL with CJK'),
]


def git(*args):
    return subprocess.run(['git'] + list(args), cwd=ROOT, capture_output=True, text=True, encoding='utf-8', errors='replace').stdout


def diff_for(mode, spec):
    if mode == 'staged':
        return git('diff', '--cached', '-U0', '--no-color')
    if mode == 'working':
        return git('diff', '-U0', '--no-color')
    return git('diff', '-U0', '--no-color', spec)


def scan(diff_text, errors_only=False):
    findings = []
    path = ''
    line_num = 0
    old_strings = []
    for line in diff_text.splitlines():
        if line.startswith('+++ b/'):
            path = line[6:]
            old_strings = []
            continue
        if line.startswith('--- '):
            continue
        if line.startswith('@@'):
            m = re.search(r'@@ -(\d+)(?:,(\d+))? \+(\d+)(?:,(\d+))? @@', line)
            line_num = int(m.group(3)) if m else 0
            if not (m and m.group(2) == '0'):
                old_strings = []
            continue
        if line.startswith('-'):
            old_strings += STR.findall(line[1:])
            continue
        if not line.startswith('+'):
            continue
        line_num += 1
        body = line[1:]
        if path.startswith(('fork/', 'third_party/')) or '/jvmtest/' in path or path.startswith(('tests/', 'packer/tests/')):
            continue
        if not path.endswith(('.java', '.kt', '.xml')):
            continue
        if 'fork-i18n-ok' in body:
            continue
        lits = [(m.start(), m.end(), m.group(0)) for m in STR.finditer(body) if CJK.search(m.group(0))]
        if not lits:
            continue
        for st, en, lit in lits:
            pre = body[:st]
            kind, why = None, ''
            if re.search(r'\bLog\.[vdiew]\s*\(', body):
                kind, why = 'ERROR', 'CJK string in a Log call (logs stay English)'
            elif re.search(r'Class\.forName|getDeclaredMethod|getDeclaredField|\.getMethod\(|\.getField\(', body):
                kind, why = 'ERROR', 'CJK string next to reflection'
            elif (re.search(r'\.(?:equals(?:IgnoreCase)?|startsWith|endsWith|indexOf|contains)\(\s*$', pre)
                  or re.match(r'\s*\.(?:equals(?:IgnoreCase)?|startsWith|endsWith|indexOf|contains)\(', body[en:])
                  or re.search(r'\bcase\s+$', pre)):
                kind, why = 'WARN', 'CJK string in a comparison (check it is a display label, not a stored or parsed value)'
            elif re.search(r'(?:putExtra|putString|putBoolean|putInt|getStringExtra|getBooleanExtra|setAction|KEY_|ACTION_)\s*\(\s*$', pre):
                kind, why = 'WARN', 'CJK string in an Intent/prefs/key position'
            else:
                inner = lit[1:-1]
                if '://' in inner or inner.startswith('/') or inner.endswith(('.xml', '.json', '.tsv', '.png', '.so', '.dll', '.zip', '.md', '.txt')):
                    kind, why = 'WARN', 'CJK string that looks like a path, URL or file name'
                elif old_strings:
                    new_ph = sorted(PLACEHOLDER.findall(lit))
                    old_ph = sorted(PLACEHOLDER.findall(' '.join(old_strings)))
                    if new_ph != old_ph:
                        kind, why = 'WARN', 'format placeholders differ from the removed line (%s -> %s)' % (old_ph, new_ph)
            if kind is None:
                continue
            if errors_only and kind != 'ERROR':
                continue
            findings.append((kind, '%s:%d: %s | %s' % (path, line_num, why, body.strip()[:160])))
    return findings


def main():
    ap = argparse.ArgumentParser(description='scan added Chinese literals for unsafe positions')
    g = ap.add_mutually_exclusive_group(required=True)
    g.add_argument('--staged', action='store_true')
    g.add_argument('--working', action='store_true')
    g.add_argument('--range', metavar='A..B')
    ap.add_argument('--errors-only', action='store_true')
    a = ap.parse_args()
    mode = 'staged' if a.staged else 'working' if a.working else 'range'
    f = scan(diff_for(mode, a.range), a.errors_only)
    for k, msg in f:
        print('%s %s' % (k, msg))
    errs = sum(1 for k, _ in f if k == 'ERROR')
    warns = len(f) - errs
    print('scan_literals: %d error(s), %d warning(s)' % (errs, warns))
    return 1 if f else 0


if __name__ == '__main__':
    sys.exit(main())
