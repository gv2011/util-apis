package com.github.gv2011.util;

import static com.github.gv2011.util.CollectionUtils.pair;
import static com.github.gv2011.util.CollectionUtils.toSingle;
import static com.github.gv2011.util.ex.Exceptions.call;
import static com.github.gv2011.util.icol.ICollections.iCollections;
import static java.util.Spliterator.NONNULL;
import static java.util.Spliterator.ORDERED;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Optional;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import com.github.gv2011.util.ex.ThrowingFunction;
import com.github.gv2011.util.icol.ICollections;
import com.github.gv2011.util.icol.IList;
import com.github.gv2011.util.icol.ISet;
import com.github.gv2011.util.icol.Opt;


public interface XStream<E> extends StreamAccess<E, XStream<E>>, Stream<E>, AutoCloseableNt{

  XStream<E> concat(final Stream<? extends E> other);

  /**
   * Use {@link #tryFindFirst} instead.
   */
  @Override
  @Deprecated
  default Optional<E> findFirst(){
    return tryFindFirst().map(Optional::of).orElseGet(Optional::empty);
  }

  /**
   * Use {@link #tryFindAny} instead.
   */
  @Override
  @Deprecated
  default Optional<E> findAny(){
    return tryFindAny().map(Optional::of).orElseGet(Optional::empty);
  }

  default Opt<E> tryFindFirst(final Predicate<? super E> predicate) {
    return filter(predicate).tryFindFirst();
  }

  default Opt<E> tryFindAny(final Predicate<? super E> predicate) {
    return filter(predicate).tryFindAny();
  }

  Opt<E> tryFindFirst();

  Opt<E> tryFindLast();

  Opt<E> tryFindAny();

  default E findSingle(){
    return collect(toSingle());
  }

  default Opt<E> toOpt(){
    return collect(CollectionUtils.toOpt());
  }

  @Override
  default IList<E> toList(){
    return collect(ICollections.toIList());
  }

  @Deprecated
  default IList<E> toIList(){
    return toList();
  }

  default ISet<E> toSet(){
    return collect(ICollections.toISet());
  }

  @Deprecated
  default ISet<E> toISet(){
    return toSet();
  }

  default E findSingle(final Predicate<? super E> predicate){
    return filter(predicate).collect(toSingle());
  }

  default Opt<E> toOpt(final Predicate<? super E> predicate){
    return filter(predicate).collect(CollectionUtils.toOpt());
  }

  @Override
  XStream<E> filter(Predicate<? super E> predicate);

  @Override
  XStream<E> sorted(Comparator<? super E> comparator);

  @Override
  XStream<E> sorted();

  @Override
  XStream<E> unordered();

  @Override
  XStream<E> sequential();

  @Override
  XStream<E> parallel();

  @Override
  CloseableSpliterator<E> spliterator();

  @Override
  <R> XStream<R> map(Function<? super E, ? extends R> mapper);

  @Override
  <R> XStream<R> flatMap(Function<? super E, ? extends Stream<? extends R>> mapper);

  @Override
  XStream<E> distinct();

  default <R> XStream<R> mapOpt(final Function<? super E, ? extends Opt<? extends R>> mapper){
    return mapCollection(mapper);
  }

  default <R> XStream<R> mapCollection(final Function<? super E, ? extends Collection<? extends R>> mapper){
    return flatMap(e->mapper.apply(e).stream());
  }

  default <R> XStream<R> mapThrowing(final ThrowingFunction<? super E, ? extends R> mapper){
    return map(e->call(()->mapper.applyThrowing(e)));
  }

  @Override
  XStream<E> onClose(Runnable closeHandler);

  default <R> XStream<Pair<E,R>> enrich(final Function<? super E, ? extends R> mapper){
    return map(e->pair(e, mapper.apply(e)));
  }

  <T> XStream<T> filter(final Class<T> clazz);

  <R> XStream<R> flatOpt(final Function<? super E, ? extends Opt<? extends R>> mapper);

  @Override
  default XStream<E> limit(final long maxSize) {
    return xStream(limit(maxSize));
  }

  @Override
  default void close() {}

  public static<T> XStream<T> of(final T t) {
      return xStream(Stream.of(t));
  }

  public static<T> XStream<T> parallelStreamOf(final T t) {
      return xStream(Stream.of(t));
  }

  @SafeVarargs
  public static<T> XStream<T> of(final T... values) {
    return xStream(Arrays.stream(values));
  }

  public static<T> XStream<T> ofArray(final T[] values) {
    return ofArray(values, false);
  }

  public static<T> XStream<T> ofArray(final T[] values, final boolean parallel) {
    return xStream(StreamSupport.stream(Arrays.spliterator(values), parallel));
  }

  public static <E> XStream<E> pStream(final Stream<E> s){
    return ICollections.pStream(s);
  }

  public static <E> XStream<E> xStream(final Stream<E> s){
    return ICollections.xStream(s);
  }

  public static <E> XStream<E> empty(){
    return ICollections.xStream(Stream.empty());
  }

  public static <E> XStream<E> fromOptional(final Optional<? extends E> optional){
    return optional.map(e->XStream.of((E)e)).orElseGet(XStream::empty);
  }

  public static <E> XStream<E> stream(
    final Supplier<? extends Spliterator<E>> supplier,
    final int characteristics,
    final boolean parallel
  ) {
    return xStream(StreamSupport.stream(supplier, characteristics, parallel));
  }

  public static <E> XStream<E> stream(final Spliterator<E> spliterator, final boolean parallel) {
    return ICollections.xStream(spliterator, parallel);
  }

  public static <E> XStream<E> fromIterator(final Iterator<? extends E> iterator) {
    return fromSpliterator(Spliterators.spliteratorUnknownSize(iterator, ORDERED|NONNULL));
  }

  public static <E> XStream<E> fromSpliterator(final Spliterator<E> spliterator) {
    return iCollections().xStream(spliterator, false);
  }

  public static <E> XStream<E> iterate(final E seed, final UnaryOperator<E> f) {
    return xStream(Stream.iterate(seed, f));
  }

  public static <E> XStream<E> iterate(final E seed, final Predicate<? super E> hasNext, final UnaryOperator<E> next){
    return xStream(Stream.iterate(seed, hasNext, next));
  }

  public static <T> XStream<T> concat(final Stream<? extends T> a, final Stream<? extends T> b) {
    return xStream(Stream.concat(a, b));
  }

  @Override
  XStream<E> takeWhile(final Predicate<? super E> predicate);

  @Override
  XStream<E> dropWhile(final Predicate<? super E> predicate);

  @Override
  @Deprecated
  default Optional<E> reduce(final BinaryOperator<E> accumulator) {
    return tryReduce(accumulator).map(Optional::of).orElseGet(Optional::empty);
  }

  Opt<E> tryReduce(BinaryOperator<E> accumulator);

  @Override
  @Deprecated
  default Optional<E> min(final Comparator<? super E> comparator) {
    return tryGetMin(comparator).map(Optional::of).orElseGet(Optional::empty);
  }

  @Override
  @Deprecated
  default Optional<E> max(final Comparator<? super E> comparator) {
    return tryGetMax(comparator).map(Optional::of).orElseGet(Optional::empty);
  }

  @SuppressWarnings({ "rawtypes", "unchecked" })
  default Opt<E> tryGetMin(){return tryGetMin((Comparator)Comparator.naturalOrder());}

  Opt<E> tryGetMin(Comparator<? super E> comparator);

  @SuppressWarnings({ "rawtypes", "unchecked" })
  default Opt<E> tryGetMax(){return tryGetMax((Comparator)Comparator.naturalOrder());}


  Opt<E> tryGetMax(Comparator<? super E> comparator);

  @Deprecated
  @Override
  Object[] toArray();

  @Deprecated
  @Override
  <A> A[] toArray(IntFunction<A[]> generator);

  default boolean hasAny(){
    return anyMatch(e->true);
  }

  default boolean isEmpty(){
    return !hasAny();
  }

}
