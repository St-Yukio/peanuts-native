package dev.peanuts.build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The games list as two devices sync it: entries keyed by title ID and game path, merged with the newest use
 * winning, with a removed-games list (peanuts removed games v1) that keeps a deletion deleted on both sides.
 */
public final class GameListMerge {
    private GameListMerge() {}

    public static final class Entry {
        public final String game;
        public final String name;
        public final String pack;
        public final String titleId;
        public final long used;

        public Entry(String titleId, String name, String game, String pack, long used) {
            this.titleId = titleId;
            this.name = name;
            this.game = game;
            this.pack = pack;
            this.used = used;
        }

        String key() {
            return GameListMerge.key(titleId, game);
        }
    }

    /** The key of one list entry: title ID (upper case) and game path, separated by a newline */
    public static String key(String titleId, String game) {
        return (titleId == null ? "" : titleId.toUpperCase(Locale.ROOT)) + "\n" + (game == null ? "" : game);
    }

    /** Parse peanuts removed games v1 text (# comments, "title ID<TAB>game path") into keys */
    public static Set<String> removed(String text) {
        HashSet<String> out = new HashSet<>();
        if (text != null) {
            for (String line : text.split("\n")) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] c = line.split("\t", 2);
                if (c.length == 2 && !c[0].trim().isEmpty() && !c[1].isEmpty()) out.add(key(c[0].trim(), c[1]));
            }
        }
        return out;
    }

    /** Write keys back as peanuts removed games v1 text, sorted */
    public static String removedText(Set<String> keys) {
        List<String> lines = new ArrayList<>();
        for (String k : keys) {
            int nl = k.indexOf('\n');
            if (nl >= 0) k = k.substring(0, nl) + "\t" + k.substring(nl + 1);
            lines.add(k);
        }
        Collections.sort(lines);
        StringBuilder sb = new StringBuilder("# peanuts removed games v1\n");
        for (String line : lines) sb.append(line).append('\n');
        return sb.toString();
    }

    public static List<Entry> merge(List<Entry> a, List<Entry> b) {
        return merge(a, b, Collections.<String>emptySet());
    }

    /** Merge two lists in order: keep valid entries not removed; for the same key the entry used more recently wins */
    public static List<Entry> merge(List<Entry> a, List<Entry> b, Set<String> removed) {
        LinkedHashMap<String, Entry> out = new LinkedHashMap<>();
        for (Entry e : a) {
            if (keep(e) && !removed.contains(e.key())) out.put(e.key(), e);
        }
        for (Entry e : b) {
            if (!keep(e) || removed.contains(e.key())) continue;
            Entry prev = out.get(e.key());
            if (prev == null || e.used > prev.used) out.put(e.key(), e);
        }
        return new ArrayList<>(out.values());
    }

    static boolean keep(Entry e) {
        return e != null && e.titleId != null && !e.titleId.isEmpty() && e.game != null && !e.game.isEmpty();
    }
}
