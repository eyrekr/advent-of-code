package com.github.eyrekr.math;

import com.github.eyrekr.ilp.Q;
import com.github.eyrekr.immutable.Longs;
import com.github.eyrekr.output.Out;

import java.util.Arrays;

public final class Algebra {

    public static final long[] E10 = {
            1L,
            10L,
            100L,
            1000L,
            10000L,
            100000L,
            1000000L,
            10000000L,
            100000000L,
            1000000000L,
            10000000000L,
            100000000000L,
            1000000000000L,
            10000000000000L,
            100000000000000L,
            1000000000000000L,
            10000000000000000L,
            100000000000000000L,
            1000000000000000000L
    };


    //region INTEGER
    public static int gcd(final int a, final int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    public static int lcm(final int a, final int b) {
        return a / gcd(a, b) * b;
    }

    public static int log2(final int n) {
        int log2 = 0;
        while ((n >> log2) != 0) log2++;
        return log2;
    }

    public static int sgn(final int i) {
        return Integer.compare(i, 0);
    }
    //endregion

    //region LONG
    public static long gcd(final long a, final long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    public static long lcm(final long a, final long b) {
        return a / gcd(a, b) * b;
    }

    public static int sgn(final long l) {
        return Long.compare(l, 0);
    }

    public static int log2(final long l) {
        int log2 = 0;
        while ((l >> log2) != 0) log2++;
        return log2;
    }

    public static int decimalDigits(final long n) {
        if (n < 0) return decimalDigits(-n);
        if (n < 10) return 1;
        if (n < 100) return 2;
        if (n < 1000) return 3;
        return decimalDigits(n / 1000) + 3;
    }

    public static Longs allDivisors(final long n) {
        Longs divisors = Longs.of(1);
        for (int i = 2; i <= n / 2; i++) if (n % i == 0) divisors = divisors.addLast(i);
        return divisors.addLast(n);
    }


    public static void rationalGaussJordanEliminationMethod(final Q[][] a, final int l) {
        final int m = a.length;
        for (int k = 0; k < Math.min(m, l); k++) gauss(a, k);
        for (int k = Math.min(m, l) - 1; k >= 0; k--) jordan(a, k);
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

    //endregion

    public static void main(String[] args) {
        final long[][] a = new long[][]{
                {-3, -1, 2},
                {2, 1, -1},
                {-2, 1, 2}};

        final long[] b = new long[]{-11, 8, -3};
        final long[][] g = gaussJordanEliminationMethod(a, b);

        Out.print("""
                                
                                
                FINAL SOLUTION OF GAUSS-JORDAN ELIMINATION WITH ROWS RESHUFFLED
                                
                """);

        M.print(g);
    }
}
