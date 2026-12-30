"""Built-in game cover assets (covers/*.webp + info.json), the alias cover fallback (Aliases.source) and the
game introduction section on GameCatalogPage."""
import json
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
APP = REPO / 'app/src/main'
JAVA = APP / 'java/dev/peanuts'
COVERS = APP / 'assets/covers'


class Assets(unittest.TestCase):
    def test_cover_assets(self):
        self.assertTrue(COVERS.is_dir())
        webp = sorted(p for p in COVERS.iterdir() if p.suffix == '.webp')
        self.assertEqual(len(webp), 200)
        self.assertTrue(all(p.stat().st_size > 1000 for p in webp))
        for tid in ('0100000000010000', '0100FC60185AE000', '0100CD4012DCA000'):
            self.assertTrue((COVERS / f'{tid}.webp').is_file(), tid)
        info = json.loads((COVERS / 'info.json').read_text(encoding='utf-8'))
        self.assertGreater(len(info), 150)
        sample = info['01003FC01670C000']
        self.assertTrue(sample['g'])
        self.assertTrue(sample['d'])
        self.assertGreaterEqual(len(sample['f']), 1)

    def test_catalog_coverage(self):
        games = json.loads((APP / 'res/raw/peanuts_games.json').read_text(encoding='utf-8'))['games']
        have = {p.stem for p in COVERS.glob('*.webp')}
        catalog = {g['title_id'] for g in games}
        self.assertEqual(catalog - have, {'01001E9023920000', '01004B10157F2000', '010054B01AD92000',
                                          '0100E8B028B54000', '0100F3400332C000'})
        self.assertEqual(have - catalog, set())


class Wiring(unittest.TestCase):
    def read(self, path):
        return (JAVA / path).read_text(encoding='utf-8')

    def test_builtin_cover_loader(self):
        pics = self.read('ui/GamePictures.java')
        self.assertIn('public static Bitmap builtin(Context context, String titleId)', pics)
        self.assertIn('Aliases.source(titleId)', pics)
        self.assertIn('"covers/"', pics)
        scanner = self.read('ui/LibraryScanner.java')
        self.assertIn('private static File builtin(Context c, Title t, File out)', scanner)
        self.assertIn('Aliases.source(t.titleId)', scanner)
        self.assertIn('baseOf(t.titleId', scanner)
        self.assertGreaterEqual(scanner.count('return builtin(c, t, out);'), 2)
        page = self.read('ui/GamePage.java')
        self.assertIn('GamePictures.builtin(a, f.titleId)', page)

    def test_alias_fallback_in_ui(self):
        about = self.read('ui/AboutPage.java')
        for m in ('THUMB_CACHE', 'builtinThumb', 'coverCarried', 'Aliases.source(titleId)', 'thumb(a, g.titleId'):
            self.assertIn(m, about)
        cat = self.read('ui/GameCatalogPage.java')
        # c487: the game page has no game introduction section (info.json stays as a data asset, unused)
        self.assertIn('GamePictures.builtin(app, game.titleId)', cat)
        for m in ('covers/info.json', '"游戏介绍"', '"玩法特色"', 'writeUp('):
            self.assertNotIn(m, cat)
        self.assertTrue((COVERS / 'info.json').is_file())


if __name__ == '__main__':
    unittest.main()
