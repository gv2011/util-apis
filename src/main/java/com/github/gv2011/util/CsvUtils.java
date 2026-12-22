package com.github.gv2011.util;

import static com.github.gv2011.util.ServiceLoaderUtils.lazyServiceLoader;
import static com.github.gv2011.util.ex.Exceptions.staticClass;

import java.io.Reader;
import java.util.Map.Entry;
import java.util.function.Function;

import com.github.gv2011.util.beans.Property;
import com.github.gv2011.util.bytes.Bytes;
import com.github.gv2011.util.icol.IList;
import com.github.gv2011.util.icol.IMap;
import com.github.gv2011.util.icol.Opt;

public final class CsvUtils {

  private CsvUtils(){staticClass();}

  private static final Constant<CsvEngine> ENGINE = lazyServiceLoader(CsvEngine.class);

  public static final CsvEngine csvEngine(){return ENGINE.get();}

  public static final <B> IList<B> read(final Bytes csvFile, final CsvFormat format, final Class<B> beanClass) {
    return csvEngine().read(csvFile, format, beanClass);
  }

  public static final <B> IList<Entry<String,B>> readEntries(final Bytes csvFile, final CsvFormat format, final Class<B> beanClass) {
    return csvEngine().readEntries(csvFile, format, beanClass);
  }

  public static interface CsvEngine{
    <B> IList<B> read(Bytes csvFile, CsvFormat format, Class<B> beanClass);
    default <B> IList<Entry<String, B>> readEntries(final Bytes csvFile, final CsvFormat format, final Class<B> beanClass){
      return readEntries(csvFile, format, beanClass, s->s);
    }
    <K,B> IList<Entry<K, B>> readEntries(Bytes csvFile, CsvFormat format, Class<B> beanClass, Function<String,K> keyParser);
    XStream<IMap<String,String>> readAsMaps(Reader csv);
  }

  public static interface CsvFormat{

    default Opt<String> tryGetKeyColumnName(){
      return Opt.empty();
    }

    default Opt<String> tryGetColumnName(final Property<?> property){
      return Opt.of(property.externalName());
    }

    default Opt<String> tryGetValue(final String propertyName){
      return Opt.empty();
    }

    default Opt<String> recordNumberProperty(){
      return Opt.empty();
    }

  }

}
