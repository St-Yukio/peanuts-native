"""Peanuts Local's docs (PR 5): its own README (peanuts-docs/multiplayer/local/README.md) with the credit line at its end, the wiki's Multiplayer
section and Players tab pointing to it, and the README's labels being the app's own words (dev.peanuts.local.LocalText and the sheet)."""
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
README = REPO / 'peanuts-docs/multiplayer/local/README.md'
LOCAL = REPO / 'app/src/main/java/dev/peanuts/local'


def read(p): return p.read_text(encoding='utf-8')


class Docs(unittest.TestCase):
    def test_readme_ends_with_the_credit(self):
        r = read(README).rstrip()
        self.assertTrue(r.endswith('Peanuts Local was designed and built by [davdxpx](https://github.com/davdxpx).'))

    def test_labels_are_the_apps(self):
        r = read(README)
        app = read(LOCAL / 'LocalText.java') + read(LOCAL / 'PlayTogether.java') + read(LOCAL / 'RoomsView.java') + \
            read(REPO / 'app/src/main/java/dev/peanuts/ingame/PlayersTab.java') + read(REPO / 'app/src/main/java/dev/peanuts/ingame/PlayersList.java')
        localized = {
            'Ready for local play': '可以本地联机',
            "Checking this game's mods for local play": '正在检查这个游戏的 Mod 能否本地联机',
            'The room is full (8 players).': '房间已满（8 名玩家）。',
        }
        for label in re.findall(r'\*\*([^*]+)\*\*', r):
            if label in ('Users', 'Share log'):   # the app's own Settings section and log button, not Peanuts Local's
                continue
            key = label.rstrip('.')
            self.assertIn(localized.get(label, key), app, f'"{label}" is not a label of the app')

    def test_no_address_written_out(self):
        self.assertIsNone(re.search(r'(^|[^0-9.])(10|192\.168|172\.(1[6-9]|2[0-9]|3[01]))\.\d+\.\d+', read(README)))

    def test_players_pages_point_to_it(self):
        self.assertIn('(../multiplayer/local/README.md)', read(REPO / 'peanuts-docs/players/README.md'))
        side = read(REPO / 'peanuts-docs/players/Side-Panel-In-Game.md')
        self.assertIn('### Players\n', side)
        self.assertIn('(../multiplayer/local/README.md)', side)


if __name__ == '__main__':
    unittest.main()
