package dev.peanuts.build;

import java.io.File;
import java.util.Locale;

/**
 * Compressed game files, .nsz and .xcz (issue #149): what the build says about them. The importer (engine/peanuts/import, nx_ncz.c) does the work: it unpacks a
 * solid file into a temporary file beside the .nup and checks every compressed NCA against its SHA-256 before it writes, reporting those as the steps
 * "unpack/&lt;file&gt;" and "check/&lt;file&gt;" ahead of the writer's own. Plain Java (JVM-tested: tests/test_compressed.py).
 */
public final class Compressed {
    private Compressed() {}

    /** An .nsz or .xcz file: imported like an .nsp or .xci, rebuilt and checked on the way */
    public static boolean is(File f) {
        if (f == null) return false;
        String n = f.getName().toLowerCase(Locale.ROOT);
        return n.endsWith(".nsz") || n.endsWith(".xcz");
    }

    /** The type in the game sheet's words: "NSZ", "XCZ", "XCI", or "" for an NSP */
    public static String kind(File f) {
        String n = f == null ? "" : f.getName().toLowerCase(Locale.ROOT);
        return n.endsWith(".nsz") ? "NSZ" : n.endsWith(".xcz") ? "XCZ" : n.endsWith(".xci") ? "XCI" : "";
    }

    static boolean prep(String step) { return step != null && (step.startsWith("unpack/") || step.startsWith("check/")); }

    /**
     * The card's detail for an importer step: "Unpacking Game.nsz: 37 %", "Checking Game.xcz: 12 %", "Reading the game files" (probe), else "Importing the game
     * files: 25 %". The writer's own steps (base/romfs, update/&lt;v&gt;/exefs, addon/&lt;id&gt;/romfs, toc) take turns as it writes, so they share one sentence
     */
    public static String stepText(String step, long done, long total) {
        String pct = total > 0 ? String.format(Locale.ROOT, ": %d %%", Math.min(100, done * 100 / total)) : "";
        if (step != null && step.startsWith("unpack/")) return "正在解包 " + step.substring(7) + pct;
        if (step != null && step.startsWith("check/")) return "正在检查 " + step.substring(6) + pct;
        if ("probe".equals(step)) return "正在读取游戏文件" + pct;
        return "正在导入游戏文件" + pct;
    }

    /**
     * Where the import is on the bar (0 to end - 1): unpacking and checking first, in proportion to their bytes against the .nup's (nupBytes, the probe's
     * size; 0 unknown: they then take a third), then the writer. The writer's own done/total count only its bytes, so the two parts never meet in the middle.
     */
    public static int percent(String step, long done, long total, long prepBytes, long nupBytes, int end) {
        int last = end - 1;
        int share = prepBytes <= 0 ? 0 : nupBytes <= 0 ? last / 3 : (int) Math.min(last - 1, Math.max(1, last * prepBytes / (prepBytes + nupBytes)));
        long frac = total > 0 ? Math.max(0, Math.min(total, done)) : 0, of = Math.max(1, total);
        if (prep(step)) return (int) (share * frac / of);
        if ("probe".equals(step)) return 0;   // before anything: the bar starts at its start
        if (total <= 0) return share;
        return share + (int) ((last - share) * frac / of);
    }

    /** What the importer's messages about a game file whose bytes do not match its own checksums say after the file and its part (nx_verify.c, nximport.c) */
    static final String DAMAGED = " is damaged: ";

    /**
     * An importer error about a compressed file, or about a game file that was cut off, is damaged or is no dump at all, in a player's words (what did not finish, that nothing
     * changed when unchanged, what to do), or null when it is not one. The importer's own message goes to the log as it is.
     */
    public static String failure(String message, String name, boolean unchanged) {
        if (message == null) return null;
        String m = message.toLowerCase(Locale.ROOT), file = fileIn(message);
        String game = name == null || name.isEmpty() ? "游戏本体" : name, same = unchanged ? "未做任何更改。" : "";
        // any game file shorter than the contents its own table lists (nx_nca.c): Retry cannot help, a new copy does (issues #488, #674)
        if (m.contains("lies outside its file"))
            return fileIn(message, "游戏文件") + " 被截断了，所以 " + game + " 没有导入。" + same
                    + " 文件比它自己声明的内容短，说明复制或下载没完成。请重新复制这个文件，然后再构建一次。";
        // #1524: a file that does not begin as a dump does (nx_nca.c: no PFS0, XCI or NCA header, "<path>: not an NSP, XCI or NCA"): the same file
        // stops the same way at every Retry, and the card said only "Tap Retry". The importer names the file by its path; the card by its name
        if (m.contains(": not an nsp, xci or nca")) {
            return fileIn(message, "游戏文件") + " 不是应用能读取的游戏转储文件，所以 " + game + " 没有导入。" + same
                    + " 它的开头不是 NSP、XCI 或 NCA 文件该有的样子：可能只是冒用游戏名的别的文件，或还没下载完。 请从你自己的转储重新复制该文件，然后再构建一次。";
        }
        // #1662, #2559, #2682: an NCA with a rights id whose ticket the file does not have (nx_nca.c, nx_direct.c): the same file stops the same way at
        // every Retry, and only a dump with its ticket helps. A personalized one is the console's own, which no other device can use
        if (m.contains("personalized"))
            return fileIn(message, "游戏文件") + " 的票证只对制作它的那台主机有效，所以 " + game + " 没有导入。" + same
                    + " 请从你的主机上用通用票证重新转储该文件，然后再构建一次。";
        if (m.contains("no ticket for its rights id"))
            return fileIn(message, "游戏文件") + " 中没有附带票证，所以 " + game + " 没有导入。" + same
                    + " 应用需要票证才能读取游戏数据，而制作该文件时没有包含它。请从你的主机上连同票证一起重新转储该文件，然后再构建一次。";
        boolean compressed = m.contains(".ncz") || m.contains(".nsz") || m.contains(".xcz") || m.contains("compressed");
        // an uncompressed game file whose bytes do not match the checksums its own hash layers hold ("<file>: the update v<n> is damaged: <why>", issue #561):
        // the same file stops the same way at every Retry
        if (!compressed && m.contains(DAMAGED))
            return fileIn(message, "游戏文件") + " 已损坏，所以 " + game + " 没有导入。" + same
                    + " 文件内容与它内部的校验值对不上，说明在复制或下载过程中被改动了。请重新复制，或从主机上重新转储，然后再构建一次。";
        // #1697, #1745, #1750: a title's meta NCA that does not read as an NCA, which the importer tells apart by the file's other NCAs (nx_nca.c
        // meta_not_nca). The card said "Tap Retry", which never helps; one whose keys read none of the file's NCAs is Compressed.keys'
        if (m.contains("does not read as an nca") && m.contains("other ncas read with the same keys"))
            return fileIn(message, "游戏文件") + " 已损坏，所以 " + game + " 没有导入。" + same + " 其中一部分读不出游戏数据，而其他部分用你的密钥能正常读取，说明密钥没问题。很可能是复制或下载时被改动了。请重新复制，或从主机上重新转储，然后再构建一次。";
        if (m.contains("does not read as an nca") && m.contains("header is not encrypted"))
            return fileIn(message, "游戏文件") + " 在转储后被某个工具改动过，所以 " + game + " 没有导入。" + same + " 它的内容是以解密形式存放的，而应用只读取主机原样转储的文件。请从主机上重新转储，然后再构建一次。";
        if (!compressed) return null;
        if (m.contains("keys inside"))
            return file + " 与你的密钥不匹配，所以 " + game + " 没有导入。" + same + " 请用你自己的转储重新压缩，或直接用未压缩的文件构建。";
        if (m.contains("zstd window") || m.contains("ncz layout") || m.contains("block layout") || m.contains("blocks, more than"))
            return file + " 使用了应用无法读取的压缩设置，所以 " + game + " 没有导入。" + same + " 请用 nsz 的默认设置重新压缩，或直接用未压缩的文件构建。";
        if (m.contains("checksum") || m.contains("cut off") || m.contains("damaged") || m.contains("does not decompress") || m.contains("not a compressed nca"))
            return file + " 已损坏或不完整，所以 " + game + " 没有导入。" + same + " 请重新复制或压缩该文件，或直接用未压缩的文件构建。";
        return null;
    }

    /**
     * An importer error about a game file the player's prod.keys cannot open ("&lt;file&gt;: &lt;nca&gt;: prod.keys has no key_area_key_application_0c", issue #1427) in a
     * player's words, or null when it is not one. The same keys stop the same way at every Retry: new keys mend it, then Retry
     */
    public static String keys(String message, String name, boolean unchanged) {
        if (message == null) return null;
        // #1697, #1745, #1750: no NCA of the file reads with the keys' header key (nx_nca.c meta_not_nca): the keys, or a file that is no dump.
        // A player whose keys build other games has the second; new keys mend the first, then Retry
        if (message.contains("(wrong header key, or not a dump?)")) {
            String game = name == null || name.isEmpty() ? "游戏本体" : name;
            return fileIn(message, "游戏文件") + " 无法用你的密钥打开，所以 " + game + " 未导入。" + (unchanged ? "未做任何更改。" : "")
                    + " 用你的密钥无法读取其中任何内容。如果这套密钥能正常构建其他游戏，说明这个文件不是本应用可读取的转储，请从主机重新转储；如果所有游戏都无法构建，请从主机重新导出密钥，在「设置 › 主机 › 密钥」中重新选择，然后点按「重试」。";
        }
        int k = message.indexOf("prod.keys has no ");
        if (k < 0) return null;
        String key = message.substring(k + 17).split("[\\s(]", 2)[0], game = name == null || name.isEmpty() ? "游戏本体" : name;
        return fileIn(message, "游戏文件") + " 需要你的 prod.keys 里缺少的密钥（" + key + "），所以 " + game + " 未导入。" + (unchanged ? "未做任何更改。" : "")
                + " 你的密钥来自比此文件要求更旧的系统固件。请更新主机后重新导出密钥，在「设置 › 主机 › 密钥」中重新选择，然后点按「重试」。";
    }

    /**
     * The importer's "the update v262144 that was picked is not in the game's files" in a player's words, or null when it is another message (GitHub issue #2816).
     * No Retry mends it: the picked file holds another title's update (another region's), or was replaced since it was picked
     */
    public static String notItsUpdate(String message, String name, boolean unchanged) {
        if (message == null || !message.contains("that was picked is not in the game's files")) return null;
        String game = name == null || name.isEmpty() ? "游戏本体" : name;
        return "为 " + game + " 选择的更新不是这个游戏的更新，所以 " + game + " 未导入。" + (unchanged ? "未做任何更改。" : "")
                + " 这个文件里可能是其他地区或版本的更新（它们的编号不同），也可能在你选择之后被替换了。请回到游戏页，点按「更新」，选择这个游戏自己的更新（或「无更新」），然后重新构建。";
    }

    /** The file an importer message names first (its messages start "<file name>: " or "<file name> is"), else "The compressed game file" */
    static String fileIn(String message) { return fileIn(message, "压缩游戏文件"); }

    /** The same, with another name for a file it cannot name. "<nca> in <path>: ..." (nximport.c) names the file by its path: its own name is taken */
    static String fileIn(String message, String otherwise) {
        int c = message.indexOf(": "), s = message.indexOf(" is ");
        int end = c < 0 ? s : s < 0 ? c : Math.min(c, s);
        String f = end > 0 ? message.substring(0, end).trim() : "";
        f = f.substring(Math.max(f.lastIndexOf('/'), f.lastIndexOf('\\')) + 1);
        String l = f.toLowerCase(Locale.ROOT);
        return l.endsWith(".nsz") || l.endsWith(".xcz") || l.endsWith(".nsp") || l.endsWith(".xci") ? f : otherwise;
    }
}
