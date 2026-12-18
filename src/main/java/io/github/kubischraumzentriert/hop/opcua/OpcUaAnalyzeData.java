package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.OpcUaConnection;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.pipeline.transform.BaseTransformData;

public class OpcUaAnalyzeData extends BaseTransformData {
  OpcUaConnection connection;
  IRowMeta output;
  boolean completed;
}
