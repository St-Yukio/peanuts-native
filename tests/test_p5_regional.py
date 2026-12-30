"""P5-2 regional releases: RegionalResolver/Aliases/SyncMerge data layer, the game table merge, and the wiring of
the alias lookup into library scanning, the catalog pages, share links and the build/scan fallbacks."""
import json
import os
import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main'
JAVA = APP / 'java/dev/peanuts'
JVM_TEST = REPO / 'app/src/jvmtest/java/dev/peanuts/build/P5RegionalJvmTest.java'

STUB_CONTEXT = '''package android.content;
public class Context { public android.content.res.AssetManager getAssets() { return null; } }
'''
STUB_ASSETS = '''package android.content.res;
import java.io.IOException;
import java.io.InputStream;
public class AssetManager { public InputStream open(String name) throws IOException { return null; } }
'''


class Classes(unittest.TestCase):
    def test_new_classes(self):
        for name in ('RegionalResolver', 'Aliases', 'GameListMerge', 'SyncKeys', 'SyncMerge', 'ThreeWay'):
            self.assertTrue((JAVA / 'build' / f'{name}.java').is_file(), name)
        resolver = (JAVA / 'build/RegionalResolver.java').read_text(encoding='utf-8')
        for m in ('class RegionalResolver', 'class ProfileEntry', 'class ScanHit', 'class ShaderMatch',
                  'sameBuild', 'mainSupported', 'hasBuild', 'sameGeneration', 'normKey', 'knownSource',
                  'verifiedSource', 'resolveScan', 'buildFamilyIndex', 'kinIndex', 'regionalShaderVerdict',
                  'missingShadersText'):
            self.assertIn(m, resolver)
        self.assertIn('0100D010190A8000', resolver)
        self.assertIn('01005A20190A6000', resolver)
        self.assertNotIn('ExternalSyntheticLambda', resolver)
        self.assertNotIn('new OpenOption[0]', (JAVA / 'build/Aliases.java').read_text(encoding='utf-8'))
        merge = (JAVA / 'build/SyncMerge.java').read_text(encoding='utf-8')
        for m in ('KEEP_BASE', 'NO_BASE', 'unionGameLists', 'gameList', 'fileNoBase', 'prefs('):
            self.assertIn(m, merge)


class Wiring(unittest.TestCase):
    def read(self, path):
        return (JAVA / path).read_text(encoding='utf-8')

    def test_profile_and_names(self):
        profile = self.read('app/Profile.java')
        for m in ('static Profile strict', 'aliasSource', 'static String served', 'forBuild', 'assetId', 'assetLayer', 'aliasVerified'):
            self.assertIn(m, profile)
        names = self.read('GameNames.java')
        self.assertIn('viaAlias', names)
        self.assertIn('id("0100D010190A8000", "火影忍者 疾风传 终极风暴 羁绊")', names)
        self.assertNotIn('0100D2D0190A4000', names)
        self.assertNotIn('NARUTO X BORUTO Ultimate Ninja STORM CONNECTIONS (US release)', names)
        self.assertIn('Aliases.source', self.read('ui/Upstream.java'))

    def test_library_scanner(self):
        scanner = self.read('ui/LibraryScanner.java')
        for m in ('registerRegional', 'probeMainBuilds', 'probeMainBuild', 'profileByBuild', 'aliasByNameOnly',
                  'profileMains', 'mainBuilds', 'mainSupported', 'RegionalResolver.hasBuild', 'Aliases.remember'):
            self.assertIn(m, scanner)
        self.assertIn('!Upstream.hasProfile(t.titleId)', scanner)
        self.assertIn('RegionalResolver.mainSupported', self.read('app/DumpLayout.java'))
        self.assertIn('Aliases.forget(c, titleId)', self.read('app/GamePagePort.java'))
        self.assertIn('Aliases.attach(this)', self.read('app/NxApp.java'))

    def test_ui_and_share(self):
        sheet = self.read('ui/GameSheet.java')
        self.assertIn('LibraryScanner.aliasByNameOnly', sheet)
        self.assertIn('本应用只是按名字猜测它是这款游戏的另一个区服版本', sheet)
        self.assertIn('LibraryScanner.mainSupported', sheet)
        share = self.read('ui/ShareLinks.java')
        self.assertIn('RegionalResolver.kinIndex', share)
        self.assertNotIn('GameNames.siblings', share)
        catalog = self.read('ui/GameCatalog.java')
        self.assertIn('static List<Entry> regions', catalog)
        page = self.read('ui/GameCatalogPage.java')
        self.assertIn('GameCatalog.regions(this, game)', page)
        self.assertIn('"区域版本"', page)
        about = self.read('ui/AboutPage.java')
        for m in ('GameNames.groupKey', 'GameNames.regionOf', 'private static String versionsLine(Shown', '本卡含 '):
            self.assertIn(m, about)

    def test_build_and_scan_alias_fallback(self):
        main = APP / 'java/dev/peanuts'
        on = REPO / 'app/src/ondevice/java/dev/peanuts/app'
        for f in ('build/Kits.java', 'build/Prepare.java', 'build/RuntimeShaders.java', 'build/RuntimeShaderMap.java', 'app/PackCheck.java'):
            self.assertIn('served', (main / f).read_text(encoding='utf-8'), f)
        self.assertIn('regionalShaderVerdict', (on / 'PackService.java').read_text(encoding='utf-8'))
        self.assertIn('Aliases.isAlias', (on / 'PackService.java').read_text(encoding='utf-8'))
        self.assertIn('missingShadersText', (on / 'Ondevice.java').read_text(encoding='utf-8'))
        self.assertIn('missingShadersText', (main / 'build/BuildService.java').read_text(encoding='utf-8'))
        self.assertIn('shadersMissing', (main / 'build/BuildService.java').read_text(encoding='utf-8'))


class Data(unittest.TestCase):
    NEW = ['0100CD4012DCA000', '01001E9023920000', '0100E8B028B54000', '010054B01AD92000', '01004B10157F2000',
           '0100F3400332C000', '01008D7016438000', '0100317013770000', '0100FC60185AE000']

    def test_catalog_and_release_lists(self):
        catalog = json.loads((APP / 'res/raw/peanuts_games.json').read_text(encoding='utf-8'))
        games = {g['title_id']: g for g in catalog['games']}
        self.assertEqual(len(games), 206)
        self.assertNotIn('0100D2D0190A4000', games)
        for tid in self.NEW:
            self.assertIn(tid, games, tid)
            self.assertTrue((REPO / 'games' / tid / 'game.tsv').is_file(), tid)
        # the catalog's order ends with the nine new entries in c450's order
        self.assertEqual(catalog['readme_order'][-len(self.NEW):], self.NEW)
        self.assertEqual(set(catalog['games'][0].keys()), {'title_id', 'name', 'profile_name', 'builds', 'readme_update', 'package', 'companion', 'since', 'contributors', 'aka', 'profile', 'note'})
        rel = (REPO / 'release/release-titles.txt').read_text(encoding='utf-8').split()
        self.assertEqual(len(rel), 207)
        self.assertEqual(len(set(rel)), 207)
        self.assertNotIn('0100D2D0190A4000', rel)
        for tid in self.NEW:
            self.assertIn(tid, rel)
        prop = (REPO / 'app/gradle.properties').read_text(encoding='utf-8')
        nx = re.search(r'^nxGames=(.*)$', prop, re.M).group(1).split(',')
        self.assertEqual(set(nx), set(rel))
        self.assertFalse((REPO / 'games/0100D2D0190A4000').exists())
        self.assertTrue((REPO / 'release/games.json').is_file())
        self.assertTrue((REPO / 'peanuts-docs/players/supported-games.md').is_file())

    def test_aligned_builds(self):
        def rows(tid):
            text = (REPO / 'games' / tid / 'game.tsv').read_text(encoding='utf-8')
            return [l.split('\t') for l in text.splitlines() if l.startswith('build\t')]
        witcher = rows('01003D100E9C6000')
        self.assertEqual([r[1] for r in witcher], ['v458752', 'v589824'])
        self.assertIn('main=c0ad3cc6d786657878f193df387f3dd8', witcher[1])
        xc2 = rows('0100F3400332C000')
        self.assertEqual([r[1] for r in xc2], ['v983040', 'v1048576'])
        self.assertIn('main=feee7afa8a1541bd67aed1a0061fbb57', xc2[0])
        by_id = {g['title_id']: g for g in json.loads((APP / 'res/raw/peanuts_games.json').read_text(encoding='utf-8'))['games']}
        self.assertEqual(by_id['01003D100E9C6000']['package'], 'v589824')
        self.assertEqual([b['display'] for b in by_id['0100F3400332C000']['builds']], ['3.0.1', '2.1.0'])
        self.assertEqual([b['display'] for b in by_id['01003D100E9C6000']['builds']], ['4.05', '4.04b'])
        for tid, main in (('0100CD4012DCA000', '33e595cff4fcb98133aec71353632f03'), ('0100FC60185AE000', '2545826ca04fc82c8cc6cc426281edf3')):
            text = (REPO / 'games' / tid / 'game.tsv').read_text(encoding='utf-8')
            self.assertIn(f'main={main}', text)
            self.assertIn('package\t' + ('v786432' if tid == '0100CD4012DCA000' else 'v393216'), text)
        self.assertIn('pad_layout\tfull', (REPO / 'games/0100FC60185AE000/game.tsv').read_text(encoding='utf-8'))


class Jvm(unittest.TestCase):
    def test_pure_logic(self):
        if not (shutil.which('javac') and shutil.which('java')):
            self.skipTest('no JDK on PATH')
        with tempfile.TemporaryDirectory() as d:
            d = Path(d)
            src = d / 'src'
            for pkg, name, body in (('android/content', 'Context.java', STUB_CONTEXT), ('android/content/res', 'AssetManager.java', STUB_ASSETS)):
                f = src / pkg / name
                f.parent.mkdir(parents=True, exist_ok=True)
                f.write_text(body, encoding='utf-8')
            classes = d / 'classes'
            classes.mkdir()
            files = [src / 'android/content/Context.java', src / 'android/content/res/AssetManager.java',
                     JAVA / 'build/RegionalResolver.java', JAVA / 'build/GameListMerge.java',
                     JAVA / 'build/ThreeWay.java', JAVA / 'build/SyncKeys.java', JVM_TEST]
            c = subprocess.run(['javac', '-encoding', 'UTF-8', '-d', str(classes)] + [str(f) for f in files], capture_output=True, text=True)
            self.assertEqual(c.returncode, 0, c.stderr)
            r = subprocess.run(['java', '-Dfile.encoding=UTF-8', '-cp', str(classes), 'dev.peanuts.build.P5RegionalJvmTest'], capture_output=True, text=True, timeout=60)
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertEqual(r.stdout.strip(), 'ok')
