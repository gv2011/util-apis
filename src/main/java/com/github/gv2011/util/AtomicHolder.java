package com.github.gv2011.util;

import java.util.concurrent.atomic.AtomicReference;

import com.github.gv2011.util.icol.Opt;

final class AtomicHolder<E> implements Holder<E> {

  private final AtomicReference<E> ref = new AtomicReference<>();

  @Override
  public Opt<E> tryGet() {
    return Opt.ofNullable(ref.get());
  }

  @Override
  public Opt<E> set(final E value) {
    return Opt.ofNullable(ref.getAndSet(value));
  }

}
