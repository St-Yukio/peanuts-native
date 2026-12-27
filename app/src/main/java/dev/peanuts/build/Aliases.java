package dev.peanuts.build;

import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Title ID aliases: a regional dump's Title ID → the profile Title ID that serves it (peanuts/profile-aliases.tsv
 * in the app's files, plus verified and name-based entries resolved on the fly). The table remembers whether an
 * entry was verified by build (the dump's main build matches the profile) or guessed by name alone.
 */
public final class Aliases {
    private static final String FILE = "peanuts/profile-aliases.tsv";
    private static final String BY_NAME_NOTE = "0 = by name alone";
    private static final Object LOCK = new Object();
    private static Context app;
    private static volatile Map<String, String> cachedProfiles;
    private static volatile long checkedAt = -1;
    static volatile long recheckNs = 1000000000L;
    private static volatile Map<String, String> rows;
    private static long stamp = -1;
    private static volatile boolean testMode;
    private static volatile Set<String> unverified;

    private Aliases() {}

    public static void attach(Context context) {
        if (app != null || context == null) return;
        app = context.getApplicationContext();
    }

    /** The profile Title ID of a Title ID (itself when it is a profile or unknown), null for null */
    public static String source(String titleId) {
        if (titleId == null) return null;
        String id = titleId.toUpperCase(Locale.ROOT);
        String saved = table().get(id);
        if (saved != null && !saved.isEmpty()) return saved;
        if (testMode) return null;
        String known = RegionalResolver.knownSource(app, id, knownProfiles());
        if (known == null) return null;
        remember(app, id, known, known.equals(RegionalResolver.verifiedSource(id)));
        return known;
    }

    /** Whether titleId is an alias of another profile (not a profile's own Title ID) */
    public static boolean isAlias(String titleId) {
        String src = source(titleId);
        return src != null && !src.equalsIgnoreCase(titleId);
    }

    public static boolean verified(String titleId) {
        if (titleId == null) return true;
        table();
        Set<String> set = unverified;
        return set == null || !set.contains(titleId.toUpperCase(Locale.ROOT));
    }

    public static boolean remember(Context context, String titleId, String profileId) {
        return remember(context, titleId, profileId, false);
    }

    /** Remember titleId → profileId; verified=false marks an entry that was matched by name alone */
    public static boolean remember(Context context, String titleId, String profileId, boolean verified) {
        if (context != null) attach(context);
        if (!hex16(titleId) || !hex16(profileId)) return false;
        String from = titleId.toUpperCase(Locale.ROOT), to = profileId.toUpperCase(Locale.ROOT);
        if (from.equals(to)) return true;
        synchronized (LOCK) {
            LinkedHashMap<String, String> map = new LinkedHashMap<>(table());
            Set<String> bad = new HashSet<>(unverifiedNow());
            if (to.equals(map.get(from)) && (verified || !bad.contains(from))) return true;
            map.put(from, to);
            if (verified) bad.remove(from); else bad.add(from);
            return write(map, bad);
        }
    }

    public static void forget(Context context, String titleId) {
        if (context != null) attach(context);
        if (!hex16(titleId)) return;
        synchronized (LOCK) {
            String id = titleId.toUpperCase(Locale.ROOT);
            LinkedHashMap<String, String> map = new LinkedHashMap<>(table());
            if (map.remove(id) == null) return;
            HashSet<String> bad = new HashSet<>(unverifiedNow());
            bad.remove(id);
            write(map, bad);
        }
    }

    private static Set<String> unverifiedNow() {
        Set<String> set = unverified;
        return set == null ? Collections.<String>emptySet() : set;
    }

    private static File file() {
        return app == null ? null : new File(app.getFilesDir(), FILE);
    }

    private static Map<String, String> table() {
        File file = file();
        if (file == null) return Collections.emptyMap();
        long now = checkedAt;
        Map<String, String> cached = rows;
        if (cached != null && System.nanoTime() - now < recheckNs) return cached;
        long length = file.isFile() ? (file.length() * 31) + file.lastModified() : 0L;
        synchronized (LOCK) {
            if (rows != null && length == stamp) {
                checkedAt = System.nanoTime();
                return rows;
            }
            LinkedHashMap<String, String> map = new LinkedHashMap<>();
            HashSet<String> bad = new HashSet<>();
            if (length != 0) {
                try {
                    List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
                    boolean header = !lines.isEmpty() && lines.get(0).startsWith("#") && lines.get(0).contains(BY_NAME_NOTE);
                    for (String line : lines) {
                        String[] c = line.trim().split("\t");
                        if (c.length < 2 || !hex16(c[0]) || !hex16(c[1])) continue;
                        String from = c[0].toUpperCase(Locale.ROOT), to = c[1].toUpperCase(Locale.ROOT);
                        if (from.equals(to) || !hasProfile(to)) continue;
                        map.put(from, to);
                        if (!header || (c.length > 2 && c[2].trim().equals("0"))) bad.add(from);
                    }
                } catch (IOException | RuntimeException e) {
                    map.clear();
                    bad.clear();
                }
            }
            rows = map;
            unverified = bad;
            stamp = length;
            checkedAt = System.nanoTime();
            return rows;
        }
    }

    private static boolean write(Map<String, String> map, Set<String> bad) {
        File file = file();
        if (file == null) return false;
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) return false;
            StringBuilder sb = new StringBuilder("# peanut profile aliases: dump title ID\tserved by profile title ID\t0 = by name alone\n");
            for (Map.Entry<String, String> e : map.entrySet()) {
                sb.append(e.getKey()).append('\t').append(e.getValue());
                if (bad.contains(e.getKey())) sb.append('\t').append('0');
                sb.append('\n');
            }
            File tmp = File.createTempFile("profile-aliases", ".tmp", parent);
            Files.write(tmp.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            synchronized (LOCK) {
                rows = map;
                unverified = bad;
                stamp = (file.length() * 31) + file.lastModified();
                checkedAt = System.nanoTime();
            }
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    private static boolean hex16(String s) {
        return s != null && s.matches("[0-9A-Fa-f]{16}");
    }

    // ---- Profile access by reflection (Profile is compiled before this class in some unit tests) ----

    private static Map<String, String> knownProfiles() {
        Map<String, String> cached = cachedProfiles;
        if (cached != null) return cached;
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        try {
            Class<?> k = Class.forName("dev.peanuts.app.Profile");
            Method all = k.getDeclaredMethod("all");
            all.setAccessible(true);
            Field titleId = k.getDeclaredField("titleId"), name = k.getDeclaredField("name");
            titleId.setAccessible(true);
            name.setAccessible(true);
            for (Object p : (List<?>) all.invoke(null)) {
                String id = String.valueOf(titleId.get(p)).toUpperCase(Locale.ROOT);
                if (hex16(id)) map.put(id, String.valueOf(name.get(p)));
            }
        } catch (LinkageError | ReflectiveOperationException | RuntimeException ignored) {
        }
        if (!map.isEmpty()) cachedProfiles = map;
        return map;
    }

    private static boolean hasProfile(String titleId) {
        try {
            Method strict = Class.forName("dev.peanuts.app.Profile").getDeclaredMethod("strict", String.class);
            strict.setAccessible(true);
            return strict.invoke(null, titleId) != null;
        } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    static void useProfilesForTest(Map<String, String> profiles) {
        cachedProfiles = profiles == null ? null : new LinkedHashMap<>(profiles);
    }

    static void useForTest(Map<String, String> map) {
        synchronized (LOCK) {
            testMode = map != null;
            rows = map == null ? null : new LinkedHashMap<>(map);
            unverified = new HashSet<>();
            stamp = -1L;
            checkedAt = -1L;
        }
    }
}
