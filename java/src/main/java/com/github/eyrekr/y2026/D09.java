package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;
import com.github.eyrekr.mutable.State;
import com.github.eyrekr.raster.Direction;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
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
        return Mainboard.from(input).repair().print().score();
    }

    @Puzzle(name = "part 2 - initial", data = Example.Initial, expected = "662985")
    @Puzzle(name = "part 2 - complex", data = Example.Complex, expected = "2663193")
    public long part2(final String input) {
        return 0;
    }

    record Mainboard(EGrid grid) {

        static Mainboard from(final String input) {
            final EGrid grid = EGrid.fromString(input);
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
            return new Mainboard(grid);
        }

        Mainboard repair() {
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

        Mainboard preventPrematureCircuitClose() {
            final int[][] circuit = circuits();
            @FunctionalInterface
            interface EndsOfTheSameCircuit {
                int circuit(Tile a, Tile b, int link);
            }
            final EndsOfTheSameCircuit endsOfTheSameCircuit = (a,b,link) -> {
                if(a.it.is(State.Open) && b.it.is(State.Open))
                    for(final int l : Decomposed[link])
                        if(a.side[l].connected
                                && a.side[l].closed
                                && b.side[l].connected
                                && b.side[l].closed
                        && )

            };
            grid.where(State.Open).each(it -> {
                if (it.is(State.Closed)) return;
                final Tile a = new Tile(it);
                if(a.side[Right].connected && !a.side[Right].closed){
                    final Tile b = new Tile(a.side[Right].it);
                    if(a.side[Up].connected && a.side[Up].closed && b.side[Up].connected && b.side[Up].closed && ){

                    }
                }

            });
            return this;
        }

        int[][] circuits() {
            final AtomicInteger count = new AtomicInteger();
            final int[][] circuit = new int[grid.m][grid.n];
            final BiConsumer<It, Integer> trace = (it, link) -> {
                int l = link;
                while (it.is(State.Closed)) {
                    circuit[it.x][it.y] = count.get();
                    it.setDirection(Directions[l]).go();
                    l = (int) it.value() & ~Opposite[l];
                }
            };

            grid.where(State.Closed).each(it -> {
                if (circuit[it.x][it.y] > 0) return;
                count.incrementAndGet();
                final int[] link = Decomposed[(int) it.value()];
                trace.accept(it.clone(), link[0]);
                trace.accept(it.clone(), link[1]);
            });

            return circuit;
        }

        Mainboard print() {
            grid.print(Mainboard::format);
            return this;
        }

        long score() {
            return grid.all().reduce(0L, (microseconds, it) -> microseconds + score(it));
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

    @Deprecated
    static class Circuits {
        final AtomicInteger count = new AtomicInteger();
        final int[][] circuit;

        Circuits(final EGrid grid) {
            circuit = new int[grid.m][grid.n];
            final Arr<It> unfinished = grid.where(State.Closed).collect();
            unfinished.whileNotEmpty(it -> {
                if (circuit[it.x][it.y] > 0) return;
                count.incrementAndGet();
                final int[] link = Decomposed[(int) it.value()];
                traceCircuit(it.clone(), link[0]);
                traceCircuit(it.clone(), link[1]);
            });
        }

        void traceCircuit(final It it, final int link) {
            int l = link;
            while (it.is(State.Closed)) {
                circuit[it.x][it.y] = count.get();
                it.setDirection(Directions[l]).go();
                l = (int) it.value() & ~Opposite[l];
            }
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
