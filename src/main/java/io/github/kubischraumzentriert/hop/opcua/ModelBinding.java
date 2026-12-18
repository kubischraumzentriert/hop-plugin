package io.github.kubischraumzentriert.hop.opcua;

import org.apache.hop.metadata.api.HopMetadataProperty;

/** One source signal mapped to one model variable. */
public class ModelBinding {
  @HopMetadataProperty(key="sourceId", injectionKey="SOURCEID") private String sourceId = "";
  @HopMetadataProperty(key="sourceNodeId", injectionKey="SOURCENODEID") private String sourceNodeId = "";
  @HopMetadataProperty(key="inputField", injectionKey="INPUTFIELD") private String inputField = "";
  @HopMetadataProperty(key="targetNamespaceUri", injectionKey="TARGETNAMESPACEURI") private String targetNamespaceUri = "";
  @HopMetadataProperty(key="targetNodeId", injectionKey="TARGETNODEID") private String targetNodeId = "";
  public ModelBinding() { }
  public ModelBinding(String a, String b, String c, String d, String e) {
    setSourceId(a); setSourceNodeId(b); setInputField(c); setTargetNamespaceUri(d); setTargetNodeId(e);
  }
  private static String clean(String s) { return s == null ? "" : s.trim(); }
  public String getSourceId() { return sourceId; } public void setSourceId(String s) { sourceId = clean(s); }
  public String getSourceNodeId() { return sourceNodeId; } public void setSourceNodeId(String s) { sourceNodeId = clean(s); }
  public String getInputField() { return inputField; } public void setInputField(String s) { inputField = clean(s); }
  public String getTargetNamespaceUri() { return targetNamespaceUri; } public void setTargetNamespaceUri(String s) { targetNamespaceUri = clean(s); }
  public String getTargetNodeId() { return targetNodeId; } public void setTargetNodeId(String s) { targetNodeId = clean(s); }
}
