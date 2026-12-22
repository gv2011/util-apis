package com.github.gv2011.util.gpath;

import com.github.gv2011.util.icol.Path;

public interface GPathFactory {

  GPath gPathRoot();

  GPath gPath(final Path filePath);

  GPath gPath(final java.nio.file.Path filePath);

}
