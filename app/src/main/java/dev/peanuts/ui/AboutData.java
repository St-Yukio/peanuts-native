package dev.peanuts.ui;

/**
 * What About › Credits and Licenses list, with where each opens (its GitHub page or its notice). The README's credits are the source: the makers of the
 * three projects Peanuts Native stands on, up to ten of its contributors, and the notices of app/NOTICE.md and
 * third_party/README.md for the parts the app carries. tests/test_peanuts_cracked.py checks the contributors against release/contributors.tsv.
 */
final class AboutData {
    private AboutData() {}

    static final String REPO = "https://github.com/igawa6/peanuts-native";
    static final String SITE = "https://peanuts-native.dev";   // the website
    static final String MIRROR = "https://git.peanuts-native.dev/igawa6/peanuts-native";   // the project's own Forgejo, kept if GitHub is unavailable
    static final String CONTRIBUTORS = REPO + "/graphs/contributors";

    /** The makers: name, project, page */
    static final String[][] MADE_BY = {
            {"igawa6", "Peanuts Native", "https://github.com/igawa6"},
            {"moceure", "Banana Native", "https://git.eden-emu.dev/moceure"},
            {"seedds", "nxnative", "https://github.com/seedds"},
    };

    /** The contributors named on the page, ten at most, from release/contributors.tsv; "Everyone on GitHub" has the rest */
    static final String[] CONTRIBUTED = {"davdxpx", "intermission88", "tapionallanaire", "g0giberry", "rossmessing", "zeedif", "Alliance-Sky", "Sed-El"};   // release/contributors.tsv

    /** Built on: name, what it is, its license, its page */
    static final String[][] BUILT_ON = {
            {"Banana Native", "moceure", "GPL-3.0-or-later", "https://git.eden-emu.dev/moceure/BananaNative"},
            {"nxnative", "seedds", "MIT", "https://github.com/seedds/nxnative"},
            {"Eden Duo", "双屏伴侣的运行时", "其声明", "https://github.com/igawa6/eden-duo"},
            {"All notices", "This app's license notice", "Read", REPO + "/blob/main/app/NOTICE.md"},
    };

    /** In the app: name, what it does here, its license, its notice */
    static final String[][] THIRD_PARTY = {
            {"Frame generation", "来自 Eden 与 lsfg-vk", "GPL-3.0-or-later", REPO + "/blob/main/app/NOTICE.md"},
            {"ZeroFG", "Frame generation without Lossless.dll", "Apache-2.0", REPO + "/blob/main/third_party/README.md"},
            {"pnk crates", "Reads and checks .pnk build kits", "GPL-3.0-only", "https://github.com/davdxpx/pnk-crates"},
            {"Build Kits", "peanuts-kits signed kit feed", "GPL-3.0-only", "https://github.com/davdxpx/peanuts-kits"},
            {"FidelityFX FSR 1", "FSR 画面放大器", "MIT", REPO + "/blob/main/third_party/README.md"},
            {"libadrenotools", "加载自定义 GPU 驱动", "BSD-2", REPO + "/blob/main/third_party/README.md"},
            {"Zstandard", "解包着色器库", "BSD", REPO + "/blob/main/third_party/README.md"},
            {"Noto Sans", "游戏使用的回退字体", "OFL-1.1", REPO + "/blob/main/third_party/README.md"},
            {"Ryujinx", "着色器转译，默认 Mii", "MIT", REPO + "/blob/main/third_party/README.md"},
            {"nx2android", "部分修复，已适配", "MIT", "https://github.com/shirai91/nx2android"},
            {"vee", "Mii 的配色与脸部布局", "MIT", "https://github.com/j0lol/vee"},
            {"bcdec", "解包 Mii 部件的贴图", "MIT", "https://github.com/iOrange/bcdec"},
            {"AmiiboAPI", "每个 amiibo 的名称、用途与图片", "MIT", "https://github.com/N3evin/AmiiboAPI"},
            {"ACNH 60 FPS + SpeedFix", "动物森友会的 tmouh 60 fps", "CC BY-NC 4.0", "https://github.com/tmouh/acnh-60fps"},
    };
}
