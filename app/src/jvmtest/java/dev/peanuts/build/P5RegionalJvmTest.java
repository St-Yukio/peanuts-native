// RegionalResolver / GameListMerge / ThreeWay / SyncKeys on the JVM: tests/test_p5_regional.py compiles and runs it with a stub android.content.Context
package dev.peanuts.build;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class P5RegionalJvmTest {
    private static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    private static RegionalResolver.ProfileEntry pe(String id, String name, String zh, Long... versions) {
        return new RegionalResolver.ProfileEntry(id, name, zh, new LinkedHashSet<>(Arrays.asList(versions)), null);
    }

    private static RegionalResolver.ProfileEntry peMains(String id, String name, String zh, Set<Long> versions, String... mains) {
        return new RegionalResolver.ProfileEntry(id, name, zh, versions, new LinkedHashSet<>(Arrays.asList(mains)));
    }

    public static void main(String[] args) {
        // ---- builds and generations ----
        check(RegionalResolver.sameBuild("0123456789ABCDEF", "0123456789abcdef0011223344556677"), "sameBuild 16 vs 32 prefix");
        check(!RegionalResolver.sameBuild("0123456789ABCDE", "0123456789ABCDEF"), "sameBuild needs 16 digits");
        check(RegionalResolver.sameGeneration("0100AAAAAAAAAAAA", "0100BBBBBBBBBBBB"), "sameGeneration platform");
        check(!RegionalResolver.sameGeneration("0100AAAAAAAAAAAA", "0400BBBBBBBBBBBB"), "different platform");
        check(RegionalResolver.mainSupported("0123456789abcdef", new HashSet<>(Collections.singletonList("0123456789abcdef0011223344556677"))), "mainSupported prefix");
        check(RegionalResolver.mainSupported(null, new HashSet<>()), "mainSupported unknown permissive");
        check(!RegionalResolver.hasBuild("ffffffffffffffff0000000000000000", new HashSet<>(Collections.singletonList("0123456789abcdef0011223344556677"))), "hasBuild mismatch");

        // ---- normalised name keys ----
        check(RegionalResolver.normKey("Persona 5 Royal (Asian release)").equals("persona5royal"), "parens, spaces folded, stop words: " + RegionalResolver.normKey("Persona 5 Royal (Asian release)"));
        check(RegionalResolver.normKey("The Legend of Zelda: Demo").isEmpty(), "demo rejected");
        check(RegionalResolver.normKey("【限定版】Unicorn Overlord").equals("unicornoverlord"), "brackets rejected");
        check(RegionalResolver.normKey("AB").equals("ab"), "short key");

        // ---- verified sources ----
        check("01005A20190A6000".equals(RegionalResolver.verifiedSource("0100d010190a8000")), "Naruto Asia verified to EU");
        check(RegionalResolver.verifiedSource("0100AAAAAAAAAAAA") == null, "unknown verified source");

        // ---- regional releases served by a profile build of their own (REGIONAL_BUILDS) ----
        Map<String, String> hk = RegionalResolver.regionalBuild("01001300232F4000", "01005270232F2000");
        check(hk != null && "e3e401c28d9fd3b1f9e033bb7bb31d42".equals(hk.get("main")) && "7bba185a35ee9b4d0af66a4df910a823".equals(hk.get("sdk")), "HK Octopath Traveler 0 build modules");
        check(RegionalResolver.regionalMains("01001300232f4000", "01005270232F2000").contains("e3e401c28d9fd3b1f9e033bb7bb31d42"), "regionalMains has the regional main");
        check(RegionalResolver.regionalBuildIs("01001300232F4000", "01005270232F2000", hk), "regionalBuildIs matches the modules");
        check(RegionalResolver.regionalBuild("01001300232F4000", "01005270232F2000".replace("52", "53")) == null, "regionalBuild needs the profile it serves");
        check("01005270232F2000".equals(RegionalResolver.regionalProfile("01001300232F4000")), "regionalProfile");

        // ---- resolveScan: own row, verified, name + version, name only, ambiguity, probe main ----
        List<RegionalResolver.ProfileEntry> entries = new ArrayList<>();
        entries.add(pe("01005A20190A6000", "NARUTO X BORUTO Ultimate Ninja STORM CONNECTIONS", "火影忍者 疾风传 终极风暴 羁绊", 655360L));
        entries.add(pe("0100BBBBBBBBBBBB", "Unicorn Overlord", "圣兽之王", 262144L));
        entries.add(pe("0100CCCCCCCCCCCC", "13 Sentinels: Aegis Rim", "十三机兵防卫圈", 0L));
        entries.add(pe("0100DDDDDDDDDDDD", "13 Sentinels: Aegis Rim (Asia)", "十三机兵防卫圈", 0L));
        check(RegionalResolver.resolveScan(null, "01005A20190A6000", Collections.emptyList(), new HashSet<>(), entries, null) == null, "own profile is not an alias");
        RegionalResolver.ScanHit h = RegionalResolver.resolveScan(null, "0100d010190a8000", Collections.emptyList(), new HashSet<>(), entries, null);
        check(h != null && h.profileTid.equals("01005A20190A6000") && !h.nameOnly, "Naruto Asia verified");
        h = RegionalResolver.resolveScan(null, "0100BBBBBBBBBB99", Collections.singletonList("Unicorn Overlord (Asian release)"), new LinkedHashSet<>(Collections.singletonList(262144L)), entries, null);
        check(h != null && h.profileTid.equals("0100BBBBBBBBBBBB") && h.nameOnly, "name + version match");
        h = RegionalResolver.resolveScan(null, "0100BBBBBBBBBB99", Collections.singletonList("Unicorn Overlord"), new LinkedHashSet<>(Collections.singletonList(999L)), entries, null);
        check(h != null && h.profileTid.equals("0100BBBBBBBBBBBB") && h.nameOnly, "name-only second pass");
        // same generation both named 13 Sentinels: ambiguous without probe
        h = RegionalResolver.resolveScan(null, "0100CCCCCCCCCC99", Collections.singletonList("13 Sentinels: Aegis Rim"), new LinkedHashSet<>(Collections.singletonList(0L)), entries, null);
        check(h == null, "two same-generation profiles with the same name are ambiguous");
        entries.set(2, peMains("0100CCCCCCCCCCCC", "13 Sentinels: Aegis Rim", "十三机兵防卫圈", new LinkedHashSet<>(Collections.singletonList(0L)), "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"));
        entries.set(3, peMains("0100DDDDDDDDDDDD", "13 Sentinels: Aegis Rim (Asia)", "十三机兵防卫圈", new LinkedHashSet<>(Collections.singletonList(0L)), "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"));
        h = RegionalResolver.resolveScan(null, "0100CCCCCCCCCC99", Collections.singletonList("13 Sentinels: Aegis Rim"), new LinkedHashSet<>(Collections.singletonList(0L)), entries, "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");
        check(h != null && h.profileTid.equals("0100DDDDDDDDDDDD"), "probe main disambiguates");
        check(RegionalResolver.resolveScan(null, "0100BBBBBBBBBB99", Collections.singletonList("Unknown"), new LinkedHashSet<>(), entries, null) == null, "no name match");

        // ---- family and kin indexes ----
        Map<String, String[]> rows = new LinkedHashMap<>();
        rows.put("01003FC01670C000", new String[]{"十三机兵防卫圈", "zh:十三机兵防卫圈"});
        rows.put("0100CCCCCCCCCC01", new String[]{"十三机兵防卫圈", "zh:十三机兵防卫圈"});
        rows.put("0100CCCCCCCCCC02", new String[]{"十三机兵防卫圈", "zh:十三机兵防卫圈"});
        rows.put("0100CCCCCCCCCC03", new String[]{"其他", "other"});
        Map<String, String> profiles = new LinkedHashMap<>();
        profiles.put("01003FC01670C000", "13 Sentinels: Aegis Rim");
        Map<String, List<String>> kin = RegionalResolver.kinIndex(rows, profiles);
        check(kin.containsKey("0100CCCCCCCCCC01") && kin.get("0100CCCCCCCCCC01").contains("01003FC01670C000") && !kin.get("0100CCCCCCCCCC01").contains("0100CCCCCCCCCC03"), "kin index points regional IDs at the profile of the same generation and name");
        check(!kin.containsKey("0100CCCCCCCCCC03"), "kin index excludes other names");

        // ---- shader verdict ----
        Set<String> want = new HashSet<>(Arrays.asList("a", "b", "c", "d"));
        RegionalResolver.ShaderMatch m = RegionalResolver.regionalShaderVerdict(want, new HashSet<>(Arrays.asList("a", "b", "x")));
        check(m.accepted && m.commonCount == 2 && m.wantCount == 4 && m.haveCount == 3 && m.extraCount == 1 && m.missingKeys.equals(Arrays.asList("c", "d")), "half overlap accepted");
        m = RegionalResolver.regionalShaderVerdict(want, new HashSet<>(Collections.singletonList("a")));
        check(!m.accepted && m.commonCount == 1, "less than half rejected");
        check(RegionalResolver.regionalShaderVerdict(Collections.emptySet(), new HashSet<>(Arrays.asList("x"))).accepted, "empty want accepted");
        check(!RegionalResolver.regionalShaderVerdict(want, Collections.emptySet()).accepted, "empty have rejected");
        check(RegionalResolver.missingShadersText(1234, 5678).contains("1,234") && RegionalResolver.missingShadersText(1, 2).contains("这个区服"), "missing shaders text");

        // ---- GameListMerge ----
        Set<String> removed = GameListMerge.removed("# c\n0100AAAAAAAAAAAA\t/a\n\n0100BBBBBBBBBBBB\t/b\n");
        check(removed.size() == 2 && removed.contains(GameListMerge.key("0100aaaaaaaaaaaa", "/a")), "removed pares");
        check(GameListMerge.removedText(removed).startsWith("# peanuts removed games v1\n") && GameListMerge.removed(GameListMerge.removedText(removed)).equals(removed), "removed roundtrip");
        GameListMerge.Entry e1 = new GameListMerge.Entry("0100AAAAAAAAAAAA", "A", "/a", "/p1", 10);
        GameListMerge.Entry e2 = new GameListMerge.Entry("0100AAAAAAAAAAAA", "A2", "/a", "/p2", 20);
        GameListMerge.Entry e3 = new GameListMerge.Entry("0100BBBBBBBBBBBB", "B", "/b", "", 5);
        GameListMerge.Entry bad = new GameListMerge.Entry("0100CCCCCCCCCCCC", "C", "", "", 1);
        List<GameListMerge.Entry> merged = GameListMerge.merge(Arrays.asList(e1, bad), Arrays.asList(e2, e3));
        check(merged.size() == 2 && merged.get(0).name.equals("A2") && merged.get(1).name.equals("B"), "merge newest use wins, invalid skipped");
        List<GameListMerge.Entry> mergedRemoved = GameListMerge.merge(Arrays.asList(e1, e3), Arrays.asList(e2), removed);
        check(mergedRemoved.isEmpty(), "removed entries left out");

        // ---- ThreeWay ----
        check(ThreeWay.noBase(false, false, false, false) == ThreeWay.NONE, "noBase none");
        check(ThreeWay.noBase(true, false, false, false) == ThreeWay.MINE, "noBase mine");
        check(ThreeWay.noBase(false, true, false, false) == ThreeWay.THEIRS, "noBase theirs");
        check(ThreeWay.noBase(true, true, true, false) == ThreeWay.MINE, "noBase agree");
        check(ThreeWay.noBase(true, true, false, false) == ThreeWay.MINE, "noBase conflict mine");
        check(ThreeWay.noBase(true, true, false, true) == ThreeWay.THEIRS, "noBase conflict theirs");
        check(ThreeWay.byKey(false, false, true, false, true, true, true) == ThreeWay.NONE, "both absent");
        check(ThreeWay.byKey(true, false, true, false, true, true, true) == ThreeWay.MINE, "mine only");
        check(ThreeWay.byKey(false, true, true, false, true, true, true) == ThreeWay.NONE, "theirs unchanged from base -> keep base");
        check(ThreeWay.byKey(false, true, true, false, true, false, true) == ThreeWay.THEIRS, "theirs changed -> theirs");
        check(ThreeWay.byKey(true, true, true, true, false, false, false) == ThreeWay.MINE, "both same");
        check(ThreeWay.byKey(true, true, true, false, true, false, true) == ThreeWay.THEIRS, "mine unchanged, theirs changed");
        check(ThreeWay.byKey(true, true, true, false, false, true, false) == ThreeWay.MINE, "mine changed, theirs unchanged");
        check(ThreeWay.byKey(true, true, true, false, false, false, true) == ThreeWay.MINE, "both changed tie mine");
        check(ThreeWay.byKey(true, true, true, false, false, false, false) == ThreeWay.THEIRS, "both changed no tie theirs");

        // ---- SyncKeys ----
        check(!SyncKeys.synced("peanuts", "sync_mate"), "peanuts skip sync_mate");
        check(!SyncKeys.synced("PEANUTS", "setup_runner"), "peanuts skip setup_*");
        check(SyncKeys.synced("peanuts", "uninstall_ask_save"), "peanuts keeps ordinary key");
        check(!SyncKeys.synced("launcher", "gpu_driver@ABCDEF0123456789"), "launcher skip gpu_driver@");
        check(!SyncKeys.synced("launcher", "gpu_driver"), "launcher skips gpu_driver itself too (optional suffix)");
        check(SyncKeys.synced("launcher", "pad_map"), "launcher keeps pad_map");
        check(SyncKeys.synced("other", "anything"), "unknown prefs kept");
        check(SyncKeys.synced(null, "x"), "null prefs kept");

        System.out.println("ok");
    }
}
