package dev.peanuts.ui;

import dev.peanuts.build.Kits;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The cloud drive share rows of quark.json: title ID -> {quark, p115}, pending marks resources not yet verified on a device.
 * {@link #standIns} adds the rows of the catalog's regional kin (a game card with no row of its own shows a kin's row, marked
 * pending as that row is), and (c487) lets a playable Chinese release's row stand in for a kin without official Chinese: its
 * own row is hidden and the Chinese row is shown instead.
 */
final class ShareTable {
    private final Set<String> pending;
    private final Map<String, Map<String, String>> rows;
    private final Map<String, Map<String, String>> stood;
    private final Set<String> stoodPending;
    private final Set<String> instead;
    static final String QUARK = "quark";
    static final String P115 = "p115";
    static final String[] DRIVES = {QUARK, P115};
    static final ShareTable EMPTY = new ShareTable(new HashMap<>(), Collections.emptySet());

    private ShareTable(Map<String, Map<String, String>> rows, Set<String> pending) {
        this(rows, pending, Collections.emptyMap(), Collections.emptySet(), Collections.emptySet());
    }

    private ShareTable(Map<String, Map<String, String>> rows, Set<String> pending, Map<String, Map<String, String>> stood, Set<String> stoodPending, Set<String> instead) {
        this.rows = rows;
        this.pending = pending;
        this.stood = stood;
        this.stoodPending = stoodPending;
        this.instead = instead;
    }

    static final class Bad extends Exception {
        private static final long serialVersionUID = 1;

        Bad(String message, Throwable cause) { super(message, cause); }
    }

    interface Json {
        Iterable<String> keys(Object obj);
        Object object(Object obj, String key);
        Object read(String s) throws Bad;
        String string(Object obj, String key);
        default boolean bool(Object obj, String key) { return "true".equalsIgnoreCase(string(obj, key)); }
    }

    static ShareTable parse(String text, Json json) throws Bad {
        Object root = json.read(text);
        Object games = json.object(root, "games");
        if (games != null) root = games;
        Map<String, Map<String, String>> rows = new HashMap<>();
        Set<String> pending = new HashSet<>();
        for (String key : json.keys(root)) {
            if (key == null || key.isEmpty()) continue;
            Map<String, String> drives = new HashMap<>();
            Object value = json.object(root, key);
            boolean isPending = false;
            if (value != null) {
                for (String drive : DRIVES) put(drives, drive, json.string(value, drive));
                isPending = json.bool(value, Kits.FIX_PENDING);
            } else {
                put(drives, QUARK, json.string(root, key));
            }
            if (!drives.isEmpty()) {
                rows.put(key(key), Collections.unmodifiableMap(drives));
                if (isPending) pending.add(key(key));
            }
        }
        return new ShareTable(rows, pending);
    }

    private static void put(Map<String, String> map, String drive, String url) {
        if (url == null || !url.startsWith("http")) return;
        map.put(drive, url);
    }

    ShareTable standIns(Map<String, List<String>> kin) {
        return standIns(kin, Collections.emptySet(), Collections.emptySet());
    }

    /**
     * @param kin the regional aliases of every profile lacking a row (kinIndex)
     * @param chineseReleases the regional title IDs registered with a Chinese name (their row can be shown for others)
     * @param noChinese the title IDs the Chinese status table says cannot play in Chinese (ZhStatus.noChinese)
     */
    ShareTable standIns(Map<String, List<String>> kin, Set<String> chineseReleases, Set<String> noChinese) {
        if (kin == null || kin.isEmpty()) return this;
        Set<String> zh = new HashSet<>();
        if (chineseReleases != null) for (String id : chineseReleases) zh.add(key(id));
        Set<String> noZh = new HashSet<>();
        if (noChinese != null) for (String id : noChinese) noZh.add(key(id));
        Map<String, List<String>> candidates = new HashMap<>();   // alias -> keys whose rows it can show
        for (Map.Entry<String, List<String>> e : kin.entrySet()) {
            String owner = key(e.getKey());
            if (e.getValue() == null || !rows.containsKey(owner)) continue;   // the owner has a row of its own
            boolean ownerChinese = zh.contains(owner);
            for (String other : e.getValue()) {
                String alias = key(other);
                if (alias.equals(owner)) continue;
                // a kin without a row shows the owner's; a kin with its own row is overridden only by the owner's Chinese row when it has none itself
                if (!rows.containsKey(alias) || (ownerChinese && noZh.contains(alias))) {
                    List<String> keys = candidates.get(alias);
                    if (keys == null) { keys = new ArrayList<>(); candidates.put(alias, keys); }
                    if (!keys.contains(owner)) keys.add(owner);
                }
            }
        }
        if (candidates.isEmpty()) return this;
        Map<String, Map<String, String>> stood = new HashMap<>();
        Set<String> stoodPending = new HashSet<>();
        Set<String> instead = new HashSet<>();
        for (Map.Entry<String, List<String>> e : candidates.entrySet()) {
            List<String> keys = e.getValue();
            keys.sort((a, b) -> {
                boolean pa = pending.contains(a), pb = pending.contains(b);
                if (pa != pb) return pa ? 1 : -1;
                return a.compareTo(b);
            });
            Map<String, String> driveMap = new HashMap<>();
            boolean anyPending = false;
            for (String owner : keys) {
                Map<String, String> row = rows.get(owner);
                boolean took = false;
                for (String drive : DRIVES) {
                    if (!driveMap.containsKey(drive) && row.containsKey(drive)) {
                        driveMap.put(drive, row.get(drive));
                        took = true;
                    }
                }
                if (took && pending.contains(owner)) anyPending = true;
            }
            stood.put(e.getKey(), Collections.unmodifiableMap(driveMap));
            if (anyPending) stoodPending.add(e.getKey());
            if (rows.containsKey(e.getKey())) instead.add(e.getKey());   // this key's own row is hidden in favour of the stand-in
        }
        return new ShareTable(rows, pending, Collections.unmodifiableMap(stood), Collections.unmodifiableSet(stoodPending), Collections.unmodifiableSet(instead));
    }

    private Map<String, String> shown(String titleId) {
        String k = key(titleId);
        Map<String, String> s = stood.get(k);
        return s != null ? s : rows.get(k);
    }

    String of(String titleId, String drive) {
        if (titleId == null || titleId.isEmpty()) return null;
        Map<String, String> m = shown(titleId);
        if (m == null) return null;
        String url = m.get(drive);
        return url == null || url.isEmpty() ? null : url;
    }

    List<String> drives(String titleId) {
        List<String> out = new ArrayList<>(DRIVES.length);
        if (titleId != null && !titleId.isEmpty()) {
            Map<String, String> m = shown(titleId);
            if (m != null) for (String drive : DRIVES) if (m.containsKey(drive)) out.add(drive);
        }
        return Collections.unmodifiableList(out);
    }

    boolean any(String titleId) { return !drives(titleId).isEmpty(); }

    boolean pending(String titleId) {
        if (titleId == null || titleId.isEmpty()) return false;
        String k = key(titleId);
        if (instead.contains(k)) return stoodPending.contains(k);
        return pending.contains(k) || stoodPending.contains(k);
    }

    boolean chineseStandIn(String titleId) {
        return titleId != null && !titleId.isEmpty() && instead.contains(key(titleId));
    }

    Set<String> chineseStandIns() { return Collections.unmodifiableSet(instead); }

    Set<String> pendingRows() { return Collections.unmodifiableSet(pending); }

    Set<String> rows() { return Collections.unmodifiableSet(rows.keySet()); }

    int count() {
        int n = 0;
        for (Map<String, String> row : rows.values()) if (!row.isEmpty()) n++;
        return n;
    }

    int count(String drive) {
        int n = 0;
        for (Map<String, String> row : rows.values()) if (row.containsKey(drive)) n++;
        return n;
    }

    private static String key(String s) { return s.toUpperCase(Locale.ROOT); }
}
