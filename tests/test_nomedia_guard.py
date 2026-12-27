"""P5-4 无媒体防护：NoMediaGuard 接入（NxApp/SaveGuard/SaveUi/BuildService）、companion/Games 可见性、
暂缓边界（不隐藏 companionRoot、不接 Installer；PureMode/CheatGuard/Pchtxt 已移入 DEFERRED）。"""
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main/java'
JAVA = APP / 'dev/peanuts'
PLANS = REPO / 'fork/plans/2026-12-26-replication'


def read(p):
    return Path(p).read_text(encoding='utf-8')


class NoMediaGuardWiring(unittest.TestCase):
    def test_class(self):
        p = JAVA / 'NoMediaGuard.java'
        self.assertTrue(p.is_file())
        s = read(p)
        for m in ('public static boolean hide(Context context, File file)', 'public static boolean hideSaveContainer(Context context, File file)',
                  'public static void protectApp(Context context)', 'NoMedia.hide(file)', 'NoMedia.hideSaveContainer(file)',
                  'MediaScannerConnection.scanFile', 'SyncKeys.LAUNCHER', 'NspDirect.MANIFEST', 'Games.load(context)',
                  'PeanutsPrefs.buildDirs(context)', 'PeanutsPrefs.gameDirs(context)', 'isMainProcess()', 'folder_save_', 'folder_pack_',
                  'sweepGameHome', 'sweepPeanutsSubdirs'):
            self.assertIn(m, s)
        self.assertNotIn('ExternalSyntheticLambda', s)
        self.assertNotIn('JADX', s)
        self.assertNotIn('hideInto(entry.companionRoot', s, 'the companion folder hiding branch stays deferred (DEFERRED §1.4)')

    def test_games_visible(self):
        s = read(JAVA / 'companion/Games.java')
        for m in ('public final class Games', 'public static final class Entry', 'public final String titleId, name, gameDir, packDir;',
                  'public File companionRoot()', 'public static List<Entry> load(Context c)'):
            self.assertIn(m, s)

    def test_call_sites(self):
        nx = read(JAVA / 'app/NxApp.java')
        self.assertEqual(nx.count('NoMediaGuard.protectApp(this);'), 1, 'every process start protects the app folders')
        sg = read(JAVA / 'app/SaveGuard.java')
        self.assertIn('import dev.peanuts.NoMediaGuard;', sg)
        self.assertEqual(sg.count('NoMediaGuard.hideSaveContainer(a, to);'), 1)
        su = read(JAVA / 'app/SaveUi.java')
        self.assertIn('import dev.peanuts.NoMediaGuard;', su)
        self.assertEqual(su.count('NoMediaGuard.hideSaveContainer(a, to);'), 2, 'save backup and save delete')
        svc = read(JAVA / 'build/BuildService.java')
        self.assertIn('import dev.peanuts.NoMediaGuard;', svc)
        self.assertEqual(svc.count('NoMediaGuard.hide(this, '), 4, 'direct import dir + destination, prepare work + destination')
        for m in ('NoMediaGuard.hide(this, directDir);', 'NoMediaGuard.hide(this, work);', 'if (destination != null && destination.isDirectory()) NoMediaGuard.hide(this, destination);'):
            self.assertIn(m, svc)

    def test_installer_and_deferred(self):
        inst = read(JAVA / 'companion/Installer.java')
        self.assertNotIn('NoMediaGuard', inst, 'companion package hiding stays deferred')
        self.assertFalse((JAVA / 'PureMode.java').exists())
        self.assertFalse((JAVA / 'app/CheatGuard.java').exists())
        self.assertFalse((JAVA / 'mods/Pchtxt.java').exists())
        deferred = read(PLANS / '2026-12-26-DEFERRED-companion-kits.md')
        for m in ('## 5. PureMode / 纯净版', '## 6. CheatGuard / Pchtxt', 'PadChannel', 'packer/ips.py'):
            self.assertIn(m, deferred)
        plan = read(PLANS / '2026-12-26-P5-build-uninstall-pure-builtin.md')
        self.assertIn('### P5-4 无媒体防护（H `NoMedia` / `NoMediaGuard`）', plan)
        self.assertIn('`PureMode`/纯净版已移入暂缓', plan)


class NoMediaTests(unittest.TestCase):
    def test_existing_nomedia_tests_pass(self):
        # NoMedia 工具本身的契约由 tests.test_uninstall 覆盖；这里只确认工具存在 .nomedia 判定与写入方法
        s = read(JAVA / 'NoMedia.java')
        for m in ('public static boolean hide(File file)', 'public static File hideSaveContainer(File file)',
                  'public static boolean isTitleIdDir(String str)', 'public static boolean isWorkDirName(String str)'):
            self.assertIn(m, s)


if __name__ == '__main__':
    unittest.main()
