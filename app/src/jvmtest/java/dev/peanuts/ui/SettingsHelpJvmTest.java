// SettingsHelp on the JVM (tests/test_settings_explain.py); prints "ok <n>" or throws
package dev.peanuts.ui;

import java.util.Set;
import java.util.TreeSet;

public final class SettingsHelpJvmTest {
    private static int n;

    private static void eq(Object want, Object got) {
        n++;
        if (!String.valueOf(want).equals(String.valueOf(got))) throw new AssertionError("\nwant: " + want + "\n got: " + got);
    }

    private static void yes(boolean b, String what) { n++; if (!b) throw new AssertionError(what); }

    public static void main(String[] a) {
        // every row of the sections has its explanation, and no explanation is for a row the sections do not have
        Set<String> rows = new TreeSet<>();
        for (SettingsSections.Section s : SettingsSections.ALL)
            for (SettingsSections.Group g : s.groups)
                for (SettingsSections.Row r : g.rows) rows.add(r.title);
        eq(rows, new TreeSet<>(SettingsHelp.titles()));

        for (String t : rows) {
            SettingsHelp.Help h = SettingsHelp.of(t);
            yes(h != null && h.text.length() > 8, t + " says what it does");
            yes(h.text.endsWith("。") || h.text.endsWith("."), t + ": a whole sentence");
            for (String bad : new String[] {"·", "•", " - ", "–", "—", "!", "DM_", "env"})
                yes(!h.text.contains(bad) && (h.deflt == null || !h.deflt.contains(bad)), t + ": no " + bad);
            yes(h.deflt == null || !h.deflt.isEmpty(), t + ": a default has words");
        }

        // defaults as a fresh install shows them; none for a row that only opens or does something
        eq("SGSR 1", SettingsHelp.of("超分辨率").deflt);
        eq("60 fps", SettingsHelp.of("帧率上限").deflt);
        eq("System", SettingsHelp.of("GPU 驱动").deflt);
        eq("On", SettingsHelp.of("下屏").deflt);
        eq("Off", SettingsHelp.of("互换屏幕").deflt);
        eq("Off", SettingsHelp.of("跟随主屏亮度").deflt);   // #1666: the second screen keeps its own brightness unless asked
        eq("Stats", SettingsHelp.of("无伴侣的游戏").deflt);   // PeanutsPrefs.bottomScreenInGames: on, with the stats page, by default
        eq("null", SettingsHelp.of("重新扫描").deflt);
        eq("null", SettingsHelp.of("分享日志").deflt);
        eq("null", SettingsHelp.of("A row nobody wrote"));
        eq("null", SettingsHelp.of(null));

        // the line under the title: the game defaults say they are for every game
        eq("画面，对所有游戏生效", SettingsHelp.place(SettingsSections.section("graphics")));
        eq("控制，对所有游戏生效", SettingsHelp.place(SettingsSections.section("controls")));
        eq("屏幕", SettingsHelp.place(SettingsSections.section("screens")));
        eq("", SettingsHelp.place(null));

        System.out.println("ok " + n);
    }
}
