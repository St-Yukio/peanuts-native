package dev.peanuts.ingame;

/**
 * Lays out a row of key hints (a key and its word) in the in-game menu's foot: side by side, in their order, and on the next row when a hint would pass
 * maxWidth; the rows' height is the tallest hint in each, and a shorter hint is centred in its row. No Android class here: KeyWrapJvmTest drives it.
 */
public final class KeyWrap {
    private KeyWrap() {}

    /** Where each hint goes (its left and top, from the container's content corner) and the block's size */
    public static final class Result {
        public final int[] x, y;
        public final int width, height, rows;

        Result(int[] x, int[] y, int width, int height, int rows) {
            this.x = x; this.y = y; this.width = width; this.height = height; this.rows = rows;
        }
    }

    /**
     * widths, heights: each hint's size (a side of 0 or less as 0); maxWidth: the room for a row (0 or less: one row, never wrapped); hGap, vGap: the gaps
     * between hints of a row and between rows
     */
    public static Result layout(int[] widths, int[] heights, int maxWidth, int hGap, int vGap) {
        int n = widths == null ? 0 : widths.length;
        int[] x = new int[n], y = new int[n], rowOf = new int[n];
        int[] rowHeights = new int[Math.max(1, n)];
        if (n == 0) return new Result(x, y, 0, 0, 0);
        int row = 0, curX = 0, rowH = 0, yOff = 0, maxRowW = 0;
        for (int i = 0; i < n; i++) {
            int w = Math.max(0, widths[i]), h = Math.max(0, heights[i]);
            if (curX > 0 && maxWidth > 0 && curX + hGap + w > maxWidth) {
                rowHeights[row] = rowH;
                maxRowW = Math.max(maxRowW, curX);
                yOff += rowH + vGap;
                row++;
                curX = 0;
                rowH = 0;
            }
            int xOff = curX == 0 ? 0 : curX + hGap;
            x[i] = xOff;
            y[i] = yOff;
            rowOf[i] = row;
            curX = xOff + w;
            if (h > rowH) rowH = h;
        }
        rowHeights[row] = rowH;
        int width = Math.max(maxRowW, curX), height = yOff + rowH;
        for (int i = 0; i < n; i++) {   // a shorter hint centred in its row's height
            int rh = rowHeights[rowOf[i]], h = Math.max(0, heights[i]);
            if (rh > h) y[i] += (rh - h) / 2;
        }
        return new Result(x, y, width, height, row + 1);
    }
}
