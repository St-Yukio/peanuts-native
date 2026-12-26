package dev.peanuts.mods;

import java.util.Locale;

/**
 * Why a cheat does not run on a build its file has no code for (MncfBuild's reasons: Mistel's spec, Appendix B, and Peanuts' own runtime: and own-only), in
 * the player's words for the page and the in-game tab: what stops it here, in a sentence, without the format's terms (UI-RULES.md 5). The reason itself goes to
 * the log. No Android classes: CheatLoaderJvmTest reads them.
 */
public final class MncfWords {
    private MncfWords() {}

    /** The reason a player keeps a cheat to the version its file is for (CheatSources.ownOnly); "own-only:&lt;that version&gt;" names it */
    public static final String OWN_ONLY = "own-only";

    /** Why a cheat does not run here */
    public static String reason(String reason) {
        String r = reason == null ? "" : reason, token = r.contains(":") ? r.substring(0, r.indexOf(':')) : r, detail = r.contains(":") ? r.substring(r.indexOf(':') + 1) : "";
        switch (token) {
            case OWN_ONLY: return "你已将该金手指限定为原适配版本" + (detail.isEmpty() ? "" : "（" + detail + "）") + "。";
            case "pattern-not-found": return "在当前游戏版本中未找到该金手指对应的代码位置。";
            case "pattern-ambiguous": return "在当前游戏版本中匹配到多处代码位置，无法确定目标位置。";
            case "expect-mismatch": return "当前游戏版本该位置的代码与金手指预期不一致。";
            case "build-unknown": return "该金手指仅针对原版本制作，无法自动迁移到其他版本。";
            case "outside": return "该金手指的目标位置超出游戏代码范围。";
            case "module-unknown": return "该金手指修改了当前版本不存在的游戏模块。";
            case "region-unknown": return "该金手指写入了 Peanuts 未识别的内存区域。";
            case "invalid": return "该金手指不包含任何有效修改。";
            case "runtime": return runtime(detail);
            default: return "你已将该金手指限定为原适配版本";
        }
    }

    /** The runtime's reasons: runtime:rewritten (section 11.3), and Peanuts' own (MncfBuild.runtimeReason) */
    static String runtime(String why) {
        switch (why.toLowerCase(Locale.ROOT)) {
            case "rewritten": return "构建时 Peanuts 重写了游戏代码的这一位置，因此该金手指无法改动它。";
            case "module": return "该金手指修改了主程序以外的模块，Peanuts 暂不支持。";
            case "region": return "该金手指写入了 Peanuts 暂无法访问的内存区域。";
            case "address": return "该金手指使用了固定地址，Switch 上不支持此类写法。";
            case "too-long": return "该金手指代码超出 Peanuts 当前支持的长度上限。";
            default: return "无法在此游戏版本中运行。";
        }
    }
}
