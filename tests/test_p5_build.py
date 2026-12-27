"""P5-3 build pipeline: kit protection (c448), the phone-made shaders step and build progress fixes (c443/c450),
the readiness gate, the key hint wrapping layout and the build port."""
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src'
JAVA = APP / 'main/java/dev/peanuts'
JVM = APP / 'jvmtest/java/dev/peanuts'


def read(p):
    return Path(p).read_text(encoding='utf-8')


class KitProtection(unittest.TestCase):
    def test_own_versions_asset(self):
        asset = APP / 'main/assets/kits/own-versions.tsv'
        self.assertTrue(asset.is_file(), 'the bundled kit versions list')
        lines = read(asset).splitlines()
        self.assertTrue(lines[0].startswith('# bundled kit versions\tformat 1'), lines[0])
        rows = [l.split('\t') for l in lines if l and not l.startswith('#')]
        titles = set(read(REPO / 'release/release-titles.txt').split())
        self.assertEqual(len(rows), len(titles))
        for c in rows:
            self.assertEqual(len(c), 2, c)
            self.assertRegex(c[0], r'^[0-9A-F]{16}$')
            self.assertRegex(c[1], r'^\d+\.\d+\.\d+')
        self.assertEqual({c[0] for c in rows}, titles)
        self.assertIn(['0100E870163CA000', '1.0.2'], rows)

    def test_kits_own_versions_and_changes(self):
        s = read(JAVA / 'build/Kits.java')
        for m in ('OWN_VERSIONS = "kits/own-versions.tsv"', 'OWN_CHANGES', 'readOwnVersions(Context c)', 'parseOwnVersions(String text)',
                  'public static String ownChange(String titleId)', 'open(OWN_VERSIONS)', 'latest(e.getValue())'):
            self.assertIn(m, s)
        self.assertIn('# bundled kit versions', s)
        self.assertIn('format 1', s)
        for m in ('"01003D100E9C6000", "加入了对 4.05 更新的支持"', '"0100F3400332C000", "加入了对 2.1.0 更新的支持"'):
            self.assertIn(m, s)
        self.assertIn('ownVersions = readOwnVersions(c);', s)

    def test_batman_kit_1_0_2(self):
        game = read(REPO / 'games/0100E870163CA000/game.tsv')
        self.assertIn('\nbaseline\t3\n', game)
        notes = read(REPO / 'kits/games/0100E870163CA000.tsv')
        self.assertIn('version\t1.0.2\t', notes)
        self.assertIn('changed\t', notes)
        r = subprocess.run([sys.executable, 'scripts/kits.py', 'next', '--check', '--only', '0100E870163CA000'], cwd=REPO, capture_output=True, text=True)
        self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
        self.assertNotIn('0100E870163CA000', r.stdout, 'the kit notes stand for the tree as it is')

    def test_kit_ask_and_pages(self):
        ask = read(JAVA / 'ui/KitAsk.java')
        for m in ('OWN_CHANGE_CARD', 'static void keepOwn(Activity a, String titleId, String name, String version, Runnable go, Runnable gone)',
                  'static void get(Activity a, KitShelf.Item i, dev.peanuts.build.KitRun.Says says, String version, Runnable go)',
                  '不建议给这个游戏换用官方套件', '汉化版给这个游戏改过内置的配置：', '暂不使用', '仍然使用',
                  'keepOwn(a, i.titleId, i.name, version, () -> asked(a, i, says, version, go), null);'):
            self.assertIn(m, ask)
        self.assertNotIn('OWN_CHANGE_CARD =', read(JAVA / 'ui/KitShelf.java'))
        versions = read(JAVA / 'ui/KitVersions.java')
        self.assertIn('KitAsk.keepOwn(a, i.titleId, i.name, v.version, go, null)', versions)
        page = read(JAVA / 'ui/KitsPage.java')
        for m in ('Kits.ownChange(i.titleId) == null', '没有自动更新', '改过内置的配置，更新官方套件会把修改覆盖', '请在列表里单独点它的「更新」'):
            self.assertIn(m, page)
        gp = read(JAVA / 'ui/GamePage.java')
        for m in ('Kits.ownChange(titleId)', 'PnkStore.installedMeta(context, titleId)', '官方套件已覆盖汉化版的修改', 'KitsPage.open((Activity) context, false)'):
            self.assertIn(m, gp)


class BuildProgress(unittest.TestCase):
    def test_capture_step_in_history(self):
        s = read(JAVA / 'build/BuildHistory.java')
        for m in ('IMPORT = 0, CODE = 1, FIND = 2, SHADERS = 3, CAPTURE = 4, FINISH = 5, COMPANION = 6, STEPS = 7',
                  'OLD_FIELDS', 'oldStep(int s)', 'return s < CAPTURE ? s : s + 1;'):
            self.assertIn(m, s)
        steps = read(JAVA / 'ui/BuildSteps.java')
        self.assertIn('"正在完成图形设置"', steps)
        self.assertIn('if (step == BuildHistory.CAPTURE) return n.stage == BuildHistory.CAPTURE;', steps)
        self.assertIn('p.titleId = titleId == null ? "" : titleId;', steps)
        pipe = read(JAVA / 'build/BuildPipeline.java')
        for m in ('case BuildHistory.CAPTURE: return BuildPercent.CAPTURE;', 'static void captureStage()', 'static void rewind(int s)'):
            self.assertIn(m, pipe)
        svc = read(JAVA / 'build/BuildService.java')
        for m in ('BuildPipeline.captureStage();', 'BuildPipeline.rewind(BuildHistory.FIND);', 'progress("prepare", percent.finish(BuildPercent.CAPTURE, SystemClock.elapsedRealtime()), "正在完成图形设置");',
                  'BuildTime.measured(h == null ? null : h.list(), r.titleId)'):
            self.assertIn(m, svc)

    def test_time_prefers_the_games_own_builds(self):
        t = read(JAVA / 'build/BuildTime.java')
        for m in ('public String titleId = "";', 'private static List<BuildHistory.Record> own(List<BuildHistory.Record> h, String titleId)',
                  'e.ms[BuildHistory.CAPTURE] = capture > 0 ? capture : -1;', 'static double[] measured(List<BuildHistory.Record> history, String titleId)',
                  'm[BuildPercent.CAPTURE] = seconds(own, h, BuildHistory.CAPTURE);'):
            self.assertIn(m, t)

    def test_percent_counts_and_wait(self):
        p = read(JAVA / 'build/BuildPercent.java')
        for m in ('private final boolean[] counted', 'private final double[] wait',
                  'if (counted[i] && i != SHADERS && i == cur)', 'if (total[j] > 0) counted[i] = true;',
                  'synchronized double seconds(int part) { return Math.max(0, wall[part] - wait[part]); }',
                  'if (counted[i] && f[i] >= 1 && i != cur) wait[i] += dt;'):
            self.assertIn(m, p)


class LaunchAndIngame(unittest.TestCase):
    def test_readiness_gate_wired(self):
        gate = read(JAVA / 'launch/ReadinessGate.java')
        for m in ('AFTER_SURFACE_MS = 120', 'FALLBACK_MS = 350', 'boolean arm()', 'boolean onSurfaceReady()', 'boolean tryFire()', 'void cancel()'):
            self.assertIn(m, gate)
        ga = read(JAVA / 'app/GameActivity.java')
        for m in ('ReadinessGate', 'holdCoverMotion(true);', 'holdCoverMotion(false);', 'if (readinessGate.onSurfaceReady()) scheduleReadinessAfterFrame();',
                  'readinessGate.cancel();', 'scheduleReadinessAfterFrame();', 'ui.postDelayed(start, dev.peanuts.launch.ReadinessGate.FALLBACK_MS);'):
            self.assertIn(m, ga)
        cover = read(JAVA / 'ui/StartCover.java')
        for m in ('public static void holdMotion(boolean hold)', 'probeHold', 'setAnimating(false);'):
            self.assertIn(m, cover)

    def test_key_wrap_and_build_port(self):
        kw = read(JAVA / 'ingame/KeyWrap.java')
        for m in ('class Result', 'public final int[] x, y;', 'public static Result layout(int[] widths, int[] heights, int maxWidth, int hGap, int vGap)'):
            self.assertIn(m, kw)
        bp = read(JAVA / 'ui/BuildPort.java')
        for m in ('PIPELINE_CLASS = "dev.peanuts.build.BuildPipeline"', 'interface Listener', 'static BuildPort get()', 'final class Stub',
                  '此应用版本无法在手机上构建游戏。', '构建无法启动。请再次点按“构建”。'):
            self.assertIn(m, bp)
        for f in ('ingame/KeyWrap.java', 'launch/ReadinessGate.java', 'ui/BuildPort.java'):
            src = read(JAVA / f)
            self.assertNotIn('ExternalSyntheticLambda', src, f)
            self.assertNotIn('JADX', src, f)


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class PureJvm(unittest.TestCase):
    def run_test(self, cls, src, test):
        with tempfile.TemporaryDirectory() as d:
            c = subprocess.run(['javac', '-Xlint:all,-serial', '-Werror', '-encoding', 'UTF-8', '-d', d, str(REPO / src), str(REPO / test)],
                               capture_output=True, text=True, encoding='utf-8', errors='replace')
            self.assertEqual(c.returncode, 0, c.stderr)
            r = subprocess.run(['java', '-Dfile.encoding=UTF-8', '-cp', d, cls], capture_output=True, text=True, timeout=120)
            self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')

    def test_key_wrap(self):
        self.run_test('dev.peanuts.ingame.KeyWrapJvmTest', 'app/src/main/java/dev/peanuts/ingame/KeyWrap.java',
                      'app/src/jvmtest/java/dev/peanuts/ingame/KeyWrapJvmTest.java')

    def test_readiness_gate(self):
        self.run_test('dev.peanuts.launch.ReadinessGateJvmTest', 'app/src/main/java/dev/peanuts/launch/ReadinessGate.java',
                      'app/src/jvmtest/java/dev/peanuts/launch/ReadinessGateJvmTest.java')
