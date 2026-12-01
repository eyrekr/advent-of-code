package com.github.eyrekr.math;

import org.apache.commons.lang3.ArrayUtils;

public final class DantzigSimplexMethod {

    /*
     * Input
     *     maximize      c・x
     *     subject to
     *                   Ax <= b
     *                    x >= 0
     *
     * Structure in general
     *
     *      A I b
     *     -c 0 0
     *
     * Structure in detail (slack variables are introduced to "absorb" the remainders)
     *
     *                 variables             slack (base)
     *                 x0  x1  x2  x3  x4  │ x5 x6 x7 x8 x9 │ b
     *    base        ─────────────────────┼────────────────┼────
     *    x5           a00 a01 a02 a03 a04 │ 1  0  0  0  0  │ b1
     *    x6           a10 a11 a12 a13 a14 │ 0  1  0  0  0  │ b2
     *    x7           a20 a21 a22 a23 a24 │ 0  0  1  0  0  │ b3
     *    x8           a30 a31 a32 a33 a34 │ 0  0  0  1  0  │ b4
     *    x9           a40 a41 a42 a43 a44 │ 0  0  0  0  1  │ b5
     *                ─────────────────────┼────────────────┼────
     *    c            -c1 -c2 -c3 -c4 -c5 │ 0  0  0  0  0  │ 0
     *
     *
     * Example
     *
     *     maximize     Z = 2x + 3y + 4z
     *     subject to
     *                  3x + 2y + z <= 10
     *                  2x + 5y + 3z <= 15
     *                  x, y, z >= 0
     *
     *     slack variables      s, t >= 0
     *     objective            Z - 2x - 3y - 4z - 0s - 0t = 0
     *     equations                3x + 2y + 1z + 1s + 0t = 10
     *                              2x + 5y + 3z + 0s + 1t = 15
     *
     *                 ┌               ┐
     *             A = │ 3  2  1  1  0 │     b = (10, 15)
     *                 │ 2  5  3  0  1 │     c = (-2, -3, -4, 0, 0)
     *                 └               ┘
     *     tableau form
     *                 ┌                     ┐
     *             T = │  3  2  1  1  0 │ 10 │
     *                 │  2  5  3  0  1 │ 15 │
     *                 │ -2 -3 -4  0  0 │  0 │ <-- objective
     *                 └                     ┘
     *                 base    s, t
     *                 free    x, y, z
     *                                     equations rewritten using free (non-base) variables
     *                                     s = 10 - 3x - 2y - z           (1)
     *                                     t = 15 - 2x - 5y - 3z          (2)
     *                                     Z =      2x + 3y + 4z          <-- objective
     *
     *     solution in the tableau form
     *
     *                 ┌    x     y     z     s     t        ┐
     *                 │   7/3   1/3    0     1   -1/3 │   5 │
     *                 │   2/3   5/3    1     0    1/3 │   5 │
     *                 │   2/3  11/3    0     0    4/3 │  20 │
     *                 └                                     ┘
     *                 base   z, s
     *                 free   x, y, t
     *                                     equations rewritten using free (non-base) variables
     *                                     z =  5 - 2/3x -  5/3y - 1/3t   (1)
     *                                     s =  5 - 7/3x -  1/3y + 1/3t   (2)
     *                                     Z = 20 - 2/3x - 11/3y - 4/3t   <-- objective
     *
     *                                    since   x, y, z, s, t >= 0
     *                                    from the objective function we get the maximum value Z = 20
     *                                    when x = y = t = 0
     *                                    and from (1) and (2) follows that z = 5 and s = 5
     */
    private final Q[][] t;
    private final int b, c;
    private final int[] base;

    private DantzigSimplexMethod(final long[][] a, final long[] b, final long[] c) {
        final int m = a.length, n = a[0].length;
        t = new Q[m + 1][m + n + 1];
        for (int i = 0; i <= m; i++) for (int j = 0; j <= m + n; j++) t[i][j] = Q.Zero;

        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) t[i][j] = Q.of(a[i][j]); // A
        for (int i = 0; i < m; i++) this.t[i][i + n] = Q.One; // E
        for (int i = 0; i < m; i++) this.t[i][m + n] = Q.of(b[i]); // b
        for (int j = 0; j < n; j++) this.t[m][j] = Q.of(-c[j]); // -c

        this.c = m;
        this.b = n + m;

        this.base = new int[m];
        for (int i = 0; i < m; i++) base[i] = m + i;
    }

    private Solution solve() {
        for (P p = pivot(); p != null; p = pivot()) normalize(p).eliminate(p);
        return null;// new Solution(t[c][b], z);
    }

    private P pivot() {
        final int[] jj = argmin(t[c], (j, value) -> j < b && value.negative ? value : Q.NaN);
        if (jj.length == 0) return null;
        final int j = jj[0];

        final int[] ii = argmin(column(j), (i, value) -> i < c && value.positive ? t[i][b].div(value) : Q.NaN);
        if (ii.length == 0) throw new IllegalStateException("system unsolvable");
        final int i = ii[0];

        base[i] = j;

        return new P(i, j);
    }

    private Q[] column(final int j) {
        final Q[] c = new Q[t.length];
        for (int i = 0; i < t.length; i++) c[i] = t[i][j];
        return c;
    }

    private static int[] argmin(final Q[] q, final Convert convert) {
        int[] args = new int[0];
        Q min = Q.NaN;
        for (int i = 0; i < q.length; i++) {
            final Q value = convert.convert(i, q[i]);
            if (value == Q.NaN || value == null) continue;
            else if (value.is(min)) args = ArrayUtils.add(args, i);
            else if (value.lowerThan(min)) {
                args = new int[]{i};
                min = value;
            }
        }
        return args;
    }

    private DantzigSimplexMethod normalize(final P p) {
        final Q f = t[p.i][p.j].inv();
        for (int j = 0; j <= b; j++) t[p.i][j] = t[p.i][j].mul(f);
        return this;
    }

    private DantzigSimplexMethod eliminate(final P p) {
        for (int i = 0; i <= c; i++)
            if (i != p.i && !t[i][p.j].zero) {
                final Q f = t[i][p.j].neg();
                for (int j = 0; j <= b; j++) t[i][j] = t[i][j].add(t[p.i][j].mul(f));
            }
        return this;
    }

    public static Solution maximize(final long[][] a, final long[] b, final long[] c) {
        return new DantzigSimplexMethod(a, b, c).solve();
    }

    public static Solution minimize(final long[][] a, final long[] b, final long[] c) {
        return maximize(M.transposed(a), c, b);
    }

    @FunctionalInterface
    private interface Convert {
        Q convert(int i, Q value);
    }

    private record P(int i, int j) {
    }

    public record Solution(Q[] x, Q z) {
    }
}
