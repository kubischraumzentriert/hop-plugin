package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.OpcUaServerRuntime;
import org.apache.hop.pipeline.transform.BaseTransformData;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class OpcUaServerData extends BaseTransformData {
  OpcUaServerRuntime runtime;
  boolean initialized;
  int sourceNodeIndex = -1, sourceIndex = -1, stateIndex = -1;
  final Map<String, Integer> valueIndexes = new LinkedHashMap<>();
  final Map<String, ServerVariable> mappings = new LinkedHashMap<>();
  Set<String> sources;
}
