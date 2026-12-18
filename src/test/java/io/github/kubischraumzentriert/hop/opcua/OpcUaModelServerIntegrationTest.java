package io.github.kubischraumzentriert.hop.opcua;

import static org.junit.jupiter.api.Assertions.*;
import io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher;
import java.net.ServerSocket;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.StatusCodes;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named="OPCUA_SERVER_INTEGRATION", matches="true")
class OpcUaModelServerIntegrationTest {
  @Test void publishesOnlyBoundVariables() throws Exception {
    int port;
    try (var socket = new ServerSocket(0, 1, java.net.InetAddress.getLoopbackAddress())) { port = socket.getLocalPort(); }
    String uri = ModelPublisher.MODEL_URI;
    String bucket = "s=Workplace.1.035/BucketTransport/bucket_transport_id";
    String amount = "s=Workplace.1.040/CastingVessel/process_snapshot/amount_of_material/value";
    try (var publisher = new ModelPublisher(ModelPublisher.DEFAULT_MODEL, List.of(
        new ModelPublisher.Binding("filling", "same", "value", uri, bucket),
        new ModelPublisher.Binding("casting", "same", "value", uri, amount)))) {
      publisher.start("127.0.0.1", "127.0.0.1", port, "/model/", "None", "None", "", "", false, null);
      var client = OpcUaClient.create("opc.tcp://127.0.0.1:" + port + "/model/");
      try {
        client.connect().get(15, TimeUnit.SECONDS);
        var ns = client.readNamespaceTable().getIndex(uri);
        assertNotNull(ns);
        var a = NodeId.parse("ns=" + ns.intValue() + ";" + bucket);
        var b = NodeId.parse("ns=" + ns.intValue() + ";" + amount);
        var initial = client.readValue(0, TimestampsToReturn.Both, a).get(10, TimeUnit.SECONDS);
        assertEquals(StatusCodes.Bad_WaitingForInitialData, initial.getStatusCode().getValue());
        publisher.update("filling", "same", f -> "SYNTH-BUCKET-0007");
        var good = client.readValue(0, TimestampsToReturn.Both, a).get(10, TimeUnit.SECONDS);
        assertTrue(good.getStatusCode().isGood());
        assertEquals("SYNTH-BUCKET-0007", good.getValue().getValue());
        assertTrue(client.readValue(0, TimestampsToReturn.Both, b).get(10, TimeUnit.SECONDS).getStatusCode().isBad());
        publisher.update("casting", "same", f -> "42.5");
        assertEquals(42.5D, client.readValue(0, TimestampsToReturn.Both, b).get(10, TimeUnit.SECONDS).getValue().getValue());
      } finally { client.disconnect().get(10, TimeUnit.SECONDS); }
    }
  }
}
