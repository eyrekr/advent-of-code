package com.github.eyrekr;

import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.output.Out;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.github.eyrekr.common.Just.firstNonBlank;
import static java.util.Comparator.comparing;

public class AdventOfCode<I> {

    private static final Pattern YearAndDay = Pattern.compile(".*y(\\d{4}).*D(\\d{1,2}).*");
    public final String puzzleInput;

    public AdventOfCode(final String puzzleInput) {
        this.puzzleInput = puzzleInput;
    }

    public AdventOfCode() {
        this.puzzleInput = tryToLoadMainResource(getClass());
    }

    public I parse(final String raw) {
        return null;
    }

    public final void solveUsingAnnotations() {
        final Method[] methods = this.getClass().getMethods();
        Arrays.sort(methods, comparing(Method::getName));
        for (final Method method : methods)
            for (final Puzzle puzzle : method.getAnnotationsByType(Puzzle.class))
                run(method, firstNonBlank(puzzle.name(), method.getName()), firstNonBlank(puzzle.data(), puzzleInput), puzzle.expected());
    }

    private void run(final Method method, final String name, final String data, final String expected) {
        try {
            Out.print("%s\n", name);

            final long t0 = System.nanoTime();
            final I input = parse(data);
            final String actual = String.valueOf(method.invoke(this, input));
            final long duration = System.nanoTime() - t0;

            if (expected.equals(actual)) Out.print("@G%s@@ in %s\n", actual, humanReadableDuration(duration));
            else Out.print(
                    "@R%s@@ (expected @C%s@@) in %s\n",
                    actual,
                    expected,
                    humanReadableDuration(duration));
        } catch (final IllegalAccessException | InvocationTargetException e) {
            ExceptionUtils.rethrow(e); // sneaky throw hack
        }
    }

    private static String tryToLoadMainResource(final Class<?> tClass) {
        final Matcher matcher = YearAndDay.matcher(tClass.getName());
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
