#!/usr/bin/env python3
"""ADR gate for this fork (fork/adr/README.md).

Every commit that changes a file outside fork/ must add or update an ADR under fork/adr/NNNN-*.md in the same
commit, and its message must carry the trailer "Fork-ADR: fork/adr/NNNN-slug.md". A commit that only changes files
under fork/ may say "Fork-ADR: none (<reason>)".

  check_adr.py --staged         pre-commit: staged non-fork changes need a staged ADR add/update
  check_adr.py --message FILE   commit-msg: the message's Fork-ADR trailer pairs with a staged ADR (or none for fork/ only)
  check_adr.py --head           pre-push: check every commit from the process base (0004) to HEAD
  check_adr.py --range A..B     check every commit in a git range

Exit 0 ok, 1 violation. Python 3.9+, standard library only.
"""
import argparse
import os
import re
import subprocess
import sys

ADR_RE = re.compile(r'^fork/adr/(\d{4})-[a-z0-9][a-z0-9-]*\.md$')
TRAILER_RE = re.compile(r'(?mi)^Fork-ADR:\s*(.+?)\s*$')
NONE_RE = re.compile(r'^none\s*\((.+)\)$', re.I)
SECTIONS = ['## 状态', '## 批次与模块', '## 上游基线', '## 背景与动机', '## 改动', '## 冲突风险与同步预案', '## 验证', '## 回滚']
PROCESS_ADR = 'fork/adr/0004-fork-process-and-skill.md'


def git(*args, cwd=None):
    p = subprocess.run(['git'] + list(args), cwd=cwd or root(), capture_output=True, text=True, encoding='utf-8', errors='replace')
    return p.returncode, p.stdout, p.stderr


def root():
    global _root
    try:
        return _root
    except NameError:
        _root = subprocess.run(['git', 'rev-parse', '--show-toplevel'], capture_output=True, text=True, check=True).stdout.strip()
        return _root


def staged_changes():
    """[(status letter, path)] staged in the index; works on an unborn branch too"""
    rc, out, _ = git('diff', '--cached', '--name-status', '--diff-filter=ACMRD')
    if rc != 0:
        out = ''.join((git('ls-files', '--cached')[1]))
        return [('A', x) for x in out.splitlines() if x.strip()]
    res = []
    for line in out.splitlines():
        if '\t' in line:
            st, path = line.split('\t', 1)
            res.append((st.strip()[0], path.strip()))
    return res


def is_fork(path):
    return path.startswith('fork/')


def adr_problems(path, text):
    miss = [s for s in SECTIONS if s not in text]
    return ['missing section: ' + s for s in miss]


def check_staged():
    changes = staged_changes()
    if not changes:
        print('check_adr: nothing staged')
        return 0
    nonfork = [p for _, p in changes if not is_fork(p)]
    if not nonfork:
        print('check_adr: fork/ files only (%d)' % len(changes))
        return 0
    adr_changed = [(st, p) for st, p in changes if ADR_RE.match(p) and st in 'AM']
    if not adr_changed:
        print('check_adr: FAIL - staged changes outside fork/ need an ADR add or update under fork/adr/NNNN-*.md in the same commit:')
        for p in nonfork[:12]:
            print('  ' + p)
        print('  see fork/adr/README.md; the commit message needs: Fork-ADR: fork/adr/NNNN-slug.md')
        return 1
    bad = 0
    for _, p in adr_changed:
        full = os.path.join(root(), p)
        if not os.path.isfile(full):
            print('check_adr: FAIL - %s is staged but not on disk' % p)
            bad = 1
            continue
        with open(full, encoding='utf-8') as f:
            probs = adr_problems(p, f.read())
        for x in probs:
            print('check_adr: FAIL - %s: %s' % (p, x))
            bad = 1
    if not bad:
        print('check_adr: ok (staged ADR: %s)' % ', '.join(p for _, p in adr_changed))
    return bad


def check_message(msg_file):
    with open(msg_file, encoding='utf-8', errors='replace') as f:
        msg = f.read()
    msg = '\n'.join(l for l in msg.splitlines() if not l.startswith('#'))
    m = TRAILER_RE.findall(msg)
    changes = staged_changes()
    nonfork = [p for _, p in changes if not is_fork(p)]
    if not m:
        print('check_adr: FAIL - the commit message has no Fork-ADR trailer (fork/adr/README.md):')
        print('  Fork-ADR: fork/adr/NNNN-slug.md        (with an ADR add/update in this commit)')
        print('  Fork-ADR: none (reason)                (only for commits that touch fork/ files alone)')
        return 1
    val = m[-1].strip().strip('`')
    if val.lower().startswith('none'):
        if not NONE_RE.match(val):
            print('check_adr: FAIL - "Fork-ADR: none" needs a reason in parentheses: none (<reason>)')
            return 1
        if nonfork:
            print('check_adr: FAIL - "Fork-ADR: none" is only for commits that change fork/ files alone; this one changes: ' + ', '.join(nonfork[:8]))
            return 1
        print('check_adr: ok (none: %s)' % val)
        return 0
    path = val.split()[0].strip()
    if not ADR_RE.match(path):
        print('check_adr: FAIL - %r is not fork/adr/NNNN-slug.md' % val)
        return 1
    adr_staged = [p for st, p in changes if p == path and st in 'AM']
    if not adr_staged:
        print('check_adr: FAIL - %s is not added or modified in this commit (stage it with the change)' % path)
        return 1
    full = os.path.join(root(), path)
    if not os.path.isfile(full):
        print('check_adr: FAIL - %s does not exist on disk' % path)
        return 1
    with open(full, encoding='utf-8') as f:
        probs = adr_problems(path, f.read())
    if probs:
        for x in probs:
            print('check_adr: FAIL - %s: %s' % (path, x))
        return 1
    print('check_adr: ok (%s)' % path)
    return 0


def process_base():
    """The commit that added ADR 0004 (the process): commits before it are grandfathered in --head/--range"""
    rc, out, _ = git('log', '--diff-filter=A', '--format=%H', '--', PROCESS_ADR)
    shas = [x.strip() for x in out.splitlines() if x.strip()]
    return shas[-1] if shas else None


def check_commit(c):
    rc, files_out, _ = git('diff-tree', '--root', '--no-commit-id', '--name-only', '-r', c)
    files = [x for x in files_out.splitlines() if x.strip()]
    nonfork = [p for p in files if not is_fork(p)]
    rc, msg, _ = git('log', '-1', '--format=%B', c)
    m = TRAILER_RE.findall(msg)
    short = c[:9]
    if not files:
        return 0
    if not m:
        if nonfork:
            print('check_adr: FAIL - %s (%s): changes %d file(s) outside fork/ but has no Fork-ADR trailer' % (short, msg.splitlines()[0][:60] if msg.splitlines() else '', len(nonfork)))
            return 1
        print('check_adr: WARN - %s: fork/ only commit without a Fork-ADR trailer' % short)
        return 0
    val = m[-1].strip().strip('`')
    if val.lower().startswith('none'):
        if nonfork:
            print('check_adr: FAIL - %s: Fork-ADR: none but the commit changes files outside fork/: %s' % (short, ', '.join(nonfork[:5])))
            return 1
        return 0
    path = val.split()[0].strip()
    if not ADR_RE.match(path):
        print('check_adr: FAIL - %s: bad Fork-ADR path %r' % (short, val))
        return 1
    if path not in files:
        print('check_adr: FAIL - %s: Fork-ADR names %s but the commit does not add or change it' % (short, path))
        return 1
    rc, text, _ = git('show', '%s:%s' % (c, path))
    probs = adr_problems(path, text)
    if probs:
        for x in probs:
            print('check_adr: FAIL - %s: %s: %s' % (short, path, x))
        return 1
    return 0


def check_range(spec):
    rc, out, err = git('rev-list', '--reverse', spec)
    if rc != 0:
        print('check_adr: FAIL - bad range %r: %s' % (spec, err.strip()))
        return 1
    base = process_base()
    bad = 0
    for c in [x.strip() for x in out.splitlines() if x.strip()]:
        if base:
            r = subprocess.run(['git', 'merge-base', '--is-ancestor', base, c], capture_output=True).returncode
            if r != 0:
                continue   # a commit from before the process: grandfathered
        bad += check_commit(c)
    total = len([x for x in out.splitlines() if x.strip()])
    if not bad:
        print('check_adr: ok (%d commit(s) checked)' % total)
    return 1 if bad else 0


def main():
    ap = argparse.ArgumentParser(description='ADR gate for the fork')
    g = ap.add_mutually_exclusive_group(required=True)
    g.add_argument('--staged', action='store_true', help='pre-commit check of the index')
    g.add_argument('--message', metavar='FILE', help='commit-msg check of a message file')
    g.add_argument('--range', metavar='A..B', help='check every commit in the range')
    g.add_argument('--head', action='store_true', help='check from the process base to HEAD')
    a = ap.parse_args()
    if a.staged:
        return check_staged()
    if a.message:
        return check_message(a.message)
    if a.range:
        return check_range(a.range)
    base = process_base()
    return check_range('%s..HEAD' % base if base else 'HEAD')


if __name__ == '__main__':
    sys.exit(main())
