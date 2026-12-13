package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;
import com.github.eyrekr.mutable.State;
import com.github.eyrekr.raster.Direction;

import java.util.function.Consumer;

public class D09 implements AdventOfCode {

    static final int Up = 1, Down = 2, Right = 4, Left = 8;
    static final int[] Opposite = new int[]{0, Down, Up, 0, Left, 0, 0, 0, Right};
    static final int[][] Decomposed = new int[][]{
            {},
            {Up},
            {Down},
            {Up, Down},
            {Right},
            {Up, Right},
            {Down, Right},
            {Up, Down, Right},
            {Left},
            {Up, Left},
            {Down, Left},
            {Up, Down, Left},
            {Right, Left},
            {Up, Right, Left},
            {Down, Right, Left},
            {Up, Down, Right, Left}
    };
    static final char[] Symbols = new char[]{'×', '╵', '╷', '│', '╶', '└', '┌', '├', '╴', '┘', '┐', '┤', '─', '┴', '┬', '┼'};
    static final State[] States = new State[]{State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Closed, State.Closed, State.Open, State.Closed, State.Open, State.Open, State.Open};
    static final Direction[] Directions = new Direction[]{null, Direction.Up, Direction.Down, null, Direction.Right, null, null, null, Direction.Left};
    static final long[] Microseconds = new long[]{0, 0, 0, 2, 0, 11, 5, 0, 0, 13, 7, 0, 3, 0, 0, 0};

    @Puzzle(name = "part 1 - initial", data = Example.Initial, expected = "290521")
    @Puzzle(name = "part 1 - simple", data = Example.Simple, expected = "50104")
    @Puzzle(name = "part 1 - complex", data = Example.Complex, expected = "1853455")
    @Puzzle(expected = "8036620203")
    public long part1(final String input) {
        return Solution.from(input).repair().print().score();
    }

    @Puzzle(name = "part 2 - initial", data = Example.Initial, expected = "662985")
    @Puzzle(name = "part 2 - complex", data = Example.Complex, expected = "2663193")
    public long part2(final String input) {
        return 0;
    }

    record Solution(EGrid grid, Arr<It>[][] cords) {

        static Solution from(final String input) {
            final EGrid grid = EGrid.fromString(input);
            final Arr<It>[][] cords = new Arr[grid.m][grid.n];

            grid.all().each(it -> {
                final int link = switch (it.ch()) {
                    case '.' -> Up | Down | Left | Right;
                    case '|' -> Up | Down;
                    case '-' -> Left | Right;
                    case 'F' -> Down | Right;
                    case '7' -> Down | Left;
                    case 'L' -> Up | Right;
                    case 'J' -> Up | Left;
                    default -> 0;
                };
                it.setSymbol(Symbols[link]).setValue(link).setState(States[link]);
            });

            // FIXME calculate cords

            return new Solution(grid, cords);
        }

        Solution repair() {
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
            return this;
        }

        Solution print() {
            grid.print(Solution::format);
            return this;
        }

        long score() {
            return grid.all().reduce(0L, (microseconds, it) -> microseconds + score(it));
        }

        Arr<It> tracePath(final It start) {
            if (start.isNot(State.Closed)) return Arr.empty();
            final Arr<It> cord = Arr.of(start);
            final int[] link = Decomposed[(int) start.value()];
            // FIXME assert that link has only 2 items
            tracePathOverLink(start, link[0], cord::addLast);
            tracePathOverLink(start, link[1], cord::addFirst);
            return cord;
        }

        void tracePathOverLink(final It start, final int link, final Consumer<It> collect) {

        }

        // advance iterator over Open and Closed if possible, so that we can use it to move behind the ends
        It advance(final It it, final int link) {
            if ((it.value() & link) == 0) return null;
            final It next = it.clone().setDirection(Directions[link]).go();
            final boolean connected = (it.value() & link) > 0 && (next.value() & Opposite[link]) > 0;
            return connected ? next : null;
        }

        static String format(final It it) {
            final int d = (int) it.value();
            return (States[d] == State.Closed ? "@g" : "@K") + Symbols[d] + "@@";
        }

        static long score(final It it) {
            final long factor = 1L + it.y + 1000L * it.x;
            return factor * Microseconds[(int) it.value()];
        }
    }


    static final class Side {
        final boolean closed;
        final boolean connected;
        final It it;

        Side(final It it, final int link) {
            this.it = switch (link) { // FIXME simplify: this.it = it.clone().go(Directions[link]);
                case Up -> it.clone().go(Direction.Up);
                case Down -> it.clone().go(Direction.Down);
                case Left -> it.clone().go(Direction.Left);
                case Right -> it.clone().go(Direction.Right);
                default -> throw new IllegalArgumentException("Unsupported link " + Symbols[link]);
            };
            this.closed = this.it.isNot(State.Open);
            this.connected = (it.value() & link) > 0 && (this.it.value() & Opposite[link]) > 0;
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

        Tile removeLinkIfNotConnected(final int link) {
            return !side[link].connected ? set(it.value() & ~link) : this;
        }

        Tile forceLinkIfEnclosed(final int link1, final int link2) { // FIXME use Decomposed[] and just 1 input value
            return side[link1].connected && side[link1].closed && side[link2].connected && side[link2].closed ? set(link1 | link2) : this;
        }

        Tile set(final long link) {
            it.setSymbol(Symbols[(int) link]).setValue(link).setState(States[(int) link]);
            return this;
        }

        Tile onChange(final Consumer<Tile> consumer) {
            if (initialValue != it.value()) consumer.accept(this);
            return this;
        }
    }

    interface Example {
        String Initial = """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
                """;
        String Simple = """
                F-7
                |#|
                L-J
                """;
        String Complex = """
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
                """;
    }

    public static void main(String[] args) {
        new D09().solveUsingAnnotations();
    }
}
