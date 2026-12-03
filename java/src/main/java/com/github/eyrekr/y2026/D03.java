package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;
import com.github.eyrekr.mutable.State;
import com.github.eyrekr.output.Out;
import com.github.eyrekr.raster.Direction;

public class D03 extends Aoc {

    final EGrid grid;

    D03(final String input) {
        grid = EGrid.fromString(input);
    }

    @Override
    public long star1() {
        final long result = grid.where(Symbol.Tree).sum(this::countSquares);
        grid.print(it -> {
            if (it.is(Symbol.Tree)) {
                if (it.is(State.Open)) return "@r#@@";
                else return "#";
            } else return ".";
        });
        return result;
    }

    long countSquares(final It a) {
        long squares = 0;

        It b = a.duplicate().setDirection(Direction.Right).go();
        while (b.inside()) {
            while (b.isNot(Symbol.Tree) && b.inside()) b.go();

            int steps = a.manhattanDistanceTo(b);
            final It a2 = a.duplicate().setDirection(Direction.Down).go(steps);
            final It b2 = b.duplicate().setDirection(Direction.Down).go(steps);
            if (a2.is(Symbol.Tree) && a2.inside() && b2.is(Symbol.Tree) && b2.inside()) {
                squares++;
                a.setState(State.Open);
                a2.setState(State.Open);
                b.setState(State.Open);
                b2.setState(State.Open);
            }

            b.go();
        }

        return squares;
    }

    @Override
    public long star2() {
        final Arr<It> trees = grid.where(Symbol.Tree).collect();
        return trees.prodUpperTriangleWith(trees, this::isSquare).countWhere(x -> x);
    }

    boolean isSquare(final It a, final It c) {
        if ((a.x + c.x) % 2 == 1 || (a.y + c.y) % 2 == 1) return false;
        final int sx = (a.x + c.x) / 2, sy = (a.y + c.y) / 2, vx = a.x - sx, vy = a.y - sy;
        return grid.it(sx - vy, sy + vx).is(Symbol.Tree) && grid.it(sx + vy, sy - vx).is(Symbol.Tree);
    }

    interface Symbol {
        char Tree = '#';
    }
}
