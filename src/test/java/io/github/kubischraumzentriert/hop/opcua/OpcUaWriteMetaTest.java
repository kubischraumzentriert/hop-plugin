package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.apache.hop.core.encryption.Encr;
import org.apache.hop.core.row.RowMeta;
import org.apache.hop.metadata.inject.HopMetadataInjector;
import org.apache.hop.metadata.serializer.memory.MemoryMetadataProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class OpcUaWriteMetaTest {
  @BeforeAll static void init() throws Exception { Encr.init("Hop"); }

  @Test void metadataInjectionAndRoundTrip() throws Exception {
    OpcUaWriteMeta meta = new OpcUaWriteMeta();
    HopMetadataInjector.inject(new MemoryMetadataProvider(), meta,
        Map.of("WRITE_MODE", "INPUT_FIELDS", "VALUE_FIELD", "payload", "CONTINUE_ON_BAD_STATUS", true), Map.of());
    assertFalse(meta.isSingleWrite());
    assertTrue(meta.isContinueOnBadStatus());
    var factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    var doc = factory.newDocumentBuilder().parse(new org.xml.sax.InputSource(
        new java.io.StringReader("<transform>" + meta.getXml() + "</transform>")));
    OpcUaWriteMeta restored = new OpcUaWriteMeta();
    restored.loadXml(doc.getDocumentElement(), new MemoryMetadataProvider());
    assertEquals("payload", restored.getValueField());
    assertFalse(restored.isSingleWrite());
    assertTrue(restored.isContinueOnBadStatus());
  }

  @Test void outputSchemaRejectsCollisions() throws Exception {
    OpcUaWriteMeta meta = new OpcUaWriteMeta();
    var row = new RowMeta();
    meta.getFields(row, "write", null, null, null, null);
    assertEquals(4, row.size());
    assertTrue(row.indexOfValue("opcua_write_success") >= 0);
    assertThrows(org.apache.hop.core.exception.HopTransformException.class,
        () -> meta.getFields(row, "write", null, null, null, null));
  }

  @Test void versionMatchesPom() throws Exception {
    String pom = java.nio.file.Files.readString(java.nio.file.Path.of("pom.xml"));
    assertTrue(pom.contains("<version>" + PluginVersion.VERSION + "</version>"));
  }
}
