package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.immutable.Seq;

import java.util.Arrays;

public class D04 extends Aoc {

    static final char[] PatternNotFound = new char[]{};
    final Seq<char[]> barcodes;

    D04(final String input) {
        barcodes = Seq.ofLinesFromString(input).map(String::toCharArray);
    }

    @Example(data = """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
            """,
            result = "16")
    @Solution("7956")
    @Override
    public long star1() {
        return barcodes.map(this::shortestPattern).toLongs(pattern -> pattern.length).sum();
    }

    @Example(data = "rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r", result = "16")
    @Solution("1768")
    @Override
    public long star2() {
        final char[] barcode = barcodes.reduce(new StringBuilder(), StringBuilder::append).toString().toCharArray();
        return shortestPattern(barcode).length;
    }

    char[] shortestPattern(final char[] barcode) {
        for (int sliceLength = 1; sliceLength <= barcode.length; sliceLength++) {
            final char[][] slices = slice(barcode, sliceLength);
            final char[] pattern = pattern(slices);
            if (pattern != PatternNotFound) return pattern;
        }
        return barcode;
    }

    char[][] slice(final char[] barcode, final int sliceLength) {
        final int n = barcode.length / sliceLength + (barcode.length % sliceLength == 0 ? 0 : 1);
        final char[][] slices = new char[n][sliceLength];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < sliceLength; j++)
                slices[i][j] = i * sliceLength + j < barcode.length ? barcode[i * sliceLength + j] : Symbol.Any;
        return slices;
    }

    char[] pattern(final char[][] slices) {
        final int sliceLength = slices[0].length;
        final char[] pattern = new char[sliceLength];
        Arrays.fill(pattern, Symbol.Any);

        for (final char[] slice : slices) {
            for (int i = 0; i < sliceLength; i++) {
                if (slice[i] == pattern[i]) ;
                else if (slice[i] == Symbol.Any) ;
                else if (pattern[i] == Symbol.Any) pattern[i] = slice[i];
                else return PatternNotFound;
            }
        }

        return pattern;
    }

    interface Symbol {
        char Any = '?';
    }

}
