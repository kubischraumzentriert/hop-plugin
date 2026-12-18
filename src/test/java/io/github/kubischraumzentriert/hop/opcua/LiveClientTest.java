package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import io.github.kubischraumzentriert.hop.opcua.core.*;
import java.util.concurrent.TimeUnit;
import org.eclipse.milo.opcua.stack.core.Identifiers;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Read-only integration check against an explicitly supplied test endpoint. */
@EnabledIfEnvironmentVariable(named = "OPCUA_TEST_ENDPOINT", matches = ".+")
class LiveClientTest {
  @Test void browseAndRead() throws Exception {
    try (var connection = OpcUaConnection.create(System.getenv("OPCUA_TEST_ENDPOINT"),
        "None", "None", "", "", "")) {
      var client = connection.getClient();
      client.connect().get(15, TimeUnit.SECONDS);
      assertFalse(client.getAddressSpace().browseNodes(Identifiers.ObjectsFolder).isEmpty());
      var value = client.readValue(0, TimestampsToReturn.Both, Identifiers.Server_ServerStatus_State)
          .get(15, TimeUnit.SECONDS);
      assertTrue(value.getStatusCode().isGood());
      assertNotNull(OpcUaBrowseNames.read(client, new org.eclipse.milo.opcua.stack.core.types.builtin.NodeId[] {
          Identifiers.Server_ServerStatus_State})[0]);
    }
  }
}
