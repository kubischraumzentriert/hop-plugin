package io.github.kubischraumzentriert.hop.opcua;
import io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher;
import org.apache.hop.pipeline.transform.BaseTransformData;
public class OpcUaModelServerData extends BaseTransformData {
  ModelPublisher publisher;
  int sourceIndex, nodeIndex;
  final java.util.Map<String,Integer> fields = new java.util.HashMap<>();
}
