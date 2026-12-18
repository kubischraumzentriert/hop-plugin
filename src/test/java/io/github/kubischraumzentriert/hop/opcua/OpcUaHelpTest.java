package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.apache.hop.core.Const;
import org.apache.hop.core.annotations.Transform;
import org.junit.jupiter.api.Test;

class OpcUaHelpTest {
  @Test void nativeHopHelpUsesAbsolutePluginDocumentationUrls() {
    check(OpcUaReadMeta.class, "opcua-read.md");
    check(OpcUaWriteMeta.class, "opcua-write.md");
    check(OpcUaServerMeta.class, "opcua-server.md");
    check(OpcUaAnalyzeMeta.class, "opcua-analyze.md");
    check(OpcUaModelServerMeta.class, "opcua-model-server.md");
  }

  private static void check(Class<?> meta, String page) {
    String expected = "https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/" + page;
    String declared = meta.getAnnotation(Transform.class).documentationUrl();
    assertEquals(expected, declared);
    assertEquals(expected, Const.getDocUrl(declared));
  }
}
