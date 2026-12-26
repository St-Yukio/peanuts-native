// SettingsSearch on the JVM (tests/test_settings_search.py); prints "ok <n>" or throws
package dev.peanuts.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class SettingsSearchJvmTest {
    private static int n;

    private static void eq(Object want, Object got) {
        n++;
        if (!String.valueOf(want).equals(String.valueOf(got))) throw new AssertionError("\nwant: " + want + "\n got: " + got);
    }

    private static final List<String> TITLES = new ArrayList<>(), TEXTS = new ArrayList<>();

    /** Every row of the sections in their order, with the value a fresh install shows */
    private static void table() {
        for (SettingsSections.Section s : SettingsSections.ALL)
            for (SettingsSections.Group g : s.groups)
                for (SettingsSections.Row r : g.rows) {
                    SettingsHelp.Help h = SettingsHelp.of(r.title);
                    TITLES.add(r.title);
                    TEXTS.add(SettingsSearch.text(r.title, s.label, g.label, h == null ? null : h.deflt));
                }
    }

    private static List<String> find(String q) {
        List<String> out = new ArrayList<>();
        for (int i : SettingsSearch.find(TITLES, TEXTS, q)) out.add(TITLES.get(i));
        return out;
    }

    public static void main(String[] a) {
        // Advanced's rule: every word, anywhere in the text, case and spaces do not matter
        eq("[]", Arrays.toString(SettingsSearch.words("   ")));
        eq("[fsr, sharp]", Arrays.toString(SettingsSearch.words("  FSR   Sharp ")));
        eq(true, SettingsSearch.matches("FSR sharpness, how strongly", SettingsSearch.words("sharp fsr")));
        eq(false, SettingsSearch.matches("FSR sharpness", SettingsSearch.words("fsr blur")));
        eq(true, SettingsSearch.matches(null, new String[0]));

        table();
        eq("[]", find(""));
        eq("[]", find("  "));
        // the title first: a title that starts with the words, then one that has them, then a row whose text has them
        eq("[超分辨率]", find("超分辨率"));
        eq("[帧率上限, 动态分辨率, 帧生成选项, 性能监视器]", find("帧率"));   // the options' target frame rate
        eq("[密钥]", find("prod.keys"));   // what it does
        eq("[主机语言, 主机模式, 密钥, 固件, 游戏内时间, 用户, Miis]", find("主机"));   // a title first, then the section Console, then what the rows do
        eq("[主机语言, 开发者视图]", find("语言"));
        eq("[GPU 驱动, 图形驱动提示, 就绪检查, 图形自检, ADB 控制（调试）]", find("驱动"));   // Smooth Experience's part (a title)
        eq("[释放空间, 直接加载 NSP / XCI, 存储]", find("空间"));
        eq("[Miis, amiibo, amiibo 图片, 固件]", find("mii"));   // the firmware brings the Mii parts; amiibo has the letters too
        eq("[超分辨率]", find("sgsr"));   // its default
        eq("[]", find("没有这种东西"));
        eq("[手柄]", find("手柄 震动"));   // rumble lives on the Controllers page
        eq("[手柄, 快捷菜单按钮]", find("按键"));

        System.out.println("ok " + n);
    }
}
