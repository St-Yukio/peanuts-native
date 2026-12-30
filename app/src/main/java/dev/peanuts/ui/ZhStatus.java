package dev.peanuts.ui;

import android.content.Context;
import android.util.Log;

import dev.peanuts.build.RegionalResolver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Official Chinese status of each catalog title, from assets/zh-status.tsv: the games that come without official Chinese and
 * what the player can do about it (another region this app builds, another region it does not, a fan translation in the cloud
 * share, or none), plus a note for games whose official Chinese has a caveat. A title not in the table is assumed to have
 * official Chinese.
 */
final class ZhStatus {
    static final String ASSET = "zh-status.tsv";
    static final String SWAP = "swap", OTHER = "other", FAN = "fan", NONE = "none", ZH = "zh";
    private static final Pattern ROW = Pattern.compile("([0-9A-Fa-f]{16})\t(swap|other|fan|none|zh)\t([^\t]+?)(?:\t((?:[0-9A-Fa-f]{16})(?:;[0-9A-Fa-f]{16})*))?");
    private static volatile Map<String, String[]> table;

    private ZhStatus() {}

    /** The status of a title (zh when the table does not list it) */
    static String of(Context c, String titleId) {
        String[] row = row(c, titleId);
        return row == null ? ZH : row[0];
    }

    /** The sentence the table adds for a title, or null */
    static String note(Context c, String titleId) {
        String[] row = row(c, titleId);
        return row == null ? null : row[1];
    }

    /** The Chinese region's title IDs for a swap or other row (empty for any other) */
    static String[] releases(Context c, String titleId) {
        String[] row = row(c, titleId);
        return row == null || row[2].isEmpty() ? new String[0] : row[2].split(";");
    }

    /**
     * Titles that cannot play in Chinese: neither zh nor other nor swap-with-verified-Chinese-region. The share table uses it
     * to let a playable Chinese release's share row stand in for its kin without Chinese.
     */
    static Set<String> noChinese(Context c) {
        Set<String> out = new HashSet<>();
        for (Map.Entry<String, String[]> e : table(c).entrySet()) {
            String status = e.getValue()[0];
            if (!OTHER.equals(status) && !ZH.equals(status) && (!SWAP.equals(status) || !sameProgram(e.getKey(), e.getValue()[2]))) out.add(e.getKey());
        }
        return Collections.unmodifiableSet(out);
    }

    private static boolean sameProgram(String titleId, String releases) {
        if (releases.isEmpty()) return false;
        try {
            for (String r : releases.split(";")) if (titleId.equalsIgnoreCase(RegionalResolver.verifiedSource(r))) return true;
        } catch (Throwable ignored) {
            // a broken regional table only means: not verified
        }
        return false;
    }

    private static String[] row(Context c, String titleId) {
        if (titleId == null || titleId.isEmpty()) return null;
        return table(c).get(titleId.toUpperCase(Locale.ROOT));
    }

    private static Map<String, String[]> table(Context c) {
        Map<String, String[]> t = table;
        if (t != null) return t;
        synchronized (ZhStatus.class) {
            if (table == null) {
                Map<String, String[]> loaded = Collections.emptyMap();
                try {
                    loaded = Collections.unmodifiableMap(parse(read(c.getApplicationContext().getAssets().open(ASSET))));
                } catch (IOException | RuntimeException e) {
                    Log.w("peanuts", "zh: the status table was not read: " + e);
                }
                table = loaded;
            }
            return table;
        }
    }

    private static String read(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            int ch;
            while ((ch = r.read()) != -1) sb.append((char) ch);
        }
        return sb.toString();
    }

    /** Parse and validate the table: a bad row is an error (the asset is checked by tests/test_zh_status.py) */
    static Map<String, String[]> parse(String text) {
        Map<String, String[]> out = new HashMap<>();
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.endsWith("\r")) line = line.substring(0, line.length() - 1);
            if (line.trim().isEmpty() || line.startsWith("#")) continue;
            Matcher m = ROW.matcher(line);
            boolean ok = m.matches();
            String releases = !ok || m.group(4) == null ? "" : m.group(4);
            if (ok) {
                String status = m.group(2);
                String note = m.group(3).trim();
                boolean noteOk = note.endsWith("。") && note.length() >= 6;
                ok = noteOk && (releases.isEmpty() || status.equals(SWAP) || status.equals(OTHER));
            }
            if (!ok) {
                throw new IllegalArgumentException("zh-status.tsv:" + (i + 1) + ": 一行是 <16 位Title ID>\\t<swap 或 other 或 fan 或 none 或 zh>\\t<一句话>[\\t<中文区服的Title ID，分号分隔>]：" + line);
            }
            String id = m.group(1).toUpperCase(Locale.ROOT);
            if (out.containsKey(id)) throw new IllegalArgumentException("zh-status.tsv:" + (i + 1) + "：Title ID " + id + " 出现了两次");
            out.put(id, new String[] {m.group(2), m.group(3).trim(), releases.toUpperCase(Locale.ROOT)});
        }
        return out;
    }
}
