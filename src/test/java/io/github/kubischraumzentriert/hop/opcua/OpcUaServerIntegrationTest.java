package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import io.github.kubischraumzentriert.hop.opcua.core.*;
import java.net.ServerSocket;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Explicit opt-in because it binds a temporary loopback port. */
@EnabledIfEnvironmentVariable(named = "OPCUA_SERVER_INTEGRATION", matches = "true")
class OpcUaServerIntegrationTest {
  @Test void publishesValuesAndDiagnostics() throws Exception {
    int port;
    try (ServerSocket socket = new ServerSocket(0, 1, java.net.InetAddress.getLoopbackAddress())) {
      port = socket.getLocalPort();
    }
    var variables = List.of(new OpcUaPublishedVariable("Temperature", "Temperature", "Int32", "value", "22", "A", "sensor"));
    var runtime = OpcUaServerRuntime.start("127.0.0.1", "127.0.0.1", port, "/hop/",
        "urn:test:hop:server", variables, "None", "None", "", "", false, null,
        true, List.of(new OpcUaSourceDiagnostic("A", 5000)));
    OpcUaClient client = OpcUaClient.create("opc.tcp://127.0.0.1:" + port + "/hop/");
    try {
      client.connect().get(15, TimeUnit.SECONDS);
      var ns = client.readNamespaceTable().getIndex("urn:test:hop:server");
      assertNotNull(ns);
      assertTrue(client.getAddressSpace().browseNodes(new NodeId(ns, "Hop")).stream()
          .anyMatch(n -> n.getBrowseName().getName().equals("Temperature")));
      assertEquals(22, read(client, new NodeId(ns, "Temperature")));
      runtime.update("Temperature", 42);
      runtime.recordInput("A", new Date());
      runtime.updateSourceState("A", "CONNECTED");
      assertEquals(42, read(client, new NodeId(ns, "Temperature")));
      assertEquals("FRESH", read(client, new NodeId(ns, "Diagnose/A/Freshness")));
      assertEquals("CONNECTED", read(client, new NodeId(ns, "Diagnose/A/SourceState")));
      assertNotNull(read(client, new NodeId(ns, "Diagnose/A/LastInputAt")));
    } finally {
      try { client.disconnect().get(10, TimeUnit.SECONDS); } finally { runtime.shutdown(); }
    }
  }

  private static Object read(OpcUaClient client, NodeId node) throws Exception {
    var value = client.readValue(0, TimestampsToReturn.Both, node).get(10, TimeUnit.SECONDS);
    assertTrue(value.getStatusCode().isGood(), "Bad status for " + node + ": " + value.getStatusCode());
    return value.getValue().getValue();
  }
}
