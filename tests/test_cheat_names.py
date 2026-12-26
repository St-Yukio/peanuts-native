"""Goldfinger names (dev.peanuts.mods.CheatNames, c450): mojibake repair, Nintendo private-use glyphs to text, the
zh-names/zh-words tables, and the calls that show cheat names in CheatsPage, ModsTab and the in-game panel."""
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
MODS = REPO / 'app/src/main/java/dev/peanuts/mods'
LAUNCHER = REPO / 'app/src/main/java/dev/peanuts/app'

STUB_CONTEXT = """package android.content;
public class Context { public android.content.res.AssetManager getAssets() { return new android.content.res.AssetManager(); } }
"""
STUB_ASSET = """package android.content.res;
public class AssetManager {
    public java.io.InputStream open(String p) throws java.io.IOException {
        String base = System.getProperty("peanuts.repo");
        return new java.io.FileInputStream(base + "/app/src/main/" + (p.startsWith("assets/") ? p : "assets/" + p));
    }
}
"""
STUB_LOG = """package android.util;
public class Log { public static int w(String t, String m) { return 0; } }
"""
TEST = """package dev.peanuts.mods;
public class CheatNamesJvmTest {
    static void eq(String what, Object got, Object want) { if (!String.valueOf(want).equals(String.valueOf(got))) throw new AssertionError(what + ": " + got + " != " + want); }
    public static void main(String[] args) throws Exception {
        eq("clean numbered", CheatNames.clean("#01. Infinite Health"), "01. Infinite Health");
        eq("icon SL", CheatNames.icons(new String(new char[] {0xE0A8})), "SL");
        eq("mojibake ZL", CheatNames.clean(CheatNames.fixMojibake("\\u00ee\\u201a\\u00a6")), "ZL");
        eq("res", CheatNames.engine("Handheld RRS 75% (720p)", new java.util.ArrayList<>()), "掌机分辨率缩放 75%（720p）");
        eq("fps", CheatNames.engine("60 FPS default", new java.util.ArrayList<>()), "60 帧（默认）");
        eq("contrast", CheatNames.engine("Contrast 20%", new java.util.ArrayList<>()), "对比度 20%");
        android.content.Context c = new android.content.Context();
        eq("dict", CheatNames.zh(c, "# money/miles x100"), "# 金钱/里程 x100");
        eq("words", CheatNames.zh(c, "Infinite Health bar ON"), "无限生命槽（开启）");
        System.out.println("ok");
    }
}
"""


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'needs a JDK')
class CheatNamesJvm(unittest.TestCase):
    def test_cheat_names(self):
        with tempfile.TemporaryDirectory() as t:
            d = Path(t)
            (d / 'src/android/content/res').mkdir(parents=True)
            (d / 'src/android/util').mkdir(parents=True)
            (d / 'src/dev/peanuts/mods').mkdir(parents=True)
            (d / 'classes').mkdir()
            (d / 'src/android/content/Context.java').write_text(STUB_CONTEXT, encoding='utf-8')
            (d / 'src/android/content/res/AssetManager.java').write_text(STUB_ASSET, encoding='utf-8')
            (d / 'src/android/util/Log.java').write_text(STUB_LOG, encoding='utf-8')
            (d / 'src/dev/peanuts/mods/CheatNamesJvmTest.java').write_text(TEST, encoding='utf-8')
            sources = [*(d / 'src').rglob('*.java'), MODS / 'CheatNames.java']
            r = subprocess.run(['javac', '-encoding', 'UTF-8', '-d', str(d / 'classes'), *map(str, sources)], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stderr)
            r = subprocess.run(['java', '-Dfile.encoding=UTF-8', f'-Dpeanuts.repo={REPO}', '-cp', str(d / 'classes'), 'dev.peanuts.mods.CheatNamesJvmTest'],
                               capture_output=True, text=True, encoding='utf-8')
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')


class Wiring(unittest.TestCase):
    def test_names_use_cheat_names(self):
        page = (MODS / 'CheatsPage.java').read_text(encoding='utf-8')
        self.assertIn('TextView t = PUi.text(a, CheatNames.zh(a, c.name)', page)
        self.assertIn('AlertDialog.Builder db = PUi.sheet(a, CheatNames.zh(a, c.name)', page)
        self.assertIn('TextView name = PUi.text(c, CheatNames.zh(c, ch.name)', page)
        tab = (MODS / 'ModsTab.java').read_text(encoding='utf-8')
        self.assertIn('name.setText(CheatNames.zh(c, b.cheat.name));', tab)
        self.assertIn('head(a, CheatNames.zh(a, g.heading))', tab)
        self.assertIn('CheatNames.zh(s.a, b.cheat.name).toLowerCase(Locale.ROOT).contains(want)', tab)
        panel = (LAUNCHER / 'SidePanel.java').read_text(encoding='utf-8')
        self.assertIn('dev.peanuts.mods.CheatNames.zh(act, e.name)', panel)
        self.assertTrue((REPO / 'app/src/main/assets/cheats/zh-names.tsv').is_file())
        self.assertTrue((REPO / 'app/src/main/assets/cheats/zh-words.tsv').is_file())
