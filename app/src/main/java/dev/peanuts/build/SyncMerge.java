package dev.peanuts.build;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Merge of two devices' app data for sync: preference files (keys with {"m": modified, "e": {key: {"t": type, "v": value}}}),
 * each key decided by ThreeWay with the last common base, and the games list unioned with GameListMerge.
 */
public final class SyncMerge {
    public static final String KEEP_BASE = "keep";
    public static final String NO_BASE = "noBase";

    private SyncMerge() {}

    public static JSONObject prefs(JSONObject mine, JSONObject theirs, JSONObject base, Set<String> removed) throws JSONException {
        return prefs(mine, theirs, base, removed, false);
    }

    /** Merge the "prefs" section of two snapshot objects, file by file; removed: games removed on either side; bool: tie preference */
    public static JSONObject prefs(JSONObject mine, JSONObject theirs, JSONObject base, Set<String> removed, boolean bool) throws JSONException {
        JSONObject mp = mine == null ? null : mine.optJSONObject("prefs");
        JSONObject tp = theirs == null ? null : theirs.optJSONObject("prefs");
        JSONObject bp = base == null ? null : base.optJSONObject("prefs");
        if (mp == null) mp = new JSONObject();
        if (tp == null) tp = new JSONObject();
        if (bp == null) bp = new JSONObject();
        JSONObject out = new JSONObject();
        HashSet<String> files = new HashSet<>(keys(mp));
        files.addAll(keys(tp));
        for (String file : files) {
            JSONObject m = mp.optJSONObject(file), t = tp.optJSONObject(file), b = bp.optJSONObject(file);
            if (m == null) out.put(file, t);
            else if (t == null) out.put(file, m);
            else out.put(file, file(file, m, t, b, removed, bool));
        }
        return out;
    }

    static JSONObject file(String file, JSONObject mine, JSONObject theirs, JSONObject base, Set<String> removed) throws JSONException {
        return file(file, mine, theirs, base, removed, false);
    }

    /** Merge one preference file with base ({"m", "e"}), or without base when base is null/has no "e" */
    static JSONObject file(String file, JSONObject mine, JSONObject theirs, JSONObject base, Set<String> removed, boolean bool) throws JSONException {
        if (base == null || base.optJSONObject("e") == null) return fileNoBase(file, mine, theirs, removed, bool);
        JSONObject me = nonNull(mine.optJSONObject("e")), te = nonNull(theirs.optJSONObject("e"));
        JSONObject be = base.optJSONObject("e");
        long mm = mine.optLong("m"), tm = theirs.optLong("m");
        boolean mineNewer = mm > tm || (mm == tm && mine.toString().compareTo(theirs.toString()) >= 0);
        JSONObject out = new JSONObject();
        JSONArray keep = null;
        for (String key : union(keys(me), keys(te))) {
            JSONObject mv = opt(me, key), tv = opt(te, key), bv = opt(be, key);
            if ("games".equals(file) && "list".equals(key)) {
                JSONObject merged = unionGameLists(mv, tv, removed);
                if (merged != null) {
                    out.put(key, merged);
                    continue;
                }
            }
            int r = ThreeWay.byKey(mv != null, tv != null, bv != null, same(mv, tv), same(mv, bv), same(tv, bv), mineNewer);
            if (r == ThreeWay.MINE) out.put(key, mv);
            else if (r == ThreeWay.THEIRS) out.put(key, tv);
            else if (tv != null) {
                if (keep == null) keep = new JSONArray();
                keep.put(key);
            }
        }
        JSONObject result = new JSONObject().put("m", Math.max(mm, tm)).put("e", out);
        if (keep != null) result.put(KEEP_BASE, keep);
        return result;
    }

    static JSONObject fileNoBase(String file, JSONObject mine, JSONObject theirs, Set<String> removed) throws JSONException {
        return fileNoBase(file, mine, theirs, removed, false);
    }

    /** Merge one preference file without base: both sides differ → keep mine (or theirs if bool prefers) and record the key in noBase */
    static JSONObject fileNoBase(String file, JSONObject mine, JSONObject theirs, Set<String> removed, boolean bool) throws JSONException {
        JSONObject me = nonNull(mine.optJSONObject("e")), te = nonNull(theirs.optJSONObject("e"));
        long mm = mine.optLong("m"), tm = theirs.optLong("m");
        JSONObject out = new JSONObject();
        JSONArray noBase = null;
        for (String key : union(keys(me), keys(te))) {
            JSONObject mv = opt(me, key), tv = opt(te, key);
            if ("games".equals(file) && "list".equals(key)) {
                JSONObject merged = unionGameLists(mv, tv, removed);
                if (merged != null) {
                    out.put(key, merged);
                    continue;
                }
            }
            boolean agree = mv != null && tv != null && same(mv, tv);
            boolean differ = mv != null && tv != null && !agree;
            int r = ThreeWay.noBase(mv != null, tv != null, agree, bool);
            if (differ) {
                if (noBase == null) noBase = new JSONArray();
                noBase.put(key);
            }
            if (r == ThreeWay.THEIRS) out.put(key, tv);
            else if (r == ThreeWay.MINE) out.put(key, mv);
        }
        JSONObject result = new JSONObject().put("m", Math.max(mm, tm)).put("e", out);
        if (noBase != null) result.put(NO_BASE, noBase);
        return result;
    }

    /** Keep the newer file's entries, overlay the other's entries older first (newer wins), for a snapshot with no base */
    static JSONObject fileNoBase(JSONObject a, JSONObject b) throws JSONException {
        long am = a.optLong("m"), bm = b.optLong("m");
        JSONObject newer = (am == bm ? a.toString().compareTo(b.toString()) < 0 : am <= bm) ? b : a;
        JSONObject older = newer == a ? b : a;
        JSONObject out = new JSONObject();
        JSONObject oe = older.optJSONObject("e"), ne = newer.optJSONObject("e");
        if (oe != null) {
            Iterator<String> it = oe.keys();
            while (it.hasNext()) {
                String key = it.next();
                out.put(key, oe.get(key));
            }
        }
        if (ne != null) {
            Iterator<String> it = ne.keys();
            while (it.hasNext()) {
                String key = it.next();
                out.put(key, ne.get(key));
            }
        }
        return new JSONObject().put("m", Math.max(am, bm)).put("e", out);
    }

    /** Union two games lists ({"t": "s", "v": JSON string of entries}) with GameListMerge; null when both are not a games list */
    static JSONObject unionGameLists(JSONObject a, JSONObject b, Set<String> removed) throws JSONException {
        List<GameListMerge.Entry> la = gameList(a), lb = gameList(b);
        if (la == null && lb == null) return null;
        if (la == null) la = new ArrayList<>();
        if (lb == null) lb = new ArrayList<>();
        List<GameListMerge.Entry> merged = GameListMerge.merge(la, lb, removed);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < merged.size(); i++) {
            GameListMerge.Entry e = merged.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"title_id\":").append(JSONObject.quote(e.titleId))
                    .append(",\"name\":").append(JSONObject.quote(e.name == null ? e.titleId : e.name))
                    .append(",\"game\":").append(JSONObject.quote(e.game))
                    .append(",\"pack\":").append(JSONObject.quote(e.pack == null ? "" : e.pack))
                    .append(",\"used\":").append(Math.max(0L, e.used))
                    .append('}');
        }
        return new JSONObject().put("t", "s").put("v", sb.append(']').toString());
    }

    public static List<GameListMerge.Entry> gameList(JSONObject o) throws JSONException {
        if (o != null && "s".equals(o.optString("t"))) {
            try {
                JSONArray arr = new JSONArray(o.optString("v", ""));
                ArrayList<GameListMerge.Entry> out = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject e = arr.optJSONObject(i);
                    if (e == null) continue;
                    String titleId = e.optString("title_id", null), game = e.optString("game", null);
                    if (titleId == null || titleId.isEmpty() || game == null || game.isEmpty()) continue;
                    out.add(new GameListMerge.Entry(titleId, e.optString("name", titleId), game, e.optString("pack", ""), e.optLong("used", 0L)));
                }
                return out;
            } catch (JSONException ignored) {
                // malformed list: treated as none
            }
        }
        return null;
    }

    private static JSONObject nonNull(JSONObject o) {
        return o == null ? new JSONObject() : o;
    }

    private static JSONObject opt(JSONObject o, String key) throws JSONException {
        if (o == null || !o.has(key) || o.isNull(key)) return null;
        return o.getJSONObject(key);
    }

    static boolean same(JSONObject a, JSONObject b) throws JSONException {
        if (a == null || b == null) return a == b;
        if (!a.optString("t").equals(b.optString("t"))) return false;
        Object av = a.opt("v"), bv = b.opt("v");
        if (av == null || bv == null) return av == bv;
        if (av instanceof Number && bv instanceof Number) return ((Number) av).doubleValue() == ((Number) bv).doubleValue();
        return String.valueOf(av).equals(String.valueOf(bv));
    }

    static List<String> keys(JSONObject o) throws JSONException {
        ArrayList<String> out = new ArrayList<>();
        if (o != null) {
            Iterator<String> it = o.keys();
            while (it.hasNext()) out.add(it.next());
        }
        return out;
    }

    private static List<String> union(List<String> a, List<String> b) {
        LinkedHashSet<String> set = new LinkedHashSet<>(a);
        set.addAll(b);
        return new ArrayList<>(set);
    }
}
