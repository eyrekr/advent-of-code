package com.github.eyrekr;

import com.github.eyrekr.output.Out;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class AocTest {

    public final String year;
    public final String day;
    public final String input;

    private Constructor constructor = Constructor.Undefined;
    private final Star star1 = new Star();
    private final Star star2 = new Star();

    protected AocTest() {
        final var pattern = Pattern.compile("y(\\d{4})\\.D(\\d{2})");
        final var matcher = pattern.matcher(getClass().getName());
        if (matcher.find()) {
            year = matcher.group(1);
            day = matcher.group(2);
            input = Out.testResource(String.format("%s/D%s.txt", year, day));
        } else throw new IllegalStateException(getClass().getName());
    }

    protected AocTest constructor(final Constructor constructor) {
        this.constructor = constructor;
        return this;
    }

    protected AocTest sample(final String sampleForBothStars) {
        star1.sample = sampleForBothStars;
        star2.sample = sampleForBothStars;
        return this;
    }

    protected AocTest star1(final String sample, final long sampleAnswer, final long answer) {
        return star1(sample, String.valueOf(sampleAnswer), String.valueOf(answer));
    }

    protected AocTest star1(final long sampleAnswer, final long answer) {
        return star1(String.valueOf(sampleAnswer), String.valueOf(answer));
    }

    protected AocTest star1(final String sample, final String sampleAnswer, final String answer) {
        star1.sample = sample;
        return star1(sampleAnswer, answer);
    }

    protected AocTest star1(final String sampleAnswer, final String answer) {
        star1.sampleAnswer = sampleAnswer;
        star1.answer = answer;
        return this;
    }

    protected AocTest star2(final String sample, final long sampleAnswer, final long answer) {
        return star2(sample, String.valueOf(sampleAnswer), String.valueOf(answer));
    }

    protected AocTest star2(final long sampleAnswer, final long answer) {
        return star2(String.valueOf(sampleAnswer), String.valueOf(answer));
    }

    protected AocTest star2(final String sample, final String sampleAnswer, final String answer) {
        star2.sample = sample;
        return star2(sampleAnswer, answer);
    }

    protected AocTest star2(final String sampleAnswer, final String answer) {
        star2.sampleAnswer = sampleAnswer;
        star2.answer = answer;
        return this;
    }

    @Test
    @Order(1)
    void star1() {
        assumeTrue(constructor != Constructor.Undefined, "no explicit constructor - see @Example/@Solution");
        final String sampleAnswer = StringUtils.isNotBlank(star1.sample)
                ? constructor.aoc(star1.sample).part1()
                : star1.sampleAnswer;

        final long t0 = System.nanoTime();
        final String answer = constructor.aoc(input).part1();
        report(star1, sampleAnswer, answer, System.nanoTime() - t0);

        assertThat(sampleAnswer).as("star 1 - sample").isEqualTo(star1.sampleAnswer);
        assertThat(answer).as("star 1").isEqualTo(star1.answer);
    }

    @Test
    @Order(2)
    void star2() {
        assumeTrue(constructor != Constructor.Undefined, "no explicit constructor - see @Example/@Solution");
        final String sampleAnswer = StringUtils.isNotBlank(star2.sample)
                ? constructor.aoc(star2.sample).part2()
                : star2.sampleAnswer;

        final long t0 = System.nanoTime();
        final String answer = constructor.aoc(input).part2();
        report(star2, sampleAnswer, answer, System.nanoTime() - t0);

        assertThat(sampleAnswer).as("star 2 - sample").isEqualTo(star2.sampleAnswer);
        assertThat(answer).as("star 2").isEqualTo(star2.answer);
    }

    private void report(final Star star, final String sampleAnswer, final String answer, final long duration) {
        final boolean sampleAnswerCorrect = star.sampleAnswer.equals(sampleAnswer);
        final boolean answerCorrect = star.answer.equals(answer);
        Out.print(
                "%-3s  %s%s  %s%16s  %s%16s  @c%8s@@\n",
                day,
                sampleAnswerCorrect && answerCorrect ? "@Y" : "@K",
                star == star1 ? "x " : "xx",
                sampleAnswerCorrect ? "@G" : "@R",
                sampleAnswer,
                answerCorrect ? "@G" : "@R",
                answer,
                format(duration));
    }


    private static String format(final long nanos) {
        if (nanos / 1_000 == 0) return nanos + "ns";
        if (nanos / 1_000_000 == 0) return (nanos / 1_000) + "µs";
        if (nanos / 1_000_000_000 == 0) return (nanos / 1_000_000) + "ms";
        return (nanos / 1_000_000_000) + "s";
    }

    private static class Star {
        String sample = "";
        String sampleAnswer = "-1";
        String answer = "-1";
    }
}
