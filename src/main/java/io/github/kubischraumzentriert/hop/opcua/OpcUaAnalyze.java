package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.hop.core.exception.HopException;
import org.apache.hop.core.row.RowMeta;
import org.apache.hop.pipeline.Pipeline;
import org.apache.hop.pipeline.PipelineMeta;
import org.apache.hop.pipeline.transform.BaseTransform;
import org.apache.hop.pipeline.transform.TransformMeta;
import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.StatusCodes;
import org.eclipse.milo.opcua.stack.core.types.builtin.*;
import org.eclipse.milo.opcua.stack.core.types.enumerated.NodeClass;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;

/** Source transform for bounded inventory and time-window activity analysis. */
public class OpcUaAnalyze extends BaseTransform<OpcUaAnalyzeMeta, OpcUaAnalyzeData> {
  public OpcUaAnalyze(TransformMeta transformMeta, OpcUaAnalyzeMeta meta, OpcUaAnalyzeData data,
      int copyNr, PipelineMeta pipelineMeta, Pipeline pipeline) {
    super(transformMeta, meta, data, copyNr, pipelineMeta, pipeline);
  }

  private String setting(String text) { return text == null ? "" : resolve(text).trim(); }
  static String[] splitNodes(String text) {
    if (text == null || text.isBlank()) return new String[0];
    return java.util.Arrays.stream(text.split("[,\\r\\n]+")).map(String::trim)
        .filter(s -> !s.isEmpty()).distinct().toArray(String[]::new);
  }
  private long number(String value, long min, long max, String label) throws HopException {
    try {
      long parsed = Long.parseLong(setting(value));
      if (parsed < min || parsed > max) throw new NumberFormatException();
      return parsed;
    } catch (NumberFormatException e) {
      throw new HopException(label + " must be between " + min + " and " + max + ".");
    }
  }

  private Object[] emptyRow() {
    Object[] row = new Object[26];
    java.util.Arrays.fill(row, 0, 15, "");
    java.util.Arrays.fill(row, 16, 26, 0L);
    return row;
  }

  private void inventory(OpcUaClient client, String[] nodes) throws Exception {
    int depth = (int) number(meta.getMaxDepth(), 0, 64, "Maximum depth");
    int count = (int) number(meta.getMaxNodes(), 1, 100000, "Maximum nodes");
    long runtime = number(meta.getMaxRuntimeMs(), 1, 3600000, "Maximum runtime");
    var outcome = OpcUaAnalyzeInventory.inspect(client, nodes, setting(meta.getNamespaceUri()),
        setting(meta.getStartNodeId()), depth, count, runtime, meta.isReadTest(),
        setting(meta.getExpectedType()), this::isStopped);
    for (var entry : outcome.entries) {
      if (isStopped()) break;
      Object[] row = emptyRow();
      row[0] = OpcUaAnalyzeMeta.INVENTORY; row[1] = entry.namespaceUri; row[2] = entry.nodeId;
      row[3] = entry.browsePath; row[4] = entry.browseName; row[5] = entry.nodeClass;
      row[6] = entry.dataType; row[7] = entry.description; row[8] = entry.engineeringUnit;
      row[9] = entry.readTest; row[10] = entry.expectedType; row[11] = entry.actualType;
      row[12] = outcome.analysisStatus;
      row[13] = outcome.complete ? "INVENTORY_COMPLETE" : "INVENTORY_PARTIAL";
      row[14] = entry.lastStatus; row[15] = outcome.complete; row[16] = outcome.durationMs;
      putRow(data.output, row);
    }
    logBasic("Inventory: " + outcome.entries.size() + " nodes, " + outcome.analysisStatus + ".");
  }

  private static String lookupFailure(Throwable error) {
    StringBuilder chain = new StringBuilder();
    for (Throwable cause = error; cause != null; cause = cause.getCause()) chain.append(cause).append(' ');
    String text = chain.toString();
    if (text.contains("Bad_UserAccessDenied") || text.contains("Bad_NotReadable")) return "NO_READ_RIGHT";
    if (text.contains("Bad_NodeIdUnknown") || text.contains("Bad_NodeIdInvalid")) return "NOT_FOUND";
    return "LOOKUP_FAILED";
  }

  private static final class Target {
    String spec, namespace, name, status;
    NodeId node;
    OpcUaActivityMetrics metrics;
    Target(String spec, String namespace, long interval) {
      this.spec = spec; this.namespace = namespace; name = spec; status = "LOOKUP_FAILED";
      metrics = new OpcUaActivityMetrics(interval);
    }
  }

  private void activity(OpcUaClient client, String[] nodes) throws Exception {
    if (nodes.length == 0) throw new HopException("Activity requires explicit variable NodeIds.");
    int max = (int) number(meta.getMaxNodes(), 1, 100000, "Maximum nodes");
    if (nodes.length > max) throw new HopException("Activity exceeds maximum nodes.");
    long interval = number(meta.getSampleIntervalMs(), 1, 60000, "Sample interval");
    long duration = number(meta.getObservationDurationMs(), 1, 86400000, "Observation duration");
    String namespace = setting(meta.getNamespaceUri());
    List<Target> targets = new ArrayList<>();
    for (String spec : nodes) {
      if (isStopped()) return;
      Target target = new Target(spec, namespace, interval); targets.add(target);
      try {
        NodeId nodeId = NodeIdSpec.resolve(spec, namespace, client);
        var node = client.getAddressSpace().getNodeAsync(nodeId).get(5, TimeUnit.SECONDS);
        String uri = client.getNamespaceTable().getUri(nodeId.getNamespaceIndex());
        target.namespace = uri == null ? "" : uri;
        if (node.getBrowseName() != null) target.name = node.getBrowseName().getName();
        if (node.getNodeClass() != NodeClass.Variable) target.status = "NOT_A_VARIABLE";
        else { target.node = nodeId; target.status = "OBSERVING"; }
      } catch (Exception e) { target.status = lookupFailure(e); }
    }
    long start = System.nanoTime(), end = start + TimeUnit.MILLISECONDS.toNanos(duration), next = start;
    while (!isStopped() && System.nanoTime() < end) {
      long probe = System.currentTimeMillis();
      for (Target target : targets) {
        if (isStopped() || System.nanoTime() >= end) break;
        if (target.node == null) continue;
        DataValue value;
        try {
          long timeout = Math.min(5000, Math.max(1, TimeUnit.NANOSECONDS.toMillis(end - System.nanoTime())));
          value = client.readValue(0, TimestampsToReturn.Both, target.node).get(timeout, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
          value = new DataValue(Variant.NULL_VALUE, new StatusCode(StatusCodes.Bad_Timeout));
        }
        target.metrics.observe(value, probe);
        target.status = value.getStatusCode() == null ? "" : value.getStatusCode().toString();
      }
      next += TimeUnit.MILLISECONDS.toNanos(interval);
      while (!isStopped() && System.nanoTime() < next && System.nanoTime() < end) {
        TimeUnit.MILLISECONDS.sleep(Math.min(100, Math.max(1, TimeUnit.NANOSECONDS.toMillis(next - System.nanoTime()))));
      }
      if (next < System.nanoTime()) next = System.nanoTime();
    }
    boolean cancelled = isStopped();
    long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    for (Target target : targets) {
      if (cancelled) break;
      boolean complete = target.node == null || target.metrics.getSamples() > 0;
      Object[] row = emptyRow();
      row[0] = OpcUaAnalyzeMeta.ACTIVITY; row[1] = target.namespace;
      row[2] = target.node == null ? target.spec : NodeIdSpec.encode(target.node, target.namespace);
      row[4] = target.name; row[5] = target.node == null ? "UNKNOWN" : "Variable";
      row[12] = target.node == null ? target.status : complete ? "COMPLETE" : "INCOMPLETE";
      row[13] = target.node == null ? target.status : target.metrics.getResult(complete);
      row[14] = target.status; row[15] = complete; row[17] = interval; row[18] = elapsed;
      row[19] = (long) target.metrics.getSamples(); row[20] = target.metrics.getValueChanges();
      row[21] = target.metrics.getStatusChanges(); row[22] = target.metrics.getSourceTimestampProgress();
      row[23] = target.metrics.getMissingSourceTimestamps(); row[24] = target.metrics.getUnreadableSamples();
      row[25] = target.metrics.getObservationGaps(); putRow(data.output, row);
    }
  }

  @Override public boolean processRow() throws HopException {
    if (data.completed || isStopped()) { setOutputDone(); return false; }
    data.completed = true;
    try {
      if (!getInputRowSets().isEmpty()) throw new HopException("Analyze is a source transform and accepts no input rows.");
      String mode = setting(meta.getMode());
      if (!OpcUaAnalyzeMeta.INVENTORY.equalsIgnoreCase(mode) && !OpcUaAnalyzeMeta.ACTIVITY.equalsIgnoreCase(mode))
        throw new HopException("Unknown analysis mode.");
      String[] nodes = splitNodes(setting(meta.getNodeIds()));
      if (nodes.length == 0 && (OpcUaAnalyzeMeta.ACTIVITY.equalsIgnoreCase(mode) || setting(meta.getStartNodeId()).isEmpty()))
        throw new HopException("Configure NodeIds or an inventory start node.");
      data.output = new RowMeta();
      meta.getFields(data.output, getTransformName(), null, null, this, metadataProvider);
      data.connection = OpcUaConnection.create(setting(meta.getEndpoint()), setting(meta.getSecurityPolicy()),
          setting(meta.getSecurityMode()), setting(meta.getUsername()),
          meta.isPasswordVariable() ? setting(meta.getPassword()) : meta.getPassword(),
          setting(meta.getServerCertificate()), meta.isTrustAllServerCertificates());
      data.connection.getClient().connect().get(15, TimeUnit.SECONDS);
      if (meta.isTrustAllServerCertificates()) logBasic("WARNING: Trust-All is enabled.");
      if (OpcUaAnalyzeMeta.ACTIVITY.equalsIgnoreCase(mode)) activity(data.connection.getClient(), nodes);
      else inventory(data.connection.getClient(), nodes);
      setOutputDone(); return false;
    } catch (Exception e) {
      throw new HopException("OPC UA Analyze failed: " + OpcUaConnection.describeFailure(e,
          setting(meta.getUsername()), setting(meta.getPassword())));
    } finally { close(); }
  }

  private void close() {
    if (data.connection != null) { data.connection.close(); data.connection = null; }
  }
  @Override public void dispose() { close(); super.dispose(); }
}
