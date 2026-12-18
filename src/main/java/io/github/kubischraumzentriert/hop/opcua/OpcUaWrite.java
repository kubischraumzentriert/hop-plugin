package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.NodeIdSpec;
import io.github.kubischraumzentriert.hop.opcua.core.OpcUaConnection;
import java.util.Arrays;
import java.util.Collections;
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
import org.eclipse.milo.opcua.stack.core.types.builtin.StatusCode;
import org.eclipse.milo.opcua.stack.core.types.builtin.Variant;
import org.eclipse.milo.opcua.stack.core.types.structured.WriteValue;

/** One OPC UA write per configured value or input row. An ambiguous write is never retried. */
public class OpcUaWrite extends BaseTransform<OpcUaWriteMeta, OpcUaWriteData> {
  public OpcUaWrite(TransformMeta transformMeta, OpcUaWriteMeta meta, OpcUaWriteData data,
      int copyNr, PipelineMeta pipelineMeta, Pipeline pipeline) {
    super(transformMeta, meta, data, copyNr, pipelineMeta, pipeline);
  }

  private String setting(String value) { return value == null ? "" : resolve(value).trim(); }

  private int field(String name, String label) throws HopException {
    int index = getInputRowMeta().indexOfValue(setting(name));
    if (index < 0) throw new HopException("Incoming " + label + " field was not found.");
    return index;
  }

  private void initialize() throws Exception {
    if (meta.isSingleWrite()) {
      if (!getInputRowSets().isEmpty())
        throw new HopException("Single-node mode does not consume input rows. Select input fields mode.");
      data.output = new RowMeta();
    } else {
      if (getInputRowMeta() == null) throw new HopException("Input fields mode requires an upstream transform.");
      data.nodeIndex = field(meta.getNodeIdField(), "NodeId");
      data.valueIndex = field(meta.getValueField(), "value");
      data.typeIndex = field(meta.getDataTypeField(), "data type");
      data.namespaceIndex = setting(meta.getNamespaceField()).isEmpty() ? -1 : field(meta.getNamespaceField(), "namespace");
      int[] fields = {data.nodeIndex, data.valueIndex, data.typeIndex, data.namespaceIndex};
      for (int i = 0; i < fields.length; i++) for (int j = i + 1; j < fields.length; j++)
        if (fields[i] >= 0 && fields[i] == fields[j])
          throw new HopException("NodeId, namespace, value and data type must use distinct input fields.");
      data.output = getInputRowMeta().clone();
    }
    meta.getFields(data.output, getTransformName(), null, null, this, metadataProvider);
    data.connection = OpcUaConnection.create(setting(meta.getEndpoint()), setting(meta.getSecurityPolicy()),
        setting(meta.getSecurityMode()), setting(meta.getUsername()), setting(meta.getPassword()),
        setting(meta.getServerCertificate()), meta.isTrustAllServerCertificates());
    data.connection.getClient().connect().get(15, TimeUnit.SECONDS);
    if (meta.isTrustAllServerCertificates() && !"None".equals(setting(meta.getSecurityPolicy())))
      logBasic("SECURITY WARNING: Trust-All is enabled. Server identity is not verified.");
    data.initialized = true;
  }

  private String cell(Object[] row, int index, String label) throws HopException {
    if (index < 0 || index >= row.length || row[index] == null || String.valueOf(row[index]).isBlank())
      throw new HopException("Input row has no " + label + ".");
    return String.valueOf(row[index]).trim();
  }

  private StatusCode write(NodeId node, Object value) throws Exception {
    WriteValue request = WriteValue.builder().nodeId(node).attributeId(AttributeId.Value.uid())
        .value(new DataValue(new Variant(value))).build();
    // A timeout may occur after the server applied the write. Never replay it.
    var response = data.connection.getClient().write(Collections.singletonList(request)).get(15, TimeUnit.SECONDS);
    StatusCode[] results = response.getResults();
    if (results == null || results.length != 1 || results[0] == null)
      throw new IllegalStateException("OPC UA Write returned an unexpected operation status.");
    return results[0];
  }

  @Override public boolean processRow() throws HopException {
    try {
      if (isStopped() || data.completed) { setOutputDone(); return false; }
      // Hop initializes the input row metadata when the first row is read.
      Object[] input = meta.isSingleWrite() ? null : getRow();
      if (!meta.isSingleWrite() && input == null) { setOutputDone(); return false; }
      if (!data.initialized) {
        try { initialize(); }
        catch (Exception e) {
          throw new HopException(OpcUaConnection.describeFailure(e, setting(meta.getUsername()), setting(meta.getPassword())));
        }
      }
      String spec, namespace, type;
      Object value;
      try {
        if (meta.isSingleWrite()) {
          spec = setting(meta.getStaticNodeId());
          if (!spec.startsWith("ns=") && !spec.startsWith("nsu="))
            throw new HopException("Single write requires a complete ns= or nsu= NodeId.");
          namespace = "";
          type = OpcUaWriteValueConverter.canonicalType(setting(meta.getStaticDataType()));
          String raw = meta.getStaticValue() == null ? "" : resolve(meta.getStaticValue());
          value = OpcUaWriteValueConverter.convert(raw, type);
        } else {
          spec = cell(input, data.nodeIndex, "NodeId");
          namespace = data.namespaceIndex < 0 || input[data.namespaceIndex] == null ? ""
              : String.valueOf(input[data.namespaceIndex]).trim();
          type = OpcUaWriteValueConverter.canonicalType(cell(input, data.typeIndex, "data type"));
          if (data.valueIndex >= input.length) throw new HopException("Input row has no value.");
          value = OpcUaWriteValueConverter.convert(input[data.valueIndex], type);
        }
      } catch (IllegalArgumentException e) {
        throw new HopException("Invalid OPC UA Write input: " + e.getMessage(), e);
      }
      NodeId node = NodeIdSpec.resolve(spec, namespace, data.connection.getClient());
      StatusCode status;
      try { status = write(node, value); }
      catch (Exception e) {
        throw new HopException("OPC UA Write failed or its outcome is unknown. The write was not retried. "
            + OpcUaConnection.describeFailure(e, setting(meta.getUsername()), setting(meta.getPassword())));
      }
      int offset = input == null ? 0 : getInputRowMeta().size();
      Object[] output = input == null ? new Object[4] : Arrays.copyOf(input, offset + 4);
      output[offset] = node.toParseableString();
      output[offset + 1] = type;
      output[offset + 2] = status.toString();
      output[offset + 3] = status.isGood();
      putRow(data.output, output);
      if (!status.isGood()) {
        String message = "OPC UA Write returned " + status + " for " + node + " (" + type + ").";
        if (!meta.isSingleWrite() && meta.isContinueOnBadStatus()) logBasic("WARNING: " + message);
        else throw new HopException(message + " The result row was emitted before stopping.");
      }
      if (meta.isSingleWrite()) { data.completed = true; setOutputDone(); return false; }
      return true;
    } catch (HopException e) { throw e; }
    catch (Exception e) {
      throw new HopException(OpcUaConnection.describeFailure(e, setting(meta.getUsername()), setting(meta.getPassword())));
    }
  }

  @Override public void dispose() {
    if (data.connection != null) { data.connection.close(); data.connection = null; }
    super.dispose();
  }
}
