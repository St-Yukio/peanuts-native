"""Per-game Rumble strength (Game settings › Controls and the in-game panel's Controls tab, under Rumble): Vibe's curve and
duty-cycle waveform, the controller's own one-shot, Prefs.rumblePct (default 20 %, per title ID), the two sliders with
their samples, and the removal of the Controllers page's old Off/Weak/Normal/Strong levels. The Vibe math is run on the
JVM with small Android stubs (skipped without a JDK)."""
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main/java/dev/peanuts'
CONTROLLERS = APP / 'controllers'
TESTS = REPO / 'tests'


def read(p):
    return Path(p).read_text(encoding='utf-8')


STUBS = {
    'android/os/Build.java': '''package android.os;
public class Build { public static class VERSION { public static final int SDK_INT = 33; } }
''',
    'android/os/SystemClock.java': '''package android.os;
public class SystemClock { public static long now = 1000; public static long uptimeMillis() { return now; } }
''',
    'android/os/VibrationAttributes.java': '''package android.os;
public class VibrationAttributes { public static final int USAGE_TOUCH = 1, USAGE_MEDIA = 2; public static VibrationAttributes createForUsage(int u) { return new VibrationAttributes(); } }
''',
    'android/os/VibrationEffect.java': '''package android.os;
public class VibrationEffect {
    public final int kind; public final long ms; public final int amp; public final long[] timings; public final int[] amps;
    public VibrationEffect(int kind, long ms, int amp, long[] timings, int[] amps) { this.kind = kind; this.ms = ms; this.amp = amp; this.timings = timings; this.amps = amps; }
    public static VibrationEffect createOneShot(long ms, int amp) { return new VibrationEffect(1, ms, amp, null, null); }
    public static VibrationEffect createWaveform(long[] t, int[] a, int repeat) { return new VibrationEffect(2, 0, 0, t, a); }
}
''',
    'android/os/Vibrator.java': '''package android.os;
public class Vibrator {
    public boolean has = true;
    public StringBuilder log = new StringBuilder();
    public VibrationEffect last;
    public boolean hasVibrator() { return has; }
    public void vibrate(VibrationEffect e) { last = e; log.append("v").append(e.kind).append(":").append(e.ms).append(":").append(e.amp).append(";"); }
    public void vibrate(VibrationEffect e, VibrationAttributes a) { vibrate(e); }
    public void cancel() { log.append("cancel;"); }
}
''',
    'android/os/VibratorManager.java': '''package android.os;
public class VibratorManager {
    public Vibrator v;
    public VibratorManager(Vibrator v) { this.v = v; }
    public Vibrator getDefaultVibrator() { return v; }
    public int[] getVibratorIds() { return v == null || !v.has ? new int[0] : new int[] {0}; }
}
''',
    'android/content/Context.java': '''package android.content;
import android.os.Vibrator; import android.os.VibratorManager;
public class Context {
    public static final String VIBRATOR_MANAGER_SERVICE = "vibrator_manager";
    public final Vibrator phone = new Vibrator();
    public final VibratorManager manager = new VibratorManager(phone);
    public Context getApplicationContext() { return this; }
    public Object getSystemService(String name) { return manager; }
}
''',
    'android/view/InputDevice.java': '''package android.view;
import android.os.VibratorManager;
public class InputDevice {
    public static final int SOURCE_GAMEPAD = 0x401, SOURCE_JOYSTICK = 0x10;
    public static InputDevice[] DEVICES = new InputDevice[0];
    public static int[] getDeviceIds() { int[] ids = new int[DEVICES.length]; for (int i = 0; i < ids.length; i++) ids[i] = i + 1; return ids; }
    public static InputDevice getDevice(int id) { return id >= 1 && id <= DEVICES.length ? DEVICES[id - 1] : null; }
    public final int sources; public final VibratorManager vm;
    public InputDevice(int sources, VibratorManager vm) { this.sources = sources; this.vm = vm; }
    public int getSources() { return sources; }
    public VibratorManager getVibratorManager() { return vm; }
}
''',
    'dev/peanuts/app/VibeJvmMain.java': '''package dev.peanuts.app;
import android.content.Context;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.InputDevice;

public class VibeJvmMain {
    static int n;
    static void yes(boolean b, String what) { n++; if (!b) throw new AssertionError(what); }
    static void eq(long want, long got, String what) { n++; if (want != got) throw new AssertionError(what + ": want " + want + " got " + got); }
    public static void main(String[] a) {
        eq(5, Vibe.STEP, "step");
        eq(20, Vibe.DEFAULT_PCT, "default");
        eq(21, Vibe.STEP_NAMES.length, "names");
        yes(Vibe.STEP_NAMES[0].equals("0%") && Vibe.STEP_NAMES[4].equals("20%") && Vibe.STEP_NAMES[20].equals("100%"), "names' words");
        yes(Math.abs(Vibe.curve(0)) < 1e-6f && Math.abs(Vibe.curve(100) - 1f) < 1e-6f, "curve ends");
        yes(Math.abs(Vibe.curve(20) - 0.08944272f) < 1e-4f, "curve(20) steeper than straight");
        eq(5, Vibe.onMs(20), "on at 20 %");
        eq(20, Vibe.offMs(20), "off at 20 %");
        eq(12, Vibe.onMs(100), "on at 100 %");
        eq(23, Vibe.phoneAmp(255, 20), "phone amplitude at 20 %");
        eq(0, Vibe.phoneAmp(255, 0), "phone silent at 0 %");
        eq(51, Vibe.padAmp(1f, 20), "pad amplitude at 20 % (linear)");
        eq(0, Vibe.padAmp(1f, 0), "pad silent at 0 %");
        VibrationEffect one = Vibe.wave(2000, 200, 100);
        eq(1, one.kind, "100 % is one continuous burst");
        eq(2000, one.ms, "one-shot length");
        eq(200, one.amp, "one-shot amplitude");
        VibrationEffect w = Vibe.wave(2000, 200, 20);
        eq(2, w.kind, "20 % is bursts and gaps");
        eq(5, w.timings[1], "burst length");
        eq(20, w.timings[2], "gap length");
        eq(200, w.amps[1], "burst amplitude");
        eq(0, w.amps[2], "gap silent");
        eq(161, w.timings.length, "80 bursts fill 2 s");

        // a connected controller with its own motor samples the setting (plain one-shot, linear); the phone stays silent
        Context c = new Context();
        Vibrator padVib = new Vibrator();
        InputDevice.DEVICES = new InputDevice[] {new InputDevice(InputDevice.SOURCE_GAMEPAD, new VibratorManager(padVib))};
        SystemClock.now = 1000;
        Vibe.preview(c, 70, 1f, 20);
        yes(padVib.log.toString().equals("v1:400:51;"), "pad sample: " + padVib.log);
        yes(c.phone.log.length() == 0, "the phone stays silent while a pad samples");
        SystemClock.now = 1200;
        Vibe.preview(c, 70, 1f, 0);
        yes(padVib.log.toString().endsWith("cancel;"), "0 % cancels the pad");
        // no controller: the phone plays the burst waveform at the curve's share
        InputDevice.DEVICES = new InputDevice[0];
        SystemClock.now = 1400;
        Vibe.preview(c, 70, 1f, 20);
        eq(2, c.phone.last.kind, "phone sample is a waveform");
        eq(23, c.phone.last.amps[1], "phone sample amplitude");
        eq(5, c.phone.last.timings[1], "phone sample burst");
        eq(20, c.phone.last.timings[2], "phone sample gap");
        SystemClock.now = 1600;
        Vibe.preview(c, 70, 1f, 100);
        eq(1, c.phone.last.kind, "100 % sample is one continuous burst");
        eq(255, c.phone.last.amp, "100 % sample amplitude");
        System.out.println("ok " + n);
    }
}
''',
}


class Source(unittest.TestCase):
    def test_vibe(self):
        s = read(APP / 'app/Vibe.java')
        for m in ('static final int STEP = 5;', 'static final int DEFAULT_PCT = 20;', 'static String[] stepNames()',
                  'static float curve(int pct)', 'Math.pow(pct / 100f, 1.5f)', 'static int phoneAmp(int raw, int pct)',
                  'static int padAmp(float level, int pct)', 'static int onMs(int pct)', 'static int offMs(int pct)',
                  'static VibrationEffect wave(int lenMs, int amp, int pct)', 'if (pct >= 95) return VibrationEffect.createOneShot(lenMs, amp);',
                  'VibrationEffect.createWaveform(timings, amps, -1)', 'static void preview(Context c, int ms, float level, int pct)',
                  'VibrationEffect.createOneShot(PAD_MS, amp)', 'if (pad != null && pad != motor(c))', 'static Vibrator pad(Context c)',
                  'static synchronized Vibrator motor(Context c)', 'VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)'):
            self.assertIn(m, s)

    def test_prefs(self):
        p = read(APP / 'app/Prefs.java')
        self.assertIn('static int rumblePct(Context c, String titleId) { return Math.max(0, Math.min(100, of(c).getInt(gameKey("rumble_pct", titleId), Vibe.DEFAULT_PCT))); }', p)
        self.assertIn('static void rumblePct(Context c, String titleId, int pct)', p)
        self.assertIn('"lsfg", "rumble_pct"}', p, 'Reset to defaults clears the game\'s own strength too')
        self.assertNotIn('rumblePctOwn', p)
        self.assertNotIn('rumblePctClear', p)

    def test_rumble(self):
        r = read(APP / 'app/Rumble.java')
        for m in ('Rumble(Context c, String titleId)', 'this.titleId = titleId;', 'Prefs.rumblePct(context, titleId)',
                  'int amp = Vibe.phoneAmp(raw, pct);', 'int amp = Vibe.padAmp(e.out, pct);', 'VibrationEffect fx = Vibe.wave(2_000, amp, pct);',
                  'private static final int PAD_MS = 400;', 'private static final long PAD_RENEW_NS = 250_000_000L;',
                  'private boolean phoneMotor(Motor m)', '((Vib) motor).vibratePhone(amp, pct)', 'v.vibrate(VibrationEffect.createOneShot(PAD_MS, amp));',
                  'e.now = Math.max(0, Math.min(1, intensity));', 'int least = Math.max(2, Math.round(amp * 0.04f));'):
            self.assertIn(m, r)
        self.assertNotIn('PadSetup.RUMBLE[', r, 'a controller follows the game\'s own strength, not a level on the Controllers page')
        self.assertNotIn('gain.put', r)
        self.assertNotIn('Map<Integer, Float> gain', r)
        ga = read(APP / 'app/GameActivity.java')
        self.assertIn('if (Prefs.rumble(this, id)) startRumble();', ga)
        self.assertIn('if (rumble == null && on) startRumble();', ga)
        self.assertIn('new Rumble(this, titleId())', ga)

    def test_game_settings_row(self):
        gs = read(APP / 'app/GameSettings.java')
        self.assertIn('"震动强度"', gs)
        self.assertIn('controls.add(new Ui.Setting(a, "📳", "震动", null)', gs)
        self.assertLess(gs.index('"震动"'), gs.index('rumbleStrength(a, controls, id);'), 'the strength slider sits under Rumble')
        self.assertLess(gs.index('rumbleStrength(a, controls, id);'), gs.index('"按键映射"'), 'and above Button mapping')
        for m in ('private static Ui.Setting rumbleStrength(MainActivity a, Section s, String id)',
                  'Ui.Setting row = new Ui.Setting(a, "🎚️", "震动强度", null);',
                  'row.view.setClickable(false);', 'row.view.setFocusable(false);',
                  'row.value(Prefs.rumblePct(a, id) + "%");',
                  '.note("游戏振动在手机或手柄上的强弱；不影响屏幕虚拟按键的触感")',
                  's.add(row);', 'SeekBar bar = new SeekBar(a);', 'bar.setMax(100 / Vibe.STEP);',
                  'bar.setProgress(Prefs.rumblePct(a, id) / Vibe.STEP);', 'bar.setContentDescription("震动强度");',
                  'row.value((v * Vibe.STEP) + "%");', 'Prefs.rumblePct(a, id, pct);', 'Vibe.preview(a, 70, 1f, pct);',
                  's.rows.addView(bar);'):
            self.assertIn(m, gs)
        self.assertNotIn('StepSlider.dialog(a, "震动强度"', gs, 'no dialog: the bar is inline, as the on-screen controls\' sliders')
        self.assertNotIn('rumblePct(a, g, again)', gs)
        self.assertNotIn('"默认（', gs[gs.index('private static Ui.Setting rumbleStrength'):gs.index('private static void motionSens')], 'no default switch for the strength row')

    def test_ingame_controls_row(self):
        side = read(APP / 'app/SidePanel.java')
        for m in ('k.toggle(0, "rumble", "震动", "游戏在控制器或手机上的振动。", Prefs.rumble(act, g)',
                  'k.notches(0, "haptics", "震动强度", "游戏振动在手机或手柄上的强弱。", strengthEnds, Prefs.rumblePct(act, g) / Vibe.STEP, i -> Vibe.STEP_NAMES[i], i -> {',
                  'int pct = i * Vibe.STEP;', 'Prefs.rumblePct(act, g, pct);', 'Vibe.preview(act, 70, 1f, pct);',
                  'strengthEnds[0] = "较弱";', 'strengthEnds[strengthEnds.length - 1] = "较强";'):
            self.assertIn(m, side)
        self.assertLess(side.index('k.toggle(0, "rumble", "震动"'), side.index('"震动强度"'), 'the strength row sits under Rumble')
        self.assertLess(side.index('"震动强度"'), side.index('"体感灵敏度"'), 'the strength row comes before the motion sensitivity row')
        self.assertIn('k.notches(0, "tilt", "体感灵敏度", "倾斜时游戏响应的强弱。", ends, Prefs.motionSens(act, g), i -> Prefs.MOTION_NAMES[i]', side)

    def test_game_areas_and_help(self):
        areas = read(APP / 'ui/GameAreas.java')
        self.assertIn('group(CONTROLS, "控制", "震动", "rumble", "震动强度", "haptics",', areas)
        help_ = read(APP / 'ui/GameHelp.java')
        self.assertIn('m.put("震动强度", "游戏自身的振动在手机或手柄上的强弱。不影响屏幕虚拟按键的触感。");', help_)

    def test_controllers_page_levels_removed(self):
        page = read(CONTROLLERS / 'ControllersActivity.java')
        for m in ('PadSetup.RUMBLE', 'RUMBLE_NAMES', 'rumbleRow', 'rumbleActive'):
            self.assertNotIn(m, page)
        pad = read(CONTROLLERS / 'PadSetup.java')
        self.assertNotIn('public static final float[] RUMBLE', pad)
        self.assertNotIn('public static final String[] RUMBLE_NAMES', pad)
        self.assertIn('public int rumble = 2;', pad, 'the old field stays so saved setups decode')


class Jvm(unittest.TestCase):
    def test_vibe_math(self):
        javac = shutil.which('javac')
        if not javac:
            self.skipTest('no javac')
        with tempfile.TemporaryDirectory() as t:
            root = Path(t)
            files = []
            for rel, code in STUBS.items():
                f = root / rel
                f.parent.mkdir(parents=True, exist_ok=True)
                f.write_text(code, encoding='utf-8')
                files.append(str(f))
            files.append(str(APP / 'app/Vibe.java'))
            subprocess.run([javac, '-encoding', 'UTF-8', '-d', str(root / 'out')] + files, check=True, capture_output=True, text=True)
            r = subprocess.run(['java', '-Dfile.encoding=UTF-8', '-cp', str(root / 'out'), 'dev.peanuts.app.VibeJvmMain'], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
            self.assertTrue(r.stdout.startswith('ok '), r.stdout)


if __name__ == '__main__':
    unittest.main()
