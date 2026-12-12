package com.github.eyrekr;

import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.output.Out;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdventOfCode<I, R> {

    private static final Pattern YearAndDay = Pattern.compile(".*y(\\d{4}).*D(\\d{1,2}).*");
    protected final String puzzleInput;

    protected AdventOfCode(final String puzzleInput) {
        this.puzzleInput = puzzleInput;
    }

    protected AdventOfCode() {
        this.puzzleInput = tryToLoadMainResource(getClass());
    }

    protected I parse(final String raw) {
        return null;
    }

    protected R part1(final I input) {
        return null;
    }

    protected R part2(final I input) {
        return null;
    }

    protected final void solveUsingAnnotations() {
        for (final Method method : getClass().getDeclaredMethods()) {
            final Example[] examples = method.getAnnotationsByType(Example.class);
            for (final Example example : examples) run(method, example.name(), example.data(), example.result());

            final Solution solution = method.getAnnotation(Solution.class);
            if (solution != null) run(method, "star", puzzleInput, solution.value());
        }
    }

    private void run(final Method method, final String id, final String data, final String expected) {
        try {
            final long t0 = System.nanoTime();
            final I input = parse(data);
            final String actual = String.valueOf(method.invoke(this, input));
            final long duration = System.nanoTime() - t0;
            if (expected.equals(actual)) Out.print(
                    "%s %-10s @G%s@@ in %s\n",
                    method.getName(),
                    id,
                    expected,
                    humanReadableDuration(duration));
            else Out.print(
                    "%s %-10s expected @G%s@@ but was @R%s@@ in %s\n",
                    method.getName(),
                    id,
                    expected,
                    actual,
                    humanReadableDuration(duration));
        } catch (final IllegalAccessException | InvocationTargetException e) {
            ExceptionUtils.rethrow(e); // sneaky throw hack
        }
    }

    private static String tryToLoadMainResource(final Class<?> tClass) {
        final Matcher matcher = YearAndDay.matcher(tClass.getName());
        if (!matcher.find()) return null;
        final String year = matcher.group(1), day = matcher.group(2);
        return Out.mainResource(String.format("%s/D%s.txt", year, day));
    }

    private static String humanReadableDuration(final long nanos) {
        if (nanos / 1_000 == 0) return nanos + "ns";
        if (nanos / 1_000_000 == 0) return (nanos / 1_000) + "µs";
        if (nanos / 1_000_000_000 == 0) return (nanos / 1_000_000) + "ms";
        return (nanos / 1_000_000_000) + "s";
    }
}
