package com.github.gv2011.util;

import java.util.function.Supplier;

import com.github.gv2011.util.icol.Opt;

public interface Holder<E> extends Supplier<E>{

  Opt<E> tryGet();

  @Override
  default E get(){
    return tryGet().get();
  }

  Opt<E> set(E value);

}
