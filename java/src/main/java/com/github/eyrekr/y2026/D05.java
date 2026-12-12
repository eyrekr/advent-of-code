package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.immutable.Longs;
import com.github.eyrekr.mutable.Arr;
import org.apache.commons.lang3.StringUtils;

import java.util.HashSet;
import java.util.Set;

/**
 * The solution is straightforward simulation of the button behaviour.
 * For the part 2, memoize digits to avoid duplicate work.
 */
public class D05 implements AdventOfCode {


    @Puzzle(name = "part 1 - example", data = "[9] [*9] [/2] [1->9] [oct] [bksp]", expected = "4268")
    @Puzzle(expected = "24395")
    public long star1(final String input) {
        final Arr<Button> buttons = Arr.fromArray(StringUtils.split(input, " ")).map(Button::from);

        final Arr<Long> reachable = Arr.of(0L); // 0 is always obtainable with 0 presses
        for (final Button b1 : buttons) {
            final long valueAfter1stPress = b1.press(0L);
            reachable.addLast(valueAfter1stPress);
            for (final Button b2 : buttons) {
                final long valueAfter2ndPress = b2.press(valueAfter1stPress);
                reachable.addLast(valueAfter2ndPress);
                for (final Button b3 : buttons) {
                    final long valueAfter3rdPress = b3.press(valueAfter2ndPress);
                    reachable.addLast(valueAfter3rdPress);
                }
            }
        }
        return reachable.unique().reduce(0L, Long::sum);
    }

    @Puzzle(name = "part 2 - example", data = "[9] [*9] [/2] [1->9] [oct] [bksp]", expected = "35332647")
    @Puzzle(expected = "41656435")
    public long star2(final String input) {
        final Arr<Button> buttons = Arr.fromArray(StringUtils.split(input, " ")).map(Button::from);

        final Set<Long> reachable = new HashSet<>();
        reachable.add(0L);

        final Arr<Long> queue = Arr.of(0L);
        queue.whileNotEmpty(value -> buttons
                .map(button -> button.pressButDoNotExceedFourDigits(value))
                .where(reachable::add)
                .each(queue::addLast));

        return Longs.fromIterable(reachable).sum();
    }

    @FunctionalInterface
    interface Button {
        long press(long value);

        default long pressButDoNotExceedFourDigits(long value) {
            final long result = press(value);
            return result > 9999 ? value : result;
        }

        static Button from(final String button) {
            return switch (button) {
                case String s when s.equals("[bksp]") -> value -> value / 10;
                case String s when s.equals("[oct]") -> value -> {
                    long result = 0;
                    long position = 1;
                    while (value > 0) {
                        final long digit = value % 8;
                        value /= 8;
                        result += digit * position;
                        position *= 10;
                    }
                    return result;
                };
                case String s when s.startsWith("[*") -> value -> value * Character.digit(s.charAt(2), 10);
                case String s when s.startsWith("[/") -> value -> value / Character.digit(s.charAt(2), 10);
                case String s when s.contains("->") -> value -> {
                    final long a = Character.digit(s.charAt(1), 10), b = Character.digit(s.charAt(4), 10);
                    if (a == value) return b; // handle correctly [0->4] when value is 0
                    long result = 0;
                    long position = 1;
                    while (value > 0) {
                        final long digit = value % 10;
                        value /= 10;
                        result += (digit == a ? b : digit) * position;
                        position *= 10;
                    }
                    return result;
                };
                default -> value -> value * 10 + Character.digit(button.charAt(1), 10);
            };
        }
    }

    public static void main(String[] args) {
        new D05().solveUsingAnnotations();
    }

}
