"""Peanuts Online's docs: its own README (peanuts-docs/multiplayer/online/README.md) with the credit line at its end, the players' index
pointing to it, and the README's labels being the app's own words (dev.peanuts.online and the quick menu's Players tab)."""
import re
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
README = REPO / 'peanuts-docs/multiplayer/online/README.md'
JAVA = REPO / 'app/src/main/java/dev/peanuts'


def read(p): return p.read_text(encoding='utf-8')


class Docs(unittest.TestCase):
    def test_readme_ends_with_the_credit(self):
        self.assertTrue(read(README).rstrip().endswith('Peanuts Online was designed and built by [davdxpx](https://github.com/davdxpx).'))

    def test_labels_are_the_apps(self):
        app = ''.join(read(p) for p in sorted((JAVA / 'online').glob('*.java'))) + read(JAVA / 'ingame/PlayersTab.java') + \
            read(JAVA / 'ingame/OnlineCard.java')
        localized = {
            'Open nextendo.network': '打开 nextendo.network',
            'Mods & Cheats': 'Mod 与金手指',
            "The sign-in didn't finish in the browser. Nothing changed.": '登录没有在浏览器里完成。未做任何更改。',
            'Friend code': '好友码',
            'Your flag in games': '你在游戏中的旗帜',
            'Held back by Nextendo': '被 Nextendo 拦下',
            'Nextendo needs a linked Discord account. Link it on nextendo.network.': 'Nextendo 需要关联 Discord 账号。请在 nextendo.network 上关联。',
            'Friend requests': '好友请求',
            'Waiting for an answer': '等待回应',
            'Send request': '发送请求',
            'Make a favorite': '设为常用',
            'No longer a favorite': '取消常用',
            'Show on Nextendo': '在 Nextendo 上显示',
            'This needs one more sign-in': '需要再登录一次',
            'Playing as': '当前玩家：',
            'Game version': '游戏版本',
            'Needs another version': '需要另一个版本',
            'Friends playing now': '好友正在玩',
            'Build the game first': '先构建游戏',
            'Online play needs the game without mods and cheats': '联机需要游戏不带 mod 和金手指',
            'Online with Nextendo': '使用 Nextendo 联机',
            'Playing online': '正在联机',
        }
        for label in re.findall(r'\*\*([^*]+)\*\*', read(README)):
            self.assertNotIn('\n', label, f'"{label}" is broken over two lines')
            key = label.rstrip('.')
            self.assertIn(localized.get(label, key), app, f'"{label}" is not a label of the app')

    def test_no_address_written_out(self):
        self.assertIsNone(re.search(r'(^|[^0-9.])(\d{1,3}\.){3}\d{1,3}([^0-9.]|$)', read(README)))

    def test_links_lead_somewhere(self):
        for target in re.findall(r'\]\((?!https?://)([^)#]+)', read(README)):
            self.assertTrue((README.parent / target).resolve().exists(), f'{target} does not exist')

    def test_players_pages_point_to_it(self):
        self.assertIn('(../multiplayer/online/README.md)', read(REPO / 'peanuts-docs/players/README.md'))


if __name__ == '__main__':
    unittest.main()
