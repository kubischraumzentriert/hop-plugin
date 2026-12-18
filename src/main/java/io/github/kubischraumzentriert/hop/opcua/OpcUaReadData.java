package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.OpcUaConnection;
import io.github.kubischraumzentriert.hop.opcua.core.OpcUaTriggerReader;
import java.util.ArrayList;
import java.util.List;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.pipeline.transform.BaseTransformData;
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;

public class OpcUaReadData extends BaseTransformData {
  OpcUaConnection connection;
  OpcUaTriggerReader trigger;
  IRowMeta output;
  NodeId[] nodes;
  String[] specs, browseNames;
  DataValue[] values;
  final List<Object[]> inputRows = new ArrayList<>();
  final List<String> namespaces = new ArrayList<>();
  int index, captures, count, attempts;
  long interval, dropped, lastProbe, captureId;
  boolean initialized;
}
