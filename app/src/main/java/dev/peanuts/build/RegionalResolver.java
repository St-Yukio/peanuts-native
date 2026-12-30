package dev.peanuts.build;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * Regional releases of one game: their Title IDs, profile names, aliases and the shared builds.
 * Pure logic plus the read-only tables (cheats/zh-game-ids.tsv); the alias table (Aliases) remembers what the
 * scan resolved, so a regional dump without a profile of its own can use the one it matches.
 */
public final class RegionalResolver {
    private static final Pattern HAN_LATIN = Pattern.compile("([\\u4e00-\\u9fff])(?=[a-z0-9])|([a-z0-9])(?=[\\u4e00-\\u9fff])");
    private static final Object LOCK = new Object();
    private static final Pattern NON_WORD = Pattern.compile("[^a-z0-9+\\u4e00-\\u9fff]+");
    private static final Pattern NOT_A_RELEASE = Pattern.compile("\\bdemo\\b|\\btrial (edition|version)\\b|\\bfree trial\\b|\\bold version\\b|体験版|体验版|试用版|测试版");
    private static final Pattern PARENS = Pattern.compile("\\([^)]*\\)|\\[[^\\]]*\\]|【[^】]*】|（[^）]*）");
    private static final Pattern ROMAN = Pattern.compile("x{0,3}(?:ix|iv|v?i{0,3})");
    private static final String SIMP = "异闻录传说马力欧莉萨尔达宝可梦巫师疯狂机兵防卫圈战略斗恶龙圣兽神剑纹章王国泪旷野动物森友会潜谍影灵古堡猎最终轩辕无双录国剑说实体游戏黄金极乐开关轨迹响应号记号星际拓荒无主边缘纪元骑士团冒险岛屿觉醒风花雪月结合探索发现归来豪华重制";
    private static final String TRAD = "異聞錄傳說瑪利歐莉薩爾達寶可夢巫師瘋狂機兵防衛圈戰略鬥惡龍聖獸神劍紋章王國淚曠野動物森友會潛諜影靈古堡獵最終軒轅無雙錄國劍說實體遊戲黃金極樂開關軌跡響應號記號星際拓荒無主邊緣紀元騎士團冒險島嶼覺醒風花雪月結合探索發現歸來豪華重製";
    private static final Set<String> STOP_WORDS;
    private static final Map<Character, Character> T2S;
    /** Regional Title IDs whose program is byte-identical to the profile's tested build: served as that profile without asking. */
    private static final Map<String, String> VERIFIED;
    /** Regional releases whose program is a build of their own in the profile that serves them: Title ID → the profile, version and modules */
    private static final Map<String, RegionalBuild> REGIONAL_BUILDS;
    private static volatile Map<String, String> familyCache;
    private static volatile Map<String, String[]> tsvCache;

    static {
        LinkedHashMap<String, String> verified = new LinkedHashMap<>();
        VERIFIED = verified;
        verified.put("010019C00E9CC000", "01003D100E9C6000");
        verified.put("0100FC60185AE000", "0100317013770000");
        verified.put("01004B10157F2000", "01005CA01580E000");
        verified.put("0100F10009870000", "0100276009872000");
        verified.put("0100D010190A8000", "01005A20190A6000");
        LinkedHashMap<String, RegionalBuild> regional = new LinkedHashMap<>();
        REGIONAL_BUILDS = regional;
        // Hong Kong / Taiwan release 1.0.5 (main e3e401c2…), served by the OCTOPATH TRAVELER 0 profile (its own 1.0.5 main is 9fe60a21…)
        regional.put("01001300232F4000", new RegionalBuild("01005270232F2000", 327680L, 327680L,
                "main", "e3e401c28d9fd3b1f9e033bb7bb31d42", "subsdk0", "ca7f78a09c547c54beac3a33ed6bf364", "sdk", "7bba185a35ee9b4d0af66a4df910a823"));
        HashSet<String> stop = new HashSet<>();
        STOP_WORDS = stop;
        Collections.addAll(stop, "the", "a", "an", "of", "and", "asia", "asian", "japan", "japanese", "jp", "korea", "korean", "kr", "us", "usa", "eu", "europe", "hk", "tw", "cn", "zh", "chinese", "edition", "version");
        T2S = new HashMap<>();
        int min = Math.min(TRAD.length(), SIMP.length());
        for (int i = 0; i < min; i++) {
            char t = TRAD.charAt(i), s = SIMP.charAt(i);
            if (t != s) T2S.put(t, s);
        }
    }

    private RegionalResolver() {}

    /** One row of a profile as the regional scan sees it: Title ID, profile name, Chinese name, build versions and main build IDs */
    public static final class ProfileEntry {
        public final Set<String> mains;
        public final String name;
        public final String titleId;
        public final Set<Long> versions;
        public final String zhName;

        public ProfileEntry(String titleId, String name, String zhName, Set<Long> versions) {
            this(titleId, name, zhName, versions, null);
        }

        public ProfileEntry(String titleId, String name, String zhName, Set<Long> versions, Set<String> mains) {
            this.titleId = titleId == null ? "" : titleId.toUpperCase(Locale.ROOT);
            this.name = name == null ? "" : name;
            this.zhName = zhName == null ? "" : zhName;
            this.versions = versions == null ? Collections.<Long>emptySet() : versions;
            this.mains = mains == null ? Collections.<String>emptySet() : mains;
        }

        boolean hasMain(String main) {
            if (main == null || main.isEmpty()) return false;
            for (String known : mains) if (sameBuild(main, known)) return true;
            return false;
        }
    }

    /** Whether two build IDs are the same build (a prefix of at least 16 hex digits counts: the profile stores 32, the dump's build row 16) */
    public static boolean sameBuild(String a, String b) {
        if (a == null || b == null) return false;
        int min = Math.min(a.length(), b.length());
        return min >= 16 && a.regionMatches(true, 0, b, 0, min);
    }

    /** Whether a dumped main build can be served by the profile's main builds; true when the profile lists none (unknown, never blocks) */
    public static boolean mainSupported(String mainBuild, Set<String> profileMains) {
        if (profileMains == null || profileMains.isEmpty() || mainBuild == null || mainBuild.isEmpty()) return true;
        return hasBuild(mainBuild, profileMains);
    }

    public static boolean hasBuild(String build, Set<String> builds) {
        if (builds == null || builds.isEmpty() || build == null || build.isEmpty()) return false;
        for (String b : builds) if (sameBuild(build, b)) return true;
        return false;
    }

    /** Whether both Title IDs are for the same platform generation (both 16 hex digits and the same platform byte) */
    public static boolean sameGeneration(String a, String b) {
        return a != null && b != null && a.length() == 16 && b.length() == 16 && a.regionMatches(true, 0, b, 0, 2);
    }

    /** The normalised name key compared across profiles and scan names; "" for a demo/trial and for empty text */
    public static String normKey(String s) {
        if (s == null || s.isEmpty()) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFKC);
        if (NOT_A_RELEASE.matcher(n.toLowerCase(Locale.ROOT)).find()) return "";
        n = Normalizer.normalize(foldTrad(PARENS.matcher(n).replaceAll(" ")).toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        StringBuilder bare = new StringBuilder(n.length());
        for (int i = 0; i < n.length(); i++) {
            char c = n.charAt(i);
            if (Character.getType(c) != Character.NON_SPACING_MARK) bare.append(c);
        }
        String key = NON_WORD.matcher(bare.toString()).replaceAll(" ").trim();
        if (key.isEmpty()) return "";
        key = HAN_LATIN.matcher(key).replaceAll("$1$2 ").trim();
        StringBuilder out = new StringBuilder(key.length());
        boolean prevRoman = false;
        for (String word : key.split(" ")) {
            if (word.isEmpty() || STOP_WORDS.contains(word)) continue;
            boolean roman = ROMAN.matcher(word).matches();
            if (out.length() > 0 && (roman || prevRoman)) out.append(' ');
            out.append(word);
            prevRoman = roman;
        }
        return out.toString();
    }

    private static String foldTrad(String s) {
        String r = s.replace("瑪利歐", "马力欧").replace("瑪莉歐", "马力欧").replace("超級瑪利歐", "超级马力欧")
                .replace("魔物獵人", "怪物猎人").replace("聖火降魔錄", "火焰纹章").replace("惡靈古堡", "生化危机")
                .replace("潛龍諜影", "潜龙谍影").replace("薩爾達", "塞尔达").replace("寶可夢", "宝可梦");
        StringBuilder sb = new StringBuilder(r.length());
        for (int i = 0; i < r.length(); i++) {
            char c = r.charAt(i);
            Character sc = T2S.get(c);
            sb.append(sc != null ? sc : c);
        }
        return sb.toString();
    }

    /** One regional release served by a profile: the profile Title ID, its version and build row, and the modules' build IDs */
    public static final class RegionalBuild {
        public final String profileTitleId;
        public final long version, build;
        public final Map<String, String> modules;
        RegionalBuild(String profileTitleId, long version, long build, String... modules) {
            this.profileTitleId = profileTitleId.toUpperCase(Locale.ROOT);
            this.version = version;
            this.build = build;
            LinkedHashMap<String, String> m = new LinkedHashMap<>();
            for (int i = 0; i + 1 < modules.length; i += 2) m.put(modules[i], modules[i + 1].toLowerCase(Locale.ROOT));
            this.modules = Collections.unmodifiableMap(m);
        }
    }

    private static RegionalBuild regionalBuildOf(String titleId, String profileTitleId) {
        if (titleId == null || titleId.length() != 16 || profileTitleId == null || profileTitleId.length() != 16) return null;
        RegionalBuild b = REGIONAL_BUILDS.get(titleId.toUpperCase(Locale.ROOT));
        return b == null || !b.profileTitleId.equals(profileTitleId.toUpperCase(Locale.ROOT)) ? null : b;
    }

    /** The modules' build IDs of a regional release served by profileTitleId, null when it is no such release */
    public static Map<String, String> regionalBuild(String titleId, String profileTitleId) {
        RegionalBuild b = regionalBuildOf(titleId, profileTitleId);
        return b == null ? null : b.modules;
    }

    /** The main build IDs of a regional release served by profileTitleId, empty when it is no such release */
    public static Set<String> regionalMains(String titleId, String profileTitleId) {
        HashSet<String> out = new HashSet<>();
        RegionalBuild b = regionalBuildOf(titleId, profileTitleId);
        if (b != null) out.add(b.modules.get("main"));
        return out;
    }

    /** Whether every module of a regional release is the build ID in modules */
    public static boolean regionalBuildIs(String titleId, String profileTitleId, Map<String, String> modules) {
        RegionalBuild b = regionalBuildOf(titleId, profileTitleId);
        if (b == null || modules == null || modules.size() != b.modules.size()) return false;
        for (Map.Entry<String, String> e : b.modules.entrySet()) {
            String have = modules.get(e.getKey());
            if (have == null || !sameBuild(have, e.getValue())) return false;
        }
        return true;
    }

    /** The profile Title ID serving a registered regional release (REGIONAL_BUILDS), null when titleId is none */
    public static String regionalProfile(String titleId) {
        if (titleId == null || titleId.length() != 16) return null;
        RegionalBuild b = REGIONAL_BUILDS.get(titleId.toUpperCase(Locale.ROOT));
        return b == null ? null : b.profileTitleId;
    }

    /** The profile a known regional Title ID is served by, or null when it is not an alias among profiles */
    public static String knownSource(Context context, String titleId, Map<String, String> profiles) {
        if (titleId == null || titleId.length() != 16) return null;
        String id = titleId.toUpperCase(Locale.ROOT);
        if (profiles != null && profiles.containsKey(id)) return null;
        String verified = VERIFIED.get(id);
        if (verified != null && (profiles == null || profiles.containsKey(verified))) return verified;
        if (context != null && profiles != null && !profiles.isEmpty()) {
            String byFamily = familyIndex(context, profiles).get(id);
            if (byFamily != null && profiles.containsKey(byFamily)) return byFamily;
        }
        return null;
    }

    /** The verified source of a regional Title ID (same program as the profile's build), null when it is not verified */
    public static String verifiedSource(String titleId) {
        if (titleId == null || titleId.length() != 16) return null;
        return VERIFIED.get(titleId.toUpperCase(Locale.ROOT));
    }

    /** Whether a row of the regional title table is a Nintendo Switch 2 Edition (not a release of its own) */
    public static boolean switch2Edition(String[] row) {
        if (row == null) return false;
        for (String s : row) if (s != null && s.toLowerCase(Locale.ROOT).contains("nintendo switch 2 edition")) return true;
        return false;
    }

    /** Regional title IDs with a Chinese name in the regional table (not Switch 2 Editions): releases playable with Chinese */
    public static Set<String> chineseReleases(Map<String, String[]> rows) {
        Set<String> out = new HashSet<>();
        if (rows != null) for (Map.Entry<String, String[]> e : rows.entrySet()) {
            String[] v = e.getValue();
            if (v != null && v.length > 0 && !v[0].trim().isEmpty() && !switch2Edition(v)) out.add(e.getKey().toUpperCase(Locale.ROOT));
        }
        return out;
    }

    public static Set<String> chineseReleases(Context context) { return chineseReleases(tsvRows(context)); }

    public static String resolveForScan(Context context, String titleId, Collection<String> names, Collection<Long> versions, Collection<ProfileEntry> profiles) {
        ScanHit hit = resolveScan(context, titleId, names, versions, profiles, null);
        return hit == null ? null : hit.profileTid;
    }

    /** The result of resolveScan: the profile Title ID, and whether it was matched by name alone (not verified by build) */
    public static final class ScanHit {
        public final boolean nameOnly;
        public final String profileTid;

        ScanHit(String profileTid, boolean nameOnly) {
            this.profileTid = profileTid;
            this.nameOnly = nameOnly;
        }
    }

    /**
     * The profile Title ID a regional scan title belongs to: verified build first, then the alias/family table, then a
     * same-generation profile matched by name (with the observed version intersection first, name alone second).
     * probeMainBuild (the dump's main build hash, may be null) disambiguates two profiles with the same name.
     */
    public static ScanHit resolveScan(Context context, String titleId, Collection<String> names, Collection<Long> versions, Collection<ProfileEntry> profiles, String probeMainBuild) {
        if (titleId == null || titleId.length() != 16 || profiles == null || profiles.isEmpty()) return null;
        String id = titleId.toUpperCase(Locale.ROOT);
        LinkedHashMap<String, String> byId = new LinkedHashMap<>();
        for (ProfileEntry p : profiles) {
            if (p.titleId.equals(id)) return null;
            byId.put(p.titleId, p.name);
        }
        String verified = VERIFIED.get(id);
        if (verified != null && byId.containsKey(verified)) return new ScanHit(verified, false);
        String known = knownSource(context, id, byId);
        if (known != null) return new ScanHit(known, true);
        HashSet<String> keys = new HashSet<>();
        if (names != null) for (String n : names) { String k = normKey(n); if (k.length() >= 2) keys.add(k); }
        if (context != null) {
            String[] row = tsvRows(context).get(id);
            if (row != null) {
                String k1 = normKey(row[0]);
                if (k1.length() >= 2) keys.add(k1);
                String k2 = normKey(row[1]);
                if (k2.length() >= 2) keys.add(k2);
            }
        }
        if (keys.isEmpty()) return null;
        String hit = matchByName(id, keys, versions, profiles, true, probeMainBuild);
        if (hit != null) return new ScanHit(hit, true);
        hit = matchByName(id, keys, versions, profiles, false, probeMainBuild);
        return hit == null ? null : new ScanHit(hit, true);
    }

    /**
     * Same-generation profile whose name/Chinese name is one of keys. requireVersion: at least one observed version
     * must be one of the profile's build versions (first pass; the second pass ignores versions). On a tie between two
     * profiles, probeMainBuild picks the one whose main build list contains it, else null.
     */
    private static String matchByName(String id, Set<String> keys, Collection<Long> versions, Collection<ProfileEntry> profiles, boolean requireVersion, String probeMainBuild) {
        String found = null;
        for (ProfileEntry p : profiles) {
            if (!sameGeneration(id, p.titleId)) continue;
            if (requireVersion) {
                if (versions == null || versions.isEmpty() || p.versions.isEmpty()) continue;
                boolean hitVersion = false;
                for (Long v : versions) {
                    if (v != null && p.versions.contains(v)) { hitVersion = true; break; }
                }
                if (!hitVersion) continue;
            }
            String nameKey = normKey(p.name);
            String zhKey = normKey(p.zhName);
            boolean nameHit = (!nameKey.isEmpty() && keys.contains(nameKey)) || (!zhKey.isEmpty() && keys.contains(zhKey));
            if (!nameHit) continue;
            if (found != null && !found.equals(p.titleId)) {
                if (probeMainBuild == null) return null;
                String unique = null;
                for (ProfileEntry other : profiles) {
                    if (other.titleId.equals(id) || !sameGeneration(id, other.titleId)) continue;
                    String nk = normKey(other.name), zk = normKey(other.zhName);
                    if (!((!nk.isEmpty() && keys.contains(nk)) || (!zk.isEmpty() && keys.contains(zk)))) continue;
                    if (!other.hasMain(probeMainBuild)) continue;
                    if (unique != null) return null;
                    unique = other.titleId;
                }
                return unique;
            }
            found = p.titleId;
        }
        return found;
    }

    /** Regional Title IDs (without a profile row of their own) → the profile Title ID whose name they share, by the table's unique key */
    public static Map<String, String> buildFamilyIndex(Map<String, String[]> rows, Map<String, String> profiles) {
        if (rows == null || rows.isEmpty() || profiles == null || profiles.isEmpty()) return Collections.emptyMap();
        Map<String, Set<String>> index = keyIndex(rows, profiles);
        HashMap<String, String> out = new HashMap<>();
        for (Map.Entry<String, String[]> e : rows.entrySet()) {
            String id = e.getKey();
            if (id.length() == 16 && id.endsWith("000") && !profiles.containsKey(id)) {
                String prefix = id.substring(0, 2);
                String[] row = e.getValue();
                String target = uniqueTarget(index, prefix, normKey(row[1]));
                if (target == null) target = uniqueTarget(index, prefix, normKey(row[0]));
                if (target != null && !target.equals(id) && sameGeneration(id, target)) out.put(id, target);
            }
        }
        return out;
    }

    private static Map<String, Set<String>> keyIndex(Map<String, String[]> rows, Map<String, String> profiles) {
        HashMap<String, Set<String>> out = new HashMap<>();
        for (Map.Entry<String, String> e : profiles.entrySet()) {
            String id = e.getKey().toUpperCase(Locale.ROOT);
            if (id.length() != 16) continue;
            String prefix = id.substring(0, 2);
            addProfileKey(out, prefix, normKey(e.getValue()), id);
            String[] row = rows.get(id);
            if (row != null) {
                addProfileKey(out, prefix, normKey(row[1]), id);
                addProfileKey(out, prefix, normKey(row[0]), id);
            }
        }
        return out;
    }

    /** For each regional Title ID without its own profile row: the other Title IDs of the same generation sharing its name or game key (sorted) */
    public static Map<String, List<String>> kinIndex(Map<String, String[]> rows, Map<String, String> profiles) {
        if (rows == null || rows.isEmpty() || profiles == null || profiles.isEmpty()) return Collections.emptyMap();
        Map<String, Set<String>> index = keyIndex(rows, profiles);
        HashSet<String> known = new HashSet<>();
        for (String id : profiles.keySet()) known.add(id.toUpperCase(Locale.ROOT));
        HashMap<String, List<String>> out = new HashMap<>();
        for (Map.Entry<String, String[]> e : rows.entrySet()) {
            String id = e.getKey();
            if (id.length() != 16 || known.contains(id)) continue;
            String prefix = id.substring(0, 2);
            String[] row = e.getValue();
            TreeSet<String> kin = new TreeSet<>();
            String[] names = {row[1], row[0]};
            for (String name : names) {
                Set<String> set = index.get(prefix + ":" + normKey(name));
                if (set == null) continue;
                for (String other : set) if (!other.equals(id) && sameGeneration(id, other)) kin.add(other);
            }
            if (!kin.isEmpty()) out.put(id, Collections.unmodifiableList(new ArrayList<>(kin)));
        }
        return out;
    }

    public static Map<String, List<String>> kinIndex(Context context, Map<String, String> profiles) {
        return kinIndex(tsvRows(context), profiles);
    }

    private static void addProfileKey(Map<String, Set<String>> map, String prefix, String key, String id) {
        if (key == null || key.length() < 3) return;
        String composite = prefix + ":" + key;
        Set<String> set = map.get(composite);
        if (set == null) {
            set = new HashSet<>();
            map.put(composite, set);
        }
        set.add(id);
    }

    private static String uniqueTarget(Map<String, Set<String>> map, String prefix, String key) {
        if (key == null || key.length() < 3) return null;
        Set<String> set = map.get(prefix + ":" + key);
        if (set == null || set.size() != 1) return null;
        return set.iterator().next();
    }

    /** The verdict of comparing a regional alias's shader map with the profile's: accepted when the keys overlap enough */
    public static final class ShaderMatch {
        public final boolean accepted;
        public final int commonCount;
        public final int extraCount;
        public final int haveCount;
        public final List<String> missingKeys;
        public final int wantCount;

        ShaderMatch(boolean accepted, int wantCount, int haveCount, int commonCount, int extraCount, List<String> missingKeys) {
            this.accepted = accepted;
            this.wantCount = wantCount;
            this.haveCount = haveCount;
            this.commonCount = commonCount;
            this.extraCount = extraCount;
            this.missingKeys = missingKeys;
        }
    }

    /** Compare the profile's shader keys (want) with the regional dump's (have): accepted when half or more overlap, or the dump adds all keys */
    public static ShaderMatch regionalShaderVerdict(Set<String> want, Set<String> have) {
        if (want == null) want = Collections.emptySet();
        if (have == null) have = Collections.emptySet();
        if (want.isEmpty()) return new ShaderMatch(true, 0, have.size(), 0, have.size(), Collections.<String>emptyList());
        if (have.isEmpty()) return new ShaderMatch(false, want.size(), 0, 0, 0, new ArrayList<>(new TreeSet<>(want)));
        TreeSet<String> missing = new TreeSet<>();
        int common = 0;
        for (String k : want) {
            if (have.contains(k)) common++;
            else missing.add(k);
        }
        int extra = have.size() - common;
        boolean accepted = missing.isEmpty() || (common > 0 && common * 2 >= want.size());
        return new ShaderMatch(accepted, want.size(), have.size(), common, extra, new ArrayList<>(missing));
    }

    /** The build message for shaders absent from a regional alias's dump (its version is another region's, not another tested version) */
    public static String missingShadersText(long missing, long total) {
        return String.format(Locale.US, "该游戏有 %,d / %,d 个着色器不在这个区服的游戏文件里，部分内容可能无法绘制；换版本也没用。", missing, total);
    }

    private static Map<String, String> familyIndex(Context context, Map<String, String> profiles) {
        Map<String, String> cached = familyCache;
        if (cached != null) return cached;
        synchronized (LOCK) {
            if (familyCache != null) return familyCache;
            familyCache = buildFamilyIndex(tsvRows(context), profiles);
            return familyCache;
        }
    }

    /** cheats/zh-game-ids.tsv rows: Title ID → {Chinese name, game key} */
    private static Map<String, String[]> tsvRows(Context context) {
        Map<String, String[]> cached = tsvCache;
        if (cached != null) return cached;
        synchronized (LOCK) {
            if (tsvCache != null) return tsvCache;
            HashMap<String, String[]> rows = new HashMap<>();
            if (context != null) {
                try (InputStream in = context.getAssets().open("cheats/zh-game-ids.tsv");
                     BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.isEmpty() || line.charAt(0) == '#') continue;
                        String[] split = line.split("\t", -1);
                        if (split.length < 3) continue;
                        String id = split[0].trim().toUpperCase(Locale.ROOT);
                        if (id.length() == 16) rows.put(id, new String[]{split[1].trim(), split[2].trim()});
                    }
                } catch (IOException | RuntimeException ignored) {
                    // a missing table only means no name-based regional lookup
                }
            }
            tsvCache = rows;
            return rows;
        }
    }
}
