package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.apache.hop.metadata.serializer.memory.MemoryMetadataProvider;
import org.apache.hop.metadata.inject.HopMetadataInjector;
import org.junit.jupiter.api.Test;

class OpcUaReadTest {
  @org.junit.jupiter.api.BeforeAll static void initializeHopPasswordEncoder() throws Exception {
    org.apache.hop.core.encryption.Encr.init("Hop");
  }

  @Test void injectionAndXmlRoundTrip() throws Exception {
    OpcUaReadMeta meta = new OpcUaReadMeta();
    assertTrue(HopMetadataInjector.isTopLevelInjectionKey(OpcUaReadMeta.class, "ENDPOINT"));
    HopMetadataInjector.inject(new MemoryMetadataProvider(), meta,
        Map.of("ENDPOINT", "${UA_ENDPOINT}", "NODE_IDS", "ns=2;s=Temperature",
            "POLLING_ENABLED", true, "POLL_COUNT", "3"), Map.of());
    assertEquals("${UA_ENDPOINT}", meta.getEndpoint());
    assertTrue(meta.isPollingEnabled());
    var factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    var doc = factory.newDocumentBuilder().parse(new org.xml.sax.InputSource(
        new java.io.StringReader("<transform>" + meta.getXml() + "</transform>")));
    OpcUaReadMeta restored = new OpcUaReadMeta();
    restored.loadXml(doc.getDocumentElement(), new MemoryMetadataProvider());
    assertEquals(meta.getEndpoint(), restored.getEndpoint());
    assertEquals(meta.getNodeIds(), restored.getNodeIds());
    assertTrue(restored.isPollingEnabled());
    assertEquals("3", restored.getPollCount());
  }

  @Test void schemaIncludesNativeAndGapFields() throws Exception {
    var meta = new OpcUaReadMeta();
    meta.setNodeIdsFromInput(true);
    meta.setReportCaptureGaps(true);
    var row = new org.apache.hop.core.row.RowMeta();
    meta.getFields(row, "read", null, null, null, null);
    assertTrue(row.indexOfValue("opcua_value_native") >= 0);
    assertTrue(row.indexOfValue("opcua_dropped_trigger_count") >= 0);
    assertEquals(17, row.size());
  }
}
