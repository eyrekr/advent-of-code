package com.github.eyrekr.y2026;

import com.github.eyrekr.AocTest;

public class D04Test extends AocTest {

    D04Test() {
        constructor(D04::new);
        star1("""
                        rgbrgbrgbr
                        ?rv
                        o??v???y
                        ??bg?v??
                        ??b?????
                        ???
                        """,
                16L, 7956L);
        star2("""
                        ?
                        """,
                -1L, -1L);
    }
}
