package com.github.gv2011.util.cache;

import com.github.gv2011.util.icol.Opt;

public interface SoftIndex<K,V> {

  default V get(final K key) {
    return tryGet(key).get();
  }

  Opt<V> tryGet(K key);

  Opt<Opt<V>> getIfPresent(K key);


}
