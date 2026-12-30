"""P4 module B/I (c450): online cheat/mod fetching and the cloud drive share cards. Checks the shipping index
assets, the link table snapshot, and that the UI entries call the new classes."""
import json
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main'
JAVA = APP / 'java/dev/peanuts'
ASSETS = APP / 'assets'


class Assets(unittest.TestCase):
    def test_cheat_index(self):
        lines = (ASSETS / 'cheats/cheat-index.tsv').read_text(encoding='utf-8').splitlines()
        self.assertGreater(len(lines), 1000)
        self.assertTrue(all(len(l.split('\t')) >= 3 for l in lines[:200]))
        self.assertTrue((ASSETS / 'cheats/cheat-revs.tsv').is_file())
        self.assertTrue(re.fullmatch(r'[0-9a-f]{40}\n?', (ASSETS / 'cheats/db-rev.txt').read_text(encoding='utf-8')))

    def test_mod_index(self):
        lines = (ASSETS / 'cheats/mod-index.tsv').read_text(encoding='utf-8').splitlines()
        self.assertGreater(len(lines), 50)
        self.assertTrue(all(len(l.split('\t')) >= 5 for l in lines[:50]))
        self.assertTrue((ASSETS / 'cheats/mod-revs.tsv').is_file())

    def test_quark_snapshot(self):
        data = json.loads((ASSETS / 'quark.json').read_text(encoding='utf-8'))
        games = data['games']
        self.assertIn('0100000000010000', games)
        for tid, v in games.items():
            self.assertRegex(tid, r'^[0-9A-F]{16}$')
            for k in v:
                if k == 'pending':
                    self.assertIsInstance(v[k], bool)
                else:
                    self.assertIn(k, ('quark', 'p115'))
                    self.assertTrue(v[k].startswith('https://'))
        self.assertGreater(len(games), 50)


class Wiring(unittest.TestCase):
    def test_share_sources(self):
        # c487: the share table is bundled (assets/quark.json) and no longer refreshed from the network
        remote = (JAVA / 'ui/ShareRemote.java').read_text(encoding='utf-8')
        self.assertNotIn('notEatOranges', remote)
        self.assertNotIn('jsdelivr', remote)
        self.assertIn('Collections.emptyList()', remote)
        links = (JAVA / 'ui/ShareLinks.java').read_text(encoding='utf-8')
        self.assertNotIn('share-links.json', links)
        self.assertNotIn('HttpsURLConnection', links)
        self.assertNotIn('ShareRemote.urls', links)
        self.assertIn('"quark.json"', links)
        self.assertIn('CheatReport.RAW', links)
        self.assertIn('ZhStatus.noChinese', links)
        table = (JAVA / 'ui/ShareTable.java').read_text(encoding='utf-8')
        self.assertIn('chineseStandIn', table)
        self.assertIn('chineseReleases', table)

    def test_online_cheats_and_mods_entries(self):
        page = (JAVA / 'mods/CheatsPage.java').read_text(encoding='utf-8')
        self.assertIn('CheatFetch.download(a, g)', page)
        pick = (JAVA / 'mods/CheatImportUi.java').read_text(encoding='utf-8')
        self.assertIn('CheatFetch.download(a, game)', pick)
        self.assertIn('在线获取金手指', pick)
        mods = (JAVA / 'settings/ModsSection.java').read_text(encoding='utf-8')
        self.assertIn('ModFetch.choose(a, titleId', mods)
        self.assertIn('ModFetch.downloadTo(', mods)
        self.assertIn('installOnline', mods)
        imp = (JAVA / 'mods/ModImportUi.java').read_text(encoding='utf-8')
        self.assertIn('在线获取 Mod', imp)

    def test_share_cards(self):
        sheet = (JAVA / 'ui/GameSheet.java').read_text(encoding='utf-8')
        self.assertIn('ShareLinks.drives(a, titleId)', sheet)
        self.assertIn('网盘分享', sheet)
        self.assertIn('已复制分享地址', sheet)
        cat = (JAVA / 'ui/GameCatalogPage.java').read_text(encoding='utf-8')
        self.assertIn('ShareLinks.drives(this, game.titleId)', cat)
        self.assertIn('待验证', cat)
        self.assertIn('ShareLinks.refresh(this)', (JAVA / 'app/NxApp.java').read_text(encoding='utf-8'))
        self.assertIn('ShareLinks.refresh(this)', (JAVA / 'app/MainActivity.java').read_text(encoding='utf-8'))
