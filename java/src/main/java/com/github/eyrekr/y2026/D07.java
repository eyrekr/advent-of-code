package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Arr;
import com.github.eyrekr.math.Q;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.github.eyrekr.math.Algebra.gem;

public class D07 extends Aoc {

    final Arr<Location> instructions;


    D07(final String input) {
        instructions = Arr.ofLinesFromString(input).map(Location::fromLine);
    }

    @Override
    public String part1() {
        return find(Site.Shovel);
    }

    @Override
    public String part2() {
        return find(Site.BarrelOfQuantumUncertainty);
    }

    String find(final String site) {
        final Map<String, Integer> variables = new HashMap<>();

        // assign number to each site (variable)
        instructions.flatMap(instruction -> switch (instruction) {
                    case At location -> Arr.of(location.name);
                    case From location -> Arr.of(location.name, location.s);
                    case Between location -> Arr.of(location.name, location.a, location.b);
                })
                .unique()
                .sortedBy(String::compareTo)
                .each((name, i, first, last) -> variables.put(name, i));

        // create matrix and use Gauss-Jordan elimination to solve it
        final int n = variables.size(), m = instructions.length;
        final long[][] a = new long[m][n];
        final long[] bx = new long[m], by = new long[m];
        instructions.each((location, i, first, last) -> {
            switch (location) {
                case At at -> {
                    a[i][variables.get(at.name)] = +1;
                    bx[i] = at.x;
                    by[i] = at.y;
                }
                case From from -> {
                    a[i][variables.get(from.name)] = +1;
                    a[i][variables.get(from.s)] = -1;
                    bx[i] = from.dx;
                    by[i] = from.dy;
                }
                case Between between -> {
                    a[i][variables.get(between.name)] = -2;
                    a[i][variables.get(between.a)] = 1;
                    a[i][variables.get(between.b)] = 1;
                }
            }
        });

        // extract the output
        final int k = variables.get(site);
        final Q[] x = gem(a, bx), y = gem(a, by);
        return String.format("%s,%s", x[k], y[k]);
    }


    sealed interface Location permits At, From, Between {
        String name();

        static Location fromLine(final String line) {
            { // A is at 10606,13707
                final Matcher match = Pattern.compile("([A-Z]+) is at (\\d+),(\\d+)").matcher(line);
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
            throw new IllegalStateException("Unexpected input: " + line);
        }
    }

    record At(String name, long x, long y) implements Location {
    }

    record From(String name, long dx, long dy, String s) implements Location {
    }

    record Between(String name, String a, String b) implements Location {
    }

    interface Site {
        String Shovel = "SHOVEL";
        String BarrelOfQuantumUncertainty = "X";
    }

}
