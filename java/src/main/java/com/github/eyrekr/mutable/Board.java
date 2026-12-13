package com.github.eyrekr.mutable;

import com.github.eyrekr.mutable.Board.It;
import org.apache.commons.lang3.StringUtils;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

@SuppressWarnings("unchecked")
public final class Board<IT extends It> implements Container<IT> {

    public static final char Void = '\0';
    public static final int None = 0, Up = 1, Down = 2, Right = 4, Left = 8;
    public static final int[] Opposite = new int[]{
            None,
            Down,
            Up,
            Up | Down,
            Left,
            Down | Left,
            Up | Left,
            Up | Down | Left,
            Right,
            Down | Right,
            Up | Right,
            Up | Down | Right,
            Right | Left,
            Down | Right | Left,
            Up | Right | Left,
            Up | Down | Right | Left
    };
    public static final int[] RotateClockwise = new int[]{
            None,
            Right,
            Left,
            Left | Right,
            Down,
            Down | Right,
            Down | Left,
            Right | Left | Down,
            Up,
            Right | Up,
            Left | Up,
            Right | Left | Up,
            Up | Down,
            Right | Down | Up,
            Left | Down | Up,
            Up | Down | Right | Left
    };
    static final int[][] Decomposed = new int[][]{
            {},
            {Up},
            {Down},
            {Up, Down},
            {Right},
            {Up, Right},
            {Down, Right},
            {Up, Down, Right},
            {Left},
            {Up, Left},
            {Down, Left},
            {Up, Down, Left},
            {Right, Left},
            {Up, Right, Left},
            {Down, Right, Left},
            {Up, Down, Right, Left}
    };
    static final char[] Symbols = new char[]{'×', '╵', '╷', '│', '╶', '└', '┌', '├', '╴', '┘', '┐', '┤', '─', '┴', '┬', '┼'};

    public final int rows;
    public final int cols;
    public final int size;
    public final char[] symbol;
    public final long[] value;
    public final int[] color;
    public final int[] component;
    public final int[] link;
    public final State[] state;

    private Board(final int rows, final int cols) {
        this.rows = rows;
        this.cols = cols;
        this.size = rows * cols;
        this.symbol = new char[size];
        this.value = new long[size];
        this.color = new int[size];
        this.component = new int[size];
        this.link = new int[size];
        this.state = new State[size];

        reset();
    }

    public Board<IT> reset() {
        for (int i = 0; i < size; i++) {
            symbol[i] = Void;
            value[i] = 0L;
            color[i] = 0;
            component[i] = 0;
            link[i] = 0;
            state[i] = State.Unseen;
        }
        return this;
    }

    /**
     * Override this method if you need your own implementation of {@code It}
     */
    public IT it() {
        return (IT) new It();
    }

    public static <T extends Board<T>.It> Board<T> empty(final int rows, final int cols) {
        return new Board<>(rows, cols);
    }

    public static <T extends Board<T>.It> Board<T> empty(final int a) {
        return new Board<>(a, a);
    }

    public static <T extends Board<T>.It> Board<T> fromString(final String input) {
        final String[] lines = StringUtils.split(input, "\n");
        final int rows = lines.length, cols = lines[0].length();
        final Board<T> board = empty(rows, cols);
        for (int row = 0; row < rows; row++)
            for (int col = 0; col < cols; col++) {
                final int link = switch (lines[row].charAt(col)) {
                    case '.' -> Up | Down | Left | Right;
                    case '|' -> Up | Down;
                    case '-' -> Left | Right;
                    case 'F' -> Down | Right;
                    case '7' -> Down | Left;
                    case 'L' -> Up | Right;
                    case 'J' -> Up | Left;
                    default -> 0;
                };
                final int i = row * cols + col;
                board.symbol[i] = Symbols[link];
                board.link[i] = link;
            }

        return board;
    }

    @Override
    public Filter where(final Predicate<? super IT> predicate) {
        return new Filter(this, predicate);
    }

    @Override
    public Board<IT> each(final Consumer<? super IT> consumer) {
        final IT it = Board.this.it();
        for (int i = 0; i < size; i++) consumer.accept((IT) it.at(i));
        return this;
    }

    @Override
    public <R> R reduce(final R init, final BiFunction<? super R, ? super IT, ? extends R> reducer) {
        final IT it = Board.this.it();
        R value = init;
        for (int i = 0; i < size; i++) value = reducer.apply(value, (IT) it.at(i));
        return value;
    }

    @Override
    public <R> R reduceTo(final R init, final BiConsumer<? super R, ? super IT> reducer) {
        final IT it = Board.this.it();
        for (int i = 0; i < size; i++) reducer.accept(init, (IT) it.at(i));
        return init;
    }

    @Override
    public Arr<IT> toArr() {
        final Arr<IT> arr = Arr.empty();
        for (int i = 0; i < size; i++) arr.addLast((IT) Board.this.it().at(i));
        return arr;
    }

    @Override
    public int count() {
        return size;
    }

    public Board<IT> print(final BiConsumer<? super StringBuilder, ? super IT> consumer) {
        final StringBuilder builder = new StringBuilder();
        final IT it = it();
        for (int i = 0; i < size; i++) {
            consumer.accept(builder, (IT) it.at(i));
            if (i % cols == 0 && i > 0) builder.append('\n');
        }
        System.out.println(builder.toString());
        return this;
    }

    public final class Filter implements Container<IT> {
        public Container<IT> source;
        public Predicate<? super IT> predicate;

        private Filter(final Container<IT> source, final Predicate<? super IT> predicate) {
            this.source = source;
            this.predicate = predicate;
        }

        public Board<IT> board() {
            return Board.this;
        }

        @Override
        public Filter where(final Predicate<? super IT> predicate) {
            return new Filter(this, predicate);
        }

        @Override
        public Filter each(final Consumer<? super IT> consumer) {
            source.each(it -> {
                if (predicate.test(it)) consumer.accept(it);
            });
            return this;
        }

        @Override
        public <R> R reduce(final R init, final BiFunction<? super R, ? super IT, ? extends R> reducer) {
            final AtomicReference<R> value = new AtomicReference<>(init);
            each(it -> value.set(reducer.apply(value.get(), it)));
            return value.get();
        }

        @Override
        public <R> R reduceTo(final R init, final BiConsumer<? super R, ? super IT> reducer) {
            final AtomicReference<R> value = new AtomicReference<>(init);
            each(it -> reducer.accept(value.get(), it));
            return value.get();
        }

        @Override
        public Arr<IT> toArr() {
            return reduceTo(Arr.empty(), (arr, it) -> arr.addLast((IT) it.clone()));
        }

        @Override
        public int count() {
            return reduce(0, (count, it) -> count + 1);
        }
    }

    public class It {
        public int row = 0, col = 0;

        public char symbol = Void;
        public long value = 0L;
        public int color = 0;
        public int component = 0;
        public int link = None;
        public State state = State.Unseen;
        public boolean inside = true;
        public int border = None;

        public IT at(final int i) {
            return at(i / cols, i % cols);
        }

        public IT at(final int row, final int col) {
            this.row = row;
            this.col = col;
            return load();
        }

        public IT follow(final int link) {
            if (hasNotLink(link)) throw new IllegalStateException("cannot follow non-existent link " + Symbols[link]);
            final IT that = clone();
            switch (link) {
                case Up -> that.at(row - 1, col);
                case Down -> that.at(row + 1, col);
                case Left -> that.at(row, col - 1);
                case Right -> that.at(row, col + 1);
                default -> throw new IllegalStateException("expected simple link but got composite " + Symbols[link]);
            }
            if (that.hasNotLink(Opposite[link])) throw new IllegalStateException("cannot follow non-existent link " + Symbols[link]);
            return at(row, col);
        }

        public IT tryToFollow(final int link) {
            final IT that = clone();
            switch (link) {
                case Up -> that.at(row - 1, col);
                case Down -> that.at(row + 1, col);
                case Left -> that.at(row, col - 1);
                case Right -> that.at(row, col + 1);
                default -> throw new IllegalStateException("expected simple link but got composite " + Symbols[link]);
            }
            return this.hasLink(link) && that.hasLink(Opposite[link]) ? at(that.row, that.col) : null;
        }

        public IT load() {
            if (row < 0 || row >= rows || col < 0 || col >= cols) {
                symbol = Void;
                value = 0L;
                color = 0;
                component = 0;
                link = None;
                state = State.Closed;
                inside = false;
                border = 0;
            } else {
                final int i = row * cols + col;
                symbol = Board.this.symbol[i];
                value = Board.this.value[i];
                color = Board.this.color[i];
                component = Board.this.component[i];
                link = Board.this.link[i];
                state = Board.this.state[i];
                inside = true;
                border = (col == 0 ? Left : None) | (row == 0 ? Up : None) | (col == cols - 1 ? Right : None) | (row == rows - 1 ? Down : None);
            }
            return (IT) this;
        }

        public IT save() {
            if (!inside) throw new IllegalStateException("cannot write outside of the board");
            final int i = row * cols + col;
            Board.this.symbol[i] = symbol;
            Board.this.value[i] = value;
            Board.this.color[i] = color;
            Board.this.component[i] = component;
            Board.this.link[i] = link;
            Board.this.state[i] = state;
            return (IT) this;
        }

        public boolean is(final char symbol) {
            return symbol == this.symbol;
        }

        public boolean isOneOf(final char... symbols) {
            for (final char symbol : symbols) if (symbol == this.symbol) return true;
            return false;
        }

        public boolean isNot(final char symbol) {
            return symbol != this.symbol;
        }

        IT set(final char symbol) {
            if (!inside) throw new IllegalStateException("cannot set symbol outside of the board");
            this.symbol = Board.this.symbol[row * cols + col] = symbol;
            return (IT) this;
        }

        public boolean is(final State state) {
            return this.state == state;
        }

        public boolean isOneOf(final State... states) {
            for (final State state : states) if (state == this.state) return true;
            return false;
        }

        public boolean isNot(final State state) {
            return state != this.state;
        }

        IT set(final State state) {
            if (!inside) throw new IllegalStateException("cannot set state outside of the board");
            this.state = Board.this.state[row * cols + col] = state;
            return (IT) this;
        }

        public boolean hasValue(final long value) {
            return this.value == value;
        }

        public boolean hasNotValue(final long value) {
            return this.value != value;
        }

        public boolean hasSameValueAs(final It that) {
            return this.value == that.value;
        }

        IT setValue(final long value) {
            if (!inside) throw new IllegalStateException("cannot set value outside of the board");
            this.value = Board.this.value[row * cols + col] = value;
            return (IT) this;
        }

        IT incrementValue() {
            if (!inside) throw new IllegalStateException("cannot increment value outside of the board");
            this.value = Board.this.value[row * cols + col] = this.value + 1;
            return (IT) this;
        }

        IT incrementValue(final long delta) {
            if (!inside) throw new IllegalStateException("cannot increment value outside of the board");
            this.value = Board.this.value[row * cols + col] = this.value + delta;
            return (IT) this;
        }

        public boolean hasColor(final int color) {
            return this.color == color;
        }

        public boolean hasNotColor(final int color) {
            return this.color != color;
        }

        public boolean hasSameColorAs(final It that) {
            return this.color == that.color;
        }

        IT setColor(final int color) {
            if (!inside) throw new IllegalStateException("cannot set color outside of the board");
            this.color = Board.this.color[row * cols + col] = color;
            return (IT) this;
        }

        public boolean isInComponent(final int component) {
            return this.component == component;
        }

        public boolean isNotInComponent(final int component) {
            return this.component != component;
        }

        public boolean isInSameComponentAs(final It that) {
            return this.component == that.component;
        }

        IT setComponent(final int component) {
            if (!inside) throw new IllegalStateException("cannot set component outside of the board");
            this.component = Board.this.component[row * cols + col] = component;
            return (IT) this;
        }

        public boolean hasLink(final int link) {
            return (this.link & link) == link;
        }

        public boolean hasNotLink(final int link) {
            return (this.link & link) != link;
        }

        public IT setLink(final int link) {
            if (!inside) throw new IllegalStateException("cannot set link outside of the board");
            this.link = Board.this.link[row * cols + col] = link;
            return (IT) this;
        }

        public IT removeLink(final int link) {
            if (!inside) throw new IllegalStateException("cannot remove link outside of the board");
            this.link = Board.this.link[row * cols + col] = this.link & ~link;
            return (IT) this;
        }

        public IT[] neighbours() {
            return (IT[]) new Object[]{
                    this, // center = this
                    clone().tryToFollow(Up),
                    clone().tryToFollow(Down),
                    null,
                    clone().tryToFollow(Right),
                    null,
                    null,
                    null,
                    clone().tryToFollow(Left)
            };
        }

        @Override
        public IT clone() {
            return (IT) Board.this.it().at(row, col);
        }

        @Override
        public boolean equals(final Object obj) {
            return obj instanceof final Board<?>.It that && that.row == this.row && that.col == this.col;
        }

        @Override
        public int hashCode() {
            return row * cols + col;
        }
    }

}
