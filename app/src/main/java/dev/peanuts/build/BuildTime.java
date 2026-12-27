package dev.peanuts.build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * How long a build will take on this device, step by step, from the builds that ran here before (BuildHistory): the median of each step, the shader step
 * by its time a shader and the import by its bytes a second. A game's own builds on this phone, when it has any, stand for its times before the others (a
 * large game's scan is not a small game's); the others are used where it has none, and BuildPercent's first guesses (a first guess, and said so) where
 * neither has. The page's time and the bar's time left start from the same figures. The Build area shows the whole; the Builds page the time left. No
 * Android class here: BuildHistoryJvmTest drives it.
 */
public final class BuildTime {
    private BuildTime() {}

    // A first guess for a step this device has not timed yet, in ms: BuildPercent.FALLBACK, the one table (the code step is its identify and rewrite)
    static final long CODE_MS = guessMs(BuildPercent.IDENTIFY) + guessMs(BuildPercent.REWRITE), FIND_MS = guessMs(BuildPercent.SPLIT),
            FINISH_MS = guessMs(BuildPercent.PACK), COMPANION_MS = guessMs(BuildPercent.COMPANION);
    static final double SHADER_MS = BuildPercent.FALLBACK[BuildPercent.SHADERS] * 1000, IMPORT_MS_PER_GB = BuildPercent.FALLBACK[BuildPercent.IMPORT] * 1000;
    /** Builds of a step it takes before this device's own figure stands for it */
    static final int ENOUGH = 1;
    /** A build's time a shader counts only from this many shaders on (a small game's shader step is mostly its fixed part) */
    static final int SHADERS_ENOUGH = 500;

    /** What a build is: the bytes it imports (0: nothing to import), its shader count (0: not known), whether a companion is installed after it, its game */
    public static final class Plan {
        public long importBytes;
        public int shaders;
        public boolean companion;
        /** The game whose own builds on this phone come first; "" for any */
        public String titleId = "";
    }

    /** The estimate: each step's ms (-1 for a step this build does not run), the whole, and how many builds of this device it was taken from */
    public static final class Estimate {
        public final long[] ms = new long[BuildHistory.STEPS];
        public long total;
        public int from;

        /** "约 32 分钟" */
        public String words() { return about(total); }

        /** "约 32 分钟（按本机 4 次构建估算）" / "约 32 分钟（首次估算）" */
        public String sentence() {
            return words() + (from == 0 ? "（首次估算）" : "（按本机 " + from + " 次构建估算）");
        }
    }

    /** The estimate of a plan, from the history (newest first or in any order; stopped builds count for the steps they finished) */
    public static Estimate of(List<BuildHistory.Record> history, Plan p) {
        Estimate e = new Estimate();
        List<BuildHistory.Record> h = history == null ? Collections.emptyList() : history;
        List<BuildHistory.Record> own = own(h, p.titleId);
        List<BuildHistory.Record> from = own.isEmpty() ? h : own;
        int used = 0;
        for (BuildHistory.Record r : from) if (!r.mods && r.timed() > 0) used++;
        e.from = used;
        e.ms[BuildHistory.IMPORT] = p.importBytes <= 0 ? -1 : importMs(own, h, p.importBytes);
        e.ms[BuildHistory.CODE] = median(own, h, BuildHistory.CODE, CODE_MS);
        e.ms[BuildHistory.FIND] = median(own, h, BuildHistory.FIND, FIND_MS);
        e.ms[BuildHistory.SHADERS] = shadersMs(own, h, p.shaders);
        long capture = median(own, BuildHistory.CAPTURE, -1);   // timed on this phone for this game only: no first guess
        e.ms[BuildHistory.CAPTURE] = capture > 0 ? capture : -1;
        e.ms[BuildHistory.FINISH] = median(own, h, BuildHistory.FINISH, FINISH_MS);
        e.ms[BuildHistory.COMPANION] = p.companion ? median(own, h, BuildHistory.COMPANION, COMPANION_MS) : -1;
        for (long m : e.ms) if (m > 0) e.total += m;
        return e;
    }

    /**
     * What is left of a build in ms: the rest of the step it is in (fraction done of it, 0 to 1) and every later step it runs. A step the estimate does not
     * run counts nothing
     */
    public static long left(Estimate e, int stage, double fraction) {
        if (e == null || stage < 0) return -1;
        double f = Math.max(0, Math.min(1, fraction));
        long t = 0;
        for (int s = stage; s < BuildHistory.STEPS; s++) {
            long m = e.ms[s];
            if (m <= 0) continue;
            t += s == stage ? Math.round(m * (1 - f)) : m;
        }
        return t;
    }

    /** "还剩约 12 分钟", "不到一分钟" */
    public static String leftWords(long ms) {
        if (ms < 0) return "";
        if (ms < 60_000) return "不到一分钟";
        return "还剩约 " + about(ms).replace("约 ", "");
    }

    /** "约 1 分钟", "约 32 分钟", "约 1 小时", "约 1 小时 20 分钟" */
    public static String about(long ms) {
        long min = Math.max(1, Math.round(ms / 60_000.0));
        if (min < 2) return "约 1 分钟";
        if (min < 60) return "约 " + min + " 分钟";
        long h = min / 60, m = Math.round((min % 60) / 5.0) * 5;
        if (m == 60) { h++; m = 0; }
        if (m == 0) return h == 1 ? "约 1 小时" : "约 " + h + " 小时";   // fork-i18n-ok: placeholders rewritten with Chinese units
        return "约 " + h + " 小时 " + m + " 分钟";   // fork-i18n-ok: placeholders rewritten with Chinese units
    }

    /**
     * This device's own times for BuildPercent (its parts, in its FALLBACK's units: the import seconds a GB, the shaders seconds a shader, the rest seconds a
     * build), the median of the builds that timed the step, this game's own first; NaN where neither timed it. The code step stands for the rewrite (the
     * check of the files before it takes seconds), and the run-time shaders' capture is a part of its own (BuildPercent.CAPTURE)
     */
    static double[] measured(List<BuildHistory.Record> history, String titleId) {
        List<BuildHistory.Record> h = history == null ? Collections.emptyList() : history;
        List<BuildHistory.Record> own = own(h, titleId);
        double[] m = new double[BuildPercent.NAMES.length];
        java.util.Arrays.fill(m, Double.NaN);
        double perGb = perGb(own);
        m[BuildPercent.IMPORT] = Double.isNaN(perGb) ? perGb(h) : perGb;
        double perShader = perShader(own);
        m[BuildPercent.SHADERS] = Double.isNaN(perShader) ? perShader(h) : perShader;
        m[BuildPercent.REWRITE] = seconds(own, h, BuildHistory.CODE);
        m[BuildPercent.SPLIT] = seconds(own, h, BuildHistory.FIND);
        m[BuildPercent.PACK] = seconds(own, h, BuildHistory.FINISH);
        m[BuildPercent.CAPTURE] = seconds(own, h, BuildHistory.CAPTURE);
        m[BuildPercent.COMPANION] = seconds(own, h, BuildHistory.COMPANION);
        return m;
    }

    private static long guessMs(int part) { return Math.round(BuildPercent.FALLBACK[part] * 1000); }

    // ---- Inside ----

    /** The builds of this game on this phone: its own times, where it has any */
    private static List<BuildHistory.Record> own(List<BuildHistory.Record> h, String titleId) {
        List<BuildHistory.Record> out = new ArrayList<>();
        if (titleId == null || titleId.isEmpty()) return out;
        for (BuildHistory.Record r : h) if (!r.mods && r.titleId != null && r.titleId.equalsIgnoreCase(titleId) && r.timed() > 0) out.add(r);
        return out;
    }

    private static double perGb(List<BuildHistory.Record> h) {
        List<Double> l = new ArrayList<>();
        for (BuildHistory.Record r : h) if (!r.mods && r.importBytes > 0 && r.ms[BuildHistory.IMPORT] > 0) l.add(r.ms[BuildHistory.IMPORT] / 1000.0 / (r.importBytes / 1e9));
        return l.size() >= ENOUGH ? mid(l) : Double.NaN;
    }

    private static double perShader(List<BuildHistory.Record> h) {
        List<Double> l = new ArrayList<>();
        for (BuildHistory.Record r : h) if (!r.mods && r.shaders >= SHADERS_ENOUGH && r.ms[BuildHistory.SHADERS] > 0) l.add(r.ms[BuildHistory.SHADERS] / 1000.0 / r.shaders);
        return l.size() >= ENOUGH ? mid(l) : Double.NaN;
    }

    private static double seconds(List<BuildHistory.Record> own, List<BuildHistory.Record> h, int step) {
        long ms = median(own, step, -1);
        if (ms <= 0) ms = median(h, step, -1);
        return ms > 0 ? ms / 1000.0 : Double.NaN;
    }

    private static long importMs(List<BuildHistory.Record> own, List<BuildHistory.Record> h, long bytes) {
        List<Double> perByte = new ArrayList<>();
        for (BuildHistory.Record r : own) if (r.importBytes > 0 && r.ms[BuildHistory.IMPORT] > 0) perByte.add(r.ms[BuildHistory.IMPORT] / (double) r.importBytes);
        if (perByte.size() < ENOUGH) {
            perByte.clear();
            for (BuildHistory.Record r : h) if (!r.mods && r.importBytes > 0 && r.ms[BuildHistory.IMPORT] > 0) perByte.add(r.ms[BuildHistory.IMPORT] / (double) r.importBytes);
        }
        if (perByte.size() >= ENOUGH) return Math.round(mid(perByte) * bytes);
        return Math.round(bytes / 1e9 * IMPORT_MS_PER_GB);
    }

    private static long shadersMs(List<BuildHistory.Record> own, List<BuildHistory.Record> h, int shaders) {
        List<Double> each = new ArrayList<>(), whole = new ArrayList<>();
        addShaders(own, each, whole);
        if (each.isEmpty() && whole.isEmpty()) addShaders(h, each, whole);
        if (shaders > 0) return Math.round((each.size() >= ENOUGH ? mid(each) : SHADER_MS) * shaders);
        if (whole.size() >= ENOUGH) return Math.round(mid(whole));
        return Math.round(SHADER_MS * BuildPercent.SOME_SHADERS);   // no count and no build here: BuildPercent's game of no count
    }

    private static void addShaders(List<BuildHistory.Record> h, List<Double> each, List<Double> whole) {
        for (BuildHistory.Record r : h) {
            if (r.mods || r.ms[BuildHistory.SHADERS] <= 0) continue;
            whole.add((double) r.ms[BuildHistory.SHADERS]);
            if (r.shaders >= SHADERS_ENOUGH) each.add(r.ms[BuildHistory.SHADERS] / (double) r.shaders);
        }
    }

    private static long median(List<BuildHistory.Record> own, List<BuildHistory.Record> h, int step, long guess) {
        long m = median(own, step, -1);
        return m > 0 ? m : median(h, step, guess);
    }

    private static long median(List<BuildHistory.Record> h, int step, long guess) {
        List<Double> l = new ArrayList<>();
        for (BuildHistory.Record r : h) if (!r.mods && r.ms[step] > 0) l.add((double) r.ms[step]);
        return l.size() >= ENOUGH ? Math.round(mid(l)) : guess;
    }

    private static double mid(List<Double> l) {
        List<Double> s = new ArrayList<>(l);
        Collections.sort(s);
        int n = s.size();
        return n % 2 == 1 ? s.get(n / 2) : (s.get(n / 2 - 1) + s.get(n / 2)) / 2;
    }
}
