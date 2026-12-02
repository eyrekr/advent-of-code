package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Arr;

public class D02 extends Aoc {

    static final Arr<Character> Waypoints = Arr.ofCharactersFromString("roygbv");
    static final long[][] d = {
            {6, 1, 2, 3, 4, 5},
            {5, 6, 1, 2, 3, 4},
            {4, 5, 6, 1, 2, 3},
            {3, 4, 5, 6, 1, 2},
            {2, 3, 4, 5, 6, 1},
            {1, 2, 3, 4, 5, 6},
    };
    final Arr<Character> program;

    D02(final String input) {
        program = Arr.ofCharactersFromString(input);
    }

    @Override
    public long star1() {

        long distance = 0;
        for (final char c : program) {
            distance++;
            for (int i = 0; i < Waypoints.length; i++)
                if (Waypoints.at(distance) == c) break;
                else distance++;
        }
        return distance;
    }

    @Override
    public long star2() {
        final long[] histogram = new long[256];
        program.each(c -> histogram[c]++);

        long distance = 0;
        char prev = 'r';
        for (final char c : "rvbgyo".toCharArray()) {// rearrange for longest distances
            if (histogram[c] > 0) {
                distance += distance(prev, c) + (histogram[c] - 1) * 6;
                prev = c;
            }
        }
        return distance;
    }

    long distance(final char a, final char b) {
        return d[code(a)][code(b)];
    }

    int code(final char c) {
        return switch (c) {
            case 'r' -> 0;
            case 'o' -> 1;
            case 'y' -> 2;
            case 'g' -> 3;
            case 'b' -> 4;
            case 'v' -> 5;
            default -> throw new IllegalArgumentException("Unexpected: " + c);
        };
    }
}
