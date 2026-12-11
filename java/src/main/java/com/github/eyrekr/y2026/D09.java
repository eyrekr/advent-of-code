package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;
import com.github.eyrekr.mutable.State;
import com.github.eyrekr.raster.Direction;

import java.util.concurrent.atomic.AtomicInteger;

public class D09 extends Aoc {

    static final int Up = 1, Down = 2, Right = 4, Left = 8;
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
    @Solution("8036620203")
    @Override
    public String part1() {
        repair();
        grid.print(this::format);
        return grid.all().reduce(0L, (microseconds, it) -> microseconds + score(it)).toString();
    }

    @Example(data = """
            F-7#F7
            L.....
            F..JF.
            L..7..
            F.....
            L-J#LJ
            """,
            result = "662985")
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
            result = "2663193")
    @Override
    public String part2() {
        return super.part2();
    }

    void repair() {
        final AtomicInteger changes = new AtomicInteger(1);
        while (changes.get() != 0) {
            changes.set(0);
            grid.where(State.Open).each(it -> {
                final Cell center = Cell.from(it), up = Cell.from(it, Up), down = Cell.from(it, Down), left = Cell.from(it, Left), right = Cell.from(it, Right);
                { // kill
                    if (up.lacks(Down)) center.remove(Up);
                    if (down.lacks(Up)) center.remove(Down);
                    if (left.lacks(Right)) center.remove(Left);
                    if (right.lacks(Left)) center.remove(Right);
                }
                { // force
                    center.force(Up | Down, up.closed && up.has(Down) && down.closed && down.has(Up));
                    center.force(Left | Right, left.closed && left.has(Right) && right.closed && right.has(Left));

                    center.force(Up | Right, up.closed && up.has(Down) && right.closed && right.has(Left));
                    center.force(Right | Down, right.closed && right.has(Left) && down.closed && down.has(Up));
                    center.force(Down | Left, down.closed && down.has(Up) && left.closed && left.has(Right));
                    center.force(Left | Up, left.closed && left.has(Right) && up.closed && up.has(Down) && center.has(Left | Up));
                }
                if (center.v != it.value()) changes.incrementAndGet();
                it.setSymbol(Symbols[center.v]).setValue(center.v).setState(States[center.v]);
            });
        }
    }

    String format(final It it) {
        final int d = (int) it.value();
        return (States[d] == State.Closed) ? String.valueOf(Symbols[d]) : "⋅";
    }

    long score(final It it) {
        final long factor = 1L + it.y + 1000L * it.x;
        return factor * Microseconds[(int) it.value()];
    }

    static class Cell {
        int v;
        boolean closed;

        static Cell from(final It it) {
            final Cell cell = new Cell();
            cell.v = (byte) it.value();
            cell.closed = it.state() != State.Open;
            return cell;
        }

        static Cell from(final It it, final int direction) {
            return switch (direction) {
                case Up -> from(it.clone().go(Direction.Up));
                case Down -> from(it.clone().go(Direction.Down));
                case Left -> from(it.clone().go(Direction.Left));
                case Right -> from(it.clone().go(Direction.Right));
                default -> throw new IllegalArgumentException("Unsupported direction: " + direction);
            };
        }

        boolean has(final int d) {
            return (d & v) == d;
        }

        boolean lacks(final int d) {
            return (d & v) != d;
        }

        void remove(final int d) {
            v &= ~d;
            closed = States[v] != State.Open;
        }

        void set(final int d) {
            v = d;
            closed = States[v] != State.Open;
        }

        void force(final int d, boolean condition) {
            if (condition && has(d)) set(d);
        }
    }
}
