package com.github.gv2011.util.http;

import static com.github.gv2011.util.BeanUtils.beanBuilder;
import static com.github.gv2011.util.CollectionUtils.pair;
import static com.github.gv2011.util.icol.ICollections.emptyPath;
import static com.github.gv2011.util.icol.ICollections.listOf;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.cert.X509Certificate;
import java.util.OptionalInt;
import java.util.function.Predicate;

import com.github.gv2011.util.Pair;
import com.github.gv2011.util.Store;
import com.github.gv2011.util.bytes.TypedBytes;
import com.github.gv2011.util.icol.IList;
import com.github.gv2011.util.icol.Opt;
import com.github.gv2011.util.sec.Domain;
import com.github.gv2011.util.sec.RsaKeyPair;

public interface HttpFactory {

  static final OptionalInt SERVER_SELECTS_PORT = OptionalInt.of(0);
  static final String AUTHORIZATION = "Authorization";
  static final String BEARER = "Bearer";
  static final String BEARER_PATTERN = BEARER+" {}";
  static final Path ACME_PROD = Paths.get(".acme-prod");
  static final Path ACME_STAGING = Paths.get(".acme-staging");

  RestClient createRestClient();

  default HttpServer createServer(final IList<Pair<Space,RequestHandler>> handlers){
    return createServer(handlers, OptionalInt.empty());
  }

  default HttpServer createServer(final RequestHandler handler, final OptionalInt httpPort){
    return createServer(listOf(pair(rootSpace(), handler)), httpPort);
  }

  default Space rootSpace(){
    return beanBuilder(Space.class).set(Space::host).to(Opt.empty()).set(Space::path).to(emptyPath()).build();
  }

  HttpServer createServer(IList<Pair<Space,RequestHandler>> handlers, OptionalInt httpPort);

  HttpServer createServer(
    IList<Pair<Space,RequestHandler>> handlers,
    OptionalInt httpPort,
    Opt<CertificateHandler> certHandler,
    Predicate<Domain> isHttpsHost,
    OptionalInt httpsPort
  );

  HttpServer createServer(
    IList<Pair<Space,RequestHandler>> handlers,
    Predicate<Domain> isHttpsHost,
    OptionalInt httpPort,
    OptionalInt httpsPort,
    OptionalInt tokenPort,
    AcmeStore acmeStore
  );

  default Response createResponse() {
    return createResponse(statusNotFound(), Opt.empty());
  }

  default Response createResponse(final TypedBytes entity) {
    return createResponse(statusOk(), Opt.of(entity));
  }

  Response createResponse(StatusCode statusCode, Opt<TypedBytes> entity);

  StatusCode statusOk();

  StatusCode statusNotFound();

  default AcmeStore openAcmeStore(final boolean production){
    return openAcmeStore(production ? ACME_PROD : ACME_STAGING);
  }

  AcmeStore openAcmeStore(Path directory);

  CertificateHandler createSelfSignedCertificateHandler(final Domain domain);

  CertificateHandler createSelfSignedCertificateHandler(final Domain domain, final Store<RsaKeyPair> keyStore, final Store<X509Certificate> certStore);

}
