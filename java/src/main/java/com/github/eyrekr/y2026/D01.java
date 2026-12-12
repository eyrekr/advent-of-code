package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.immutable.Longs;

public class D01 implements AdventOfCode {

    static final String Example = """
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
            """;

    @Puzzle(name = "star 1 - example", data = Example, expected = "186276")
    @Puzzle(expected = "71020800")
    public long star1(final String input) {
        return Longs.fromString(input).uniqueSortedByFrequency().last(3).prod();
    }

    @Puzzle(name = "star 2 - example", data = Example, expected = "193050")
    @Puzzle(expected = "31507434")
    public long star2(final String input) {
        return Longs.fromString(input).uniqueSortedByFrequency().first(3).prod();
    }

    public static void main(String[] args) {
        new D01().solveUsingAnnotations();
    }
}
