package com.github.eyrekr.y2026;

import com.github.eyrekr.AocTest;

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
                "10185,13797",
                "15286,14726");
        star2("X is at 0,0", "0,0", "11719,14667");
    }
}
