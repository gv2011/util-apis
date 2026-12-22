package com.github.gv2011.util.beans;

import static com.github.gv2011.util.ex.Exceptions.format;

import com.github.gv2011.util.Verify;

public interface ValueVerifier<T> {

  /**
   * @return empty for OK, error message otherwise.
   */
  default String verify(final T methodResult){
    return isValid(methodResult)
      ? ""
      : Verify.verify(violationDescription(methodResult), d->!d.isEmpty())
    ;
  }

  boolean isValid(T value);

  default String violationDescription(final T value){
    return format("Value {} is invalid.", value);
  }

}
