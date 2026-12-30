"""c487 batch 1 data sync: DQ7 Reimagined Asian release profile/catalog/kit/shares, Octopath Traveler 0 HK/TW
60 fps rows + regional build resolver, compressed covers, c487 tool fixes (game.py, patch_nso, vk_android_*)."""
import json
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main'
JAVA = APP / 'java/dev/peanuts'


def read(p):
    return Path(p).read_text(encoding='utf-8')


class Dq7Asian(unittest.TestCase):
    def test_profile_and_tables(self):
        g = read(REPO / 'games/0100505021440000/game.tsv')
        for m in ('title_id\t0100505021440000', 'build\tv0\t1.0.0\tmain=ab06020960edd8285b7ff5fad2e3224b',
                  'build\tv131072\t1.2.0\tmain=2af81ff85004a975d22f43414e582aac', 'fps_target\t60'):
            self.assertIn(m, g)
        for f in ('bf_want.tsv', 'shader_facts.tsv', 'shader_facts_manual.tsv', 'shader_map.tsv.conflicts.tsv', 'README.md'):
            self.assertTrue((REPO / 'games/0100505021440000' / f).is_file(), f)
        self.assertEqual(read(REPO / 'kits/tables/0100505021440000.tsv'), read(REPO / 'kits/tables/0100A9D01C446000.tsv'))
        self.assertIn('<!-- games table row: build=1.2.0 | sdk=19.3.1 | engine=Unreal Engine 4.27 -->', read(REPO / 'games/0100505021440000/README.md'))
        self.assertIn('DRAGON QUEST VII Reimagined (Asian release)', read(REPO / 'games/README.md'))

    def test_catalog_and_kit(self):
        self.assertIn('0100505021440000', read(REPO / 'release/release-titles.txt').split())
        self.assertIn('0100505021440000\tDRAGON QUEST VII Reimagined (Asian release)', read(REPO / 'release/games.tsv'))
        self.assertIn('0100505021440000\t1.0.0', read(APP / 'assets/kits/own-versions.tsv'))
        notes = read(REPO / 'kits/games/0100505021440000.tsv')
        self.assertRegex(notes, r'version\t1\.0\.0\t2026-12-26\t0\.2\.3\t[0-9a-f]{64}')
        self.assertIn('Builds the Asian release of the game', notes)
        self.assertIn('nxGames=', read(REPO / 'app/gradle.properties'))
        self.assertIn(',0100505021440000', read(REPO / 'app/gradle.properties'))
        cat = {g['title_id']: g for g in json.loads(read(APP / 'res/raw/peanuts_games.json'))['games']}
        self.assertIn('0100505021440000', cat)
        self.assertEqual([b['display'] for b in cat['0100505021440000']['builds']], ['1.2.0', '1.0.0'])

    def test_names_and_shares(self):
        rows = read(APP / 'assets/cheats/zh-game-ids.tsv').splitlines()
        self.assertIn('0100505021440000\t勇者斗恶龙7 重制版\tdragon quest vii reimagined', rows)
        self.assertIn('01001300232F4000\t歧路旅人0\toctopath traveler 0', rows)
        gnames = read(JAVA / 'GameNames.java')
        self.assertIn('id("0100505021440000", "勇者斗恶龙7 重制版");', gnames)
        self.assertIn('region("0100505021440000", "亚版");', gnames)
        q = json.loads(read(APP / 'assets/quark.json'))['games']
        self.assertEqual(q['0100505021440000']['quark'], 'https://pan.quark.cn/s/3777ad480318')
        self.assertEqual(q['0100A9D01C446000'], {'quark': 'https://pan.quark.cn/s/3777ad480318'})


class OctopathHk(unittest.TestCase):
    def test_fpslocker_and_regional_build(self):
        g = read(REPO / 'games/01005270232F2000/game.tsv')
        for m in ('fpslocker\te3e401c28d9fd3b1f9e033bb7bb31d42\tzero_i32\t0x6c546e8\t2\t0',
                  'fpslocker\te3e401c28d9fd3b1f9e033bb7bb31d42\ttarget_f32\t0x7c768e0\t2\t0'):
            self.assertIn(m, g)
        r = read(JAVA / 'build/RegionalResolver.java')
        for m in ('REGIONAL_BUILDS', 'regional.put("01001300232F4000", new RegionalBuild("01005270232F2000", 327680L, 327680L,',
                  '"main", "e3e401c28d9fd3b1f9e033bb7bb31d42"', 'public static Set<String> regionalMains(',
                  'public static Map<String, String> regionalBuild(', 'public static boolean regionalBuildIs('):
            self.assertIn(m, r)
        self.assertIn('info.mains.addAll(RegionalResolver.regionalMains(titleId, info.aliasOf));', read(JAVA / 'ui/LibraryScanner.java'))
        d = read(JAVA / 'app/DumpLayout.java')
        self.assertIn('dev.peanuts.build.RegionalResolver.regionalProfile(f.titleId)', d)
        self.assertIn('dev.peanuts.build.RegionalResolver.regionalBuild(f.titleId, prof.titleId)', d)
        self.assertIn('id("01001300232F4000", "歧路旅人0");', read(JAVA / 'GameNames.java'))


class CoversAndTools(unittest.TestCase):
    def test_covers(self):
        covers = list((APP / 'assets/covers').glob('*.webp'))
        self.assertGreaterEqual(len(covers), 438)
        self.assertTrue((APP / 'assets/covers/info.json').is_file())

    def test_tool_fixes(self):
        gp = read(REPO / 'games/game.py')
        self.assertIn("os.environ.get('DM_GAMES_DIR', '').split(os.pathsep)", gp)
        self.assertIn("tmp.write_text(text, encoding='utf-8')", gp)
        for f in ('packer/vk_android_delta.py', 'packer/vk_android_upgrade.py'):
            self.assertIn("encoding='utf-8'", read(REPO / f))
        pn = read(REPO / 'packer/patch_nso.py')
        self.assertIn('def spill_loop_sites(img, ranges):', pn)
        self.assertIn("stat('spill_loop')", pn)
        w = read(REPO / 'games/01003D100E9C6000/game.tsv')
        self.assertIn('build\tv589824\t4.05\tmain=c0ad3cc6d786657878f193df387f3dd8\tsdk=d5a1029a57d8cd4fdf4eacad87b0cfd0', w)
        self.assertIn('shader_versions\tv458752 v589824', w)


if __name__ == '__main__':
    unittest.main()
