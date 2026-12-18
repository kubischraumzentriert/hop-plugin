package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import io.github.kubischraumzentriert.hop.opcua.core.OpcUaActivityMetrics;
import io.github.kubischraumzentriert.hop.opcua.core.OpcUaAnalyzeInventory;
import org.apache.hop.core.encryption.Encr;
import org.apache.hop.core.row.RowMeta;
import org.apache.hop.metadata.inject.HopMetadataInjector;
import org.apache.hop.metadata.serializer.memory.MemoryMetadataProvider;
import org.eclipse.milo.opcua.stack.core.StatusCodes;
import org.eclipse.milo.opcua.stack.core.types.builtin.*;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class OpcUaAnalyzeTest {
  @BeforeAll static void init() throws Exception { Encr.init("Hop"); }

  @Test void metadataRoundTripAndInjection() throws Exception {
    OpcUaAnalyzeMeta meta = new OpcUaAnalyzeMeta();
    assertEquals("Inventory", meta.getMode());
    HopMetadataInjector.inject(new MemoryMetadataProvider(), meta,
        Map.of("MODE", "Activity", "NODE_IDS", "Sequence", "SAMPLE_INTERVAL_MS", "125"), Map.of());
    var factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    var doc = factory.newDocumentBuilder().parse(new org.xml.sax.InputSource(
        new java.io.StringReader("<transform>" + meta.getXml() + "</transform>")));
    OpcUaAnalyzeMeta restored = new OpcUaAnalyzeMeta();
    restored.loadXml(doc.getDocumentElement(), new MemoryMetadataProvider());
    assertEquals("Activity", restored.getMode()); assertEquals("Sequence", restored.getNodeIds());
    assertEquals("125", restored.getSampleIntervalMs());
    RowMeta fields = new RowMeta(); restored.getFields(fields, "Analyze", null, null, null, null);
    assertEquals(26, fields.size());
    assertThrows(org.apache.hop.core.exception.HopTransformException.class,
        () -> restored.getFields(fields, "Analyze", null, null, null, null));
    assertArrayEquals(new String[] {"A", "B"}, OpcUaAnalyze.splitNodes(" A, B\nA "));
  }

  private static DataValue sample(Object value, StatusCode status, Long time) {
    return new DataValue(new Variant(value), status, time == null ? null : new DateTime(new java.util.Date(time)), null);
  }

  @Test void inventoryClassifiesStatusAndTypes() {
    assertEquals("READABLE", OpcUaAnalyzeInventory.classify(sample(1, StatusCode.GOOD, 1000L), "Int32", "Int32"));
    assertEquals("TYPE_MISMATCH", OpcUaAnalyzeInventory.classify(sample(1, StatusCode.GOOD, 1000L), "String", "Int32"));
    assertEquals("READABLE_UNCERTAIN", OpcUaAnalyzeInventory.classify(sample(1, StatusCode.UNCERTAIN, 1000L), "", "Int32"));
    assertEquals("NO_READ_RIGHT", OpcUaAnalyzeInventory.classify(
        sample(null, new StatusCode(StatusCodes.Bad_UserAccessDenied), null), "", ""));
  }

  @Test void activitySeparatesValueStatusAndTimestamp() {
    var metrics = new OpcUaActivityMetrics(100);
    metrics.observe(sample(7, StatusCode.GOOD, 1000L), 1000);
    metrics.observe(sample(7, StatusCode.UNCERTAIN, 2000L), 1100);
    assertEquals(0, metrics.getValueChanges()); assertEquals(1, metrics.getStatusChanges());
    assertEquals(1, metrics.getSourceTimestampProgress()); assertEquals("UNCHANGED_IN_WINDOW", metrics.getResult(true));
    metrics.observe(sample(8, StatusCode.GOOD, null), 4000);
    assertEquals("VALUE_CHANGED", metrics.getResult(true)); assertEquals(1, metrics.getObservationGaps());
    assertEquals("INCOMPLETE", metrics.getResult(false));
  }

  @Test void unreadableAndInsufficientSamplesAreDistinct() {
    var metrics = new OpcUaActivityMetrics(100);
    metrics.observe(sample(null, new StatusCode(StatusCodes.Bad_Timeout), null), 1000);
    assertEquals("UNREADABLE", metrics.getResult(true));
    metrics.observe(sample(7, StatusCode.GOOD, null), 1100);
    assertEquals("INSUFFICIENT_READABLE_SAMPLES", metrics.getResult(true));
  }
}
