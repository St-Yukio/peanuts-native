// the in-game key hints' wrapping layout (KeyWrap) on the JVM; tests/test_p5_build.py runs it
package dev.peanuts.ingame;

public final class KeyWrapJvmTest {
    private static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    public static void main(String[] args) {
        KeyWrap.Result none = KeyWrap.layout(new int[0], new int[0], 300, 10, 6);
        check(none.rows == 0 && none.width == 0 && none.height == 0 && none.x.length == 0, "no hints: nothing");
        KeyWrap.Result empty = KeyWrap.layout(null, null, 300, 10, 6);
        check(empty.rows == 0, "no widths: nothing");

        // one row: 40 + 10 + 50 + 10 + 30 = 140 wide, the tallest 24; the 20-high hints centred in it
        KeyWrap.Result a = KeyWrap.layout(new int[] {40, 50, 30}, new int[] {20, 24, 20}, 300, 10, 6);
        check(a.rows == 1 && a.width == 140 && a.height == 24, "one row: " + a.width + "x" + a.height);
        check(a.x[0] == 0 && a.x[1] == 50 && a.x[2] == 110, "x in a row");
        check(a.y[0] == 2 && a.y[1] == 0 && a.y[2] == 2, "centred in the row");

        // wrapped at 100: the third hint goes to the second row, 24 + 6 below
        KeyWrap.Result b = KeyWrap.layout(new int[] {40, 50, 30}, new int[] {20, 24, 20}, 100, 10, 6);
        check(b.rows == 2, "two rows: " + b.rows);
        check(b.width == 100 && b.height == 50, "the block's size: " + b.width + "x" + b.height);
        check(b.x[2] == 0 && b.y[2] == 30, "the wrapped hint at the second row's start");

        // a gap exactly filling the row stays on it; no room given (0) never wraps
        KeyWrap.Result edge = KeyWrap.layout(new int[] {45, 45}, new int[] {20, 20}, 100, 10, 6);
        check(edge.rows == 1, "45 + 10 + 45 fits 100");
        KeyWrap.Result wide = KeyWrap.layout(new int[] {80, 80}, new int[] {20, 20}, 0, 10, 6);
        check(wide.rows == 1 && wide.width == 170, "no room given: one row");

        // a hint wider than the room is alone on its row, not dropped
        KeyWrap.Result over = KeyWrap.layout(new int[] {30, 150, 30}, new int[] {20, 20, 20}, 100, 10, 6);
        check(over.rows == 3 && over.width == 150, "an oversized hint alone on its row");
        System.out.println("ok");
    }
}
