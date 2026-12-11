package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.State;
import com.github.eyrekr.raster.Direction;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class D09 extends Aoc {

    static final byte Up = 1, Down = 2, Right = 4, Left = 8;
    static final char[] Symbols = new char[]{'×', '╵', '╷', '│', '╶', '└', '┌', '├', '╴', '┘', '┐', '┤', '─', '┴', '┬', '┼'};
    static final State[] States = new State[]{State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Open, State.Open, State.Open};
    static final long[] Microseconds = new long[]{0, 0, 0, 2, 0, 11, 5, 0, 0, 13, 7, 0, 3, 0, 0, 0};
    final EGrid grid;

    D09(final String input) {
        grid = EGrid.fromString(input);
        grid.all().each(it -> {
            final byte d = switch (it.ch()) {
                case '.' -> Up | Down | Left | Right;
                case '|' -> Up | Down;
                case '-' -> Left | Right;
                case 'F' -> Down | Right;
                case '7' -> Down | Left;
                case 'L' -> Up | Right;
                case 'J' -> Up | Left;
                default -> 0;
            };
            it.setSymbol(Symbols[d]).setValue(d).setState(States[d]);
        });
    }

    @Example(data = """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
            """,
            result = "290521")
    @Example(data = """
            F-7
            |#|
            L-J
            """,
            result = "50104")
    @Example(data = """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
            """,
            result = "1853455")
    @Override
    public String part1() {
        final AtomicInteger changes = new AtomicInteger(1);
        while (changes.get() != 0) {
            changes.set(0);
            grid.where(State.Open).each(it -> {
                byte d = (byte) it.value();

                final byte a = (byte) it.clone().go(Direction.Up).value();
                final byte b = (byte) it.clone().go(Direction.Down).value();
                final byte l = (byte) it.clone().go(Direction.Left).value();
                final byte r = (byte) it.clone().go(Direction.Right).value();
                { // kill
                    if ((a & Down) == 0) d &= ~Up;
                    if ((b & Up) == 0) d &= ~Down;
                    if ((l & Right) == 0) d &= ~Left;
                    if ((r & Left) == 0) d &= ~Right;
                }
                { // connect

                }
                if (d != (byte) it.value()) changes.incrementAndGet();
                it.setSymbol(Symbols[d]).setValue(d).setState(States[d]);
            });
        }
        grid.print(it -> {
            final byte d = (byte) it.value();
            return (States[d] == State.Closed) ? String.valueOf(Symbols[d]) : ".";
        });
        return "";
    }
}
