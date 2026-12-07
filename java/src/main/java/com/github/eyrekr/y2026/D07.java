package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.output.Out;

import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.function.Predicate.not;

public class D07 extends Aoc {

    final Arr<Location> locations;

    D07(final String input) {
        locations = Arr.ofLinesFromString(input).map(Location::fromLine);
    }

    //10185,13797
    @Override
    public long star1() {
        find(Name.Shovel);
        return 0L;
    }

    @Override
    public long star2() {
        find(Name.BarrelOfQuantumUncertainty);
        return 0L;
    }

    void find(final String name) {
        final Map<String, Location> index = locations.toMap(Location::name);

        final Arr<Location> nonFinalLocations = locations.copy().where(not(Location::isFinal));
        while (nonFinalLocations.isNotEmpty() && !(index.get(name) instanceof At)) {
            nonFinalLocations.where(location -> {
                final At at = location.tryToFinalize(index::get);
                if (at == null) return true;
                index.put(at.name, at);
                Out.print("%-10s %d,%d\n", at.name, at.x, at.y);
                return false;
            });
        }
    }

    sealed interface Location permits At, From, Between {
        String name();

        default At tryToFinalize(final Function<String, Location> index) {
            return null;
        }

        default boolean isFinal() {
            return switch (this) {
                case At at -> true;
                case From from -> false;
                case Between between -> false;
            };
        }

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

    record From(String name, long dx, long dy, String from) implements Location {
        @Override
        public At tryToFinalize(final Function<String, Location> index) {
            return index.apply(from) instanceof final At at
                    ? new At(name, at.x + dx, at.y + dy)
                    : null;
        }
    }

    record Between(String name, String a, String b) implements Location {
        @Override
        public At tryToFinalize(final Function<String, Location> index) {
            return index.apply(a) instanceof final At a && index.apply(b) instanceof final At b
                    ? new At(name, (a.x + b.x) / 2, (a.y + b.y) / 2)
                    : null;
        }
    }

    interface Name {
        String Shovel = "SHOVEL";
        String BarrelOfQuantumUncertainty = "X";
    }

}
