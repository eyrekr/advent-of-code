package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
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

    @Override
    public long star1() {
        return trees.prodUpperTriangleWith(trees, this::isSquare).count(true);
    }

    boolean isSquare(final It a, final It c) {
        return a.x < c.x // remove degenerate squares
                && c.x - a.x == c.y - a.y // make sure they are squares (edges have the same length)
                && grid.it(a.x, c.y).is(Symbol.Tree)
                && grid.it(c.x, a.y).is(Symbol.Tree);
    }

    @Override
    public long star2() {
        // divide by 2, because we get the same square ABCD for upper edge AB and BC :facepalm:
        return trees.prodUpperTriangleWith(trees, this::isRotatedSquare).count(true) / 2;
    }

    boolean isRotatedSquare(final It a, final It b) {
        final int vx = b.x - a.x, vy = b.y - a.y;
        if (vx == 0 && vy == 0) return false; // remove degenerate squares
        return grid.it(a.x - vy, a.y + vx).is(Symbol.Tree)
                && grid.it(b.x - vy, b.y + vx).is(Symbol.Tree);
    }

    interface Symbol {
        char Tree = '#';
    }
}
