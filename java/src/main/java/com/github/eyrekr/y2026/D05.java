package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.output.Out;
import org.apache.commons.lang3.StringUtils;

public class D05 extends Aoc {

    final Arr<Button> buttons;

    D05(final String input) {
        // [9] [*9] [/2] [1->9] [oct] [bksp]
        // [0->4] [/2] [oct] [8] [*7] [1->9] [*6] [bksp] [9]
        this.buttons = Arr.fromArray(StringUtils.split(input, " ")).map(Button::from);
    }

    // 21313 is too low
    @Override
    public long star1() {
        Out.print("""
                D05.star1()
                """);
        final Arr<Long> obtainableNumbers = Arr.of(0L); // 0 is always obtainable with 0 presses
        for (final Button b1 : buttons) {
            final long valueAfter1stPress = b1.press(0L);
            obtainableNumbers.addLast(valueAfter1stPress);
            for (final Button b2 : buttons) {
                final long valueAfter2ndPress = b2.press(valueAfter1stPress);
                obtainableNumbers.addLast(valueAfter2ndPress);
                for (final Button b3 : buttons) {
                    final long valueAfter3rdPress = b3.press(valueAfter2ndPress);
                    obtainableNumbers.addLast(valueAfter3rdPress);
                }
            }
        }
        return obtainableNumbers.unique().sortedBy(a -> a).print("\n").reduce(0L, Long::sum);
    }

    @FunctionalInterface
    interface Button {
        long press(long value);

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
                    if (a == value) return b;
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

}
