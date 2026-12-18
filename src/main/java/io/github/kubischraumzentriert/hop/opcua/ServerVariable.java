package io.github.kubischraumzentriert.hop.opcua;

import org.apache.hop.metadata.api.HopMetadataProperty;

/** Serializable Hop configuration for one published variable. */
public class ServerVariable {
  @HopMetadataProperty(key = "nodeId", injectionKey = "NODEID")
  private String nodeId = "";
  @HopMetadataProperty(key = "browseName", injectionKey = "BROWSENAME")
  private String browseName = "";
  @HopMetadataProperty(key = "dataType", injectionKey = "DATATYPE")
  private String dataType = "";
  @HopMetadataProperty(key = "inputField", injectionKey = "INPUTFIELD")
  private String inputField = "";
  @HopMetadataProperty(key = "initialValue", injectionKey = "INITIALVALUE")
  private String initialValue = "";
  @HopMetadataProperty(key = "sourceId", injectionKey = "SOURCEID")
  private String sourceId = "";
  @HopMetadataProperty(key = "sourceNodeId", injectionKey = "SOURCENODEID")
  private String sourceNodeId = "";
  public String getNodeId() { return nodeId; }
  public void setNodeId(String value) { nodeId = value == null ? "" : value; }
  public String getBrowseName() { return browseName; }
  public void setBrowseName(String value) { browseName = value == null ? "" : value; }
  public String getDataType() { return dataType; }
  public void setDataType(String value) { dataType = value == null ? "" : value; }
  public String getInputField() { return inputField; }
  public void setInputField(String value) { inputField = value == null ? "" : value; }
  public String getInitialValue() { return initialValue; }
  public void setInitialValue(String value) { initialValue = value == null ? "" : value; }
  public String getSourceId() { return sourceId; }
  public void setSourceId(String value) { sourceId = value == null ? "" : value; }
  public String getSourceNodeId() { return sourceNodeId; }
  public void setSourceNodeId(String value) { sourceNodeId = value == null ? "" : value; }
}
