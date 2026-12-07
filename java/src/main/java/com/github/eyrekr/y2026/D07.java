package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Arr;
import com.github.eyrekr.output.Out;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.function.Predicate.not;

public class D07 extends Aoc {

    final Arr<Instruction> instructions;
    final Set<String> existingLocations;

    D07(final String input) {
        Arr<Instruction> originalInstructions = Arr.ofLinesFromString(input).map(Instruction::fromLine),
                invertedFromInstructions = originalInstructions.flatMap(i -> switch (i) {
                    case At at -> Arr.empty();
                    case From from -> Arr.of(from.inverted());
                    case Between between -> Arr.empty();
                });
        instructions = originalInstructions.addLast(invertedFromInstructions);
        existingLocations = instructions.map(Instruction::name).toSet();
    }

    //10185,13797
    @Override
    public long star1() {
        final At shovel = find(Name.Shovel, new HashMap<>(), new HashSet<>());
        Out.print("%s %d,%d\n", shovel.name, shovel.x, shovel.y);
        return 0L;
    }

    @Override
    public long star2() {
        final At barrel = find(Name.BarrelOfQuantumUncertainty, new HashMap<>(), new HashSet<>());
        Out.print("%s %d,%d\n", barrel.name, barrel.x, barrel.y);
        return 0L;
    }

    At find(final String name, final Map<String, At> finalLocations, final Set<Instruction> seen) {
        Out.print("find(%s)\n", name);
        if (finalLocations.containsKey(name)) return finalLocations.get(name);
        final Arr<Instruction> candidates = instructions
                .where(instruction -> instruction.hasName(name))
                .where(not(seen::contains));
        candidates.print("\n", (instr, i, first, last) -> "           " + (i + 1) + ": " + instr);
        final Instruction candidate = firstAndOnly(candidates);
        seen.add(candidate);
        if (candidate instanceof final From from) seen.add(from.inverted());
        return evaluate(candidate, finalLocations, seen);
    }

    /*
    There can be more than one instruction for every location, for example
    1. CD is between FTH and PCH
    2. CD is +80,+71 from PVDV

    The points FTH & PCH might not even exist, but it serves as s placeholder.
    We cannot resolve CD using "CD is between FTH and PCH", but we can resolve it using "CD is +80,+71 from PVDV".

    Then, instruction like "X is between PCH and FTH" can be resolved not by resolving it directly,
    but by checking if there is another location with the same instruction: "CD is between FTH and PCH".
     */
    At evaluate(final Instruction instruction, final Map<String, At> finalLocations, final Set<Instruction> seen) {
        Out.print("evaluate(%s)\n", instruction);
        if (needsAlternative(instruction)) {
            Out.print(" - needs alternative\n");
            final Instruction alternative = findAlternative(instruction);
            Out.print(" - alternative: %s\n", alternative);
            seen.add(alternative);
            if (alternative instanceof final From from) seen.add(from.inverted());

            final At finalLocation = evaluate(alternative, finalLocations, seen);
            finalLocations.put(finalLocation.name(), finalLocation);
            return finalLocation;
        }

        final At finalLocation = switch (instruction) {
            case At at -> at;
            case From from -> {
                final At source = find(from.s, finalLocations, seen);
                yield new At(from.name, from.dx + source.x, from.dy + source.y);
            }
            case Between between -> {
                final At a = find(between.a, finalLocations, seen), b = find(between.b, finalLocations, seen);
                yield new At(between.name, (a.x + b.x) / 2, (a.y + b.y) / 2);
            }
        };
        finalLocations.put(finalLocation.name, finalLocation);
        return finalLocation;
    }

    boolean needsAlternative(final Instruction instruction) {
        return switch (instruction) {
            case At at -> false;
            case From from -> !existingLocations.contains(from.s);
            case Between between -> !existingLocations.contains(between.a) || !existingLocations.contains(between.b);
        };
    }

    Instruction findAlternative(final Instruction instruction) {
        Out.print("    -> findAlternative(%s)\n", instruction);
        final Arr<Instruction> aliases = instructions.where(instruction::sameAs).where(not(instruction::equals));
        aliases.print("\n", (instr, i, first, last) -> "           " + (i + 1) + ": " + instr);
        final Instruction alias = firstAndOnly(aliases);
        return firstAndOnly(instructions.where(alias::hasTheSameName).where(not(alias::equals)));
    }

    Instruction firstAndOnly(final Arr<Instruction> instructions) {
        if (instructions.length != 1) throw new IllegalArgumentException("Unambiguous or not found in " + instructions);
        return instructions.at(0);
    }

    sealed interface Instruction permits At, From, Between {
        String name();

        default boolean hasTheSameName(final Instruction that) {
            return that.name().equals(this.name());
        }

        default boolean hasName(final String name) {
            return this.name().equals(name);
        }

        boolean sameAs(Instruction instruction);

        static Instruction fromLine(final String line) {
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

    record At(String name, long x, long y) implements Instruction {
        @Override
        public boolean sameAs(final Instruction instruction) {
            return switch (instruction) {
                case At that -> x == that.x && y == that.y;
                case From from -> false;
                case Between between -> false;
            };
        }
    }

    record From(String name, long dx, long dy, String s) implements Instruction {
        @Override
        public boolean sameAs(final Instruction instruction) {
            return switch (instruction) {
                case At at -> false;
                case From that -> dx == that.dx && dy == that.dy && s.equals(that.s);
                case Between between -> false;
            };
        }

        From inverted() {
            return new From(s, -dx, -dy, name);
        }
    }

    record Between(String name, String a, String b) implements Instruction {
        @Override
        public boolean sameAs(final Instruction instruction) {
            return switch (instruction) {
                case At at -> false;
                case From from -> false;
                case Between that -> a.equals(that.a) && b.equals(that.b) || a.equals(that.b) && b.equals(that.a);
            };
        }
    }

    interface Name {
        String Shovel = "SHOVEL";
        String BarrelOfQuantumUncertainty = "X";
    }

}
