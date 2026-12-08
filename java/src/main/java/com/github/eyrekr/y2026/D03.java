package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.annotation.Example;
import com.github.eyrekr.annotation.Solution;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;

public class D03 extends Aoc {

    final EGrid grid;
    final Arr<It> trees;

    D03(final String input) {
        grid = EGrid.fromString(input);
        trees = grid.where(Symbol.Tree).collect();
    }

    @Example(data = """
            .##..
            .##.#
            .....
            #.##.
            ..##.
            """,
            result = "2")
    @Solution("380")
    @Override
    public long star1() {
        return trees.prodUpperTriangleWith(trees, this::isSquare).count(true);
    }

    boolean isSquare(final It a, final It b) {
        final int size = b.x - a.x;
        return size > 0 // remove degenerate squares
                && a.y == b.y // the edge is horizontal
                && grid.it(a.x, a.y + size).is(Symbol.Tree)
                && grid.it(b.x, b.y + size).is(Symbol.Tree);
    }

    @Example(data = """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
            """,
            result = "6")
    @Solution("1980")
    @Override
    public long star2() {
        // divide by 2, because we get the same square ABCD for edges AB and AD :facepalm:
        return trees.prodUpperTriangleWith(trees, this::isRotatedSquare).count(true) / 2;
    }

    boolean isRotatedSquare(final It a, final It b) {
        final int vx = b.x - a.x, vy = b.y - a.y;
        return grid.it(a.x - vy, a.y + vx).is(Symbol.Tree)
                && grid.it(b.x - vy, b.y + vx).is(Symbol.Tree);
    }

    interface Symbol {
        char Tree = '#';
    }
}
