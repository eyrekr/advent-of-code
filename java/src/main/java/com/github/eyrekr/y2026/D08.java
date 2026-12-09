package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.mutable.Arr;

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
 * Step 1 is the most difficult one, I was not able to figure out any clever function that would give me the block number directly.
 * The approach I picked was to iterate over each block one by one and incrementing the left and right boundaries as I go,
 * hoping that the size of the block grows fast enough to reach the block that contains the position {@code i} "reasonably fast".
 * For the offset of {@code 10^15} we need cca square root of {@code 10^15} iterations to find the block, which is {@code 10^7}.
 * Fortunately, on my M1 Pro MacBook that finishes "reasonably fast".
 * <p>
 * The blocks grow with the {@code sum} of {@code i} from {@code 0} to {@code k}, giving {@code k*(k+1)/2 + n - 1} boundary,
 * with {@code n} being the length of the seed.
 * The inverse function to that works with {@code sqrt}.
 * <p>
 * For example, what letter is at position {@code 28}?
 * Position {@code 28} falls into the block {@code 7}.
 * Block {@code 7} starts with position {@code 26} and has length {@code 7} so it ends with {@code 32}.
 * That does not seem right, but the positions are inclusive, the actual sequence is {@code 26 27 28 29 30 31 32}.
 * Block {@code 7} has the same letters as positions {@code 2*(7-1)}..{@code 7-1}, so {@code 12-6}, the sequence is {@code 12 11 10 9 8 7 6}.
 * Letter at position {@code 28} is the same as letter at position {@code 10}.
 * Position {@code 10} lands in block {@code 3} and position {@code 10} has the same letter as position {@code 2}.
 * Position {@code 2} is in block {@code 0}, the {@code seed}, the letter is {@code c}.
 * The answer is: positions {@code 28 10 2} have the same letter: {@code c}.
 * <p/>
 * Caveat: positions in the example start counting from {@code 1} and not {@code 0}.
 */
public class D08 extends Aoc {

    static final long Offset = 100_000_000_000_000L;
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
        return solve(0);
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
        return solve(Offset);
    }

    String solve(final long offset) {
        return Arr.range(input.start - 1 + offset, input.start - 1 + offset + input.length)
                .map(this::reduceToPositionInSeed)
                .map(Long::intValue)
                .map(input.seed::charAt)
                .toString();
    }

    long reduceToPositionInSeed(final long position) {
        final BlockWithRightEdge blockWithRightEdge = findBlock(position);
        if (blockWithRightEdge.block == 0) return position;
        final long 𝛿 = blockWithRightEdge.rightEdge - position, leftEdge = blockWithRightEdge.block - 1;
        return reduceToPositionInSeed(leftEdge + 𝛿);
    }

    BlockWithRightEdge findBlock(final long position) {
        long rightEdge = input.seed.length() - 1, block = 0;
        while (position > rightEdge) {
            block++;
            rightEdge += block;
        }
        return new BlockWithRightEdge(block, rightEdge);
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

    record BlockWithRightEdge(long block, long rightEdge) {
    }
}
