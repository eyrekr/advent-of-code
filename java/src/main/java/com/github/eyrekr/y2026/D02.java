package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.immutable.Arr;
import com.github.eyrekr.immutable.Seq;

import java.util.concurrent.atomic.AtomicInteger;

public class D02 implements AdventOfCode {

    static final int[][] d = {
            {6, 1, 2, 3, 4, 5},
            {5, 6, 1, 2, 3, 4},
            {4, 5, 6, 1, 2, 3},
            {3, 4, 5, 6, 1, 2},
            {2, 3, 4, 5, 6, 1},
            {1, 2, 3, 4, 5, 6},
    };

    @Puzzle(name = "star 1 - example", data = "obbvb", expected = "16")
    @Puzzle(expected = "3341")
    public long star1(final String input) {
        final Arr<Integer> program = Arr.ofCharactersFromString(input).map(D02::waypoint);

        long distance = 0;
        int previous = 0;
        for (final int current : program) {
            distance += d[previous][current];
            previous = current;
        }
        return distance;
    }

    @Puzzle(name = "star 2 - exmaple", data = "rybryb", expected = "32")
    @Puzzle(expected = "5497")
    public long star2(final String input) {
        final Arr<Integer> program = Arr.ofCharactersFromString(input).map(D02::waypoint);

        final long[] histogram = new long[6];
        program.each(waypoint -> histogram[waypoint]++);
        return Seq.of('r', 'v', 'b', 'g', 'y', 'o') // rearrange waypoints to get the longest distances
                .map(D02::waypoint)
                .carryMap(
                        new AtomicInteger(0), // previous waypoint
                        (previous, current) -> histogram[current] > 0
                                ? d[previous.getAndSet(current)][current] + (histogram[current] - 1) * 6
                                : 0L)
                .sum(l -> l);
    }

    static int waypoint(final char ch) {
        return switch (ch) {
            case 'r' -> 0;
            case 'o' -> 1;
            case 'y' -> 2;
            case 'g' -> 3;
            case 'b' -> 4;
            case 'v' -> 5;
            default -> throw new IllegalArgumentException("Unexpected: " + ch);
        };
    }

    public static void main(String[] args) {
        new D02().solveUsingAnnotations();
    }
}
