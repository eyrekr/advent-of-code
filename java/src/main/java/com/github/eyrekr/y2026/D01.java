package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Longs;

public class D01 extends Aoc {

    final Longs ids;

    D01(final String input) {
        ids = Longs.fromString(input).uniqueSortedByFrequency();
    }

    @Override
    public long star1() {
        return ids.last(3).prod();
    }

    @Override
    public long star2() {
        return ids.first(3).prod();
    }
}
