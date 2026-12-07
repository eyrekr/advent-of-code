package com.github.eyrekr.math;

import com.github.eyrekr.annotation.ReturnsNewInstance;
import com.github.eyrekr.output.Out;

import java.util.Objects;


/**
 * Operations for row-based matrices {@code A = m🞨n}.
 * Naming conventions are as follows:
 * <ol>
 *     <li>{@code m} - number of rows; {@code i} - iteration over rows</li>
 *     <li>{@code n} - number of columns; {@code j} - iteration over columns</li>
 * </ol>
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
public final class M {

    //region LONG
    @ReturnsNewInstance
    public static long[][] copy(final long[][] a) {
        final int m = a.length, n = a[0].length;
        final long[][] t = new long[m][n];
        for (int i = 0; i < m; i++) System.arraycopy(a[i], 0, t[i], 0, n);
        return t;
    }

    @ReturnsNewInstance
    public static long[][] transposed(final long[][] a) {
        final int m = a.length, n = a[0].length;
        final long[][] t = new long[n][m];
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) t[j][i] = a[i][j];
        return t;
    }

    public static void transpose(final long[][] a) {
        final int m = a.length, n = a[0].length;
        if (m != n) panic("expected an n🞨n matrix, got %d🞨%d", m, n);
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++) {
                final long t = a[i][j];
                a[i][j] = a[j][i];
                a[j][i] = t;
            }
    }

    @ReturnsNewInstance
    public static long[][] unit(final int n) {
        final long[][] t = new long[n][n];
        for (int i = 0; i < n; i++) t[i][i] = 1;
        return t;
    }

    @ReturnsNewInstance
    public static long[][] appendRow(final long[][] a, final long[] b) {
        final int m = a.length, n = a[0].length;
        if (b.length != n) panic("expected row length %d, got %d", n, b.length);
        final long[][] t = new long[m + 1][n];
        paste(a, t, 0, 0);
        System.arraycopy(b, 0, t[m], 0, n);
        return t;
    }

    @ReturnsNewInstance
    public static long[][] removeRow(final long[][] a, final int p) {
        final int m = a.length - 1, n = a[0].length, r = ring(p, m);
        final long[][] t = new long[m][n];
        for (int i = 0; i < m; i++) System.arraycopy(a[i < r ? i : i + 1], 0, t[i], 0, n);
        return t;
    }

    @ReturnsNewInstance
    public static long[][] appendColumn(final long[][] a, final long[] b) {
        final int m = a.length, n = a[0].length;
        if (b.length != m) panic("expected column length %d, got %d", m, b.length);
        final long[][] t = new long[m][n + 1];
        paste(a, t, 0, 0);
        for (int i = 0; i < m; i++) t[i][n] = b[i];
        return t;
    }

    @ReturnsNewInstance
    public static long[][] removeColumn(final long[][] a, final int p) {
        final int m = a.length, n = a[0].length - 1, c = ring(p, n);
        final long[][] t = new long[m][n];
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) t[i][j] = a[i][j < c ? j : j + 1];
        return t;
    }

    @ReturnsNewInstance
    public static long[][] appendMatrix(final long[][] a, final long[][] b) {
        final int m = a.length, n = a[0].length + b[0].length;
        if (a.length != b.length)
            panic("expected 2nd matrix %d🞨%d, got %d🞨%d", a.length, b[0].length, b.length, b[0].length);
        final long[][] t = new long[m][n];
        paste(a, t, 0, 0);
        paste(b, t, 0, a[0].length);
        return t;
    }

    @ReturnsNewInstance
    public static long[][] subMatrix(final long[][] a, final int i1, final int j1, final int i2, final int j2) {
        final int m = a.length, n = a[0].length, m0 = ringDistance(i1, i2, m), n0 = ringDistance(j1, j2, n);
        final long[][] t = new long[m0][n0];
        for (int i = 0; i < m0; i++) for (int j = 0; j < n0; j++) t[i][j] = a[ring(i + i1, m)][ring(j + j1, n)];
        return t;
    }

    @ReturnsNewInstance
    public static long[] row(final long[][] a, final int p) {
        final int n = a[0].length, i = ring(p, n);
        final long[] t = new long[n];
        System.arraycopy(a[i], 0, t, 0, n);
        return t;
    }

    @ReturnsNewInstance
    public static long[] column(final long[][] a, final int p) {
        final int m = a.length, j = ring(p, m);
        final long[] t = new long[m];
        for (int i = 0; i < m; i++) t[i] = a[i][j];
        return t;
    }

    @ReturnsNewInstance
    public static long[][] mapped(final long[][] a, final Long2D f) {
        final int m = a.length, n = a[0].length;
        final long[][] t = new long[m][n];
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) t[i][j] = f.apply(i, j, a[i][j]);
        return t;
    }

    public static void map(final long[][] a, final Long2D f) {
        final int m = a.length, n = a[0].length;
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) a[i][j] = f.apply(i, j, a[i][j]);
    }

    public static void mapRow(final long[] a, final Long1D f) {
        for (int i = 0; i < a.length; i++) a[i] = f.apply(i, a[i]);
    }

    public static void swapRows(final long[][] a, final int p1, final int p2) {
        final int n = a[0].length, i1 = ring(p1, n), i2 = ring(p2, n);
        if (i1 == i2) return;
        for (int j = 0; j < n; j++) {
            final long t = a[i1][j];
            a[i1][j] = a[i2][j];
            a[i2][j] = t;
        }
    }

    @ReturnsNewInstance
    public static long[][] sum(final long[][] a, final long[][] b) {
        final int m = a.length, n = a[0].length;
        if (b.length != m || b[0].length != n)
            panic("expected 2nd matrix %d🞨%d, got %d🞨%d", m, n, b.length, b[0].length);
        final long[][] c = new long[m][n];
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) c[i][j] = a[i][j] + b[i][j];
        return c;
    }

    public static void add(final long[][] a, final long[][] b) {
        final int m = Math.min(a.length, b.length), n = Math.min(a[0].length, b[0].length);
        if (b.length != m || b[0].length != n)
            panic("expected 2nd matrix %d🞨%d, got %d🞨%d", m, n, b.length, b[0].length);
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) a[i][j] += b[i][j];
    }

    @ReturnsNewInstance
    public static long[] product(final long[][] a, final long[] b) {
        final int m = a.length, n = a[0].length;
        if (b.length != n) panic("expected column length %d, got %d", n, b.length);
        final long[] c = new long[m];
        for (int i = 0; i < m; i++) c[i] = dot(a[i], b);
        return c;
    }

    public static long dot(final long[] a, final long[] b) {
        long c = 0;
        for (int i = 0; i < Math.min(a.length, b.length); i++) c += a[i] * b[i];
        return c;
    }

    private static long[][] paste(final long[][] src, final long[][] tgt, final int i0, final int j0) {
        final int m = Math.min(src.length, tgt.length), n = Math.min(src[0].length, tgt[0].length);
        for (int i = 0; i < m; i++) System.arraycopy(src[i], 0, tgt[i0 + i], j0, n);
        return tgt;
    }

    public static long[][] print(final long[][] a, final int l) {
        final int m = a.length, n = a[0].length;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++)
                if (a[i][j] == 0) Out.print("@w%" + l + "d@@", a[i][j]);
                else if (a[i][j] < 0) Out.print("@r%" + l + "d@@", a[i][j]);
                else Out.print("@g%" + l + "d@@", a[i][j]);
            Out.print("\n");
        }
        return a;
    }

    public static boolean equals(final long[][] a, final long[][] b) {
        final int m = a.length, n = a[0].length;
        if (b.length != m || b[0].length != n) return false;
        for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) if (a[i][j] != b[i][j]) return false;
        return true;
    }

    @ReturnsNewInstance
    public static long[][] shuffledRows(final long[][] a, final int[] order) {
        final int m = a.length, n = a[0].length;
        final long[][] t = new long[m][n];
        for (int i = 0; i < m; i++) System.arraycopy(a[ring(order[i], m)], 0, t[i], 0, n);
        return t;
    }

    @ReturnsNewInstance
    public static Q[][] toRational(final long[][] a) {
        final int m = a.length, n = a[0].length;
        final Q[][] t = new Q[m][n];
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) t[i][j] = Q.of(a[i][j]);
        return t;
    }

    @FunctionalInterface
    public interface Long2D {
        long apply(int i, int j, long x);
    }

    @FunctionalInterface
    public interface Long1D {
        long apply(int i, long x);
    }
    //endregion

    //region RATIONAL
    @ReturnsNewInstance
    public static Q[][] unitOfRationals(final int n) {
        final Q[][] t = new Q[n][n];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) t[i][j] = i == j ? Q.One : Q.Zero;
        return t;
    }

    @ReturnsNewInstance
    public static Q[] toRational(final long[] a) {
        final Q[] t = new Q[a.length];
        for (int i = 0; i < a.length; i++) t[i] = Q.of(a[i]);
        return t;
    }

    @ReturnsNewInstance
    public static Q[][] appendColumn(final Q[][] a, final Q[] b) {
        final int m = a.length, n = a[0].length;
        if (b.length != m) panic("expected column length %d, got %d", m, b.length);
        final Q[][] t = new Q[m][n + 1];
        paste(a, t, 0, 0);
        for (int i = 0; i < m; i++) t[i][n] = b[i];
        return t;
    }

    private static void paste(final Q[][] src, final Q[][] tgt, final int i0, final int j0) {
        final int m = Math.min(src.length, tgt.length), n = Math.min(src[0].length, tgt[0].length);
        for (int i = 0; i < m; i++) System.arraycopy(src[i], 0, tgt[i0 + i], j0, n);
    }

    public static boolean equals(final Q[][] a, final Q[][] b) {
        final int m = a.length, n = a[0].length;
        if (b.length != m || b[0].length != n) return false;
        for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) if (!Objects.equals(a[i][j], b[i][j])) return false;
        return true;
    }

    public static void print(final Q[][] a, final int l) {
        for (final Q[] row : a) {
            for (final Q q : row) {
                if (q.zero) Out.print("@w%" + l + "s@@", q);
                else if (q.negative) Out.print("@r%" + l + "s@@", q);
                else Out.print("@g%" + l + "s@@", q);
            }
            Out.print("\n");
        }
    }

    public static long[][] toInteger(final Q[][] a) {
        final int m = a.length, n = a[0].length;
        final long[][] t = new long[m][n];
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) t[i][j] = a[i][j].longValue();
        return t;
    }
    //endregion

    private static void panic(final String format, final Object... args) {
        throw new IllegalStateException(String.format(format, args));
    }

    /**
     * Give meaning to negative indexes.
     * <pre>
     *     0   1   2   3   4
     *    -5  -4  -3  -2  -1
     *    ....            -6
     *  ─────────────────────
     *   a00 a01 a02 a03 a04
     *   a10 a11 a12 a13 a14
     *   a20 a21 a22 a23 a24
     * </pre>
     * The last two rows can be indexed as {@code -2, -1} instead of {@code n-2, n-1}.
     * No need to know the dimensions {@code m🞨n} of the matrix.
     */
    private static int ring(final int i, final int n) {
        return i >= 0 ? i % n : n + i % n;
    }

    private static int ringDistance(final int p1, final int p2, final int n) {
        final int i1 = ring(p1, n), i2 = ring(p2, n);
        return i1 <= i2 ? i2 - i1 + 1 : (n - i1) + i2;
    }
}
