package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;
import com.github.eyrekr.mutable.State;
import com.github.eyrekr.raster.Direction;

import java.util.function.Consumer;

public class D09 extends Aoc {

    static final int Up = 1, Down = 2, Right = 4, Left = 8;
    static final int[] Opposite = new int[]{0, Down, Up, 0, Left, 0, 0, 0, Right};
    static final char[] Symbols = new char[]{'×', '╵', '╷', '│', '╶', '└', '┌', '├', '╴', '┘', '┐', '┤', '─', '┴', '┬', '┼'};
    static final State[] States = new State[]{State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Open, State.Open, State.Open};
    static final long[] Microseconds = new long[]{0, 0, 0, 2, 0, 11, 5, 0, 0, 13, 7, 0, 3, 0, 0, 0};

    final EGrid grid;

    D09(final String input) {
        grid = EGrid.fromString(input);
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
        final Arr<It> unfinished = grid.where(State.Open).collect();
        unfinished.whileNotEmpty(it -> {
            if (it.is(State.Closed)) return;
            new Tile(it)
                    .removeIfNotConnected(Up)
                    .removeIfNotConnected(Down)
                    .removeIfNotConnected(Right)
                    .removeIfNotConnected(Left)
                    .closeIfEnforced(Up, Down)
                    .closeIfEnforced(Left, Right)
                    .closeIfEnforced(Up, Right)
                    .closeIfEnforced(Right, Down)
                    .closeIfEnforced(Down, Left)
                    .closeIfEnforced(Left, Up)
                    .onChange(tile -> {
                        for (final Neighbour n : tile.n) if (n != null && !n.closed) unfinished.addLast(n.it);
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

    static class Neighbour {
        final boolean closed;
        final boolean connected;
        final It it;

        Neighbour(final It it, final int direction) {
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
        final Neighbour[] n;
        final long initialValue;

        Tile(final It it) {
            this.it = it;
            this.initialValue = it.value();
            this.n = new Neighbour[]{null, new Neighbour(it, Up), new Neighbour(it, Down), null, new Neighbour(it, Right), null, null, null, new Neighbour(it, Left)};
        }

        Tile removeIfNotConnected(final int d) {
            return !n[d].connected ? set(it.value() & ~d) : this;
        }

        Tile closeIfEnforced(final int a, final int b) {
            return n[a].connected && n[a].closed && n[b].connected && n[b].closed ? set(a | b) : this;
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
}
