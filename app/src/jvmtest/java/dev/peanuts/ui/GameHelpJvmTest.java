// GameHelp on the JVM (tests/test_game_page.py); prints "ok <n>" or throws
package dev.peanuts.ui;

public final class GameHelpJvmTest {
    private static int n;

    private static void yes(boolean b, String what) { n++; if (!b) throw new AssertionError(what); }

    public static void main(String[] a) {
        // every row the areas know is explained, in calm words: sentences, no separator glyph, no dash, no exclamation
        for (String t : GameAreas.titles()) {
            String h = GameHelp.of(t);
            if (t.equals("金手指") || t.equals("金手指文件")) continue;   // Mods & Cheats' rows explain themselves (dev.peanuts.mods.CheatsPage)
            yes(h != null, t + " is explained");
            yes(h.endsWith("。") || h.endsWith("."), t + ": a sentence");
            yes(!h.contains("·") && !h.contains("—") && !h.contains("–") && !h.contains("!"), t + ": no separator glyph, dash or exclamation");
            yes(h.length() <= 170, t + ": short enough for the second screen");
        }
        // and only those: a help line for a title the page does not have would never show
        for (String t : GameHelp.titles()) yes(GameAreas.titles().contains(t), t + " is a row the areas know");
        yes(GameHelp.of("nope") == null, "an unknown row has no help");
        yes(GameHelp.of(null) == null, "null has no help");
        yes(GameHelp.of(" 超分辨率 ") != null, "the title is trimmed");
        // actions: their line says what they do, not how they are set
        yes(GameHelp.action("备份存档") && GameHelp.action("重新准备") && GameHelp.action("分享日志…"), "actions");   // Build again is the Build area's Rebuild
        yes(!GameHelp.action("超分辨率") && !GameHelp.action("游玩时长") && !GameHelp.action(null), "settings and facts are not actions");
        for (String t : new String[] {"备份存档", "恢复存档", "导入存档", "复制给其他用户", "删除存档数据", "重新准备",
                "准备中", "导出游戏包…", "导入游戏包…", "文件夹", "添加到主屏幕", "分享日志…", "分享日志", "分享构建日志"})
            yes(GameAreas.titles().contains(t) && GameHelp.action(t), t + " is an action the areas know");
        System.out.println("ok " + n);
    }
}
