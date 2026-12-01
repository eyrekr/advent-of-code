package com.github.eyrekr.y2026;

import com.github.eyrekr.AocTest;

public class D01Test extends AocTest {

    D01Test() {
        constructor(D01::new);
        sample("""
                57
                57
                55
                57
                76
                78
                57
                45
                43
                78
                43
                76
                43
                78
                57
                45
                57
                76
                43
                43
                76
                """);
        star1(186276L, 71020800L);
        star2(193050L, 31507434L);
    }
}
