package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.hop.core.exception.HopException;
import org.apache.hop.core.row.RowMeta;
import org.apache.hop.pipeline.Pipeline;
import org.apache.hop.pipeline.PipelineMeta;
import org.apache.hop.pipeline.transform.BaseTransform;
import org.apache.hop.pipeline.transform.TransformMeta;
import org.eclipse.milo.opcua.stack.core.AttributeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.eclipse.milo.opcua.stack.core.types.structured.ReadValueId;

/** Owns the client and subscription for one transform copy. */
public class OpcUaRead extends BaseTransform<OpcUaReadMeta, OpcUaReadData> {
  public OpcUaRead(TransformMeta transformMeta, OpcUaReadMeta meta, OpcUaReadData data,
      int copyNr, PipelineMeta pipelineMeta, Pipeline pipeline) {
    super(transformMeta, meta, data, copyNr, pipelineMeta, pipeline);
  }

  private String setting(String value) { return value == null ? "" : resolve(value).trim(); }

  private int number(String value, int minimum, String label) throws HopException {
    try {
      int n = Integer.parseInt(setting(value));
      if (n < minimum) throw new NumberFormatException();
      return n;
    } catch (NumberFormatException e) {
      throw new HopException(label + " must be an integer >= " + minimum);
    }
  }

  private long interval(String value, String label) throws HopException {
    try {
      long n = Long.parseLong(setting(value));
      if (n < 1) throw new NumberFormatException();
      return n;
    } catch (NumberFormatException e) {
      throw new HopException(label + " must be an integer >= 1 ms");
    }
  }

  private void configure() throws HopException {
    if ((meta.isRouteBadStatusToError() || meta.isRouteUncertainStatusToError() || meta.isReportCaptureGaps())
        && !getTransformMeta().isDoingErrorHandling()) {
      throw new HopException("Configure an error hop for status routing or capture-gap reporting.");
    }
    if (meta.isPollingEnabled() && meta.isTriggerEnabled())
      throw new HopException("Polling and trigger subscription are mutually exclusive.");
    data.count = meta.isPollingEnabled() || meta.isTriggerEnabled() ? number(meta.getPollCount(), 0, "Count") : 1;
    data.interval = meta.isTriggerEnabled() ? interval(meta.getTriggerPublishingIntervalMs(), "Publishing interval")
        : meta.isPollingEnabled() ? interval(meta.getPollingIntervalMs(), "Polling interval") : 0;
    number(meta.getReconnectAttempts(), 0, "Reconnect attempts");
    List<String> specs = new ArrayList<>();
    if (!meta.isNodeIdsFromInput()) {
      specs.addAll(Arrays.asList(setting(meta.getNodeIds()).split(",", -1)));
    }
    data.specs = specs.toArray(String[]::new);
    data.initialized = true;
  }

  private boolean loadInputs() throws HopException {
    Object[] row = getRow();
    if (row == null) return false;
    var inputMeta = getInputRowMeta();
    String nodeField = setting(meta.getNodeIdField());
    String nsField = setting(meta.getNamespaceUriField());
    if (nodeField.isEmpty()) throw new HopException("Select an incoming NodeId field.");
    int node = inputMeta.indexOfValue(nodeField);
    int ns = nsField.isEmpty() ? -1 : inputMeta.indexOfValue(nsField);
    if (node < 0 || (!nsField.isEmpty() && ns < 0) || node == ns)
      throw new HopException("NodeId and optional namespace must refer to distinct existing fields.");
    List<String> specs = new ArrayList<>();
    while (row != null && !isStopped()) {
      String specification = inputMeta.getString(row, node);
      if (specification == null || specification.isBlank())
        throw new HopException("Missing NodeId in input row " + (specs.size() + 1));
      specs.add(specification.trim());
      String namespace = ns < 0 ? "" : inputMeta.getString(row, ns);
      data.namespaces.add(namespace == null ? "" : namespace.trim());
      data.inputRows.add(Arrays.copyOf(row, inputMeta.size()));
      row = getRow();
    }
    if (isStopped()) return false;
    data.specs = specs.toArray(String[]::new);
    data.output = getInputRowMeta().clone();
    meta.getFields(data.output, getTransformName(), null, null, this, metadataProvider);
    return true;
  }

  private void connect() throws Exception {
    closeClient();
    data.connection = OpcUaConnection.create(setting(meta.getEndpoint()), setting(meta.getSecurityPolicy()),
        setting(meta.getSecurityMode()), setting(meta.getUsername()), setting(meta.getPassword()),
        setting(meta.getServerCertificate()), meta.isTrustAllServerCertificates());
    var client = data.connection.getClient();
    client.connect().get(15, TimeUnit.SECONDS);
    data.dropped = 0;
    data.lastProbe = System.nanoTime();
    prepareNodes();
  }

  private void prepareNodes() throws Exception {
    var client = data.connection.getClient();
    data.nodes = new NodeId[data.specs.length];
    for (int i = 0; i < data.nodes.length; i++) {
      String ns = meta.isNodeIdsFromInput() ? data.namespaces.get(i) : setting(meta.getNamespaceUri());
      data.nodes[i] = NodeIdSpec.resolve(data.specs[i], ns,
          meta.isNodeIdsFromInput() && meta.isNamespaceIndexFromInput(), client);
    }
    try { data.browseNames = OpcUaBrowseNames.read(client, data.nodes); }
    catch (Exception e) { data.browseNames = new String[data.nodes.length]; logBasic("BrowseName attributes unavailable."); }
    if (meta.isTriggerEnabled()) {
      NodeId trigger = NodeIdSpec.resolve(setting(meta.getTriggerNodeId()), setting(meta.getNamespaceUri()), client);
      data.trigger = new OpcUaTriggerReader(client, trigger, data.nodes,
          Double.parseDouble(setting(meta.getTriggerDeadband())), data.interval);
    }
  }

  private void closeClient() {
    if (data.trigger != null) { data.trigger.close(); data.trigger = null; }
    if (data.connection != null) { data.connection.close(); data.connection = null; }
  }

  private void pause(long millis) throws InterruptedException {
    while (millis > 0 && !isStopped()) {
      long part = Math.min(250, millis);
      Thread.sleep(part);
      millis -= part;
    }
  }

  private void reconnect(Exception failure) throws Exception {
    int limit = number(meta.getReconnectAttempts(), 0, "Reconnect attempts");
    int attempt = 0;
    Exception last = failure;
    while (!isStopped() && (limit == 0 || attempt < limit)) {
      if (!OpcUaReconnectPolicy.isTransient(last)) throw last;
      pause(OpcUaReconnectPolicy.delayForAttempt(++attempt));
      if (isStopped()) return;
      try { connect(); logBasic("OPC UA connection restored; capture completeness during outage is unknown."); return; }
      catch (Exception e) { last = e; }
    }
    if (!isStopped()) throw last;
  }

  private DataValue[] capture() throws Exception {
    var client = data.connection.getClient();
    if (data.trigger != null) return data.trigger.nextSnapshot(500);
    if (!meta.isBatchReadEnabled()) {
      DataValue[] values = new DataValue[data.nodes.length];
      for (int i = 0; i < values.length; i++)
        values[i] = client.readValue(0.0, TimestampsToReturn.Both, data.nodes[i]).get(15, TimeUnit.SECONDS);
      return values;
    }
    List<ReadValueId> reads = new ArrayList<>();
    for (NodeId node : data.nodes)
      reads.add(ReadValueId.builder().nodeId(node).attributeId(AttributeId.Value.uid()).build());
    return client.read(0.0, TimestampsToReturn.Both, reads)
        .thenApply(r -> r.getResults()).get(15, TimeUnit.SECONDS);
  }

  private void gap(String code, long dropped, Date start, Date end) throws HopException {
    if (!meta.isReportCaptureGaps()) return;
    Object[] row = new Object[(meta.isNodeIdsFromInput() ? getInputRowMeta().size() : 0) + 17];
    int offset = row.length - 8;
    row[offset] = "CAPTURE_GAP"; row[offset + 1] = code;
    row[offset + 2] = getTransformName() + "." + getCopy();
    row[offset + 3] = end == null ? new Date() : end;
    row[offset + 4] = start;
    row[offset + 5] = end;
    if (start != null && end != null) row[offset + 6] = Math.max(0L, end.getTime() - start.getTime());
    if (dropped > 0) row[offset + 7] = dropped;
    putError(data.output, row, 1, "OPC UA capture completeness is unknown.", "event_code", code);
  }

  @Override public boolean processRow() throws HopException {
    try {
      if (!data.initialized) {
        configure();
        if (meta.isNodeIdsFromInput()) {
          if (!loadInputs()) { setOutputDone(); return false; }
        } else {
          data.output = new RowMeta();
          meta.getFields(data.output, getTransformName(), null, null, this, metadataProvider);
        }
        try { connect(); }
        catch (Exception e) { reconnect(e); }
      }
      if (isStopped()) { setOutputDone(); return false; }
      if (data.values == null && data.count > 0 && data.captures >= data.count) {
        setOutputDone(); return false;
      }
      if (data.values == null) {
        try {
          data.values = capture();
          if (data.values == null && data.trigger != null
              && System.nanoTime() - data.lastProbe >= TimeUnit.SECONDS.toNanos(5)) {
            data.trigger.checkConnection();
            data.lastProbe = System.nanoTime();
          }
        } catch (Exception e) {
          if (!OpcUaReconnectPolicy.isTransient(e)) throw e;
          Date outageStart = new Date();
          reconnect(e);
          if (!isStopped()) gap("OPCUA_GAP_CONNECTION_OUTAGE", 0, outageStart, new Date());
          return !isStopped();
        }
        if (data.trigger != null) {
          long dropped = data.trigger.getDroppedEventCount();
          if (dropped > data.dropped) {
            logBasic("WARNING: OPC UA trigger notifications were dropped: " + (dropped - data.dropped));
            gap("OPCUA_GAP_TRIGGER_QUEUE_OVERFLOW", dropped - data.dropped, null, null);
          }
          data.dropped = dropped;
        }
        if (data.values == null) return true;
        if (data.values.length != data.nodes.length) throw new HopException("Unexpected OPC UA read result length.");
        data.captures++;
        data.captureId++;
        data.index = 0;
      }
      int i = data.index;
      DataValue value = data.values[i];
      if (value == null) throw new HopException("OPC UA returned a null DataValue.");
      Object raw = value.getValue() == null ? null : value.getValue().getValue();
      var time = value.getSourceTime();
      Object[] base = new Object[meta.isReportCaptureGaps() ? 17 : 9];
      base[0] = NodeIdSpec.display(data.specs[i], data.nodes[i]);
      base[1] = raw == null ? null : String.valueOf(raw);
      base[2] = org.apache.hop.core.util.JsonUtil.mapObjectToJson(OpcUaValueMapper.toJavaValue(raw));
      base[3] = OpcUaValueMapper.typeName(raw);
      base[4] = String.valueOf(value.getStatusCode());
      base[5] = time == null ? null : time.toString();
      base[6] = time == null ? null : time.getJavaDate();
      base[7] = String.valueOf(data.captureId);
      base[8] = data.browseNames[i];
      Object[] row = base;
      if (meta.isNodeIdsFromInput()) {
        Object[] input = data.inputRows.get(i);
        row = Arrays.copyOf(input, input.length + base.length);
        System.arraycopy(base, 0, row, input.length, base.length);
      }
      var status = value.getStatusCode();
      boolean bad = status != null && status.isBad() && meta.isRouteBadStatusToError();
      boolean uncertain = status != null && status.isUncertain() && meta.isRouteUncertainStatusToError();
      if (bad || uncertain) {
        String code = bad ? "OPCUA_BAD_STATUS" : "OPCUA_UNCERTAIN_STATUS";
        if (meta.isReportCaptureGaps()) {
          int offset = row.length - 8;
          row[offset] = "MEASUREMENT_ERROR"; row[offset + 1] = code;
          row[offset + 2] = getTransformName() + "." + getCopy(); row[offset + 3] = new Date();
        }
        putError(data.output, row, 1, "OPC UA status " + status,
            meta.isNodeIdsFromInput() ? "opcua_status" : "status", code);
      } else putRow(data.output, row);
      if (++data.index == data.nodes.length) {
        data.values = null;
        if (!meta.isTriggerEnabled() && (data.count == 0 || data.captures < data.count)) pause(data.interval);
      }
      return true;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt(); setOutputDone(); return false;
    } catch (Exception e) {
      throw new HopException(OpcUaConnection.describeFailure(e, setting(meta.getUsername()), setting(meta.getPassword())));
    }
  }

  @Override public void dispose() { closeClient(); super.dispose(); }
}
