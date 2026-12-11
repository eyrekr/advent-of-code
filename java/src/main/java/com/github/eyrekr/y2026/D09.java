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
    @Solution("X")
    @Override
    public String part1() {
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
                    if (up.closed && up.has(Down) && down.closed && down.has(Up) && center.has(Up | Down)) center.set(Up | Down);
                    if (left.closed && left.has(Right) && right.closed && right.has(Left) && center.has(Left | Right)) center.set(Left | Right);

                    if (up.closed && up.has(Down) && right.closed && right.has(Left) && center.has(Up | Right)) center.set(Up | Right);
                    if (right.closed && right.has(Left) && down.closed && down.has(Up) && center.has(Right | Down)) center.set(Right | Down);
                    if (down.closed && down.has(Up) && left.closed && left.has(Right) && center.has(Down | Left)) center.set(Down | Left);
                    if (left.closed && left.has(Right) && up.closed && up.has(Down) && center.has(Left | Up)) center.set(Left | Up);
                }
                if (center.v != it.value()) changes.incrementAndGet();
                it.setSymbol(Symbols[center.v]).setValue(center.v).setState(States[center.v]);
            });
        }
        grid.print(it -> {
            final byte d = (byte) it.value();
            return (States[d] == State.Closed) ? String.valueOf(Symbols[d]) : "⋅";
        });
        return "";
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

        Cell remove(final int d) {
            v &= ~d;
            closed = States[v] != State.Open;
            return this;
        }

        Cell set(final int d) {
            v = d;
            closed = States[v] != State.Open;
            return this;
        }
    }
}
