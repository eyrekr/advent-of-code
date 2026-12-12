package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.mutable.Arr;

import java.math.BigInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The insight comes from the way how the password is constructed block by block.
 * <pre>
 * ┌────────────────────────╥────╥─────────╥──────────────╥───────────────────╥────────────────────────╥─────────────────────────────╥────
 * │ 0                      ║ 1  ║ 2       ║ 3            ║ 4                 ║ 5                      ║ 6                           ║  BLOCK
 * ├────┬────┬────┬────┬────╫────╫────┬────╫────┬────┬────╫────┬────┬────┬────╫────┬────┬────┬────┬────╫────┬────┬────┬────┬────┬────╫────
 * │  0 │  1 │  2 │  3 │  4 ║  5 ║  6 │  7 ║  8 │  9 │ 10 ║ 11 │ 12 │ 13 │ 14 ║ 15 │ 16 │ 17 │ 18 │ 19 ║ 20 │ 21 │ 22 │ 23 │ 24 │ 25 ║  POSITION
 * ├────┼────┼────┼────┼────╫────╫────┼────╫────┼────┼────╫────┼────┼────┼────╫────┼────┼────┼────┼────╫────┼────┼────┼────┼────┼────╫────
 * │  a │  b │  c │  d │  e ║  a ║  c │  b ║  e │  d │  c ║  d │  e │  a │  c ║  e │  b │  c │  a │  e ║  c │  d │  e │  b │  c │  a ║  LETTER
 * ├────┼────┼────┼────┼────╫────╫────┼────╫────┼────┼────╫────┼────┼────┼────╫────┼────┼────┼────┼────╫────┼────┼────┼────┼────┼────╫────
 * │  0 │  1 │  2 │  3 │  4 ║  0 ║  2 │  1 ║  4 │  3 │  2 ║  6 │  5 │  4 │  3 ║  8 │  7 │  6 │  5 │  4 ║ 10 │  9 │  8 │  7 │  6 │  5 ║  TAKEN FROM POSITION
 * └────┴────┴────┴────┴────╨────╨────┴────╨────┴────┴────╨────┴────┴────┴────╨────┴────┴────┴────┴────╨────┴────┴────┴────┴────┴────╨────
 * </pre>
 * Block {@code 0} is special, this is the seed.
 * Each subsequent block {@code k} has the following properties:
 * <ol>
 *     <li>the length is {@code k}</li>
 *     <li>the letters in the block are the same as the letters in positions {@code 2(k-1)}..{@code (k-1)}</li>
 * </ol>
 * Take block {@code 6} as an example - the length is {@code 6}
 * and the letters {@code cdebca} on positions {@code 20-25} are the same as characters on positions {@code 10-5}.
 * <p>
 * This gives the idea for the algorithm:
 * <ol>
 *     <li>for position {@code i} find the block {@code k} that contains {@code i}</li>
 *     <li>if we land in block {@code 0}, return the letter at the position</li>
 *     <li>the block {@code k} has the same letter as {@code 2(k-1)}..{@code (k-1)}, use the boundaries from step 1 to find the position in the block</li>
 *     <li>repeat the steps for the new position</li>
 * </ol>
 * The block {@code k} for position {@code p} is derived like this:
 * right edge {@code r} of block {@code k} is {@code r} = {@code (n - 1) + SUM i, i=1..k} = {@code (n - 1) + k*(k + 1)/2}
 * where {@code n} is the length of the seed.
 * An inverse function gives block {@code k} for position {@code p}. {@code k} is the smallest possible {@code k} such that {@code p} <= {@code r}.
 * Expand {@code p} <= {@code r} = {@code (n - 1) + k*(k + 1)/2},
 * reorder to {@code 0} <= {@code k^2 +k -2*(p - (n - 1))} = {@code k^2 + k + 2*(n - p - 1)},
 * solve for {@code D} = {@code 1 - 8*(n - p - 1)}, {@code k'} = {@code (- 1 + sqrt(D)) / 2}.
 * {@code k'} is the positive point where the parabola crosses x-axis, it is a real number.
 * Compensating for that means {@code k} = {@code ⌊k'⌋} or {@code ⌊k' + 1⌋}.
 * <p>
 * For example, when seed length is {@code 5} and position {@code 59}
 * then {@code D} = {@code 441} -> {@code k'} = {@code (√441 - 1) / 2} = {@code 10} which is correct.
 * For position {@code 60} the root {@code k'} is {@code 10.09..}, but the correct block is {@code 11}.
 * <p>
 * Knowing how to get the block for a position, what letter is at position {@code 28}?
 * Position {@code 28} falls into the block {@code 7}.
 * Block {@code 7} starts with position {@code 26} and has length {@code 7} so it ends with {@code 32}.
 * That does not seem right, but the positions are inclusive, the actual sequence is {@code 26 27 28 29 30 31 32}.
 * Block {@code 7} has the same letters as positions {@code 2*(7-1)}..{@code 7-1}, so {@code 12-6}, the sequence is {@code 12 11 10 9 8 7 6}.
 * Letter at position {@code 28} is the same as letter at position {@code 10}.
 * Position {@code 10} lands in block {@code 3} and position {@code 10} has the same letter as position {@code 2}.
 * Position {@code 2} is in block {@code 0}, the {@code seed}, the letter is {@code c}.
 * The answer is: positions {@code 28 10 2} have the same letter: {@code c}.
 * <p>
 * Caveat: positions in the example input start counting from {@code 1} and not {@code 0}.
 */
public class D08 implements AdventOfCode {

    static final long Offset = 100_000_000_000_000L;

    @Puzzle(name = "part 1 - example",
            data = """
                    Seed: abcde
                    Password start: 60
                    Password length: 8
                    """,
            expected = "dceacbed")
    @Puzzle(expected = "gvdnvpjdntspjdgd")
    public String part1(final String input) {
        return Solution.from(input).solve(0);
    }

    @Puzzle(name = "part 2 - example",
            data = """
                    Seed: abcde
                    Password start: 60
                    Password length: 8
                    """,
            expected = "edebcaac"
    )
    @Puzzle(expected = "pjndgvtsppvntspj")
    public String part2(final String input) {
        return Solution.from(input).solve(Offset);
    }

    record Solution(String seed, int start, int length) {
        static Solution from(final String input) {
            final Matcher match = Pattern.compile("""
                                    Seed: (\\w+)
                                    Password start: (\\d+)
                                    Password length: (\\d+)
                                    """,
                            Pattern.DOTALL | Pattern.MULTILINE)
                    .matcher(input);
            if (match.matches()) return new Solution(match.group(1), Integer.parseInt(match.group(2)), Integer.parseInt(match.group(3)));
            throw new IllegalStateException(input);
        }

        long rightEdgeOfBlock(final long k) {
            return k * (k + 1) / 2 + seed.length() - 1;
        }

        String solve(final long offset) {
            return Arr.range(start - 1 + offset, start - 1 + offset + length)
                    .map(this::reduceToPositionInSeed)
                    .map(Long::intValue)
                    .map(seed::charAt)
                    .toString();
        }

        long reduceToPositionInSeed(final long position) {
            final long k = findBlock(position);
            return k == 0 ? position : reduceToPositionInSeed(k - 1 + rightEdgeOfBlock(k) - position);
        }

        long findBlock(final long position) {
            final long n = seed.length();
            if (position < n) return 0;
            final long d = 1 - 8 * (n - 1 - position);
            final long k = (BigInteger.valueOf(d).sqrt().longValue() - 1) / 2;
            return position <= rightEdgeOfBlock(k) ? k : k + 1;
        }
    }

    public static void main(String[] args) {
        new D08().solveUsingAnnotations();
    }
}
