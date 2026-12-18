package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import io.github.kubischraumzentriert.hop.opcua.core.*;
import java.util.List;
import java.util.Map;
import org.apache.hop.core.encryption.Encr;
import org.apache.hop.metadata.inject.HopMetadataInjector;
import org.apache.hop.metadata.serializer.memory.MemoryMetadataProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class OpcUaServerTest {
  @BeforeAll static void init() throws Exception { Encr.init("Hop"); }

  @Test void metadataRoundTripAndInjection() throws Exception {
    OpcUaServerMeta meta = new OpcUaServerMeta();
    HopMetadataInjector.inject(new MemoryMetadataProvider(), meta,
        Map.of("PORT", "4859", "SOURCE_ID_FIELD", "source_id"), Map.of());
    meta.getVariables().get(0).setSourceId("A");
    meta.getVariables().get(0).setSourceNodeId("Sequence");
    ServerSource source = new ServerSource(); source.setSourceId("A"); source.setMaxAgeMs("1000");
    meta.setSources(List.of(source)); meta.setDiagnosticsEnabled(true);
    var factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    var doc = factory.newDocumentBuilder().parse(new org.xml.sax.InputSource(
        new java.io.StringReader("<transform>" + meta.getXml() + "</transform>")));
    OpcUaServerMeta restored = new OpcUaServerMeta();
    restored.loadXml(doc.getDocumentElement(), new MemoryMetadataProvider());
    assertEquals("4859", restored.getPort());
    assertEquals("source_id", restored.getSourceIdField());
    assertTrue(restored.isDiagnosticsEnabled());
    assertEquals("Sequence", restored.getVariables().get(0).getSourceNodeId());
    assertEquals("1000", restored.getSources().get(0).getMaxAgeMs());
  }

  @Test void rejectsDuplicateNodesAndIncompleteMappings() {
    OpcUaServerMeta meta = new OpcUaServerMeta();
    var variable = meta.getVariables().get(0);
    assertThrows(IllegalArgumentException.class, () -> OpcUaServer.validate(
        List.of(variable, variable), List.of(), "", "", "", false));
    assertThrows(IllegalArgumentException.class, () -> OpcUaServer.validate(
        List.of(variable), List.of(), "node_id", "source_id", "", false));
  }

  @Test void secureEndpointRequiresCredentials() {
    var variables = List.of(new OpcUaPublishedVariable("Counter", "Counter", "Int32", "", "0"));
    assertThrows(IllegalArgumentException.class, () -> OpcUaServerRuntime.start("127.0.0.1",
        "127.0.0.1", 4844, "/hop/", "urn:test:hop", variables,
        "Basic256Sha256", "SignAndEncrypt", "", "", false, null, false, List.of()));
  }
}
