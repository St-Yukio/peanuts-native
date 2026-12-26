package dev.peanuts.ui;

import dev.peanuts.build.Kits;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class ShareTable {
    private final Set<String> pending;
    private final Map<String, Map<String, String>> rows;
    private final Map<String, Map<String, String>> stood;
    private final Set<String> stoodPending;
    static final String QUARK = "quark";
    static final String P115 = "p115";
    static final String[] DRIVES = {QUARK, P115};
    static final ShareTable EMPTY = new ShareTable(new HashMap(), Collections.emptySet());

    private ShareTable(Map<String, Map<String, String>> map, Set<String> set) {
        this(map, set, Collections.emptyMap(), Collections.emptySet());
    }

    private ShareTable(Map<String, Map<String, String>> map, Set<String> set, Map<String, Map<String, String>> map2, Set<String> set2) {
        this.rows = map;
        this.pending = set;
        this.stood = map2;
        this.stoodPending = set2;
    }

    static final class Bad extends Exception {
        private static final long serialVersionUID = 1;

        Bad(String str, Throwable th) {
            super(str, th);
        }
    }

    interface Json {
        Iterable<String> keys(Object obj);

        Object object(Object obj, String str);

        Object read(String str) throws Bad;

        String string(Object obj, String str);

        default boolean bool(Object obj, String str) {
            return "true".equalsIgnoreCase(string(obj, str));
        }
    }

    static ShareTable parse(String str, Json json) throws Bad {
        Object obj = json.read(str);
        Object objObject = json.object(obj, "games");
        if (objObject != null) {
            obj = objObject;
        }
        HashMap map = new HashMap();
        HashSet hashSet = new HashSet();
        for (String str2 : json.keys(obj)) {
            if (str2 != null && !str2.isEmpty()) {
                HashMap map2 = new HashMap();
                Object objObject2 = json.object(obj, str2);
                boolean zBool = false;
                if (objObject2 != null) {
                    for (String str3 : DRIVES) {
                        put(map2, str3, json.string(objObject2, str3));
                    }
                    zBool = json.bool(objObject2, Kits.FIX_PENDING);
                } else {
                    put(map2, QUARK, json.string(obj, str2));
                }
                if (!map2.isEmpty()) {
                    map.put(key(str2), Collections.unmodifiableMap(map2));
                    if (zBool) {
                        hashSet.add(key(str2));
                    }
                }
            }
        }
        return new ShareTable(map, hashSet);
    }

    private static void put(Map<String, String> map, String str, String str2) {
        if (str2 == null || !str2.startsWith("http")) {
            return;
        }
        map.put(str, str2);
    }

    ShareTable standIns(Map<String, List<String>> map) {
        if (map != null && !map.isEmpty()) {
            Map<String, List<String>> map2 = new HashMap<>();
            for (Map.Entry<String, List<String>> entry : map.entrySet()) {
                String strKey = key(entry.getKey());
                if (entry.getValue() != null && this.rows.containsKey(strKey)) {
                    Iterator<String> it = entry.getValue().iterator();
                    while (it.hasNext()) {
                        String strKey2 = key(it.next());
                        if (!strKey2.equals(strKey) && !this.rows.containsKey(strKey2)) {
                            List<String> arrayList = map2.get(strKey2);
                            if (arrayList == null) {
                                arrayList = new ArrayList<>();
                                map2.put(strKey2, arrayList);
                            }
                            if (!arrayList.contains(strKey)) {
                                arrayList.add(strKey);
                            }
                        }
                    }
                }
            }
            if (!map2.isEmpty()) {
                Map<String, Map<String, String>> map3 = new HashMap<>();
                Set<String> hashSet = new HashSet<>();
                for (Map.Entry<String, List<String>> entry2 : map2.entrySet()) {
                    List<String> list = entry2.getValue();
                    list.sort((a, b) -> {
                        boolean pa = this.pending.contains(a), pb = this.pending.contains(b);
                        if (pa != pb) return pa ? 1 : -1;
                        return a.compareTo(b);
                    });
                    Map<String, String> map4 = new HashMap<>();
                    for (String str : list) {
                        Map<String, String> map5 = this.rows.get(str);
                        boolean z = false;
                        for (String str2 : DRIVES) {
                            if (!map4.containsKey(str2) && map5.containsKey(str2)) {
                                map4.put(str2, map5.get(str2));
                                z = true;
                            }
                        }
                        if (z && this.pending.contains(str)) hashSet.add(entry2.getKey());
                    }
                    map3.put(entry2.getKey(), Collections.unmodifiableMap(map4));
                }
                return new ShareTable(this.rows, this.pending, Collections.unmodifiableMap(map3), Collections.unmodifiableSet(hashSet));
            }
        }
        return this;
    }

    private Map<String, String> shown(String str) {
        String strKey = key(str);
        Map<String, String> map = this.rows.get(strKey);
        return map != null ? map : this.stood.get(strKey);
    }

    String of(String str, String str2) {
        Map<String, String> mapShown;
        String str3;
        if (str == null || str.isEmpty() || (mapShown = shown(str)) == null || (str3 = mapShown.get(str2)) == null || str3.isEmpty()) {
            return null;
        }
        return str3;
    }

    List<String> drives(String str) {
        Map<String, String> mapShown;
        String[] strArr = DRIVES;
        ArrayList arrayList = new ArrayList(strArr.length);
        if (str != null && !str.isEmpty() && (mapShown = shown(str)) != null) {
            for (String str2 : strArr) {
                if (mapShown.containsKey(str2)) {
                    arrayList.add(str2);
                }
            }
        }
        return Collections.unmodifiableList(arrayList);
    }

    boolean any(String str) {
        return !drives(str).isEmpty();
    }

    boolean pending(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        String strKey = key(str);
        return this.pending.contains(strKey) || this.stoodPending.contains(strKey);
    }

    Set<String> pendingRows() {
        return Collections.unmodifiableSet(this.pending);
    }

    Set<String> rows() {
        return Collections.unmodifiableSet(this.rows.keySet());
    }

    int count() {
        Iterator<Map<String, String>> it = this.rows.values().iterator();
        int i = 0;
        while (it.hasNext()) {
            if (!it.next().isEmpty()) {
                i++;
            }
        }
        return i;
    }

    int count(String str) {
        Iterator<Map<String, String>> it = this.rows.values().iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().containsKey(str)) {
                i++;
            }
        }
        return i;
    }

    private static String key(String str) {
        return str.toUpperCase(Locale.ROOT);
    }
}
