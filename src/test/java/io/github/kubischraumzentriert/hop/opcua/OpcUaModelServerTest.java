package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher;
import java.util.List;
import java.util.Map;
import org.apache.hop.core.encryption.Encr;
import org.apache.hop.metadata.inject.HopMetadataInjector;
import org.apache.hop.metadata.serializer.memory.MemoryMetadataProvider;
import org.junit.jupiter.api.Test;

class OpcUaModelServerTest {
  static final String URI = ModelPublisher.MODEL_URI;
  static final String BUCKET = "s=Workplace.1.035/BucketTransport/bucket_transport_id";

  @Test void extractsLogicalSourceFromConstantMetadata() throws Exception {
    String xml = "<fields><field><name>source_id</name><nullif>casting-1040</nullif></field></fields>";
    assertEquals("casting-1040", ModelSourceIds.constantValue(xml, "source_id"));
    assertNull(ModelSourceIds.constantValue(xml, "missing"));
  }

  @Test void metadataRoundTripAndInjection() throws Exception {
    Encr.init("Hop");
    var meta = new OpcUaModelServerMeta();
    HopMetadataInjector.inject(new MemoryMetadataProvider(), meta, Map.of("PORT", "4861"), Map.of());
    meta.setBindings(List.of(new ModelBinding("filling", "tag", "value", URI, BUCKET)));
    var factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    var doc = factory.newDocumentBuilder().parse(new org.xml.sax.InputSource(
        new java.io.StringReader("<transform>" + meta.getXml() + "</transform>")));
    var restored = new OpcUaModelServerMeta();
    restored.loadXml(doc.getDocumentElement(), new MemoryMetadataProvider());
    assertEquals("4861", restored.getPort());
    assertEquals(BUCKET, restored.getBindings().get(0).getTargetNodeId());
  }

  @Test void validatesModelAndBindings() throws Exception {
    var vars = ModelPublisher.variables(ModelPublisher.DEFAULT_MODEL);
    assertTrue(vars.stream().anyMatch(v -> v.node().equals(BUCKET) && v.live() && v.type().equals("String")));
    var b = new ModelPublisher.Binding("filling", "tag", "value", URI, BUCKET);
    try (var publisher = new ModelPublisher(ModelPublisher.DEFAULT_MODEL, List.of(b))) {
      assertEquals(java.util.Set.of("value"), publisher.fields());
    }
    assertThrows(IllegalArgumentException.class, () -> new ModelPublisher(ModelPublisher.DEFAULT_MODEL, List.of(b,b)));
    assertThrows(IllegalArgumentException.class, () -> new ModelPublisher(ModelPublisher.DEFAULT_MODEL,
        List.of(new ModelPublisher.Binding("filling", "tag", "value", URI, "s=unknown"))));
  }
}
