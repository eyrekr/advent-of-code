package com.github.eyrekr.math;

import com.github.eyrekr.output.Out;

public final class GaussJordanElimination {

    public static Q[][] apply(final Q[][] a, final int l) {
        final int m = a.length;
        for (int k = 0; k < Math.min(m, l); k++) gauss(a, k);
        for (int k = Math.min(m, l) - 1; k >= 0; k--) jordan(a, k);
        return a;
    }

    private static void gauss(final Q[][] a, final int k) {
        pivot(a, k);
        normalize(a, k);
        eliminate(a, k);
    }

    private static void pivot(final Q[][] a, final int j) {
        int i = j;
        while (i < a.length && a[i][j].zero) i++;
        if (i == j || i >= a.length) return;
        swap(a, i, j);
    }

    private static void swap(final Q[][] a, final int i1, final int i2) {
        if (i1 == i2) return;
        final Q[] t = a[i1];
        a[i1] = a[i2];
        a[i2] = t;
    }

    private static void normalize(final Q[][] a, final int i) {
        if (a[i][i].zero) return;
        final Q f = a[i][i].inv();
        for (int j = i; j < a[i].length; j++) a[i][j] = a[i][j].mul(f);
    }

    private static void eliminate(final Q[][] a, final int k) {
        if (a[k][k].zero) return;
        final int m = a.length, n = a[0].length;
        for (int i = k + 1; i < m; i++) {
            if (a[i][k].zero) continue;
            final Q f = a[i][k].neg();
            for (int j = k; j < n; j++) a[i][j] = a[i][j].add(a[k][j].mul(f));
        }
    }

    private static void jordan(final Q[][] a, final int k) {
        final int m = a.length, n = a[0].length;
        for (int i = k - 1; i >= 0; i--) {
            if (a[i][k].zero) continue;
            final Q f = a[i][k].neg();
            for (int j = k; j < n; j++) a[i][j] = a[i][j].add(a[k][j].mul(f));
        }
    }

    private static void print(final Q[][] a, final int l) {
        for (final Q[] row : a) {
            for (final Q x : row) {
                if (x.zero) Out.print("@k%" + l + "s@@", x);
                else if (x.negative) Out.print("@r%" + l + "s@@", x);
                else Out.print("@g%" + l + "s@@", x);
            }
            Out.print("\n");
        }
    }

    public static void main(String[] args) {
        final long[][] a = new long[][]{
                {-3, -1, 2, -11},
                {2, 1, -1, 8},
                {-2, 1, 2, -3}};
        final Q[][] b = apply(M.toRational(a), 3);
        print(b, 5);
    }
}
