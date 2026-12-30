"""zh-status.tsv: the Chinese status table (c487). Checks every row's format, that every title is in the catalog, that the
counts by status are as shipped, and that fan-translation games have a cloud share."""
import json
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main'
ASSET = APP / 'assets/zh-status.tsv'
ROW = re.compile(r'([0-9A-Fa-f]{16})\t(swap|other|fan|none|zh)\t([^\t]+?)(?:\t((?:[0-9A-Fa-f]{16})(?:;[0-9A-Fa-f]{16})*))?$')


def rows():
    return [l.rstrip('\r\n') for l in ASSET.read_text(encoding='utf-8-sig').splitlines() if l.strip() and not l.startswith('#')]


class ZhStatusTable(unittest.TestCase):
    def test_format(self):
        data = rows()
        self.assertEqual(len(data), 71)
        seen = set()
        counts = {}
        for i, line in enumerate(data, 1):
            m = ROW.match(line)
            self.assertIsNotNone(m, f'line {i}: {line}')
            tid, status, note, rel = m.groups()
            self.assertNotIn(tid.upper(), seen, f'duplicate {tid}')
            seen.add(tid.upper())
            counts[status] = counts.get(status, 0) + 1
            self.assertTrue(note.endswith('。') and len(note) >= 6, f'line {i}: note {note}')
            if rel:
                self.assertIn(status, ('swap', 'other'), f'line {i}: releases only on swap/other')
                for r in rel.split(';'):
                    self.assertRegex(r, r'^[0-9A-Fa-f]{16}$')
        self.assertEqual(counts, {'fan': 5, 'none': 19, 'other': 20, 'swap': 12, 'zh': 15})

    def test_titles_in_catalog_and_fan_shares(self):
        catalog = json.loads((APP / 'res/raw/peanuts_games.json').read_text(encoding='utf-8'))
        ids = {g['title_id'].upper() for g in catalog['games']}
        shares = {k.upper() for k in json.loads((APP / 'assets/quark.json').read_text(encoding='utf-8'))['games']}
        for line in rows():
            tid, status, note, rel = ROW.match(line).groups()
            self.assertIn(tid.upper(), ids, f'{tid} not in catalog')
            if status == 'fan':
                self.assertIn(tid.upper(), shares, f'fan translation {tid} has no share row')

    def test_java_table_and_uses(self):
        java = (APP / 'java/dev/peanuts/ui/ZhStatus.java').read_text(encoding='utf-8')
        for m in ('ASSET = "zh-status.tsv"', 'static String of(', 'static String note(', 'static String[] releases(',
                  'static Set<String> noChinese(', 'RegionalResolver.verifiedSource', 'static Map<String, String[]> parse('):
            self.assertIn(m, java)
        about = (APP / 'java/dev/peanuts/ui/AboutPage.java').read_text(encoding='utf-8')
        for m in ('自带中文', '换区中文', '别区有中文', '民间汉化', '无中文', 'zhState(', 'zhBadge(', 'zhSay(',
                  '有网盘', '待验证', 'ZhStatus.note('):
            self.assertIn(m, about)
        page = (APP / 'java/dev/peanuts/ui/GameCatalogPage.java').read_text(encoding='utf-8')
        for m in ('zhNote(', 'ZhStatus.of(', 'ZhStatus.releases(', '有官方中文的区服（本应用已支持）'):
            self.assertIn(m, page)
        resolver = (APP / 'java/dev/peanuts/build/RegionalResolver.java').read_text(encoding='utf-8')
        for m in ('switch2Edition(', 'chineseReleases('):
            self.assertIn(m, resolver)


if __name__ == '__main__':
    unittest.main()
