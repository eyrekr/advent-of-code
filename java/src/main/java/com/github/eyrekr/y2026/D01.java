package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.immutable.Longs;

public class D01 extends Aoc {

    final Longs ids;

    D01(final String input) {
        ids = Longs.fromString(input).uniqueSortedByFrequency();
    }

    @Example(data = """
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
            """,
            result = "186276")
    @Solution("71020800")
    @Override
    public long star1() {
        return ids.last(3).prod();
    }

    @Example(data = """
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
            """,
            result = "193050")
    @Solution("31507434")
    @Override
    public long star2() {
        return ids.first(3).prod();
    }
}
