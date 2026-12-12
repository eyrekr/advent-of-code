package com.github.eyrekr.y2026;

import com.github.eyrekr.AdventOfCode;
import com.github.eyrekr.annotation.Puzzle;
import com.github.eyrekr.mutable.Arr;
import com.github.eyrekr.mutable.EGrid;
import com.github.eyrekr.mutable.EGrid.It;

public class D03 implements AdventOfCode {

    @Puzzle(name = "part 1 - example",
            data = """
                    .##..
                    .##.#
                    .....
                    #.##.
                    ..##.
                    """,
            expected = "2")
    @Puzzle(expected = "380")
    public long star1(final String input) {
        final Solution solution = Solution.from(input);
        return solution.trees.prodUpperTriangleWith(solution.trees, solution::isSquare).count(true);
    }

    @Puzzle(name = "part 2 - example",
            data = """
                    ..#....
                    ....#..
                    .#....#
                    ...#...
                    #....#.
                    ..#....
                    ....#..
                    """,
            expected = "6")
    @Puzzle(expected = "1980")
    public long star2(final String input) {
        final Solution solution = Solution.from(input);

        // divide by 2, because we get the same square ABCD for edges AB and AD :facepalm:
        return solution.trees.prodUpperTriangleWith(solution.trees, solution::isRotatedSquare).count(true) / 2;
    }

    record Solution(EGrid grid, Arr<It> trees) {
        static Solution from(final String input) {
            final EGrid grid = EGrid.fromString(input);
            final Arr<It> trees = grid.where(Symbol.Tree).collect();
            return new Solution(grid, trees);
        }

        boolean isSquare(final It a, final It b) {
            final int size = b.x - a.x;
            return size > 0 // remove degenerate squares
                    && a.y == b.y // the edge is horizontal
                    && grid.it(a.x, a.y + size).is(Symbol.Tree)
                    && grid.it(b.x, b.y + size).is(Symbol.Tree);
        }

        boolean isRotatedSquare(final It a, final It b) {
            final int vx = b.x - a.x, vy = b.y - a.y;
            return grid.it(a.x - vy, a.y + vx).is(Symbol.Tree)
                    && grid.it(b.x - vy, b.y + vx).is(Symbol.Tree);
        }
    }

    interface Symbol {
        char Tree = '#';
    }

    public static void main(String[] args) {
        new D03().solveUsingAnnotations();
    }
}
