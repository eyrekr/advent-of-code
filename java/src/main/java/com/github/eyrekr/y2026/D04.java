package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.immutable.Seq;

import java.util.Arrays;

public class D04 extends Aoc {

    static final char[] PatternNotFound = new char[]{};
    final Seq<char[]> barcodes;

    D04(final String input) {
        barcodes = Seq.ofLinesFromString(input).map(String::toCharArray);
    }

    @Override
    public long star1() {
        return barcodes.map(this::shortestPattern).toLongs(a -> a.length).sum();
    }

    char[] shortestPattern(final char[] barcode) {
        for (int i = 1; i <= barcode.length; i++) {
            final char[][] slices = slice(barcode, i);
            final char[] pattern = pattern(slices);
            if (pattern != PatternNotFound) return pattern;
        }
        throw new IllegalStateException("no pattern found for barcode " + String.valueOf(barcode));
    }

    char[][] slice(final char[] barcode, final int l) {
        final int n = barcode.length / l + (barcode.length % l == 0 ? 0 : 1);
        final char[][] slices = new char[n][l];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < l; j++)
                slices[i][j] = i * l + j < barcode.length ? barcode[i * l + j] : Symbol.Any;
        return slices;
    }

    char[] pattern(final char[][] slices) {
        final int l = slices[0].length;
        final char[] pattern = new char[l];
        Arrays.fill(pattern, Symbol.Any);

        for (final char[] slice : slices) {
            for (int i = 0; i < l; i++) {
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
