package com.github.eyrekr.math;


/**
 * Rows and columns are zero indexed (adhering to coding conventions, not mathematical conventions).
 * <pre>
 * A = m🞨n = 3🞨4
 *               <- j ->
 *             0   1   2   3
 *          ──────────────────
 *  ↑  0    a00 a01 a02 a03
 *  i   1    a10 a11 a12 a13
 *  ↓  2    a20 a21 a22 a23
 * </pre>
 */
final class GaussJordanElimination {

    private final Q[][] a;
    private final int m, n, l;

    GaussJordanElimination(final Q[][] a, final int l) {
        this.a = a;
        this.m = a.length;
        this.n = a[0].length;
        this.l = l;
    }

    Q[] solve(final long[] b) {
        final Q[][] q = new GaussJordanElimination(M.appendColumn(a, b), 1);
        return M.column(q, n - 1);
    }

    Q[][] solve() {
        final int[] pivotColumns = new int[m];
        int row = 0;

        // Gauss -> row echelon form
        for (int c = 0; c < n - l && row < m; c++) {
            final int p = findPivotInColumn(row, c);
            if (p < 0) continue;
            swapRows(row, p).normalizeRow(row, c).eliminateDown(row, c);
            pivotColumns[row] = c;
            row++;
        }

        // Jordan -> reduced form
        for (int r = row - 1; r >= 0; r--) eliminateUp(r, pivotColumns[r]);
        return a;
    }

    private int findPivotInColumn(final int r, final int c) {
        for (int i = r; i < m; i++) if (!a[i][c].zero) return i;
        return -1;
    }

    private GaussJordanElimination swapRows(final int r1, final int r2) {
        if (r1 != r2) {
            final Q[] t = a[r1];
            a[r1] = a[r2];
            a[r2] = t;
        }
        return this;
    }

    private GaussJordanElimination normalizeRow(final int r, final int c) {
        final Q f = a[r][c].inv();
        for (int j = c; j < n; j++) a[r][j] = a[r][j].mul(f);
        return this;
    }

    private GaussJordanElimination eliminateDown(final int r, final int c) {
        for (int i = r + 1; i < m; i++) {
            if (a[i][c].zero) continue;
            final Q f = a[i][c].neg();
            for (int j = c; j < n; j++) a[i][j] = a[i][j].add(a[r][j].mul(f));
        }
        return this;
    }

    private GaussJordanElimination eliminateUp(final int r, final int c) {
        for (int i = r - 1; i >= 0; i--) {
            if (a[i][c].zero) continue;
            final Q f = a[i][c].neg();
            for (int j = c; j < n; j++) a[i][j] = a[i][j].add(a[r][j].mul(f));
        }
        return this;
    }

}
