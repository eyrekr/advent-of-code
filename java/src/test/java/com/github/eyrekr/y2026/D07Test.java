package com.github.eyrekr.y2026;

import com.github.eyrekr.AocTest;
import org.junit.jupiter.api.Test;

public class D07Test extends AocTest {

    D07Test() {
        constructor(D07::new);
        star1(
                """
                        A is at 10606,13707
                        B is +17,-161 from A
                        C is -91,+60 from D
                        E is at 10379,13888
                        G is +0,-0 from H
                        SHOVEL is between F and C
                        F is at 9960,13817
                        D is between E and B
                        """,
                0L, 0L);
        star2("X is at 0,0", 0L, 0L);
    }

    @Test
    void test() {
        new D07(input).star2();
    }
}
