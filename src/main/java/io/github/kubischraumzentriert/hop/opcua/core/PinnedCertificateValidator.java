package io.github.kubischraumzentriert.hop.opcua.core;

import java.security.cert.X509Certificate;
import java.util.List;
import org.eclipse.milo.opcua.stack.client.security.ClientCertificateValidator;
import org.eclipse.milo.opcua.stack.core.StatusCodes;
import org.eclipse.milo.opcua.stack.core.UaException;

/** Restricts the trust-list validator to the certificate selected for this connection. */
final class PinnedCertificateValidator implements ClientCertificateValidator {
  private final X509Certificate expected;
  private final ClientCertificateValidator delegate;

  PinnedCertificateValidator(X509Certificate expected, ClientCertificateValidator delegate) {
    this.expected = expected;
    this.delegate = delegate;
  }

  private void check(List<X509Certificate> chain) throws UaException {
    if (chain == null || chain.isEmpty() || !expected.equals(chain.get(0))) {
      throw new UaException(StatusCodes.Bad_CertificateUntrusted);
    }
  }

  @Override public void validateCertificateChain(List<X509Certificate> chain) throws UaException {
    check(chain);
    delegate.validateCertificateChain(chain);
  }

  @Override public void validateCertificateChain(List<X509Certificate> chain, String uri, String... hosts)
      throws UaException {
    check(chain);
    delegate.validateCertificateChain(chain, uri, hosts);
  }
}
