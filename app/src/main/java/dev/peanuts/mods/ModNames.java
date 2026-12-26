package dev.peanuts.mods;

import android.content.Context;
import android.util.Log;
import dev.peanuts.GameNames;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Chinese names of mods for the mod list: the dictionary assets/cheats/zh-mods.tsv (English name TAB Chinese name) and a whole-game
 * mod pack's name ("<game> Mod 整包"), from the English name ModNames.zh(c, name, name) is given. A name the dictionary does not
 * know is returned as it is.
 */
public final class ModNames {
    private static final String TAG = "peanuts", ASSET = "cheats/zh-mods.tsv";
    private static final Map<String, String> EMPTY = Collections.emptyMap();
    private static Map<String, String> table;
    private static boolean tried;
    private static final Pattern WHOLE = Pattern.compile("\\[([0-9A-Fa-f]{16})\\](\\s*\\[[^\\]]*\\])*\\s*$");
    private static final Pattern ANY = Pattern.compile("\\[([0-9A-Fa-f]{16})\\]");

    private ModNames() { }

    /** The Chinese name of a mod called name, or name when none is known */
    public static String zh(Context c, String name, String fallback) {
        if (c == null || fallback == null || fallback.isEmpty()) return fallback;
        String s = fallback.trim();
        String tid = packTid(s);
        if (tid != null) {
            String g = GameNames.of(tid, null);
            if (g == null || g.isEmpty()) g = s.substring(0, s.indexOf('[')).trim();
            return g + " Mod 整包";
        }
        Map<String, String> dict = dict(c);
        String zh = dict.get(s);
        if (zh == null) zh = dict.get(s.toLowerCase(Locale.ROOT));
        return zh != null ? zh : fallback;
    }

    private static String packTid(String s) {
        Matcher m = WHOLE.matcher(s);
        if (m.find()) return m.group(1).toUpperCase(Locale.ROOT);
        if (!s.endsWith("[mods]")) return null;
        Matcher any = ANY.matcher(s);
        return any.find() ? any.group(1).toUpperCase(Locale.ROOT) : null;
    }

    private static synchronized Map<String, String> dict(Context c) {
        if (table != null) return table;
        if (tried) return EMPTY;
        tried = true;
        Map<String, String> map = new LinkedHashMap<>();
        try (InputStream in = c.getAssets().open(ASSET)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            for (String line : new String(out.toByteArray(), StandardCharsets.UTF_8).split("\n")) {
                int tab = line.indexOf('\t');
                if (tab <= 0) continue;
                String k = line.substring(0, tab).trim();
                if (!k.isEmpty()) map.put(k.toLowerCase(Locale.ROOT), line.substring(tab + 1).trim());
            }
        } catch (IOException e) {
            Log.w(TAG, "mods: reading cheats/zh-mods.tsv: " + e);
        }
        table = map;
        return map;
    }
}
