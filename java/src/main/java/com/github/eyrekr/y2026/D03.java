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
        return a.x < c.x && c.x - a.x == c.y - a.y && grid.it(a.x, c.y).is(Symbol.Tree) && grid.it(c.x, a.y).is(Symbol.Tree);
    }

    @Override
    public long star2() {
        return trees.prodUpperTriangleWith(trees, this::isRotatedSquare).countWhere(BooleanUtils::isTrue);
    }

    boolean isRotatedSquare(final It a, final It c) {
        if ((a.x + c.x) % 2 == 1 || (a.y + c.y) % 2 == 1) return false;
        final int sx = (a.x + c.x) / 2, sy = (a.y + c.y) / 2, vx = a.x - sx, vy = a.y - sy;
        return grid.it(sx - vy, sy + vx).is(Symbol.Tree) && grid.it(sx + vy, sy - vx).is(Symbol.Tree);
    }

    interface Symbol {
        char Tree = '#';
    }
}
