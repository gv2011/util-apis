package com.github.gv2011.util;

import com.github.gv2011.util.ann.NotThreadSafe;
import com.github.gv2011.util.icol.Opt;

@NotThreadSafe
final class SimpleHolder<E> implements Holder<E> {

  private Opt<E> value = Opt.empty();

  @Override
  public Opt<E> tryGet() {
    return value;
  }

  @Override
  public Opt<E> set(final E value) {
    final Opt<E> result = this.value;
    this.value = Opt.of(value);
    return result;
  }

}
