package com.github.eyrekr.math;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GaussJordanEliminationTest {

    @Test
    void testRegularSystem() {
        final var a = new long[][]{
                {-3, -1, 2, -11},
                {2, 1, -1, 8},
                {-2, 1, 2, -3}};
        final var b = GaussJordanElimination.solve(M.toRational(a));
        M.print(b, 3);
        assertThat(b).isEqualTo(M.toRational(new long[][]{
                {1, 0, 0, 2},
                {0, 1, 0, 3},
                {0, 0, 1, -1}}));
    }

    @Test
    void testInverseMatrix() {
        final var a = new long[][]{
                {2, -1, 0, 1, 0, 0},
                {-1, 2, -1, 0, 1, 0},
                {0, -1, 2, 0, 0, 1}};
        final var b = GaussJordanElimination.solve(M.toRational(a));
        M.print(b, 5);
        assertThat(b).isEqualTo(new Q[][]{
                {Q.One, Q.Zero, Q.Zero, Q.of(3, 4), Q.of(1, 2), Q.of(1, 4)},
                {Q.Zero, Q.One, Q.Zero, Q.of(1, 2), Q.One, Q.of(1, 2)},
                {Q.Zero, Q.Zero, Q.One, Q.of(1, 4), Q.of(1, 2), Q.of(3, 4)}});
    }

    @Test
    void testInverseMatrixTiny() {
        final var a = new long[][]{
                {0, 1, 1, 0},
                {1, 0, 0, 1}};
        final var b = GaussJordanElimination.solve(M.toRational(a));
        M.print(b, 2);
        assertThat(b).isEqualTo(M.toRational(new long[][]{
                {1, 0, 0, 1},
                {0, 1, 1, 0}}));
    }

    @Test
    void testDegeneratedSystem() {
        final var a = new long[][]{
                {1, 3, 1, 9},
                {1, 1, -1, 1},
                {3, 11, 5, 35}};
        final var b = GaussJordanElimination.solve(M.toRational(a));
        M.print(b, 3);
        assertThat(b).isEqualTo(M.toRational(new long[][]{
                {1, 0, -2, -3},
                {0, 1, 1, 4},
                {0, 0, 0, 0}}));
    }

    @Test
    void testOverspecifiedUnsolvableSystem() {
        final var a = new long[][]{
                {0, 0, 0, 1, 1},
                {0, 1, 0, 1, 1},
                {0, 0, 1, 0, 1},
                {0, 0, 1, 1, 1},
                {1, 0, 1, 0, 1},
                {1, 1, 0, 0, 1}};
        // Elimination only in the first 4 columns!
        // This is why the `limit` argument was introduced.
        final var b = GaussJordanElimination.solve(M.toRational(a), 4);
        M.print(b, 3);
        assertThat(b).isEqualTo(M.toRational(new long[][]{
                {1, 0, 0, 0, 0},
                {0, 1, 0, 0, 1},
                {0, 0, 1, 0, 1},
                {0, 0, 0, 1, 0},
                {0, 0, 0, 0, 1}, // this row has no solution
                {0, 0, 0, 0, 0}}));
    }

    @Test
    void testFreeColumnInTheMiddle() {
        final var a = new long[][]{
                {1, 1, 1, 6},
                {0, 0, 1, 3}};
        final var b = GaussJordanElimination.solve(M.toRational(a));
        M.print(b, 3);
        assertThat(b).isEqualTo(M.toRational(new long[][]{
                {1, 1, 0, 3},
                {0, 0, 1, 3}}));
    }

    @Test
    void testUnit() {
        final var a = M.unitOfRationals(5);
        final var b = GaussJordanElimination.solve(a);
        M.print(b, 2);
        assertThat(b).isEqualTo(a);
    }
}
