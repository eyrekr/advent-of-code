package com.github.eyrekr.y2026;

import com.github.eyrekr.Aoc;
import com.github.eyrekr.mutable.EGrid;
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

    long countSquares(final EGrid.It a) {
        long squares = 0;

        EGrid.It b = a.duplicate().setDirection(Direction.Right).go();
        while (b.inside()) {
            while (b.isNot(Symbol.Tree) && b.inside()) b.go();

            int steps = a.manhattanDistanceTo(b);
            final EGrid.It a2 = a.duplicate().setDirection(Direction.Down).go(steps);
            final EGrid.It b2 = b.duplicate().setDirection(Direction.Down).go(steps);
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

    long countRotatedSquares(final EGrid.It a) {
        long squares = 0;
    }

    interface Symbol {
        char Tree = '#';
    }

    record Square(int x1, int y1, int x2, int y2) {
        static Square of(final EGrid.It a, final EGrid.It b) {
            return new Square(a.x, a.y, b.x, b.y);
        }

        boolean isSquare() {

        }
    }
}
