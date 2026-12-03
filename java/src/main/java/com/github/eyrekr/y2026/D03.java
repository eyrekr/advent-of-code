package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;
import org.apache.commons.lang3.BooleanUtils;

public class D03 extends Aoc {

    final EGrid grid;
    final Arr<It> trees;

    D03(final String input) {
        grid = EGrid.fromString(input);
        trees = grid.where(Symbol.Tree).collect();
    }

    @Override
    public long star1() {
        return trees.prodUpperTriangleWith(trees, this::isSquare).countWhere(BooleanUtils::isTrue);
    }

    boolean isSquare(final It a, final It c) {
        return a.x < c.x // remove degenerate squares
                && c.x - a.x == c.y - a.y // make sure they are squares (edges have the same length)
                && grid.it(a.x, c.y).is(Symbol.Tree)
                && grid.it(c.x, a.y).is(Symbol.Tree);
    }

    @Override
    public long star2() {
        return trees.prodUpperTriangleWith(trees, this::isRotatedSquare).countWhere(BooleanUtils::isTrue) / 2;
    }

    boolean isRotatedSquare(final It a, final It c) {
        final int vx = c.x - a.x, vy = c.y - a.y;
        // if only one of them is mid-point, the math does not work, but if both or none are, it fits
        // e.g. (0,0)->(1,1)
        if (vx % 2 != 0 ^ vy % 2 != 0) return false;
        return grid.it((a.x + c.x - vy) / 2, (a.y + c.y + vx) / 2).is(Symbol.Tree)
                && grid.it((a.x + c.x + vy) / 2, (a.y + c.y - vx) / 2).is(Symbol.Tree);
    }

    interface Symbol {
        char Tree = '#';
    }
}
