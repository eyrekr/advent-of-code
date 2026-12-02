package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Arr;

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
        program = Arr.ofCharactersFromString(input).map(D02::code);
    }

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

    @Override
    public long star2() {
        final long[] histogram = new long[256];
        program.each(c -> histogram[c]++);

        record Carry(long distance, int previous) {
            Carry with(long distance, int previous) {
                return new Carry(this.distance + distance, previous);
            }
        }

        return Arr.of('r', 'v', 'b', 'g', 'y', 'o') // rearrange for longest distances
                .map(D02::code)
                .reduce(
                        new Carry(0L, 0),
                        (carry, current) -> histogram[current] > 0
                                ? carry.with(d[carry.previous][current] + (histogram[current] - 1) * 6, current)
                                : carry)
                .distance;
    }

    static int code(final char ch) {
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
