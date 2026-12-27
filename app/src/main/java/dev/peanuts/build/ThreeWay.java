package dev.peanuts.build;

/**
 * Three-way merge decision for one key: NONE (omit, keep the base), MINE or THEIRS.
 * Flags: both sides present (mine, theirs) and base present (base); same(a, b) says whether two sides agree.
 */
public final class ThreeWay {
    public static final int NONE = 0;
    public static final int MINE = 1;
    public static final int THEIRS = 2;

    private ThreeWay() {}

    /** No base: both present and different → MINE, or THEIRS when theirsIfBoth says so */
    public static int noBase(boolean mine, boolean theirs, boolean same, boolean theirsIfBoth) {
        if (!mine && !theirs) return NONE;
        if (!theirs) return MINE;
        if (mine) return (!same && theirsIfBoth) ? THEIRS : MINE;
        return THEIRS;
    }

    /**
     * With base: mine/theirs present, basePresent, sameMineTheirs, changedMine/changedTheirs (each side differs from
     * base), tie (mine is at least as new as theirs; the tie breaker when both changed differently).
     * Returns MINE, THEIRS or NONE (conflict: keep base and record the key).
     */
    public static int resolve(boolean mine, boolean theirs, boolean basePresent, boolean sameMineTheirs, boolean changedMine, boolean changedTheirs, boolean tie) {
        if (!mine && !theirs) return NONE;
        if (!theirs) return MINE;
        if (!mine) return (!basePresent || changedTheirs) ? THEIRS : NONE;
        if (sameMineTheirs) return MINE;
        if (!changedMine || changedTheirs) return ((!changedTheirs || changedMine) && tie) ? MINE : THEIRS;
        return MINE;
    }

    /** byKey version: changedMine/changedTheirs are given as same(current, base) flags */
    public static int byKey(boolean mine, boolean theirs, boolean basePresent, boolean sameMineTheirs, boolean sameMineBase, boolean sameTheirsBase, boolean tie) {
        return resolve(mine, theirs, basePresent, sameMineTheirs, !sameMineBase, !sameTheirsBase, tie);
    }
}
