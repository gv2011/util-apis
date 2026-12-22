package com.github.gv2011.util.http;

import java.net.URI;

import com.github.gv2011.util.AutoCloseableNt;
import com.github.gv2011.util.icol.Opt;
import com.github.gv2011.util.json.JsonNode;

public interface RestClient extends AutoCloseableNt{

  default JsonNode read(final URI url){
    return read(url, Opt.empty());
  }

  JsonNode read(final URI url, Opt<String> authToken);

  default JsonNode post(final URI url, final JsonNode body){
    return post(url, body, Opt.empty());
  }

  JsonNode post(final URI url, JsonNode body, Opt<String> authToken);

}
