package com.github.eyrekr.mutable;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

public interface Container<E> {
    Container<E> where(Predicate<? super E> predicate);

    Container<E> each(Consumer<? super E> consumer);

    <R> R reduce(R init, BiFunction<? super R, ? super E, ? extends R> reducer);

    <R> R reduceTo(R init, BiConsumer<? super R, ? super E> reducer);

    Arr<E> toArr();

    int count();
}
