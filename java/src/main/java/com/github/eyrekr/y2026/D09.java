package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;
import com.github.eyrekr.mutable.State;
import com.github.eyrekr.raster.Direction;

import java.util.function.Consumer;

public class D09 extends AdventOfCode<EGrid, Long> {

    static final int Up = 1, Down = 2, Right = 4, Left = 8;
    static final int[] Opposite = new int[]{0, Down, Up, 0, Left, 0, 0, 0, Right};
    static final char[] Symbols = new char[]{'×', '╵', '╷', '│', '╶', '└', '┌', '├', '╴', '┘', '┐', '┤', '─', '┴', '┬', '┼'};
    static final State[] States = new State[]{State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Open, State.Open, State.Open};
    static final long[] Microseconds = new long[]{0, 0, 0, 2, 0, 11, 5, 0, 0, 13, 7, 0, 3, 0, 0, 0};

    @Override
    public EGrid parse(final String input) {
        final EGrid grid = EGrid.fromString(input);
        grid.all().each(it -> {
            final int d = switch (it.ch()) {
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
        return grid;
    }

    @Example(
            name = "initial",
            data = """
                    ...#..
                    ......
                    F...F.
                    L..7..
                    ......
                    ...#..
                    """,
            result = "290521")
    @Example(name = "simple",
            data = """
                    F-7
                    |#|
                    L-J
                    """,
            result = "50104")
    @Example(
            name = "complex",
            data = """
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
    public Long part1(final EGrid grid) {
        repair(grid);
        grid.print(this::format);
        return grid.all().reduce(0L, (microseconds, it) -> microseconds + score(it));
    }

    @Example(
            name = "initial",
            data = """
                    F-7#F7
                    L.....
                    F..JF.
                    L..7..
                    F.....
                    L-J#LJ
                    """,
            result = "662985")
    @Example(
            name = "complex",
            data = """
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
    public Long part2(final EGrid grid) {
        return null;
    }

    void repair(final EGrid grid) {
        final Arr<It> unfinished = grid.where(State.Open).collect(); // faster than HashSet (even with duplicates)
        unfinished.whileNotEmpty(it -> {
            if (it.is(State.Closed)) return;
            new Tile(it)
                    .removeLinkIfNotConnected(Up)
                    .removeLinkIfNotConnected(Down)
                    .removeLinkIfNotConnected(Right)
                    .removeLinkIfNotConnected(Left)
                    .forceLinkIfEnclosed(Up, Down)
                    .forceLinkIfEnclosed(Left, Right)
                    .forceLinkIfEnclosed(Up, Right)
                    .forceLinkIfEnclosed(Right, Down)
                    .forceLinkIfEnclosed(Down, Left)
                    .forceLinkIfEnclosed(Left, Up)
                    .onChange(tile -> {
                        for (final Side side : tile.side) if (side != null && !side.closed) unfinished.addLast(side.it);
                    });
        });
    }

    String format(final It it) {
        final int d = (int) it.value();
        return (States[d] == State.Closed) ? String.valueOf(Symbols[d]) : "⋅";
    }

    long score(final It it) {
        final long factor = 1L + it.y + 1000L * it.x;
        return factor * Microseconds[(int) it.value()];
    }

    static final class Side {
        final boolean closed;
        final boolean connected;
        final It it;

        Side(final It it, final int direction) {
            this.it = switch (direction) {
                case Up -> it.clone().go(Direction.Up);
                case Down -> it.clone().go(Direction.Down);
                case Left -> it.clone().go(Direction.Left);
                case Right -> it.clone().go(Direction.Right);
                default -> throw new IllegalArgumentException("Unsupported direction: " + direction);
            };
            this.closed = this.it.isNot(State.Open);
            this.connected = (it.value() & direction) > 0 && (this.it.value() & Opposite[direction]) > 0;
        }
    }

    static final class Tile {
        final It it;
        final Side[] side;
        final long initialValue;

        Tile(final It it) {
            this.it = it;
            this.initialValue = it.value();
            this.side = new Side[]{null, new Side(it, Up), new Side(it, Down), null, new Side(it, Right), null, null, null, new Side(it, Left)};
        }

        Tile removeLinkIfNotConnected(final int d) {
            return !side[d].connected ? set(it.value() & ~d) : this;
        }

        Tile forceLinkIfEnclosed(final int a, final int b) {
            return side[a].connected && side[a].closed && side[b].connected && side[b].closed ? set(a | b) : this;
        }

        Tile set(final long value) {
            it.setSymbol(Symbols[(int) value]).setValue(value).setState(States[(int) value]);
            return this;
        }

        Tile onChange(final Consumer<Tile> consumer) {
            if (initialValue != it.value()) consumer.accept(this);
            return this;
        }
    }

    public static void main(String[] args) {
        new D09().solveUsingAnnotations();
    }
}
