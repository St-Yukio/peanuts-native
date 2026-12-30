"""c487 batch 2: Chinese status five classes in About/Games, bundled-only share table with Chinese stand-ins, game page
re-pick file / remove from list, build retry opens the game page, and the fork's source label (yukio版)."""
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main'
JAVA = APP / 'java/dev/peanuts'


def read(p):
    return Path(p).read_text(encoding='utf-8')


class ChineseStatus(unittest.TestCase):
    def test_zh_status_asset_and_table(self):
        self.assertTrue((APP / 'assets/zh-status.tsv').is_file())
        zh = read(JAVA / 'ui/ZhStatus.java')
        for m in ('ASSET = "zh-status.tsv"', 'static String of(', 'static String note(', 'static String[] releases(',
                  'static Set<String> noChinese(', 'RegionalResolver.verifiedSource'):
            self.assertIn(m, zh)

    def test_about_page_filters_and_badges(self):
        about = read(JAVA / 'ui/AboutPage.java')
        for m in ('"全部"', '"本版新增 " + GameCatalog.appVersion', '"含双屏伴侣"', '"有网盘"', '"自带中文"',
                  '"换区中文"', '"别区有中文"', '"民间汉化"', '"无中文"'):
            self.assertIn(m, about)
        self.assertIn('s.any(e -> ShareLinks.any(a, e.titleId))', about)
        self.assertIn('待验证', about)
        self.assertIn('中文：', about)
        page = read(JAVA / 'ui/GameCatalogPage.java')
        self.assertIn('zhNote(column)', page)
        self.assertIn('有官方中文的区服（本应用还没有适配）', page)

    def test_c487_game_names_and_list_dedup(self):
        # c487 hand names: 13 Sentinels' Japanese ID merges into the same card, plus the other titles that lacked a Chinese name
        names = read(JAVA / 'GameNames.java')
        for m in ('id("010045C014650000", "十三机兵防卫圈");', 'region("010045C014650000", "日版");',
                  'region("0100B8E016F76000", "亚版");', 'region("0100A9D01C446000", "欧美日版");',
                  'id("01000B202041A000", "小镇惊魂");', 'name("DreadOut", "小镇惊魂");',
                  'name("AI: The Somnium Files", "AI：梦境档案");',
                  'name("DRAGON QUEST VII Reimagined (Asian release)", "勇者斗恶龙7 重制版");'):
            self.assertIn(m, names)
        about = read(JAVA / 'ui/AboutPage.java')
        # the card shows the Chinese name with the catalog's own name after it when it differs (c487 Shown.label)
        self.assertIn('String label()', about)
        self.assertIn('return name + "（" + orig + "）";', about)
        self.assertIn('new Shown(key, catalog, e.name)', about)
        self.assertIn('e.title = s.label();', about)

    def test_c487_list_page_check_now_chinese(self):
        about = read(JAVA / 'ui/AboutPage.java')
        for m in ('列表来自构建套件，检查于 ', '当前是本版本自带的列表。点「检查更新」可从构建套件获取完整列表。',
                  'PUi.button(a, "检查更新"', 'b.setText("检查中")', '列表没能获取。请联网后再试一次。'):
            self.assertIn(m, about)
        for m in ('From the build kits', 'Check now', 'Checking', 'These are the games the app came with', 'The list could not be checked'):
            self.assertNotIn(m, about)

    def test_c487_detail_page_layout(self):
        page = read(JAVA / 'ui/GameCatalogPage.java')
        for m in ('String[] TABS = {"概览", "更新日志", "更多"}', '本应用支持的版本', '支持版本与Title ID',
                  '点按复制Title ID', '打开分享页', '复制地址', '你的文件带了一个本应用不构建的更新档',
                  '你的文件是这个版本不构建的更新档', '本应用支持的版本', '暂无更新记录'):
            self.assertIn(m, page)
        for m in ('游戏介绍', 'writeUp', 'writeUpOf', '玩法特色', 'covers/info.json'):
            self.assertNotIn(m, page)
        # sections are grouped under the three tabs like c487
        self.assertIn('if (tab == 0) {', page)
        self.assertIn('if (tab == 1) {', page)
        self.assertIn('versions(column);', page)
        self.assertIn('share(column);', page)
        self.assertIn('regions(column);', page)
        self.assertIn('known(column);', page)

    def test_regional_chinese_releases(self):
        r = read(JAVA / 'build/RegionalResolver.java')
        self.assertIn('public static boolean switch2Edition(String[] row)', r)
        self.assertIn('public static Set<String> chineseReleases(Map<String, String[]> rows)', r)
        self.assertIn('public static Set<String> chineseReleases(Context context)', r)


class BundledShares(unittest.TestCase):
    def test_no_network_refresh(self):
        links = read(JAVA / 'ui/ShareLinks.java')
        self.assertNotIn('share-links.json', links)
        self.assertNotIn('HttpsURLConnection', links)
        self.assertNotIn('ShareRemote', links)
        self.assertIn('readShipped', links)
        remote = read(JAVA / 'ui/ShareRemote.java')
        self.assertIn('static List<String> urls() { return Collections.emptyList(); }', remote)
        self.assertNotIn('notEatOranges', remote)

    def test_chinese_stand_in_jvm(self):
        if not (shutil.which('javac') and shutil.which('java')):
            self.skipTest('no JDK on PATH')
        with tempfile.TemporaryDirectory() as d:
            d = Path(d)
            stub = d / 'dev/peanuts/build/Kits.java'
            stub.parent.mkdir(parents=True)
            stub.write_text('package dev.peanuts.build;\npublic final class Kits { public static final String FIX_PENDING = "pending"; }\n', encoding='utf-8')
            out = d / 'classes'
            out.mkdir()
            test = REPO / 'app/src/jvmtest/java/dev/peanuts/ui/ShareTableJvmTest.java'
            c = subprocess.run(['javac', '-encoding', 'UTF-8', '-d', str(out), str(stub), str(JAVA / 'ui/ShareTable.java'), str(test)],
                               capture_output=True, text=True, encoding='utf-8', errors='replace')
            self.assertEqual(c.returncode, 0, c.stderr)
            r = subprocess.run(['java', '-Dfile.encoding=UTF-8', '-cp', str(out), 'dev.peanuts.ui.ShareTableJvmTest'],
                               capture_output=True, text=True, encoding='utf-8', errors='replace', timeout=60)
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')

    def test_chinese_stand_in_rule(self):
        links = read(JAVA / 'ui/ShareLinks.java')
        self.assertIn('shareTable.standIns(kinIndex(context), RegionalResolver.chineseReleases(context), ZhStatus.noChinese(context))', links)
        self.assertIn('static boolean chineseStandIn(', links)
        table = read(JAVA / 'ui/ShareTable.java')
        for m in ('Set<String> instead', 'ShareTable standIns(Map<String, List<String>> kin, Set<String> chineseReleases, Set<String> noChinese)',
                  'boolean chineseStandIn(', 'Set<String> chineseStandIns(', 'if (instead.contains(k)) return stoodPending.contains(k);',
                  'Map<String, String> s = stood.get(k);'):
            self.assertIn(m, table)


class GamePageRemoveAndRelink(unittest.TestCase):
    def test_game_sheet_actions(self):
        sheet = read(JAVA / 'ui/GameSheet.java')
        for m in ('private void removeCard()', '从游戏列表移除', 'private void confirmRemoveFromList()',
                  'private String listedGameDir()', 'private void relinkBase()', '重新选择文件',
                  'b == null || baseGone ? new Object[] {"重新选择文件"', 'Library.forgetScanned(titleId)',
                  'GamePagePort.removeListed(a, titleId, listed)', 'GamePagePort.relink(a, titleId, name, listedGameDir(), pack)',
                  'removeCard();'):
            self.assertIn(m, sheet)

    def test_supporting_methods(self):
        port = read(JAVA / 'app/GamePagePort.java')
        self.assertIn('public static boolean relink(android.app.Activity activity, String titleId, String name, String gameDir, String packDir)', port)
        self.assertIn('main.relink(game);', port)
        lib = read(JAVA / 'ui/Library.java')
        self.assertIn('static void forgetScanned(String titleId)', lib)
        self.assertIn('lastTitles = kept;', lib)
        self.assertIn('lib.titles = kept2;', lib)


class RetryOpensGamePage(unittest.TestCase):
    def test_own_stopped_and_builds_open(self):
        h = read(JAVA / 'build/BuildHistory.java')
        self.assertIn('public boolean ownStopped() { return stopped() && !mods; }', h)
        page = read(JAVA / 'ui/BuildsPage.java')
        for m in ('last.ownStopped() && pageHere(a, titleId)', 'GameSheet.open(a, titleId);', 'private static boolean pageHere(Activity a, String titleId)',
                  'if (last != null) tab = HISTORY;'):
            self.assertIn(m, page)


class ForkSourceLabel(unittest.TestCase):
    def test_yukio_label(self):
        prefs = read(JAVA / 'app/Prefs.java')
        self.assertIn('public static final String FORK = "yukio版";', prefs)
        self.assertIn('static String buildLine()', prefs)
        self.assertIn('return buildId() + " · " + FORK;', prefs)
        self.assertIn('return BuildConfig.NX_PEANUTS_ID + " · " + FORK;', prefs)
        main = read(JAVA / 'app/MainActivity.java')
        self.assertIn('Prefs.buildLine()', main)
        self.assertIn('Prefs.FORK', main)
        self.assertIn('本版本是 " + Prefs.FORK + "：在 Peanuts Native 基础上修改', main)
        self.assertIn('NX_COMMIT', main)
        about = read(JAVA / 'ui/AboutPage.java')
        self.assertIn('dev.peanuts.app.Prefs.FORK', about)
        self.assertIn('本版本是 " + dev.peanuts.app.Prefs.FORK + "：在 Peanuts Native 基础上修改', about)
        panel = read(JAVA / 'ui/BottomPanel.java')
        self.assertIn('dev.peanuts.app.Prefs.FORK', panel)
        for path in ('app/Prefs.java', 'app/MainActivity.java', 'ui/AboutPage.java', 'ui/BottomPanel.java'):
            self.assertNotIn('花生汉化工程', read(JAVA / path), path)
            self.assertNotIn('4f2eb7ffd003', read(JAVA / path), path)


if __name__ == '__main__':
    unittest.main()
