package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import io.github.kubischraumzentriert.hop.opcua.core.*;
import org.junit.jupiter.api.Test;

class CoreTest {
  @Test void resolvesExplicitNodeIdsWithoutServer() {
    var id = NodeIdSpec.resolve("ns=2;s=Temperature", "", null);
    assertEquals("nsu=urn:test|s=Temperature", NodeIdSpec.encode(id, "urn:test"));
    assertThrows(IllegalArgumentException.class, () -> NodeIdSpec.resolve("Temperature", "", null));
  }

  @Test void rejectsCredentialsOnUnsecuredEndpoint() {
    assertThrows(IllegalArgumentException.class, () -> OpcUaConnection.create(
        "opc.tcp://localhost:4840", "None", "None", "test-user", "", ""));
  }

  @Test void backoffIsCapped() {
    assertEquals(1000, OpcUaReconnectPolicy.delayForAttempt(1));
    assertEquals(30000, OpcUaReconnectPolicy.delayForAttempt(100));
    assertFalse(OpcUaReconnectPolicy.isTransient(new IllegalArgumentException("Invalid configuration")));
  }
}
