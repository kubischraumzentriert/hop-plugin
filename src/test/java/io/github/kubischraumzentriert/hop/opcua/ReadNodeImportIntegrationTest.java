package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import org.apache.hop.core.variables.Variables;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Uses the explicitly configured synthetic source without changing it. */
@EnabledIfEnvironmentVariable(named="OPCUA_READ_IMPORT_TEST_ENDPOINT", matches=".+")
class ReadNodeImportIntegrationTest {
  @Test void importsConfiguredSourceNodeIds() throws Exception {
    var read = new OpcUaReadMeta();
    read.setEndpoint(System.getenv("OPCUA_READ_IMPORT_TEST_ENDPOINT"));
    read.setNamespaceUri("urn:hop:example:model-source");
    read.setNodeIds("C1040_K01_MAT_KG,C1040_SHOT_P1_FILL_MM");
    var imported = ServerVariableImporter.fromRead(read, new Variables());
    assertEquals(2, imported.size());
    assertEquals("C1040_K01_MAT_KG", imported.get(0).getSourceNodeId());
    assertEquals("C1040_SHOT_P1_FILL_MM", imported.get(1).getSourceNodeId());
  }
}
