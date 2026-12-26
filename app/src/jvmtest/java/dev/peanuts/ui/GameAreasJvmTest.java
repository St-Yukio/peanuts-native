// GameAreas on the JVM (tests/test_game_page.py); prints "ok <n>" or throws
package dev.peanuts.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class GameAreasJvmTest {
    private static int n;

    private static void eq(Object want, Object got) {
        n++;
        if (!String.valueOf(want).equals(String.valueOf(got))) throw new AssertionError("\nwant: " + want + "\n got: " + got);
    }

    private static void yes(boolean b, String what) { n++; if (!b) throw new AssertionError(what); }

    public static void main(String[] a) {
        // the ten areas, in the tiles' order, each with its icon and its line (amiibo only shows for a game that uses amiibo)
        List<String> labels = new ArrayList<>();
        Set<String> icons = new HashSet<>();
        for (GameAreas.Area ar : GameAreas.ALL) {
            labels.add(ar.label);
            yes(ar.icon != null && !ar.icon.isEmpty(), ar.key + " has an icon");
            yes(icons.add(ar.icon), ar.key + "'s icon is its own");
            yes(ar.line != null && (ar.line.endsWith("。") || ar.line.endsWith(".")), ar.key + " has a line");
            yes(!ar.line.contains("·") && !ar.line.contains("—") && !ar.line.contains("–"), ar.key + "'s line has no separator glyph or dash");
            eq(ar, GameAreas.area(ar.key));
        }
        eq("[画面, Mod 与金手指, 存档, 游戏选项, 控制, amiibo, 双屏伴侣, 构建, 文件, 帮助, Peanuts 联机, 高级]", labels);   // the Build area
        eq(null, GameAreas.area("nope"));

        // L1 / R1: round, among the areas the page has
        List<String> shown = Arrays.asList(GameAreas.GRAPHICS, GameAreas.MODS, GameAreas.SAVES, GameAreas.FILES);
        eq(GameAreas.MODS, GameAreas.step(shown, GameAreas.GRAPHICS, 1));
        eq(GameAreas.FILES, GameAreas.step(shown, GameAreas.GRAPHICS, -1));
        eq(GameAreas.GRAPHICS, GameAreas.step(shown, GameAreas.FILES, 1));
        eq(GameAreas.GRAPHICS, GameAreas.step(shown, GameAreas.HELP, 1));   // an area the page lacks: its first
        eq("x", GameAreas.step(new ArrayList<>(), "x", 1));

        // upstream's rows, by their titles, whatever heading they were built under
        eq("graphics/驱动/driver", GameAreas.place("GPU 驱动", "速度", "🎮"));
        eq("graphics/画面/upscale", GameAreas.place("超分辨率", "画面", "🔍"));
        eq("graphics/画面/scale", GameAreas.place("分辨率缩放", "画面", "🔍"));
        eq("graphics/画面/docked", GameAreas.place("主机模式", null, "📺"));
        eq("graphics/画面/display", GameAreas.place("显示", "画面", "📺"));
        eq("graphics/速度/lock", GameAreas.place("保持 60 帧", "速度", "🎯"));
        eq("graphics/速度/frame-gen", GameAreas.place("帧生成", "速度", "✨"));   // on / off for this game (#893)
        eq("controls/控制/aim", GameAreas.place("体感灵敏度", "控制", "🎯"));
        eq("controls/控制/touch-controls", GameAreas.place("屏幕控制器", "控制", "🎮"));
        eq("options/游戏选项/cartridge", GameAreas.place("Switch 2 版", null, "🎮"));
        eq("options/游戏选项/language", GameAreas.place("游戏语言", "游戏选项", "🌐"));
        eq("saves/存档/save-up", GameAreas.place("备份存档", null, "💾"));
        eq("saves/存档/users", GameAreas.place("复制给其他用户", null, ""));
        eq("build/准备/prism", GameAreas.place("重新准备", "游戏包", "🔁"));   // upstream's Prepare rows in the Build area
        eq("build/准备/hourglass", GameAreas.place("准备中", "游戏包", "⏳"));
        eq("files/游戏包/pack-out", GameAreas.place("导出游戏包…", "游戏包", "📦"));
        eq("files/本机/shortcut", GameAreas.place("添加到主屏幕", "更多", "🏠"));
        eq("help/帮助/clock", GameAreas.place("游玩时长", "更多", "⏱️"));
        eq("help/帮助/share", GameAreas.place("分享日志…", "更多", "📨"));
        eq("advanced/高级/search", GameAreas.place("高级开关", "高级", "🛠️"));
        eq("advanced/高级/memory", GameAreas.place("省内存模式", "高级", "💾"));
        eq("companion/双屏伴侣/companion", GameAreas.place("双屏伴侣", null, ""));   // the row's title
        eq("companion/双屏伴侣/tv-companion", GameAreas.place("显示伴侣", null, ""));

        // a profile's own switch: Game options, its icon by its emoji (GameSettings.optionIcon)
        eq("options/游戏选项/resolution", GameAreas.place("A game's own switch", "游戏选项", "🔭"));
        eq("options/游戏选项/memory", GameAreas.place("Bigger pool", "游戏选项", "🧠"));
        // a row the table does not know: the area of its heading, in More, its emoji kept
        eq("graphics/更多/null", GameAreas.place("A new picture row", "画面", "🖼️"));
        eq("advanced/更多/null", GameAreas.place("A new tester row", "高级", "🧪"));
        eq("files/更多/null", GameAreas.place("A new pack row", "游戏包", "📦"));
        eq("help/更多/null", GameAreas.place("A new row", "更多", "x"));
        eq("options/更多/null", GameAreas.place("A row with no heading", null, null));

        // every known row has an icon, and each title has its own (a few share a meaning: the sharpness rows, the two Share log titles)
        for (String t : GameAreas.titles()) yes(GameAreas.place(t, null, null).icon != null, t + " has an icon");

        // the groups of an area in their order, More last
        eq("[驱动, 画面, 速度, 更多]", GameAreas.groups(GameAreas.GRAPHICS));
        eq("[游戏包, 本机, 更多]", GameAreas.groups(GameAreas.FILES));
        eq("[准备, 更多]", GameAreas.groups(GameAreas.BUILD));   // upstream's Prepare rows, in the Build area
        eq("[更多]", GameAreas.groups(GameAreas.MODS));

        // icons that follow the value
        GameAreas.Place cm = GameAreas.place("主机模式", null, null);
        eq("docked", GameAreas.icon(cm, "主机模式", "Docked (default)", null));
        eq("console", GameAreas.icon(cm, "主机模式", "Handheld", null));
        eq("docked", GameAreas.icon(cm, "主机模式", "主机模式 (默认)", null));   // other words: the table's
        eq(null, GameAreas.icon(null, "x", null, null));

        // the tiles' lines
        eq("Fit", GameAreas.shortValue("Fit (keep aspect)"));
        eq("As in Settings", GameAreas.shortValue("As in Settings: Custom (4 buttons moved)"));
        eq("Catalog not loaded", GameAreas.shortValue("Catalog not loaded. Check the connection."));
        eq("Never drops to 30", GameAreas.shortValue("Never drops to 30; less even under 60"));
        eq("Phone's language", GameAreas.shortValue("Phone's language · English (US)"));   // upstream's own separator is cut, not shown on a tile
        eq(null, GameAreas.shortValue("  "));
        eq(null, GameAreas.shortValue(null));
        yes(GameAreas.shortValue("A value that is far too long to fit on a tile at all").length() <= 28, "a long value is cut");
        eq("Recommended, SGSR 1, 30 fps", GameAreas.line("Recommended", null, "SGSR 1", "", "30 fps"));
        eq("German", GameAreas.line("German", "German"));
        eq("", GameAreas.line());

        System.out.println("ok " + n);
    }
}
