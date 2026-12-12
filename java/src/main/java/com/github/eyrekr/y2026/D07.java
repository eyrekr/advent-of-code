package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.immutable.Arr;
import com.github.eyrekr.math.Q;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.github.eyrekr.math.Algebra.gem;

/**
 * The insight is to treat the whole input as a <b>set of linear equations</b> and not as a graph.
 * Treating it as a graph requires adding "implicit edges".
 * For example, {@code B is +17,-161 from A} also means that {@code A is -17,+161 from B}.
 * More edges have to be added for rules of type {@code D is between E and B}.
 * The amount of edges quickly becomes overwhelming for any search.
 * <p>
 * Treating the problem as set of linear equations gives us these relationships for free.
 * Rewriting {@code B is +17,-161 from A} to equation {@code B - A = (17,-161)} expresses both edges.
 * <p>
 * The solution is to rewrite all locations to equations using these rules:
 * <ol>
 *     <li>{@code A is at 10606,13707} -> {@code A = (10606,13707)}</li>
 *     <li>{@code B is +17,-161 from A} -> {@code A - B = (17,-161)}</li>
 *     <li>{@code D is between E and B} -> {@code E + B - 2D = (0,0)}</li>
 * </ol>
 * Solving the sparse matrix with Gauss-Jordan elimination method is fast.
 */
public class D07 implements AdventOfCode {

    @Puzzle(name = "part 1 - example",
            data = """
                    A is at 10606,13707
                    B is +17,-161 from A
                    C is -91,+60 from D
                    E is at 10379,13888
                    G is +0,-0 from H
                    SHOVEL is between F and C
                    F is at 9960,13817
                    D is between E and B
                    """,
            expected = "10185,13797")
    @Puzzle(expected = "15286,14726")
    public String part1(final String input) {
        final Arr<Location> locations = Arr.ofLinesFromString(input).map(Location::fromLine);
        return find(locations, "SHOVEL");
    }

    @Puzzle(expected = "11719,14667")
    public String part2(final String input) {
        final Arr<Location> locations = Arr.ofLinesFromString(input).map(Location::fromLine);
        return find(locations, "X");
    }

    String find(final Arr<Location> locations, final String site) {
        // assign a number to each location name (variable)
        final Map<String, Integer> v = new HashMap<>();
        locations.flatMap(Location::allInvolvedNames).unique().sortedBy(String::compareTo).each((name, i, first, last) -> v.put(name, i));

        // convert to set of linear equations
        final int n = v.size(), m = locations.length;
        final long[][] a = new long[m][n];
        final long[] bx = new long[m], by = new long[m];
        locations.each((location, i, first, last) -> {
            switch (location) {
                case At l -> { // name = (x,y)
                    a[i][v.get(l.name)] = +1;
                    bx[i] = l.x;
                    by[i] = l.y;
                }
                case From l -> { // source + (dx,dy) = name  ->  name - source = (dx,dy)
                    a[i][v.get(l.name)] = +1;
                    a[i][v.get(l.source)] = -1;
                    bx[i] = l.dx;
                    by[i] = l.dy;
                }
                case Between l -> { // (a + b)/2 = name  ->  a + b - 2×name = (0,0)
                    a[i][v.get(l.name)] = -2;
                    a[i][v.get(l.a)] = 1;
                    a[i][v.get(l.b)] = 1;
                }
            }
        });

        // solve + extract the output
        final Q[] x = gem(a, bx), y = gem(a, by);
        final int k = v.get(site);
        return String.format("%s,%s", x[k], y[k]);
    }

    sealed interface Location permits At, From, Between {
        String name();

        default Arr<String> allInvolvedNames() {
            return switch (this) {
                case At location -> Arr.of(location.name);
                case From location -> Arr.of(location.name, location.source);
                case Between location -> Arr.of(location.name, location.a, location.b);
            };
        }

        static Location fromLine(final String line) {
            { // A is at 10606,13707
                final Matcher match = Pattern.compile("([A-Z]+) is at ([+-]?\\d+),([+-]?\\d+)").matcher(line);
                if (match.matches()) return new At(
                        match.group(1),
                        Long.parseLong(match.group(2)),
                        Long.parseLong(match.group(3)));
            }
            { // B is +17,-161 from A
                final Matcher match = Pattern.compile("([A-Z]+) is ([+-]?\\d+),([+-]?\\d+) from ([A-Z]+)").matcher(line);
                if (match.matches()) return new From(
                        match.group(1),
                        Long.parseLong(match.group(2)),
                        Long.parseLong(match.group(3)),
                        match.group(4));
            }
            { // D is between E and B
                final Matcher match = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)").matcher(line);
                if (match.matches()) return new Between(
                        match.group(1),
                        match.group(2),
                        match.group(3));
            }
            throw new IllegalStateException("unexpected input: " + line);
        }
    }

    record At(String name, long x, long y) implements Location {
    }

    record From(String name, long dx, long dy, String source) implements Location {
    }

    record Between(String name, String a, String b) implements Location {
    }

    public static void main(String[] args) {
        new D07().solveUsingAnnotations();
    }
}
