package com.github.gv2011.util.json;

import static com.github.gv2011.util.ex.Exceptions.callWithCloseable;

import java.io.InputStream;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collector;

import com.github.gv2011.util.FileUtils;
import com.github.gv2011.util.StreamUtils;
import com.github.gv2011.util.bytes.Bytes;
import com.github.gv2011.util.ex.ThrowingSupplier;
import com.github.gv2011.util.icol.IList;
import com.github.gv2011.util.icol.ISortedMap;
import com.github.gv2011.util.icol.Opt;
import com.github.gv2011.util.num.Decimal;
import com.github.gv2011.util.num.NumUtils;
import com.github.gv2011.util.serviceloader.Service;

@Service(defaultImplementation="com.github.gv2011.util.json.imp/com.github.gv2011.util.json.imp.JsonFactoryImp")
public interface JsonFactory {

  static final boolean COMPACT_DEFAULT = false;

  JsonNode deserialize(String json);

  default JsonNode deserialize(final ThrowingSupplier<InputStream> in) {
    return callWithCloseable(in, s->(JsonNode)jsonReader(StreamUtils.reader(s)).readNode());
  }

  default String serialize(final JsonNode json){
    return serialize(json, COMPACT_DEFAULT);
  }

  default String serialize(final JsonNode json, final boolean compact){
    return callWithCloseable(StringWriter::new, sw->{
      final JsonWriter jsonWriter = jsonWriter(sw, compact);
      json.write(jsonWriter);
      jsonWriter.flush();
      return sw.toString();
    });
  }

  JsonReader jsonReader(Reader in);

  JsonWriter jsonWriter(Writer writer, final boolean compact);

  JsonList asJsonList(IList<?> list, Function<Object,JsonNode> converter);

  Collector<JsonNode,?,JsonList> toJsonList();

  <T> Collector<T, ?, JsonObject> toJsonObject(
    final Function<? super T, String> keyMapper,
    final Function<? super T, JsonNode> valueMapper
  );

  JsonList emptyList();


  Collector<Entry<String,JsonNode>, ?, JsonObject> toJsonObject();

  JsonObject toJsonObject(String key, JsonNode value);

  JsonObject toJsonObject(ISortedMap<String, JsonNode> entries);

  JsonNull jsonNull();

  JsonString primitive(String s);

  default JsonString primitive(final Instant time){
    return primitive(time.toString());
  }

  JsonString primitive(Bytes b);

  JsonNumber primitive(Decimal number);

  default JsonNumber primitive(final int i){
    return primitive(NumUtils.num(i));
  }

  default JsonNumber primitive(final long i){
    return primitive(NumUtils.num(i));
  }

  default JsonNumber primitive(final BigDecimal d){
    return primitive(NumUtils.num(d));
  }

  JsonBoolean primitive(boolean b);

  default Opt<JsonNode> tryDeserialize(final Path file){
    return FileUtils.tryReadText(file).map(this::deserialize);
  }

}
