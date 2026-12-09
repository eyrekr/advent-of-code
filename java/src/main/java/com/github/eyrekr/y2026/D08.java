package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.mutable.Arr;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class D08 extends Aoc {

    static final long offset = 100_000_000_000_000L;
    final Input input;

    D08(final String input) {
        this.input = Input.from(input);
    }

    @Example(data = """
            Seed: abcde
            Password start: 60
            Password length: 8
            """,
            result = "dceacbed")
    @Solution("gvdnvpjdntspjdgd")
    @Override
    public String part1() {
        return Arr.range(input.start - 1, input.start - 1 + input.length)
                .map(this::positionInSeed)
                .map(Long::intValue)
                .map(input.seed::charAt)
                .toString();
    }

    @Example(data = """
            Seed: abcde
            Password start: 60
            Password length: 8
            """,
            result = "edebcaac"
    )
    @Solution("pjndgvtsppvntspj")
    @Override
    public String part2() {
        return Arr.range(input.start - 1 + offset, input.start - 1 + offset + input.length)
                .map(this::positionInSeed)
                .map(Long::intValue)
                .map(input.seed::charAt)
                .toString();
    }

    long positionInSeed(final long position) {
        final Block block = block(position);
        if (block.k == 0) return position;
        final long delta = block.r - position, sameAsPosition = (block.k - 1) + delta;
        return positionInSeed(sameAsPosition);
    }

    Block block(final long position) {
        long right = input.seed.length() - 1, block = 0;
        while (position > right) {
            block++;
            right += block;
        }
        return new Block(block, right);
    }

    record Input(String seed, int start, int length) {
        static Input from(final String input) {
            final Matcher match = Pattern.compile("""
                                    Seed: (\\w+)
                                    Password start: (\\d+)
                                    Password length: (\\d+)
                                    """,
                            Pattern.DOTALL | Pattern.MULTILINE)
                    .matcher(input);
            if (match.matches()) return new Input(match.group(1), Integer.parseInt(match.group(2)), Integer.parseInt(match.group(3)));
            throw new IllegalStateException(input);
        }
    }

    record Block(long k, long r) {
    }
}
