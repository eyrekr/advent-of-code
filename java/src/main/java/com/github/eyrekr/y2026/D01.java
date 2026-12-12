package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.immutable.Longs;

public class D01 extends Aoc {

    final Longs ids;

    D01(final String input) {
        ids = Longs.fromString(input).uniqueSortedByFrequency();
    }

    @Puzzle(data = """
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
            expected = "186276")
    @Puzzle(expected = "71020800")
    @Override
    public long star1() {
        return ids.last(3).prod();
    }

    @Puzzle(data = """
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
            expected = "193050")
    @Puzzle(expected = "31507434")
    @Override
    public long star2() {
        return ids.first(3).prod();
    }
}
