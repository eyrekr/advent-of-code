package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.immutable.Arr;
import com.github.eyrekr.immutable.Seq;

import java.util.concurrent.atomic.AtomicInteger;

public class D02 extends Aoc {

    static final int[][] d = {
            {6, 1, 2, 3, 4, 5},
            {5, 6, 1, 2, 3, 4},
            {4, 5, 6, 1, 2, 3},
            {3, 4, 5, 6, 1, 2},
            {2, 3, 4, 5, 6, 1},
            {1, 2, 3, 4, 5, 6},
    };

    final Arr<Integer> program;

    D02(final String input) {
        program = Arr.ofCharactersFromString(input).map(D02::waypoint);
    }

    @Example(data = "obbvb", result = "16")
    @Solution("3341")
    @Override
    public long star1() {
        long distance = 0;
        int previous = 0;
        for (final int current : program) {
            distance += d[previous][current];
            previous = current;
        }
        return distance;
    }

    @Example(data = "rybryb", result = "32")
    @Solution("5497")
    @Override
    public long star2() {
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
}
