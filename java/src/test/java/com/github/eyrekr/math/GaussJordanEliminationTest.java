package com.github.eyrekr.math;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GaussJordanEliminationTest {

    @Test
    void testRegularSystem() {
        final var a = new long[][]{
                {-3, -1, 2},
                {2, 1, -1},
                {-2, 1, 2}};
        final var b = new long[]{-11, 8, -3};

        final var gem = new GaussJordanElimination(a, b);
        final var x = gem.solve();

        M.print(gem.a, 3);
        assertThat(gem.a).isEqualTo(M.toRational(new long[][]{
                {1, 0, 0},
                {0, 1, 0},
                {0, 0, 1}}));
        assertThat(gem.b).isEqualTo(M.toRational(new long[]{2, 3, -1}));
        assertThat(x).isEqualTo(M.toRational(new long[]{2, 3, -1}));
    }

    @Test
    void testPivotRequiresRowSwap() {
        final var a = new long[][]{
                {0, 1, 1},
                {1, 0, 0}};
        final var b = new long[]{0, 1};

        final var gem = new GaussJordanElimination(a, b);
        final var x = gem.solve();

        M.print(gem.a, 2);
        assertThat(gem.a).isEqualTo(M.toRational(new long[][]{
                {1, 0, 0},
                {0, 1, 1}}));
        assertThat(gem.b).isEqualTo(M.toRational(new long[]{1, 0}));
        assertThat(x).isEqualTo(M.toRational(new long[]{1, 0, 0}));
    }

    @Test
    void testDegeneratedSystem() {
        final var a = new long[][]{
                {1, 3, 1},
                {1, 1, -1},
                {3, 11, 5}};
        final var b = new long[]{9, 1, 35};

        final var gem = new GaussJordanElimination(a, b);
        final var x = gem.solve();

        M.print(gem.a, 3);
        assertThat(gem.a).isEqualTo(M.toRational(new long[][]{
                {1, 0, -2},
                {0, 1, 1},
                {0, 0, 0}}));
        assertThat(gem.b).isEqualTo(M.toRational(new long[]{-3, 4, 0}));
        assertThat(x).isEqualTo(M.toRational(new long[]{-3, 4, 0})); // free variable is 0
    }

    @Test
    void testOverspecifiedUnsolvableSystem() {
        final var a = new long[][]{
                {0, 0, 0, 1},
                {0, 1, 0, 1},
                {0, 0, 1, 0},
                {0, 0, 1, 1},
                {1, 0, 1, 0},
                {1, 1, 0, 0}};
        final var b = new long[]{1, 1, 1, 1, 1, 1};

        final var gem = new GaussJordanElimination(a, b);
        final var x = gem.solve();

        M.print(gem.a, 3);
        assertThat(gem.a).isEqualTo(M.toRational(new long[][]{
                {1, 0, 0, 0},
                {0, 1, 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1},
                {0, 0, 0, 0},
                {0, 0, 0, 0}}));
        assertThat(gem.b).isEqualTo(M.toRational(new long[]{0, 1, 1, 0, 1, 0})); // the 5th row reads 0 = 1
        assertThat(x).isNull();
    }

    @Test
    void testFreeColumnInTheMiddle() {
        final var a = new long[][]{
                {1, 1, 1},
                {0, 0, 1}};
        final var b = new long[]{6, 3};

        final var gem = new GaussJordanElimination(a, b);
        final var x = gem.solve();

        M.print(gem.a, 3);
        assertThat(gem.a).isEqualTo(M.toRational(new long[][]{
                {1, 1, 0},
                {0, 0, 1}}));
        assertThat(gem.b).isEqualTo(M.toRational(new long[]{3, 3}));
        assertThat(x).isEqualTo(M.toRational(new long[]{3, 0, 3}));
    }

}
