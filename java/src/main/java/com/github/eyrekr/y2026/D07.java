package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.output.Out;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class D07 extends Aoc {

    final Map<String, Location> locations;

    D07(final String input) {
        locations = Arr.ofLinesFromString(input).map(Location::fromLine).toMap(Location::name);
    }

    //10185,13797
    @Override
    public long star1() {
        final At shovel = find(Name.Shovel);
        Out.print("%s %d,%d\n", shovel.name, shovel.x, shovel.y);
        return 0L;
    }

    @Override
    public long star2() {
        final At barrel = find(Name.BarrelOfQuantumUncertainty);
        Out.print("%s %d,%d\n", barrel.name, barrel.x, barrel.y);
        return 0L;
    }

    At find(final String name) {
        return switch (locations.get(name)) {
            case At at -> at;
            case From from -> {
                final At a = find(from.a);
                final At location = new At(name, a.x + from.dx, a.y + from.dy);
                locations.put(name, location);
                //Out.print("%-10s %d,%d\n", location.name, location.x, location.y);
                yield location;
            }
            case Between between -> {
                final At a = find(between.a());
                final At b = find(between.b());
                final At location = new At(name, (a.x + b.x) / 2, (a.y + b.y) / 2);
                locations.put(name, location);
                //Out.print("%-10s %d,%d\n", location.name, location.x, location.y);
                yield location;
            }
            case null -> throw new IllegalStateException("Cannot find " + name);
        };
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

    record From(String name, long dx, long dy, String a) implements Location {
    }

    record Between(String name, String a, String b) implements Location {
    }

    interface Name {
        String Shovel = "SHOVEL";
        String BarrelOfQuantumUncertainty = "X";
    }

}
