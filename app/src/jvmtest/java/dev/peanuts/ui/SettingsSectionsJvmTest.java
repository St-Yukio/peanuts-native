// SettingsSections on the JVM (tests/test_settings_sections.py); prints "ok <n>" or throws
package dev.peanuts.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SettingsSectionsJvmTest {
    private static int n;

    private static void eq(Object want, Object got) {
        n++;
        if (!String.valueOf(want).equals(String.valueOf(got))) throw new AssertionError("\nwant: " + want + "\n got: " + got);
    }

    private static void yes(boolean b, String what) { n++; if (!b) throw new AssertionError(what); }

    public static void main(String[] a) {
        // the ten sections, in the sidebar's order, each with its icon
        List<String> labels = new ArrayList<>();
        for (SettingsSections.Section s : SettingsSections.ALL) {
            labels.add(s.label);
            yes(s.icon != null && !s.icon.isEmpty(), s.key + " has an icon");
            yes(s.line != null && !s.line.isEmpty(), s.key + " has a line under its title");
            yes(!SettingsSections.summary(s, DeviceScreens.Kind.TWO_SCREENS).equals(s.line), s.key + " has a few words of what it holds (a tablet's tile)");
            for (DeviceScreens.Kind k : DeviceScreens.Kind.values())   // only Screens shows the kind of device
                eq(s.key.equals("screens") ? k.icon : s.icon, SettingsSections.icon(s, k));
            eq(s.icon, SettingsSections.icon(s, DeviceScreens.Kind.TWO_SCREENS));
        }
        eq("[游戏库, 主机, 画面, 控制, 屏幕, 用户, 应用, 帮助, 开发者, 关于]", labels);
        eq(labels, SettingsSections.names());

        // the rows of the long page, by the heading they were built under
        eq("library/文件夹", SettingsSections.place("游戏文件夹", "游戏库"));
        // every folder a row of its kind, then Add folder, then the per-game Folders and Rescan (issue #546)
        eq("library/文件夹", SettingsSections.place("更新与 DLC 文件夹", "游戏库"));
        eq("library/文件夹", SettingsSections.place("构建文件夹", "游戏库"));
        eq("library/文件夹", SettingsSections.place("添加文件夹", "游戏库"));
        SettingsSections.Section lib = SettingsSections.section("library");
        String[] folderOrder = {"游戏文件夹", "更新与 DLC 文件夹", "构建文件夹", "添加文件夹", "文件夹", "重新扫描"};
        for (int i = 1; i < folderOrder.length; i++)
            yes(SettingsSections.order(lib, "文件夹", folderOrder[i - 1]) < SettingsSections.order(lib, "文件夹", folderOrder[i]), folderOrder[i - 1] + " before " + folderOrder[i]);
        eq("addons", SettingsSections.place("更新与 DLC 文件夹", "游戏库").icon);   // its own folder icon (pi_addons)
        eq("add", SettingsSections.place("添加文件夹", "游戏库").icon);
        eq("library/空间", SettingsSections.place("存储", "系统"));
        eq("console/密钥与固件", SettingsSections.place("密钥", "游戏库"));
        eq("console/密钥与固件", SettingsSections.place("固件", "游戏库"));
        eq("console/时钟", SettingsSections.place("游戏内时间", "系统"));
        eq("graphics/驱动", SettingsSections.place("GPU 驱动", "系统"));
        eq("graphics/画面", SettingsSections.place("超分辨率", "性能与画面"));
        eq("graphics/速度", SettingsSections.place("性能监视器", "Display"));
        eq("screens/Second screen", SettingsSections.place("互换屏幕", "游戏库"));
        eq("screens/Second screen", SettingsSections.place("跟随主屏亮度", "游戏库"));   // #1666
        eq("sun", SettingsSections.place("跟随主屏亮度", "游戏库").icon);
        eq("screens/Display", SettingsSections.place("准备期间保持屏幕常亮", "系统"));
        // the Xbox button label swap row is removed (owner 2026-11-26)
        eq("users/用户", SettingsSections.place("用户", "系统"));
        eq("users/Miis", SettingsSections.place("Miis", "游戏库"));
        eq("app/手感", SettingsSections.place("触感反馈", "游戏库"));
        eq("app/游戏内面板", SettingsSections.place("Mod 标签页", "游戏库"));   // not under Controls, which is the controller's
        eq("app/更新", SettingsSections.place("检查更新", "更新"));
        eq("app/附加", SettingsSections.place("顺畅体验", "游戏库"));   // Smooth Experience (dev.peanuts.smooth), built with Library's rows
        eq("app/附加", SettingsSections.place("启动画面", "游戏库"));   // its parts right under it
        eq("app/附加", SettingsSections.place("与其他应用声音同播", "游戏库"));   // #819, built with Library's rows
        eq("audio", SettingsSections.place("与其他应用声音同播", null).icon);
        eq("developer/测试", SettingsSections.place("开发者视图", "游戏库"));
        eq("help/问题与日志", SettingsSections.place("常见问答", "更新"));
        eq("help/问题与日志", SettingsSections.place("分享日志", "帮助"));
        eq("developer/测试", SettingsSections.place("高级", "系统"));
        eq("developer/测试", SettingsSections.place("ADB 控制（调试）", "帮助"));
        eq("graphics", SettingsSections.place("超分辨率", null).section.key);   // the title decides, whatever the heading
        eq("upscale", SettingsSections.place("超分辨率", null).icon);   // the game page's icon for it

        // a row the table does not know: the section of its heading, in More, no icon (its emoji stays)
        eq("screens/更多", SettingsSections.place("A new display row", "Display"));
        eq("graphics/更多", SettingsSections.place("A new picture row", "性能与画面"));
        eq("app/更多", SettingsSections.place("A row under a new heading", "Somewhere new"));
        eq("app/更多", SettingsSections.place("A row with no heading", null));
        eq("null", SettingsSections.place("A row with no heading", null).icon);

        // no title in two places, every group has rows, More comes last
        Set<String> seen = new HashSet<>();
        for (SettingsSections.Section s : SettingsSections.ALL) {
            List<String> order = SettingsSections.groupOrder(s);
            eq(SettingsSections.MORE, order.get(order.size() - 1));
            for (SettingsSections.Group g : s.groups) {
                yes(!g.rows.isEmpty(), s.key + "/" + g.label + " has rows");
                for (SettingsSections.Row r : g.rows) {
                    yes(seen.add(r.title), r.title + " is in one place only");
                    yes(r.icon != null && !r.icon.isEmpty(), r.title + " has an icon");
                    eq(g.rows.indexOf(r), SettingsSections.order(s, g.label, r.title));
                }
            }
        }
        eq(Integer.MAX_VALUE, SettingsSections.order(SettingsSections.section("graphics"), "画面", "Not in the table"));

        // the control interface's names: a section (label or key), a group, an old heading
        eq("graphics/null", SettingsSections.find("画面"));
        eq("graphics/null", SettingsSections.find("  graphics "));
        eq("graphics/驱动", SettingsSections.find("驱动"));
        eq("graphics/null", SettingsSections.find("性能与画面"));
        eq("console/null", SettingsSections.find("系统"));
        eq("app/更新", SettingsSections.find("更新"));   // a group of App now, and the old heading's rows are there
        eq("screens/Display", SettingsSections.find("Display"));   // the old heading Display is a group of Screens now
        eq("null", SettingsSections.find("Nowhere"));
        eq("null", SettingsSections.find(null));

        // icons that show what a row is set to: its value line's first word(s), or its switch
        SettingsSections.Place screens = SettingsSections.place("下屏", null);
        eq("companion", SettingsSections.icon(screens, "下屏", "On: a second screen shows the game you are on", null));
        eq("screens-android", SettingsSections.icon(screens, "下屏", "Off: a second screen shows Android's own launcher", null));
        eq("swap-on", SettingsSections.icon(screens, "互换屏幕", "On: games start on the other screen", null));
        eq("swap-off", SettingsSections.icon(screens, "互换屏幕", "Off: games start on this screen", null));
        eq("swap-off", SettingsSections.icon(SettingsSections.place("互换屏幕", null), "互换屏幕", "Onward", null));   // a word, not a prefix: the table's icon
        eq("screens-cover", SettingsSections.icon(screens, "无伴侣的游戏", "The game's cover stays on the second screen", null));
        eq("screens-android", SettingsSections.icon(screens, "无伴侣的游戏", "Needs Bottom screen on.", null));
        eq("screen-rotate", SettingsSections.icon(screens, "屏幕旋转", "Automatic: the game follows the phone's rotation", null));
        eq("screen-landscape", SettingsSections.icon(screens, "屏幕旋转", "Landscape: the game window stays horizontal", null));
        eq("screen-landscape", SettingsSections.icon(screens, "屏幕旋转", "Landscape (fixed): the game window keeps one landscape side", null));
        eq("screen-landscape-reverse", SettingsSections.icon(screens, "屏幕旋转", "Reverse landscape (fixed): the game window keeps the other", null));
        eq("awake", SettingsSections.icon(screens, "准备期间保持屏幕常亮", "While Home shows a game being prepared", true));
        eq("sleep", SettingsSections.icon(screens, "准备期间保持屏幕常亮", "While Home shows a game being prepared", false));
        SettingsSections.Place mode = SettingsSections.place("主机模式", null);
        eq("docked", SettingsSections.icon(mode, "主机模式", "Docked", null));
        eq("console", SettingsSections.icon(mode, "主机模式", "Handheld", null));
        eq("touch-controls", SettingsSections.icon(SettingsSections.place("屏幕控制器", null), "屏幕控制器", null, null));   // its own page
        eq("controls/触摸", SettingsSections.place("屏幕控制器", null));
        eq("docked", SettingsSections.icon(mode, "主机模式", "Each game's own (most: Docked)", null));   // no word of its own: the table's
        eq("upscale", SettingsSections.icon(SettingsSections.place("超分辨率", null), "超分辨率", "FSR", null));   // a row that does not follow its value
        eq("null", String.valueOf(SettingsSections.icon(SettingsSections.place("Not in the table", null), "Not in the table", "On", null)));
        yes(SettingsSections.followsValue("互换屏幕") && !SettingsSections.followsValue("超分辨率"), "followsValue");
        yes(!SettingsSections.summary(SettingsSections.section("screens"), DeviceScreens.Kind.PHONE).contains("Both"), "one screen: Screens' tile says nothing of two");
        // Screens' groups: the second screen's rows, then where the companion goes, the TV, the display
        eq("[Second screen, Companion, TV, Display, 更多]", SettingsSections.groupOrder(SettingsSections.section("screens")));
        eq("screens/Companion", SettingsSections.place("游戏旁的双屏伴侣", null));
        eq("screens/Companion", SettingsSections.place("电视上的双屏伴侣", null));
        eq("app/游戏专用", SettingsSections.place("Companions", null));
        eq("app/游戏专用", SettingsSections.place("构建套件", null));
        eq("screens/TV", SettingsSections.place("电视与显示器", null));
        eq("beside", SettingsSections.icon(SettingsSections.place("游戏旁的双屏伴侣", null), "游戏旁的双屏伴侣", "On", true));
        eq("screen-landscape", SettingsSections.icon(SettingsSections.place("游戏旁的双屏伴侣", null), "游戏旁的双屏伴侣", "Off", false));
        eq("tv-companion", SettingsSections.icon(SettingsSections.place("电视上的双屏伴侣", null), "电视上的双屏伴侣", "On", true));
        eq("tv", SettingsSections.icon(SettingsSections.place("电视上的双屏伴侣", null), "电视上的双屏伴侣", "Off", false));

        // a phone's cards (SettingsPage's overview): the values a section is set to, short ones only; else its few words
        java.util.Map<String, String> now = new java.util.HashMap<>();
        now.put("GPU 驱动", "系统");
        now.put("帧率上限", "60 fps");
        now.put("主题", "Classic");
        now.put("主界面布局", "Grid");
        now.put("Button mapping", "Default");
        now.put("游玩时长", "Needed to build a game (Build asks for them). Tap to pick it.");   // a sentence about the row, not a value
        List<String> shown = new ArrayList<>();
        for (String[] f : SettingsSections.glance(SettingsSections.section("graphics"), now::get)) shown.add(f[0] + ": " + f[1]);
        eq("[驱动: 系统, 帧率: 60 fps]", shown);
        shown.clear();
        for (String[] f : SettingsSections.glance(SettingsSections.section("app"), now::get)) shown.add(f[0] + ": " + f[1]);
        eq("[主题: Classic, 主界面: Grid]", shown);
        eq(0, SettingsSections.glance(lib, now::get).size());   // too long: Library says its few words
        // real values: a custom driver's label (GpuDriver.label) and the Played total line (PlayTime.totalLine) are shortened, not dropped
        now.put("GPU 驱动", "Turnip v27.0.0-R3 (Vulkan 1.4.368)");
        now.put("游玩时长", "Less than a minute across 1 game");
        shown.clear();
        for (String[] f : SettingsSections.glance(SettingsSections.section("graphics"), now::get)) shown.add(f[0] + ": " + f[1]);
        eq("[驱动: Turnip v27.0.0-R3, 帧率: 60 fps]", shown);
        now.put("GPU 驱动", "Mesa Turnip Adreno Custom Build v27.0.0-R3 (Vulkan 1.4.368)");
        eq("驱动: Mesa Turnip Adreno Custom\u2026", SettingsSections.glance(SettingsSections.section("graphics"), now::get).get(0)[0] + ": " + SettingsSections.glance(SettingsSections.section("graphics"), now::get).get(0)[1]);
        eq("游玩时长: Less than a minute", SettingsSections.glance(lib, now::get).get(0)[0] + ": " + SettingsSections.glance(lib, now::get).get(0)[1]);
        now.put("游玩时长", "12 h 40 min across 10 games");
        eq("12 h 40 min", SettingsSections.glance(lib, now::get).get(0)[1]);
        now.put("GPU 驱动", "系统");
        now.put("游玩时长", "Needed to build a game (Build asks for them). Tap to pick it.");
        eq(0, SettingsSections.glance(SettingsSections.section("screens"), now::get).size());   // no Bottom screen row (one screen)
        for (SettingsSections.Section s : SettingsSections.ALL) {
            String b = SettingsSections.brief(s);
            yes(!b.equals(s.line) && b.length() <= SettingsSections.GLANCE_LONGEST + 4, s.key + " has its fewest words for a phone's card: " + b);
        }

        System.out.println("ok " + n);
    }
}
