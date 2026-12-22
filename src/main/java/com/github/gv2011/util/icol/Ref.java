package com.github.gv2011.util.icol;

import static com.github.gv2011.util.Verify.verify;
import static com.github.gv2011.util.icol.ICollections.toISet;

import java.util.Collection;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.github.gv2011.util.ann.Nullable;
import com.github.gv2011.util.ex.ThrowingFunction;
import com.github.gv2011.util.ex.ThrowingSupplier;

public abstract class Ref<E> implements Single<E>{

  @Override
  public final int size() {
    return 1;
  }

  @Override
  public final boolean contains(final Object o) {
    return get().equals(o);
  }

  @Override
  public final Iterator<E> iterator() {
    return new It();
  }

  @Override
  public final Object[] toArray() {
    return new Object[]{get()};
  }

  @Override
  public final boolean containsAll(final Collection<?> c) {
    return c.parallelStream().allMatch(e->e.equals(get()));
  }

  @Override
  public final boolean isPresent() {
    return true;
  }

  @Override
  public final Opt<E> filter(final Predicate<? super E> predicate) {
    return predicate.test(get()) ? this : ICollections.empty();
  }

  @SuppressWarnings("unchecked")
  @Override
  public final <U> Opt<U> flatMap(final Function<? super E, ? extends Opt<? extends U>> mapper) {
    return (Opt<U>) mapper.apply(get());
  }

  @Override
  public final Ref<E> or(final Supplier<? extends Opt<? extends E>> supplier) {
    return this;
  }

  @Override
  public final E orElse(final E other) {
    return get();
  }

  @Override
  public @Nullable E orNull() {
    return get();
  }

  @Override
  public final E orElseGet(final ThrowingSupplier<? extends E> supplier) {
    return get();
  }

  @Override
  public final <X extends Throwable> E orElseThrow(final Supplier<? extends X> exceptionSupplier) throws X {
    return get();
  }

  @Override
  public ISet<E> addElement(final E other) {
    return Stream.of(get(), other).collect(toISet());
  }

  @Override
  public <F> Single<F> map(final ThrowingFunction<? super E, ? extends F> mapping) {
    return ICollections.single(mapping.apply(get()));
  }

  @Override
  public <F> ISet<F> mapDistinct(final ThrowingFunction<? super E, ? extends F> mapping) {
    return map(mapping);
  }

  @Override
  public final int hashCode() {
    return get().hashCode();
  }

  @Override
  public final boolean equals(final Object obj) {
    if(this==obj) return true;
    else if(obj instanceof Opt){
      final Opt<?> opt = ((Opt<?>) obj);
      if(opt.isPresent()) return get().equals(opt.get());
      else return false;
    }
    else if(!(obj instanceof Set)) return false;
    else{
      final Set<?> other = (Set<?>) obj;
      if(other.size()!=1) return false;
      else return get().equals(other.iterator().next());
    }
  }

  @Override
  public final String toString() {
    return "["+get()+"]";
  }

  private final class It implements ListIterator<E> {
    private boolean done;
    @Override
    public boolean hasNext() {return !done;}
    @Override
    public E next() {
      verify(!done);
      done = true;
      return get();
    }
    @Override
    public boolean hasPrevious() {
      return done;
    }
    @Override
    public E previous() {
      verify(done);
      done = false;
      return get();
    }
    @Override
    public int nextIndex() {
      return done ? 1 : 0;
    }
    @Override
    public int previousIndex() {
      return done ? 0 : -1;
    }
    @Override
    public void remove() {
      throw new UnsupportedOperationException();
    }
    @Override
    public void set(final E e) {
      throw new UnsupportedOperationException();
    }
    @Override
    public void add(final E e) {
      throw new UnsupportedOperationException();
    }
  }


}
