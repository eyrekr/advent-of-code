package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Arr;
import com.github.eyrekr.math.GaussJordanElimination;
import com.github.eyrekr.math.M;
import com.github.eyrekr.math.Q;
import com.github.eyrekr.output.Out;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class D07 extends Aoc {

    final Arr<Instruction> instructions;
    final Map<String, Integer> variables = new HashMap<>();

    D07(final String input) {
        instructions = Arr.ofLinesFromString(input).map(Instruction::fromLine);
    }

    //10185,13797
    @Override
    public long star1() {
        return 0L;
    }

    @Override
    public long star2() {
        { // assign number to each name
            instructions.flatMap(instruction -> switch (instruction) {
                        case At location -> Arr.of(location.name);
                        case From location -> Arr.of(location.name, location.s);
                        case Between location -> Arr.of(location.name, location.a, location.b);
                    })
                    .unique()
                    .sortedBy(String::compareTo)
                    .each((name, i, first, last) -> variables.put(name, i));
        }
        { // create matrix and use Gauss-Jordan elimination to solve it
            final int n = variables.size(), m = instructions.length;
            final long[][] a = new long[m][n];
            final long[] x = new long[m], y = new long[m];
            instructions.each((instruction, i, first, last) -> {
                switch (instruction) {
                    case At at -> {
                        a[i][variables.get(at.name)] = +1;
                        x[i] = at.x;
                        y[i] = at.y;
                    }
                    case From from -> {
                        a[i][variables.get(from.name)] = +1;
                        a[i][variables.get(from.s)] = -1;
                        x[i] = from.dx;
                        y[i] = from.dy;
                    }
                    case Between between -> {
                        a[i][variables.get(between.name)] = -2;
                        a[i][variables.get(between.a)] = 1;
                        a[i][variables.get(between.b)] = 1;
                    }
                }
            });

            {
                final Q[][] solutionForX = GaussJordanElimination.solve(M.toRational(M.appendColumn(a, x)), n);
                int barrelX = variables.get(Name.BarrelOfQuantumUncertainty);
                int barrelY = 0;
                while (solutionForX[barrelY][barrelX].compareTo(Q.Zero) == 0) barrelY++;

                Out.print("x=%s\n", solutionForX[barrelY][n].div(solutionForX[barrelY][barrelX]));
            }

            {
                final Q[][] solutionForY = GaussJordanElimination.solve(M.toRational(M.appendColumn(a, y)), n);
                int barrelX = variables.get(Name.BarrelOfQuantumUncertainty);
                int barrelY = 0;
                while (solutionForY[barrelY][barrelX].compareTo(Q.Zero) == 0) barrelY++;

                Out.print("y=%s\n", solutionForY[barrelY][n].div(solutionForY[barrelY][barrelX]));
            }
        }


        return 0L;
    }


    sealed interface Instruction permits At, From, Between {
        String name();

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
    }

    record From(String name, long dx, long dy, String s) implements Instruction {
    }

    record Between(String name, String a, String b) implements Instruction {
    }

    interface Name {
        String Shovel = "SHOVEL";
        String BarrelOfQuantumUncertainty = "X";
    }

}
