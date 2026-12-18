package io.github.kubischraumzentriert.hop.opcua.core;

/** One explicitly declared OPC UA variable exposed by the embedded server. */
public final class OpcUaPublishedVariable {
  private final String nodeId;
  private final String sourceId;
  private final String sourceNodeId;
  private final String browseName;
  private final String dataType;
  private final String inputField;
  private final String initialValue;

  public OpcUaPublishedVariable(String nodeId, String browseName, String dataType,
      String inputField, String initialValue) {
    this(nodeId, browseName, dataType, inputField, initialValue, "", "");
  }

  public OpcUaPublishedVariable(String nodeId, String browseName, String dataType,
      String inputField, String initialValue, String sourceNodeId) {
    this(nodeId, browseName, dataType, inputField, initialValue, "", sourceNodeId);
  }

  public OpcUaPublishedVariable(String nodeId, String browseName, String dataType,
      String inputField, String initialValue, String sourceId, String sourceNodeId) {
    this.nodeId = value(nodeId);
    this.sourceId = value(sourceId);
    this.sourceNodeId = value(sourceNodeId);
    this.browseName = value(browseName);
    this.dataType = value(dataType);
    this.inputField = value(inputField);
    this.initialValue = value(initialValue);
  }

  private static String value(String text) { return text == null ? "" : text.trim(); }
  public String getNodeId() { return nodeId; }
  public String getSourceId() { return sourceId; }
  public String getSourceNodeId() { return sourceNodeId; }
  public String getBrowseName() { return browseName; }
  public String getDataType() { return dataType; }
  public String getInputField() { return inputField; }
  public String getInitialValue() { return initialValue; }
}
