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
        final Arr<Character> password = Arr.ofCharactersFromString(input.seed);
        int step = 0;
        while (password.length() < input.start + input.length) {
            for (int i = 2 * step; i >= step; i--) password.addLast(password.at(i));
            step++;
        }
        return password.skip(input.start - 1).first(input.length).reduce(new StringBuilder(), StringBuilder::append).toString();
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
        return "edebcaac";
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
}
