package dev.peanuts.update;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The Chinese text of a release's update notes: assets/update/notes-zh/<tag>.md, the same Markdown the release carries in English.
 * raw() finds a file for a tag in the forms a release or the app's version names it (v0.2.2.1-1, v0.2.2.1, 0.2.2.1, 0.2.3 and
 * v0.2.3-1); of() falls back to the English text when no Chinese file exists.
 */
public final class NotesZh {
    private static final String DIR = "update/notes-zh/";

    private NotesZh() { }

    /** The Chinese notes for a release tag, or notes when there are none */
    public static String of(Context c, String tag, String notes) {
        String raw = raw(c, tag);
        if (raw != null) return raw;
        return notes != null ? notes : "";
    }

    /** The Chinese notes file for a version or tag, or null when there is none */
    public static String raw(Context c, String tag) {
        if (c == null || tag == null || tag.isEmpty()) return null;
        String t = tag.trim();
        String a = t.replaceFirst("^v", "");
        String b = a.replaceFirst("-\\d+$", "");
        String[] names = { t, a, b, "v" + t, "v" + a, "v" + b, "v" + b + "-1" };
        for (String name : names) {
            String s = read(c, DIR + name + ".md");
            if (s != null) return s;
        }
        return null;
    }

    private static String read(Context c, String path) {
        try (InputStream in = c.getAssets().open(path)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            String s = new String(out.toByteArray(), StandardCharsets.UTF_8).trim();
            return s.isEmpty() ? null : s;
        } catch (IOException e) {
            return null;
        }
    }
}
