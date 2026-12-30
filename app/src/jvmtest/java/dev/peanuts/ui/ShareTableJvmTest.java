// ShareTable's regional and Chinese stand-ins on the JVM; tests/test_c487_batch2.py runs it (with a stub Kits constant)
package dev.peanuts.ui;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ShareTableJvmTest {
    private static final String A = "0100505021440000", B = "0100A9D01C446000";   // A: Chinese release with a share; B: its kin with an own share
    private static final String C = "01001300232F4000", D = "01005270232F2000", E = "0100111111111111";   // C: Chinese release; D: kin with own; E: kin without

    private static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    private static final class MapJson implements ShareTable.Json {
        final Map<String, Object> root = new HashMap<>();

        void game(String id, String quark, boolean pending) {
            Map<String, Object> row = new HashMap<>();
            row.put("quark", quark);
            row.put("pending", pending);
            root.put(id, row);
        }

        @Override public Object read(String s) { return root; }
        @Override public Object object(Object o, String key) { return ((Map<?, ?>) o).get(key); }
        @Override public String string(Object o, String key) {
            Object v = ((Map<?, ?>) o).get(key);
            return v instanceof String ? (String) v : null;
        }
        @Override public boolean bool(Object o, String key) { return Boolean.TRUE.equals(((Map<?, ?>) o).get(key)); }
        @Override public Iterable<String> keys(Object o) {
            Iterator<String> it = ((Map<String, ?>) o).keySet().iterator();
            return () -> it;
        }
    }

    public static void main(String[] args) throws Exception {
        MapJson json = new MapJson();
        json.game(A, "https://pan.quark.cn/s/aaaaaaaaaaaa", true);
        json.game(B, "https://pan.quark.cn/s/bbbbbbbbbbbb", false);
        json.game(C, "https://pan.quark.cn/s/cccccccccccc", true);
        json.game(D, "https://pan.quark.cn/s/dddddddddddd", false);
        ShareTable parsed = ShareTable.parse("x", json);
        check(parsed.count() == 4, "4 rows");

        Map<String, List<String>> kin = new HashMap<>();
        kin.put(A, Collections.singletonList(B));
        kin.put(C, Arrays.asList(D, E));
        Set<String> zh = new HashSet<>(Arrays.asList(A, C));
        Set<String> noZh = new HashSet<>(Arrays.asList(B, D));

        ShareTable with = parsed.standIns(kin, zh, noZh);
        // B's own row is hidden for A's Chinese row; pending follows A (true); B is marked as a Chinese stand-in
        check(with.chineseStandIn(B), "B is a Chinese stand-in");
        check(with.of(B, ShareTable.QUARK).endsWith("aaaaaaaaaaaa"), "B shows A's link");
        check(with.pending(B), "B pending follows A");
        check(with.chineseStandIn(D), "D is a Chinese stand-in");
        check(with.of(D, ShareTable.QUARK).endsWith("cccccccccccc"), "D shows C's link");
        check(with.pending(D), "D pending follows C");
        // E has no row: it shows C's row as a regional stand-in but is not a Chinese override
        check(with.of(E, ShareTable.QUARK).endsWith("cccccccccccc"), "E shows C's link");
        check(with.pending(E), "E pending follows C");
        check(!with.chineseStandIn(E), "E is not a Chinese override");
        // A and C keep their own rows
        check(with.of(A, ShareTable.QUARK).endsWith("aaaaaaaaaaaa"), "A keeps its row");
        check(with.of(C, ShareTable.QUARK).endsWith("cccccccccccc"), "C keeps its row");

        // Without noChinese, the kin's own row wins (regional stand-in only for rows it lacks)
        ShareTable plain = parsed.standIns(kin, zh, Collections.emptySet());
        check(plain.of(B, ShareTable.QUARK).endsWith("bbbbbbbbbbbb"), "B keeps its own row without noChinese");
        check(!plain.chineseStandIn(B), "no override without noChinese");
        check(!plain.pending(B), "B not pending");

        // Without chineseReleases, no row is overridden either
        ShareTable withoutZh = parsed.standIns(kin, Collections.emptySet(), noZh);
        check(withoutZh.of(B, ShareTable.QUARK).endsWith("bbbbbbbbbbbb"), "B keeps its own row without chineseReleases");

        // The one-argument overload keeps the old regional behavior
        ShareTable single = parsed.standIns(kin);
        check(single.of(E, ShareTable.QUARK).endsWith("cccccccccccc"), "E shows C's link in the one-argument call");
        check(single.of(B, ShareTable.QUARK).endsWith("bbbbbbbbbbbb"), "B keeps its own row in the one-argument call");
        System.out.println("ok");
    }
}
