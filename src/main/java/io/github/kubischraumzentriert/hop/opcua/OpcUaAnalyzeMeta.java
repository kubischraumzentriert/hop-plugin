package io.github.kubischraumzentriert.hop.opcua;

import org.apache.hop.core.annotations.Transform;
import org.apache.hop.core.exception.HopTransformException;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.core.row.IValueMeta;
import org.apache.hop.core.row.value.ValueMetaBoolean;
import org.apache.hop.core.row.value.ValueMetaInteger;
import org.apache.hop.core.row.value.ValueMetaString;
import org.apache.hop.core.variables.IVariables;
import org.apache.hop.metadata.api.HopMetadataProperty;
import org.apache.hop.metadata.api.IHopMetadataProvider;
import org.apache.hop.pipeline.transform.BaseTransformMeta;
import org.apache.hop.pipeline.transform.TransformMeta;

@Transform(id = "KubischOpcUaAnalyze", name = "OPC UA Analyze", categoryDescription = "Input",
    description = "Read-only bounded OPC UA inventory and activity analysis.", image = "opcua-analyze.svg",
    documentationUrl = OpcUaHelp.ANALYZE_DOCUMENTATION_URL)
public class OpcUaAnalyzeMeta extends BaseTransformMeta<OpcUaAnalyze, OpcUaAnalyzeData> {
  public static final String INVENTORY = "Inventory", ACTIVITY = "Activity";
  @HopMetadataProperty(key = "mode", injectionKey = "MODE")
  private String mode = "Inventory";
  @HopMetadataProperty(key = "endpoint", injectionKey = "ENDPOINT")
  private String endpoint = "opc.tcp://127.0.0.1:4841/wii/";
  @HopMetadataProperty(key = "namespace_uri", injectionKey = "NAMESPACE_URI")
  private String namespaceUri = "";
  @HopMetadataProperty(key = "node_ids", injectionKey = "NODE_IDS")
  private String nodeIds = "";
  @HopMetadataProperty(key = "start_node_id", injectionKey = "START_NODE_ID")
  private String startNodeId = "";
  @HopMetadataProperty(key = "max_depth", injectionKey = "MAX_DEPTH")
  private String maxDepth = "4";
  @HopMetadataProperty(key = "max_nodes", injectionKey = "MAX_NODES")
  private String maxNodes = "1000";
  @HopMetadataProperty(key = "max_runtime_ms", injectionKey = "MAX_RUNTIME_MS")
  private String maxRuntimeMs = "30000";
  @HopMetadataProperty(key = "expected_type", injectionKey = "EXPECTED_TYPE")
  private String expectedType = "";
  @HopMetadataProperty(key = "sample_interval_ms", injectionKey = "SAMPLE_INTERVAL_MS")
  private String sampleIntervalMs = "250";
  @HopMetadataProperty(key = "observation_duration_ms", injectionKey = "OBSERVATION_DURATION_MS")
  private String observationDurationMs = "5000";
  @HopMetadataProperty(key = "security_policy", injectionKey = "SECURITY_POLICY")
  private String securityPolicy = "None";
  @HopMetadataProperty(key = "security_mode", injectionKey = "SECURITY_MODE")
  private String securityMode = "None";
  @HopMetadataProperty(key = "username", injectionKey = "USERNAME")
  private String username = "";
  @HopMetadataProperty(key = "password", injectionKey = "PASSWORD", password = true)
  private String password = "";
  @HopMetadataProperty(key = "server_certificate", injectionKey = "SERVER_CERTIFICATE")
  private String serverCertificate = "";
  @HopMetadataProperty(key = "read_test", injectionKey = "READ_TEST")
  private boolean readTest;
  @HopMetadataProperty(key = "password_variable", injectionKey = "PASSWORD_VARIABLE")
  private boolean passwordVariable;
  @HopMetadataProperty(key = "trust_all_server_certificates", injectionKey = "TRUST_ALL_SERVER_CERTIFICATES")
  private boolean trustAllServerCertificates;
  public String getMode() { return mode; }
  public void setMode(String value) { mode = value; }
  public String getEndpoint() { return endpoint; }
  public void setEndpoint(String value) { endpoint = value; }
  public String getNamespaceUri() { return namespaceUri; }
  public void setNamespaceUri(String value) { namespaceUri = value; }
  public String getNodeIds() { return nodeIds; }
  public void setNodeIds(String value) { nodeIds = value; }
  public String getStartNodeId() { return startNodeId; }
  public void setStartNodeId(String value) { startNodeId = value; }
  public String getMaxDepth() { return maxDepth; }
  public void setMaxDepth(String value) { maxDepth = value; }
  public String getMaxNodes() { return maxNodes; }
  public void setMaxNodes(String value) { maxNodes = value; }
  public String getMaxRuntimeMs() { return maxRuntimeMs; }
  public void setMaxRuntimeMs(String value) { maxRuntimeMs = value; }
  public String getExpectedType() { return expectedType; }
  public void setExpectedType(String value) { expectedType = value; }
  public String getSampleIntervalMs() { return sampleIntervalMs; }
  public void setSampleIntervalMs(String value) { sampleIntervalMs = value; }
  public String getObservationDurationMs() { return observationDurationMs; }
  public void setObservationDurationMs(String value) { observationDurationMs = value; }
  public String getSecurityPolicy() { return securityPolicy; }
  public void setSecurityPolicy(String value) { securityPolicy = value; }
  public String getSecurityMode() { return securityMode; }
  public void setSecurityMode(String value) { securityMode = value; }
  public String getUsername() { return username; }
  public void setUsername(String value) { username = value; }
  public String getPassword() { return password; }
  public void setPassword(String value) { password = value; }
  public String getServerCertificate() { return serverCertificate; }
  public void setServerCertificate(String value) { serverCertificate = value; }
  public boolean isReadTest() { return readTest; }
  public void setReadTest(boolean value) { readTest = value; }
  public boolean isPasswordVariable() { return passwordVariable; }
  public void setPasswordVariable(boolean value) { passwordVariable = value; }
  public boolean isTrustAllServerCertificates() { return trustAllServerCertificates; }
  public void setTrustAllServerCertificates(boolean value) { trustAllServerCertificates = value; }

  @Override public void setDefault() {
    mode = "Inventory";
    endpoint = "opc.tcp://127.0.0.1:4841/wii/";
    namespaceUri = "";
    nodeIds = "";
    startNodeId = "";
    maxDepth = "4";
    maxNodes = "1000";
    maxRuntimeMs = "30000";
    expectedType = "";
    sampleIntervalMs = "250";
    observationDurationMs = "5000";
    securityPolicy = "None";
    securityMode = "None";
    username = "";
    password = "";
    serverCertificate = "";
    readTest = false;
    passwordVariable = false;
    trustAllServerCertificates = false;

  }

  static final String[] STRINGS = {"analysis_mode", "namespace_uri", "node_id", "browse_path",
      "browse_name", "node_class", "data_type", "description", "engineering_unit", "read_test",
      "expected_type", "actual_type", "analysis_status", "analysis_result", "last_status"};
  static final String[] NUMBERS = {"scan_duration_ms", "sample_interval_ms", "observation_duration_ms",
      "sample_count", "value_changes", "status_changes", "source_timestamp_progress",
      "missing_source_timestamps", "unreadable_samples", "observation_gaps"};

  @Override public void getFields(IRowMeta row, String origin, IRowMeta[] info, TransformMeta next,
      IVariables variables, IHopMetadataProvider provider) throws HopTransformException {
    for (String name : STRINGS) add(row, new ValueMetaString(name), origin);
    add(row, new ValueMetaBoolean("scan_complete"), origin);
    for (String name : NUMBERS) add(row, new ValueMetaInteger(name), origin);
  }

  private static void add(IRowMeta row, IValueMeta field, String origin) throws HopTransformException {
    if (row.indexOfValue(field.getName()) >= 0)
      throw new HopTransformException("Duplicate Analyze output field: " + field.getName());
    field.setOrigin(origin); row.addValueMeta(field);
  }
}
