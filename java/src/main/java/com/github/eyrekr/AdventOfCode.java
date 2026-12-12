package com.github.eyrekr;

import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.output.Out;
import com.google.common.base.Suppliers;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.Comparator.comparing;
import static org.apache.commons.lang3.StringUtils.firstNonBlank;

public interface AdventOfCode {

    default void solveUsingAnnotations() {
        final Supplier<String> puzzleInput = Suppliers.memoize(() -> tryToLoadMainResource(getClass()));
        final Method[] methods = this.getClass().getMethods();
        Arrays.sort(methods, comparing(Method::getName));
        for (final Method method : methods)
            for (final Puzzle puzzle : method.getAnnotationsByType(Puzzle.class))
                run(method, firstNonBlank(puzzle.name(), method.getName()), firstNonBlank(puzzle.data(), puzzleInput.get()), puzzle.expected());
    }

    private void run(final Method method, final String description, final String input, final String expectedOutput) {
        try {
            Out.print("%s\n", description);

            final long t0 = System.nanoTime();
            final String actual = String.valueOf(method.invoke(this, input));
            final String duration = humanReadableDuration(System.nanoTime() - t0);

            if (expectedOutput.equals(actual)) Out.print("@G%s@@ in %s\n", actual, duration);
            else Out.print("@R%s@@ (expected @C%s@@) in %s\n", actual, expectedOutput, duration);
        } catch (final IllegalAccessException | InvocationTargetException e) {
            ExceptionUtils.rethrow(e); // sneaky throw hack
        }
    }

    private static String tryToLoadMainResource(final Class<?> tClass) {
        final Matcher matcher = Pattern.compile(".*y(\\d{4}).*D(\\d{1,2}).*").matcher(tClass.getName());
        if (!matcher.find()) return null;
        final String year = matcher.group(1), day = matcher.group(2);
        try {
            return Out.mainResource(String.format("%s/D%s.txt", year, day));
        } catch (final Exception e) {
            Out.print("src/main/resources/%s/D%s.txt @mdoes not exist!@@\n");
            return null;
        }
    }

    private static String humanReadableDuration(final long nanos) {
        if (nanos / 1_000 == 0) return nanos + "ns";
        if (nanos / 1_000_000 == 0) return (nanos / 1_000) + "µs";
        if (nanos / 1_000_000_000 == 0) return (nanos / 1_000_000) + "ms";
        return (nanos / 1_000_000_000) + "s";
    }
}
