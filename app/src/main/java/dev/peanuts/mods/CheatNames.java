package dev.peanuts.mods;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Chinese names of cheats: the dictionary assets/cheats/zh-names.tsv (whole names) and assets/cheats/zh-words.tsv
 * (word by word), with the repairs an imported cheat name needs: mojibake bytes, Nintendo's private-use button and
 * stick glyphs, stray markers and numbers.
 */
public final class CheatNames {
    static final String ASSET = "cheats/zh-names.tsv";
    static final String WORDS = "cheats/zh-words.tsv";
    private static final String CONTINUATION = "€‚ƒ„…†‡ˆ‰Š‹ŒŽ‘’“”•–—˜™š›œžŸ";

    private static Map<String, String> table;
    private static boolean tried;
    private static boolean triedWords;
    private static List<String[]> wordList;
    private static final Map<String, String> EMPTY = Collections.emptyMap();
    private static final List<String[]> NO_WORDS = Collections.emptyList();

    private static final Map<String, String> CACHE = Collections.synchronizedMap(new LinkedHashMap<String, String>(1024, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > 16384; }
    });

    private static final String[] BUTTONS = {"A", "B", "X", "Y", "L", "R", "ZL", "ZR", "SL", "SR"};
    private static final Pattern KEEP = Pattern.compile("(?i)([0-9]+([.,][0-9]+)*|\\d+x|x\\d+|fps|rrs|amiibo|qte|tp|ep|hp|mp|sp|ap|bp|gp|ncd|wip|hud|fov|nfc|iv|tm|tr|pp|cp|de|hl|ams|jp|us|eu|mm|nd|rd|th|st|zit|cjb|zl|zr|[abxyrl]|l3|r3|ls|rs|aa|dof|ssao|ssa0|taa|taau|fxaa|msaa|vsync|drs|gfx|z|\\d+p|\\d+k|4k|8k|1m|9k|6k|p|k|v[0-9]+(\\.[0-9]+)*)");
    private static final Pattern CHAR_PRE = Pattern.compile("^(?i)(?:C|P)([1-4])\\s*[-:.]\\s*");
    private static final Pattern NUMBERED = Pattern.compile("^\\s*#\\s*([0-9]+[a-z]?)\\s*[.、)]?\\s*");
    private static final Pattern LEAD_NUMBER = Pattern.compile("^(\\d+[a-z]?\\.\\s+)(.*)$");
    private static final Pattern FPS = Pattern.compile("^(\\d+)\\s*FPS\\s*(default)?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern RES = Pattern.compile("^(Handheld|Docked)\\s+RRS\\s+(\\d+)%\\s+\\((\\d+p)\\)");
    private static final Pattern MODE_RES = Pattern.compile("^(Handheld|Docked)\\s+(\\d+p)$");
    private static final Pattern PCT = Pattern.compile("^(Contrast|Saturation)\\s+(\\d+)%$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DOES_NOT = Pattern.compile("(?i)\\b(?:does|do)\\s+n[o']?t?\\s+(decrease|reduce|deplete|consume|dec|drop|break|run out|use up)\\b");
    private static final Pattern TAIL_ON = Pattern.compile("(?i)(?:\\s+|\\s*[\\[(]\\s*)(on|off)\\s*[\\])]?$");

    private CheatNames() { }

    private static boolean leadByte(char c) { return (c >= 194 && c <= 223) || (c >= 224 && c <= 244); }

    private static boolean continuationByte(char c) { return (c >= 128 && c <= 191) || CONTINUATION.indexOf(c) >= 0; }

    /** The Chinese name of a cheat, or the name cleaned of mojibake and glyphs when no translation matches */
    public static String zh(Context context, String name) {
        if (name == null || name.isEmpty()) return name;
        String hit = CACHE.get(name);
        if (hit != null) return hit;
        String out = zhFromTables(name, dict(context), wordList(context));
        if (name.length() <= 512) CACHE.put(name, out);
        return out;
    }

    static String zhFromTables(String name, Map<String, String> table, List<String[]> words) {
        if (name == null || name.isEmpty()) return name;
        name = clean(name);
        String fixed = fixMojibake(name);
        if (!fixed.equals(name)) name = clean(fixed);
        if (!hasCjk(name)) {
            String hit = table.get(name);
            if (hit == null) hit = table.get(name.trim());
            if (hit != null) return hit;
            String engine = engine(name, words);
            if (engine != null) return engine;
        }
        return name;
    }

    private static String readAsset(Context c, String path) throws IOException {
        InputStream in = c.getAssets().open(path);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            try { in.close(); } catch (IOException ignored) { }
        }
    }

    private static synchronized Map<String, String> dict(Context c) {
        if (table != null) return table;
        if (tried) return table != null ? table : EMPTY;
        tried = true;
        Map<String, String> map = new LinkedHashMap<>();
        try {
            String[] lines = readAsset(c, ASSET).split("\n");
            for (String line : lines) {
                int tab = line.indexOf('\t');
                if (tab <= 0) continue;
                String key = clean(line.substring(0, tab).trim());
                if (key.isEmpty() || map.containsKey(key)) continue;
                map.put(key, line.substring(tab + 1).trim());
            }
        } catch (IOException e) {
            android.util.Log.w("peanuts", "cheats: reading " + ASSET + ": " + e);
        }
        table = map;
        return table;
    }

    private static boolean hasCjk(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x4E00 && c <= 0x9FFF) return true;
        }
        return false;
    }

    static String fixMojibake(String s) {
        if (s == null || s.isEmpty() || !looksMojibake(s)) return s;
        String cur = s;
        for (int round = 0; round < 3 && looksMojibake(cur); round++) {
            String next = reconvert(cur, "windows-1252");
            if (next == null) next = reconvert(cur, "ISO-8859-1");
            if (next == null) break;
            cur = next;
        }
        return looksMojibake(cur) ? s : cur;
    }

    private static boolean looksMojibake(String s) {
        for (int i = 0; i + 1 < s.length(); i++) {
            if (leadByte(s.charAt(i)) && continuationByte(s.charAt(i + 1))) return true;
        }
        return false;
    }

    private static String reconvert(String s, String charset) {
        try {
            if (!Charset.forName(charset).newEncoder().canEncode(s)) return null;
            String out = new String(s.getBytes(charset), StandardCharsets.UTF_8);
            return out.indexOf(0xFFFD) >= 0 ? null : out;
        } catch (Exception e) {
            return null;
        }
    }

    private static String invisible(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean drop = (c >= 8203 && c <= 8207) || (c >= 8234 && c <= 8238) || (c >= 8288 && c <= 8303) || c == 65279 || c == 173;
            if (!drop) sb.append(c);
        }
        return sb.toString();
    }

    static String clean(String s) {
        String out = icons(invisible(s).replace((char) 8470, '#').replace((char) 9839, '#').replace((char) 9834, '#'))
                .replace((char) 9733, ' ').replace((char) 9734, ' ')
                .replaceAll("[►◥◤▲▼◆■□●○•·*]+", " ")
                .replaceFirst("^\\s*--+", "").replaceAll("--+\\s*$", "");
        Matcher m = NUMBERED.matcher(out);
        if (m.find()) out = m.group(1) + ". " + out.substring(m.end());
        return out.replaceAll("\\s{2,}", " ").trim();
    }

    static String icons(String s) {
        StringBuilder sb = null;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            String icon = icon(c);
            if (icon != null) {
                if (sb == null) sb = new StringBuilder(s.substring(0, i));
                sb.append(icon);
            } else if (sb != null) {
                sb.append(c);
            }
        }
        return sb == null ? s : sb.toString();
    }

    private static String icon(char c) {
        if (c >= 0xE0A0 && c <= 0xE0A9) return BUTTONS[c - 0xE0A0];
        if (c >= 0xE0E0 && c <= 0xE0E9) return BUTTONS[c - 0xE0E0];
        switch (c) {
            case 0xE090: return "摇杆右";
            case 0xE091: return "摇杆左";
            case 0xE092: return "摇杆上";
            case 0xE093: return "摇杆下";
            case 0xE094: return "摇杆右上";
            case 0xE095: return "摇杆右下";
            case 0xE096: return "摇杆左下";
            case 0xE097: return "摇杆左上";
            case 0xE0AB: return "十字键右";
            case 0xE0AC: return "十字键下";
            case 0xE0AD: return "十字键上";
            case 0xE0AE: return "十字键左";
            case 0xE0AF: return "↑";
            case 0xE0B0: return "↓";
            case 0xE0B1: return "←";
            case 0xE0B2: return "→";
            case 0xE0B3: return "+";
            case 0xE0B4: return "-";
            case 0xE0B5: return "+";
            case 0xE0B6: return "-";
            case 0xE0C1: return "左摇杆";
            case 0xE0C2: return "右摇杆";
            case 0xE0C4: return "L3";
            case 0xE0C5: return "R3";
            case 0xE0EA: return "十字键";
            case 0xE0EB: return "十字键右";
            case 0xE0EC: return "十字键下";
            case 0xE0ED: return "十字键上";
            case 0xE0EE: return "十字键左";
            case 0xE0EF: return "+";
            case 0xE0F0: return "-";
            case 0xE100: return "摇杆";
            case 0xE101: return "左摇杆";
            case 0xE102: return "右摇杆";
            case 0xE104: return "L3";
            case 0xE105: return "R3";
            default: return null;
        }
    }

    private static synchronized List<String[]> wordList(Context c) {
        if (wordList != null) return wordList;
        if (triedWords) return wordList != null ? wordList : NO_WORDS;
        triedWords = true;
        List<String[]> list = new ArrayList<>();
        try {
            String[] lines = readAsset(c, WORDS).split("\n");
            for (String line : lines) {
                int tab = line.indexOf('\t');
                if (tab <= 0) continue;
                String key = line.substring(0, tab).trim().toLowerCase(Locale.ROOT);
                if (key.isEmpty()) continue;
                list.add(new String[] {key, line.substring(tab + 1).trim()});
            }
        } catch (IOException e) {
            android.util.Log.w("peanuts", "cheats: reading " + WORDS + ": " + e);
        }
        if (list.isEmpty()) {
            wordList = NO_WORDS;
            return NO_WORDS;
        }
        Collections.sort(list, (a, b) -> b[0].length() - a[0].length());
        wordList = list;
        return list;
    }

    static String engine(String s, List<String[]> words) {
        String lead = "";
        Matcher m = LEAD_NUMBER.matcher(s);
        if (m.matches()) {
            lead = m.group(1);
            s = m.group(2);
        }
        Matcher mr = RES.matcher(s);
        if (mr.matches()) return lead + mode(mr.group(1)) + "分辨率缩放 " + mr.group(2) + "%（" + mr.group(3) + "）";
        Matcher mm = MODE_RES.matcher(s);
        if (mm.matches()) return lead + mode(mm.group(1)) + " " + mm.group(2);
        Matcher mf = FPS.matcher(s);
        if (mf.matches()) return lead + mf.group(1) + " 帧" + (mf.group(2) != null ? "（默认）" : "");
        Matcher mp = PCT.matcher(s);
        if (mp.matches()) return lead + ("Contrast".equalsIgnoreCase(mp.group(1)) ? "对比度" : "饱和度") + " " + mp.group(2) + "%";

        String charPrefix = "";
        Matcher mc = CHAR_PRE.matcher(s);
        if (mc.find()) {
            charPrefix = "角色" + mc.group(1) + "：";
            s = s.substring(mc.end());
        }
        String tail = "";
        Matcher mt = TAIL_ON.matcher(s);
        if (mt.find()) {
            tail = "ON".equalsIgnoreCase(mt.group(1)) ? "（开启）" : "（关闭）";
            s = s.substring(0, mt.start());
        }
        Matcher md = DOES_NOT.matcher(s);
        StringBuilder sb = new StringBuilder();
        int last = 0;
        while (md.find()) {
            String v = md.group(1).toLowerCase(Locale.ROOT);
            String zh;
            if (v.equals("deplete") || v.equals("consume")) zh = "不消耗";
            else if (v.equals("break")) zh = "不会损坏";
            else if (v.equals("run out")) zh = "不会耗尽";
            else if (v.equals("use up")) zh = "不会用完";
            else zh = "不减少";
            sb.append(s, last, md.start()).append(zh);
            last = md.end();
        }
        sb.append(s, last, s.length());
        String translated = translateWords(sb.toString(), words);
        if (translated == null) return null;
        return lead + charPrefix + translated + tail;
    }

    private static String mode(String s) { return "Handheld".equals(s) ? "掌机" : "主机"; }

    private static String translateWords(String s, List<String[]> words) {
        String folded = foldAccents(s);
        if (!folded.equals(s)) {
            String ascii = translateWordsAscii(folded, words);
            if (ascii != null) return ascii;
        }
        return translateWordsAscii(s, words);
    }

    private static String foldAccents(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 192 && c <= 591) return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        }
        return s;
    }

    private static String translateWordsAscii(String s, List<String[]> words) {
        StringBuilder sb = new StringBuilder();
        String lower = s.toLowerCase(Locale.ROOT);
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c >= 0x4E00 && c <= 0x9FFF) {
                sb.append(c);
            } else if (Character.isLetter(c)) {
                String[] hit = null;
                for (String[] w : words) {
                    if (lower.startsWith(w[0], i)) {
                        boolean before = i == 0 || !Character.isLetterOrDigit(s.charAt(i - 1));
                        int end = i + w[0].length();
                        boolean after = end >= s.length() || !Character.isLetterOrDigit(s.charAt(end));
                        if (before && after) { hit = w; break; }
                    }
                }
                if (hit == null) {
                    int j = i;
                    while (j < s.length() && Character.isLetter(s.charAt(j))) j++;
                    while (j < s.length() && Character.isDigit(s.charAt(j))) j++;
                    String token = s.substring(i, j);
                    if (!KEEP.matcher(token).matches()) return null;
                    append(sb, token);
                    i = j;
                    continue;
                }
                if (hit[1].isEmpty()) {
                    if (hit[0].length() <= 1) append(sb, s.substring(i, i + hit[0].length()));
                } else {
                    append(sb, hit[1].equals(hit[0]) ? s.substring(i, i + hit[0].length()) : hit[1]);
                }
                i += hit[0].length();
                continue;
            } else if (Character.isDigit(c)) {
                int j = i;
                while (j < s.length() && (Character.isDigit(s.charAt(j)) || s.charAt(j) == '.' || s.charAt(j) == ',')) j++;
                append(sb, s.substring(i, j));
                i = j;
                continue;
            } else if (c == '%' || c == '+' || c == '-' || c == '/' || c == ':') {
                int j = i;
                while (j < s.length() && "+-/%.:x×".indexOf(s.charAt(j)) >= 0) j++;
                if (j > i + 1 && "+-".indexOf(s.charAt(j - 1)) >= 0 && j < s.length() && Character.isLetter(s.charAt(j))) j--;
                append(sb, s.substring(i, j));
                i = j;
                continue;
            } else {
                sb.append(c);
            }
            i++;
        }
        String out = sb.toString()
                .replaceAll("(?<=[\\u4e00-\\u9fff）】]) (?=[\\u4e00-\\u9fff【（])", "")
                .replaceAll("([（(])\\s*（\\s*([^（）()]*)\\s*）\\s*([）)])", "$1$2$3")
                .replaceAll("([（(\\[【])\\s+", "$1")
                .replaceAll("\\s+([）)\\]】])", "$1")
                .replaceAll("([（(,，])\\s*([+\\-])\\s+(?=[\\u4e00-\\u9fff])", "$1$2")
                .replaceAll("(?<=[\\u4e00-\\u9fff]) (?=-[A-Za-z0-9])", "")
                .replaceAll("\\s{2,}", " ").trim();
        return out.isEmpty() || !hasCjk(out) ? null : out;
    }

    private static void append(StringBuilder sb, String s) {
        if (s.isEmpty()) return;
        boolean cjk = hasCjk(s);
        boolean afterCjk = sb.length() > 0 && hasCjk(sb.substring(Math.max(0, sb.length() - 2)));
        boolean space = sb.length() > 0 && Character.isWhitespace(sb.charAt(sb.length() - 1));
        if (sb.length() > 0 && !space && cjk != afterCjk) sb.append(' ');
        sb.append(s);
    }
}
