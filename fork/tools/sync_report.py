#!/usr/bin/env python3
"""Upstream conflict forecast for this fork (fork/README.md, fork/adr/README.md).

Reads fork/baseline.txt (the upstream tag and commit this fork is aligned to) and fork/upstream-map.tsv (the files
this fork changes, their ADR and risk), then lists the files upstream has changed since the baseline that are also
in our map: exactly where a merge with the new upstream will conflict or silently drop our change.

  sync_report.py                 report against upstream/main (the ref, or the tag to sync to with --to)
  sync_report.py --to v0.2.4-1   report against another upstream ref
  sync_report.py --fetch         git fetch upstream --tags first
  sync_report.py --strict        exit 1 when any mapped file was touched upstream (a merge needs review)

Python 3.9+, standard library only. Read-only: changes nothing in the repository.
"""
import argparse
import collections
import os
import subprocess
import sys

ROOT = subprocess.run(['git', 'rev-parse', '--show-toplevel'], capture_output=True, text=True, check=True).stdout.strip()


def git(*args):
    p = subprocess.run(['git'] + list(args), cwd=ROOT, capture_output=True, text=True, encoding='utf-8', errors='replace')
    return p.returncode, p.stdout, p.stderr


def baseline():
    text = open(os.path.join(ROOT, 'fork', 'baseline.txt'), encoding='utf-8').read().split()
    tag = text[0] if text else '?'
    sha = text[1] if len(text) > 1 else ''
    rc, out, _ = git('rev-parse', '-q', '--verify', sha + '^{commit}')
    if rc != 0 or not sha:
        print('sync_report: baseline commit %r not found - fix fork/baseline.txt' % sha, file=sys.stderr)
        sys.exit(2)
    return tag, sha


def load_map():
    path = os.path.join(ROOT, 'fork', 'upstream-map.tsv')
    rows = []
    with open(path, encoding='utf-8') as f:
        for line in f:
            if not line.strip() or line.startswith('#'):
                continue
            cells = line.rstrip('\n').split('\t')
            if cells[0] == 'file':
                continue
            cells += [''] * 6
            rows.append({'file': cells[0], 'adr': cells[1], 'module': cells[2], 'risk': cells[3], 'old': cells[4], 'note': cells[5]})
    return rows


def main():
    ap = argparse.ArgumentParser(description='forecast conflicts between upstream and this fork')
    ap.add_argument('--to', default='upstream/main', help='upstream ref to compare with (default upstream/main)')
    ap.add_argument('--fetch', action='store_true', help='fetch upstream --tags first')
    ap.add_argument('--strict', action='store_true', help='exit 1 when any mapped file changed upstream')
    ap.add_argument('--json', action='store_true', help='machine-readable output')
    a = ap.parse_args()
    if a.fetch:
        rc, _, err = git('fetch', 'upstream', '--tags')
        if rc != 0:
            print('sync_report: git fetch upstream --tags failed: ' + err.strip(), file=sys.stderr)
            return 2
    tag, base = baseline()
    rc, to, err = git('rev-parse', '--verify', a.to + '^{commit}')
    if rc != 0:
        print('sync_report: unknown ref %r (%s)' % (a.to, err.strip()), file=sys.stderr)
        return 2
    to = to.strip()
    if to == base:
        print('sync_report: baseline %s (%s) is already %s: nothing new upstream' % (tag, base[:9], a.to))
        return 0
    rc, names, _ = git('diff', '--name-only', base, to)
    upstream_files = [x for x in names.splitlines() if x.strip()]
    rc, log, _ = git('log', '--no-merges', '--name-only', '--format=', '%s..%s' % (base, to))
    commits = collections.Counter(x for x in log.splitlines() if x.strip())
    rows = load_map()
    mapped = {r['file']: r for r in rows}
    hits = []
    for f in upstream_files:
        if f in mapped:
            r = mapped[f]
            hits.append({'file': f, 'adr': r['adr'], 'module': r['module'], 'risk': r['risk'], 'commits': commits.get(f, 0)})
    order = {'high': 0, 'med': 1, 'low': 2}
    hits.sort(key=lambda h: (order.get(h['risk'], 3), -h['commits'], h['file']))
    if a.json:
        import json
        print(json.dumps({'baseline': {'tag': tag, 'commit': base}, 'to': a.to, 'to_commit': to, 'upstream_changed': len(upstream_files), 'overlap': hits}, ensure_ascii=False, indent=2))
        return 1 if (a.strict and hits) else 0
    print('sync_report: fork baseline %s (%s) -> %s (%s)' % (tag, base[:9], a.to, to[:9]))
    print('upstream changed %d file(s) since the baseline; %d of them are in fork/upstream-map.tsv (%d mapped files)' % (len(upstream_files), len(hits), len(rows)))
    if not hits:
        print('no overlap: a merge with upstream should apply cleanly for every file this fork changes')
        return 0
    print()
    print('| risk | upstream commits | adr | module | file |')
    print('|---|---|---|---|---|')
    for h in hits:
        print('| %s | %d | %s | %s | `%s` |' % (h['risk'], h['commits'], h['adr'], h['module'], h['file']))
    print()
    print('Read each file\'s ADR (fork/adr/NNNN-*.md) "冲突风险与同步预案" before resolving. Merge upstream into the mod branch; keep upstream logic first, then replay our change.')
    return 1 if a.strict else 0


if __name__ == '__main__':
    sys.exit(main())
