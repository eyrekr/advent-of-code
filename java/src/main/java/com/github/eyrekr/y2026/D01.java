package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Longs;
import com.github.eyrekr.mutable.Arr;

import java.util.Comparator;
import java.util.Map;

public class D01 extends Aoc {

    final Longs ids;

    D01(final String input) {
        ids = Longs.fromString(input);
    }

    @Override
    public long star1() {
        return ids.histogram()
                .entrySet()
                .stream()
                .sorted(Comparator.comparing(entry -> -entry.getValue()))
                .limit(3)
                .mapToLong(Map.Entry::getKey)
                .reduce(1L, (a, b) -> a * b);
    }

    @Override
    public long star2() {
        return ids.histogram()
                .entrySet()
                .stream()
                .sorted(Comparator.comparing(Map.Entry::getValue))
                .limit(3)
                .mapToLong(Map.Entry::getKey)
                .reduce(1L, (a, b) -> a * b);
    }
}
