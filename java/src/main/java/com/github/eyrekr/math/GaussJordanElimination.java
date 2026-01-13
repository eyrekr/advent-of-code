package com.github.eyrekr.math;

public final class GaussJordanElimination {

    private final Q[][] a;
    private final int m, n;

    public static Q[][] apply(final Q[][] a) {
        return apply(a, Integer.MAX_VALUE);
    }

    public static Q[][] apply(final Q[][] a, final int limit) {
        return new GaussJordanElimination(a).calculate(limit);
    }

    public GaussJordanElimination(final Q[][] a) {
        this.a = a;
        this.m = a.length;
        this.n = a[0].length;
    }

    public Q[][] calculate() {
        return calculate(Integer.MAX_VALUE);
    }

    public Q[][] calculate(final int limit) {
        final int l = Math.min(Math.min(a.length, a[0].length), limit);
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

        return a;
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

    public static void main(String[] args) {

    }
}
