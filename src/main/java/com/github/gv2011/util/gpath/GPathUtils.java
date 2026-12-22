package com.github.gv2011.util.gpath;

import static com.github.gv2011.util.ServiceLoaderUtils.lazyServiceLoader;
import static com.github.gv2011.util.ex.Exceptions.staticClass;

import com.github.gv2011.util.Constant;

public final class GPathUtils {

  private GPathUtils(){staticClass();}

  private static final Constant<GPathFactory> FACTORY = lazyServiceLoader(GPathFactory.class);

  public static final GPathFactory gPathFactory(){return FACTORY.get();}

}
