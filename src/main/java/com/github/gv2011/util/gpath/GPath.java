package com.github.gv2011.util.gpath;

import com.github.gv2011.util.XStream;
import com.github.gv2011.util.icol.Opt;
import com.github.gv2011.util.icol.Path;
import com.github.gv2011.util.tstr.TypedString;

public interface GPath extends TypedString<GPath>{

  Path asPath();

  Opt<java.nio.file.Path> asFilePath();

  boolean isAvailable();

  Opt<GPath> parent();

  String name();

  XStream<? extends GPath> list();

  GPath resolve(String element);

}
