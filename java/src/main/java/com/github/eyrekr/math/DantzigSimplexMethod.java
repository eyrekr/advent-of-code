package com.github.eyrekr.math;

import org.apache.commons.lang3.ArrayUtils;

public final class DantzigSimplexMethod {

    /* Structure in general
     *
     *      A E b
     *     -c 0 0
     *
     * Structure in detail
     *
     *                variables        slack
     *                x0 x1 x2 x3 x4 │ x5 x6 x7 x8 x9 │ b
     *    base        ───────────────┼────────────────┼───
     *    x5           0  0  0  0  1 │ 1  0  0  0  0  │ 1
     *    x6           0  1  0  0  1 │ 0  1  0  0  0  │ 1
     *    x7           0  0  1  1  0 │ 0  0  1  0  0  │ 1
     *    x8           1  0  0  0  1 │ 0  0  0  1  0  │ 1
     *    x9           1  1  1  0  0 │ 0  0  0  0  1  │ 1
     *                ───────────────┼────────────────┼───
     *    c           -3 -5 -4 -7 -1 │ 0  0  0  0  0  │ 0
     */
    private final Q[][] t;
    private final int b, c;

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
    }

    private Q solve() {
        for (P p = pivot(); p != null; p = pivot()) normalize(p).eliminate(p);
        return t[c][b];
    }

    private P pivot() {
        final int[] jj = argmin(t[c], (j, value) -> j < b && value.negative ? value : Q.Infinity);
        if (jj.length == 0) return null;
        final int j = jj[0];

        final int[] ii = argmin(column(j), (i, value) -> i < c && value.positive ? t[i][b].div(value) : Q.Infinity);
        if (ii.length == 0) throw new IllegalStateException("system unsolvable");
        final int i = ii[0];

        return new P(i, j);
    }

    private Q[] column(final int j) {
        final Q[] c = new Q[t.length];
        for (int i = 0; i < t.length; i++) c[i] = t[i][j];
        return c;
    }

    private static int[] argmin(final Q[] q, final Convert convert) {
        int[] args = new int[0];
        Q min = Q.Infinity;
        for (int i = 0; i < q.length; i++) {
            final Q value = convert.convert(i, q[i]);
            if (value.is(min)) args = ArrayUtils.add(args, i); // this does not work properly!!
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

    public static Q maximize(final long[][] a, final long[] b, final long[] c) {
        return new DantzigSimplexMethod(a, b, c).solve();
    }

    public static Q minimize(final long[][] a, final long[] b, final long[] c) {
        return maximize(M.transposed(a), c, b);
    }

    @FunctionalInterface
    private interface Convert {
        Q convert(int i, Q value);
    }

    private record P(int i, int j) {
    }
}
