"""Module A home Chinese names: Title.zhName/shown() feeding Library.Row.name, both Chinese and English in Home's Find,
pinyin-aware Name A-Z sorting and the Chinese pinyin initial on the letter rail / ZL-ZR jump."""
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
UI = REPO / 'app/src/main/java/dev/peanuts/ui'
JVM = REPO / 'app/src/jvmtest/java/dev/peanuts/ui'


class Wiring(unittest.TestCase):
    def read(self, name):
        return (UI / name).read_text(encoding='utf-8')

    def test_scanner_sets_and_shows_chinese_name(self):
        scanner = self.read('LibraryScanner.java')
        self.assertIn('String zhName = "";', scanner)
        self.assertIn('String shown() { return !zhName.isEmpty() ? zhName : !name.isEmpty() ? name : titleId; }', scanner)
        self.assertIn('t.zhName = GameNames.of(t.titleId, t.name);', scanner)
        self.assertIn('if (!Upstream.hasProfile(t.titleId) && registerRegional(t)) t.zhName = GameNames.of(t.titleId, t.name);', scanner)

    def test_home_rows_use_shown_and_search_both(self):
        lib = self.read('Library.java')
        self.assertIn('String name() { return title != null ? title.shown()', lib)
        self.assertIn('String rawName()', lib)
        self.assertIn('r.name().toLowerCase(Locale.ROOT).contains(q) || r.rawName().toLowerCase(Locale.ROOT).contains(q)', lib)
        self.assertIn('t.shown()', lib)
        self.assertNotIn('String name() { return title != null ? title.name : entry.name; }', lib)

    def test_other_surfaces_use_shown(self):
        sheet = self.read('GameSheet.java')
        for m in ('title.shown()', 't.shown()'):
            self.assertIn(m, sheet)
        self.assertIn('t.shown()', self.read('PackImportUi.java'))
        self.assertIn('t.shown()', self.read('LibrarySettings.java'))
        self.assertIn('t.shown()', self.read('BuildsPage.java'))

    def test_sort_and_letters_handle_chinese(self):
        sort = self.read('LibrarySort.java')
        self.assertIn('Collator.getInstance(Locale.CHINA)', sort)
        self.assertIn('collator.setStrength(Collator.PRIMARY)', sort)
        order = self.read('HomeOrder.java')
        for m in ('interface Pinyin', 'android.icu.text.Transliterator', 'Han-Latin; Latin-ASCII; Upper()', 'hanLetter'):
            self.assertIn(m, order)


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'no JDK')
class Jvm(unittest.TestCase):
    def run_test(self, sources, main):
        with tempfile.TemporaryDirectory(prefix='homezh_') as d:
            c = subprocess.run(['javac', '-encoding', 'UTF-8', '-Xlint:all', '-Werror', '-d', d] + [str(s) for s in sources], capture_output=True, text=True)
            self.assertEqual(c.returncode, 0, c.stderr)
            r = subprocess.run(['java', '-Dfile.encoding=UTF-8', '-cp', d, main], capture_output=True, text=True, timeout=60)
            self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
            self.assertRegex(r.stdout, r'^ok( \d+)?$')

    def test_home_order_chinese_pinyin(self):
        self.run_test([UI / 'HomeOrder.java', JVM / 'HomeOrderJvmTest.java'], 'dev.peanuts.ui.HomeOrderJvmTest')

    def test_library_sort_chinese_collator(self):
        self.run_test([UI / 'LibrarySort.java', JVM / 'LibrarySortJvmTest.java'], 'dev.peanuts.ui.LibrarySortJvmTest')


if __name__ == '__main__':
    unittest.main()
