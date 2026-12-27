"""c442 游戏内菜单底栏合并：Rail 的底栏随内容显示（不再固定两行空白）、按键提示条（keysBar/KeysFlowLayout/KeyWrap）、
ModsTab 键条移入底栏与 SidePanel/InGamePanel/ModsPanel 接线。"""
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[1]
JAVA = REPO / 'app/src/main/java/dev/peanuts'


def read(p):
    return Path(p).read_text(encoding='utf-8')


class FootBar(unittest.TestCase):
    def test_rail_foot(self):
        rail = read(JAVA / 'ingame/Rail.java')
        for m in ('private final LinearLayout keysBar;', 'help.setVisibility(View.GONE);', 'foot.setVisibility(View.GONE);',
                  'private boolean beside(int w)', 'private void stack(boolean under)', 'private void gap(View v, boolean top)',
                  'private boolean own() { return keysBar != null && keysBar.getVisibility() == View.VISIBLE; }',
                  'boolean showHints = pad && !own();',
                  'foot.setVisibility(!showHints && !own() && help.getVisibility() != View.VISIBLE ? View.GONE : View.VISIBLE);',
                  'public void keys(String[][] keys)', 'private static final class KeysFlowLayout extends ViewGroup',
                  'placed = KeyWrap.layout(ws, hs, max, hGap, vGap);', 'KeysFlowLayout flow = new KeysFlowLayout(c, Look.dp(c, 10), Look.dp(c, 6));'):
            self.assertIn(m, rail)
        self.assertNotIn('boolean used = pad && !touch.getAsBoolean();', rail, 'the buttons stay while a controller is attached')
        self.assertNotIn('foot.setVisibility(onGame && !used ? View.GONE : View.VISIBLE);', rail)
        self.assertNotIn('setMinimumHeight', rail, 'no fixed minimum height for the foot')

    def test_keys_wiring(self):
        side = read(JAVA / 'app/SidePanel.java')
        self.assertIn('InGamePanel.keys(this, null);', side, 'each tab build starts without key hints')
        panel = read(JAVA / 'app/InGamePanel.java')
        self.assertIn('static void keys(SidePanel p, String[][] keys) { Rail r = rails.get(p); if (r != null) r.keys(keys); }', panel)
        mods = read(JAVA / 'app/ModsPanel.java')
        self.assertEqual(mods.count('@Override public void keys(String[][] keys) { InGamePanel.keys(p, keys); }'), 2)
        mt = read(JAVA / 'mods/ModsTab.java')
        for m in ('default void keys(String[][] keys) {}', 'host.keys(keyLegend(cheats > 0));',
                  'private static String[][] keyLegend(boolean cheats)',
                  '{{"A", "切换"}, {"Y", "详情"}, {"X", "全部关闭"}, {"L R", "切页"}, {"B", "关闭"}}',
                  '{{"A", "切换"}, {"L R", "切页"}, {"B", "关闭"}}'):
            self.assertIn(m, mt)
        self.assertNotIn('box.addView(keys(a, cheats > 0));', mt)


if __name__ == '__main__':
    unittest.main()
