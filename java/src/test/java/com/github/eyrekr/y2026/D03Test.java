package com.github.eyrekr.y2026;

import com.github.eyrekr.AocTest;

public class D03Test extends AocTest {

    D03Test() {
        constructor(D03::new);
        star1("""
                        .##..
                        .##.#
                        .....
                        #.##.
                        ..##.
                        """,
                2L, 380L);
        star2("""
                        ..#....
                        ....#..
                        .#....#
                        ...#...
                        #....#.
                        ..#....
                        ....#..
                        """,
                6L, 1980L);
    }
}
