package com.github.eyrekr.math;

public final class Q implements Comparable<Q> {

    // interned values
    public static final Q Zero = new Q(0, 1, true, false, false, "0");
    public static final Q One = new Q(1, 1, false, false, true, "1");
    public static final Q NegativeOne = new Q(-1, 1, false, true, false, "-1");
    public static final Q NaN = new Q(0, 0, false, false, false, "NaN");

    public final long a;
    public final long b;
    public final boolean zero;
    public final boolean negative;
    public final boolean positive;
    public final String symbol;

    private Q(long a, long b, boolean zero, boolean negative, boolean positive, String symbol) {
        this.a = a;
        this.b = b;
        this.zero = zero;
        this.negative = negative;
        this.positive = positive;
        this.symbol = symbol;
    }

    public static Q of(final long a) {
        return new Q(a, 1, a == 0, a < 0, a > 0, null);
    }

    public static Q of(final long a, final long b) {
        if (b == 0) return NaN;
        if (a == 0) return Zero;
        if (a == b) return One;
        if (a == -b) return NegativeOne;
        if (b < 0) return of(-a, -b);

        final long gcd = Algebra.gcd(Math.abs(a), Math.abs(b));
        return new Q(a / gcd, b / gcd, false, a * b < 0, a * b > 0, null);
    }

    public Q abs() {
        return negative ? neg() : this;
    }

    public Q neg() {
        return of(-a, b);
    }

    public Q add(final Q that) {
        return this.b == that.b
                ? of(this.a + that.a, this.b)
                : of(this.a * that.b + that.a * this.b, this.b * that.b);
    }

    public Q mul(final Q that) {
        return of(this.a * that.a, this.b * that.b);
    }


    public Q div(final Q that) {
        return mul(that.inv());
    }

    public Q inv() {
        return of(b, a);
    }

    @Override
    public boolean equals(final Object obj) {
        return this == obj || obj instanceof Q that && this.a == that.a && this.b == that.b;
    }

    @Override
    public int hashCode() {
        return (int) (a ^ b);
    }

    @Override
    public String toString() {
        if (symbol != null) return symbol;
        if (isInteger()) return String.valueOf(a);
        return a + "/" + b;
    }

    @Override
    public int compareTo(final Q that) {
        if (this == NaN && that == NaN) return 0;
        if (this == NaN) return 1;
        if (that == NaN) return -1;
        return Long.compare(this.a * that.b, that.a * this.b);
    }

    public boolean is(final long a) {
        return this.a == a && this.b == 1;
    }

    public boolean is(final long a, final long b) {
        return this.a == a && this.b == b;
    }

    public boolean is(final Q that) {
        return this.equals(that);
    }

    public boolean isNot(final long a) {
        return !is(a);
    }

    public boolean isNot(final long a, final long b) {
        return !is(a, b);
    }

    public boolean isNot(final Q that) {
        return !isNot(that);
    }

    public boolean isInteger() {
        return Math.abs(b) == 1;
    }

    public boolean isRational() {
        return Math.abs(b) > 1;
    }

    public boolean lowerThan(final Q that) {
        return compareTo(that) < 0;
    }

    public boolean greaterThan(final Q that) {
        return compareTo(that) > 0;
    }

    public long longValue() {
        return a / b;
    }
}
