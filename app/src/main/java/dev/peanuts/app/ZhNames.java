package dev.peanuts.app;

/**
 * Chinese names, help lines, defaults, warnings, option labels and owners of the advanced settings table (AdvancedTable), keyed by
 * the setting's DM_* name: the app's advanced settings pages show these in place of the English rows of
 * assets/advanced/advanced_settings.tsv. A setting without a row here keeps its English text.
 */
final class ZhNames {
private static final String[] ROWS = {"DM_VK_UBWC_RAWVIEW\t跨格式视图禁用 UBWC 压缩\t路面或地面显示成黑色、灰色的方块（Turnip 驱动、Adreno 7 系显卡）\t开，与官方原版一致", "DM_LSFG_MIN_FPS\t帧生成下限\t游戏跑得慢时生成的帧很难看（调高它）；0 表示始终生成\t30 fps", "DM_VK_IMG_PSI\t内存压力保护\t内存明明够用，贴图却反复重载、卡顿（关则沿用旧行为）\t开：Android 因内存紧张时，贴图缓存会自动缩小", "DM_VK_MESH_PREPASS_SKIP\t网格预通道变通方案\t模型上出现尖刺或闪烁（针对高通显卡驱动的变通方案）\t高通驱动且其网格着色器开启时为开，否则为关", "DM_VK_IMG_LIMIT_MB\t贴图缓存上限\t游戏因内存不足被系统杀掉（调低）或贴图不停重载（调高）\t按可用内存自动测算", "DM_VK_TEX_SOFT\t柔化贴图\t游戏内存耗尽；大尺寸贴图会失去最精细的一级，看起来略糊\t由游戏配置决定", "DM_VK_TEX_SOFT_LEVELS\t柔化贴图级数\t开了柔化贴图后游戏仍然内存耗尽（级数越多越省内存，贴图也越模糊）\t1 级"};

private static final String[] OPTIONS = {"DM_VK_UBWC_RAWVIEW\t0\t关（保留压缩）", "DM_VK_UBWC_RAWVIEW\t1\t开（禁用压缩）", "DM_VK_IMG_PSI\t0\t关", "DM_VK_IMG_PSI\t1\t开", "DM_VK_MESH_PREPASS_SKIP\t0\t关", "DM_VK_MESH_PREPASS_SKIP\t1\t开", "DM_VK_TEX_SOFT\t0\t关", "DM_VK_TEX_SOFT\t1\t开", "DM_VK_TEX_SOFT_LEVELS\t1\t1 级", "DM_VK_TEX_SOFT_LEVELS\t2\t2 级", "DM_VK_TEX_SOFT_LEVELS\t3\t3 级"};

private static final String[] WARNS = {"DM_VK_IMG_LIMIT_MB\t上限过高会让 Android 杀掉游戏。", "DM_VK_TEX_SOFT\t贴图会略微变软。并非在每个游戏上都测量过。", "DM_VK_TEX_SOFT_LEVELS\t级数越多，贴图越模糊。"};

private static final String[] OWNERS = {"Game settings > Frame rate cap\t游戏设置 › 帧率上限", "Game settings > Game language\t游戏设置 › 游戏语言", "Game settings > RAM saver\t游戏设置 › 省内存模式", "Game settings > Motion sensitivity\t游戏设置 › 体感灵敏度", "Game settings > GPU timing\t游戏设置 › GPU 计时", "Game settings > Classic render passes\t游戏设置 › 经典渲染通道", "Game settings > Instanced draws\t游戏设置 › 实例化绘制", "Game settings > Background pipelines\t游戏设置 › 后台管线", "Game settings > Full vegetation\t游戏设置 › 完整植被", "Settings > Rumble\t设置 › 震动", "Settings > GPU driver\t设置 › GPU 驱动"};

    private ZhNames() { }

    private static String field(String[] table, String name, int col) {
        for (String row : table) {
            String[] f = row.split("\t", -1);
            if (f[0].equals(name) && f.length > col) return f[col];
        }
        return "";
    }

    static String label(String name) { return field(ROWS, name, 1); }

    static String tryIf(String name) { return field(ROWS, name, 2); }

    static String deflt(String name) { return field(ROWS, name, 3); }

    static String warn(String name) { return field(WARNS, name, 1); }

    static String owner(String name) { return field(OWNERS, name, 1); }

    static String option(String name, String value) {
        for (String row : OPTIONS) {
            String[] f = row.split("\t", -1);
            if (f[0].equals(name) && f.length > 2 && f[1].equals(value)) return f[2];
        }
        return "";
    }

    /** All of a setting's Chinese words (label, try-if, default, options, warning), for the settings search */
    static String searchable(String name) {
        StringBuilder sb = new StringBuilder();
        for (String row : ROWS) {
            String[] f = row.split("\t", -1);
            if (f[0].equals(name)) for (int i = 1; i < f.length; i++) sb.append(f[i]).append(' ');
        }
        for (String row : OPTIONS) {
            String[] f = row.split("\t", -1);
            if (f[0].equals(name) && f.length > 2) sb.append(f[2]).append(' ');
        }
        for (String row : WARNS) {
            String[] f = row.split("\t", -1);
            if (f[0].equals(name) && f.length > 1) sb.append(f[1]).append(' ');
        }
        return sb.toString();
    }
}
