package com.github.eyrekr.math;

import com.github.eyrekr.output.Out;

public final class GaussJordanElimination {

    public final Q[][] a;
    public final int l, m, n;

    public static GaussJordanElimination apply(final Q[][] a, final int l) {
        return new GaussJordanElimination(a, l).calculate();
    }

    public static GaussJordanElimination apply(final long[][] a, final int l) {
        return apply(M.toRational(a), l);
    }

    private GaussJordanElimination(final Q[][] a, final int l) {
        this.a = a;
        this.l = Math.min(a.length, l);
        this.m = a.length;
        this.n = a[0].length;
    }

    private GaussJordanElimination calculate() {
        // Gauss -> upper triangular form
        for (int k = 0; k < l; k++) {
            pivot(k);
            normalize(k);
            eliminateDown(k);
        }

        // Jordan -> diagonal form
        for (int k = l - 1; k >= 0; k--) {
            eliminateUp(k);
        }

        return this;
    }

    private GaussJordanElimination pivot(final int j) {
        int i = j;
        while (i < m && a[i][j].zero) i++;
        if (i == j || i >= m) return this;
        swap(i, j);
        return this;
    }

    private GaussJordanElimination swap(final int i1, final int i2) {
        if (i1 != i2) {
            final Q[] t = a[i1];
            a[i1] = a[i2];
            a[i2] = t;
        }
        return this;
    }

    private GaussJordanElimination normalize(final int i) {
        if (a[i][i].zero) return this;
        final Q f = a[i][i].inv();
        for (int j = i; j < n; j++) a[i][j] = a[i][j].mul(f);
        return this;
    }

    private GaussJordanElimination eliminateDown(final int k) {
        if (a[k][k].zero) return this;
        for (int i = k + 1; i < m; i++) {
            if (a[i][k].zero) continue;
            final Q f = a[i][k].neg();
            for (int j = k; j < n; j++) a[i][j] = a[i][j].add(a[k][j].mul(f));
        }
        return this;
    }

    private GaussJordanElimination eliminateUp(final int k) {
        for (int i = k - 1; i >= 0; i--) {
            if (a[i][k].zero) continue;
            final Q f = a[i][k].neg();
            for (int j = k; j < n; j++) a[i][j] = a[i][j].add(a[k][j].mul(f));
        }
        return this;
    }

    private GaussJordanElimination print(final int l) {
        for (final Q[] row : a) {
            for (final Q q : row) {
                if (q.zero) Out.print("@w%" + l + "s@@", q);
                else if (q.negative) Out.print("@r%" + l + "s@@", q);
                else Out.print("@g%" + l + "s@@", q);
            }
            Out.print("\n");
        }
        return this;
    }

    public static void main(String[] args) {
        final long[][] a = new long[][]{
                {-3, -1, 2, -11},
                {2, 1, -1, 8},
                {-2, 1, 2, -3}};
        apply(a, 3).print(5);
    }
}
