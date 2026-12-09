package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.immutable.Int;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.output.Out;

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
        return Arr.range(input.start-1, input.start -1+ input.length)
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
    @Override
    public String part2() {
        return Arr.range(input.start + offset, input.start + offset + input.length)
                .map(this::positionInSeed)
                .map(Long::intValue)
                .map(input.seed::charAt)
                .toString();
    }

    long positionInSeed(final long position) {
        Out.print("position: %d\n", position);
        final Block block = block(position);
        Out.print("block: %d  [%d,%d]\n", block.k, block.r - block.k + 1, block.r);
        if (block.k == 0) return position;
        final long delta = block.r - position, sameAsPosition = (block.k - 1) + delta;
        Out.print("mapped: %d  ->  %d\n", position, sameAsPosition);
        return positionInSeed(sameAsPosition);
    }

    Block block(final long position) {
        long right = input.seed.length() - 1, block = 0;
        while (position > right) {
            Out.print("checking block: %d  [%d,%d]\n", block, right - block + 1, right);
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
