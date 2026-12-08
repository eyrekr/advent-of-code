package com.github.eyrekr.math;

import java.util.Arrays;

/**
 * Solve the set of linear equations {@code A.x = b}.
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
 * <p>
 */
final class GaussJordanElimination {

    final Q[][] a;
    final Q[] b;
    final int m, n;
    final Q[] x;

    GaussJordanElimination(final Q[][] a, final Q[] b) {
        if (b.length != a.length) throw new IllegalArgumentException("incompatible right hand side");
        this.a = a;
        this.b = b;
        this.m = a.length;
        this.n = a[0].length;
        this.x = new Q[n];
        Arrays.fill(x, Q.Zero);
    }

    GaussJordanElimination(final long[][] a, final long[] b) {
        this(M.toRational(a), M.toRational(b));
    }

    Q[] solve() {
        final int[] pivotColumns = new int[m];
        int row = 0;

        // Gauss -> row echelon form
        for (int c = 0; c < n && row < m; c++) {
            final int p = findPivotInColumn(row, c);
            if (p < 0) continue;
            swapRows(row, p).normalizeRow(row, c).eliminateDown(row, c);
            pivotColumns[row] = c;
            row++;
        }

        // Jordan -> reduced form
        for (int r = row - 1; r >= 0; r--) eliminateUp(r, pivotColumns[r]);

        // variable values
        for (int r = 0; r < row; r++) x[pivotColumns[r]] = b[r];
        for (int r = row; r < m; r++) if (!b[r].zero) return null;
        return x;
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
            final Q u = b[r1];
            b[r1] = b[r2];
            b[r2] = u;
        }
        return this;
    }

    private GaussJordanElimination normalizeRow(final int r, final int c) {
        final Q f = a[r][c].inv();
        for (int j = c; j < n; j++) a[r][j] = a[r][j].mul(f);
        b[r] = b[r].mul(f);
        return this;
    }

    private GaussJordanElimination eliminateDown(final int r, final int c) {
        for (int i = r + 1; i < m; i++) eliminate(r, i, c);
        return this;
    }

    private GaussJordanElimination eliminateUp(final int r, final int c) {
        for (int i = r - 1; i >= 0; i--) eliminate(r, i, c);
        return this;
    }

    private void eliminate(final int r, final int i, final int c) {
        if (a[i][c].zero) return;
        final Q f = a[i][c].neg();
        for (int j = c; j < n; j++) a[i][j] = a[i][j].add(a[r][j].mul(f));
        b[i] = b[i].add(b[r].mul(f));
    }

}
