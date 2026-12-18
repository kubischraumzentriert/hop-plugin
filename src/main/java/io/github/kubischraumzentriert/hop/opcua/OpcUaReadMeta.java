package io.github.kubischraumzentriert.hop.opcua;

import org.apache.hop.core.annotations.Transform;
import org.apache.hop.core.exception.HopTransformException;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.core.row.value.*;
import org.apache.hop.core.variables.IVariables;
import org.apache.hop.metadata.api.HopMetadataProperty;
import org.apache.hop.metadata.api.IHopMetadataProvider;
import org.apache.hop.pipeline.transform.BaseTransformMeta;
import org.apache.hop.pipeline.transform.TransformMeta;

@Transform(id = "KubischOpcUaRead", documentationUrl = OpcUaHelp.DOCUMENTATION_URL, name = "OPC UA Read",
    description = "Read OPC UA variables by polling or trigger subscription.",
    categoryDescription = "Input", image = "opcua.svg")
public class OpcUaReadMeta extends BaseTransformMeta<OpcUaRead, OpcUaReadData> {
  @HopMetadataProperty(key = "endpoint", injectionKey = "ENDPOINT")
  private String endpoint = "opc.tcp://127.0.0.1:4841/wii/";
  @HopMetadataProperty(key = "namespace_uri", injectionKey = "NAMESPACE_URI")
  private String namespaceUri = "";
  @HopMetadataProperty(key = "node_ids", injectionKey = "NODE_IDS")
  private String nodeIds = "Sequence";
  @HopMetadataProperty(key = "node_ids_from_input", injectionKey = "NODE_IDS_FROM_INPUT")
  private boolean nodeIdsFromInput = false;
  @HopMetadataProperty(key = "node_id_field", injectionKey = "NODE_ID_FIELD")
  private String nodeIdField = "node_id";
  @HopMetadataProperty(key = "namespace_uri_field", injectionKey = "NAMESPACE_URI_FIELD")
  private String namespaceUriField = "namespace_uri";
  @HopMetadataProperty(key = "namespace_index_from_input", injectionKey = "NAMESPACE_INDEX_FROM_INPUT")
  private boolean namespaceIndexFromInput = false;
  @HopMetadataProperty(key = "polling_enabled", injectionKey = "POLLING_ENABLED")
  private boolean pollingEnabled = false;
  @HopMetadataProperty(key = "polling_interval_ms", injectionKey = "POLLING_INTERVAL_MS")
  private String pollingIntervalMs = "1000";
  @HopMetadataProperty(key = "poll_count", injectionKey = "POLL_COUNT")
  private String pollCount = "1";
  @HopMetadataProperty(key = "batch_read_enabled", injectionKey = "BATCH_READ_ENABLED")
  private boolean batchReadEnabled = false;
  @HopMetadataProperty(key = "trigger_enabled", injectionKey = "TRIGGER_ENABLED")
  private boolean triggerEnabled = false;
  @HopMetadataProperty(key = "trigger_node_id", injectionKey = "TRIGGER_NODE_ID")
  private String triggerNodeId = "";
  @HopMetadataProperty(key = "trigger_deadband", injectionKey = "TRIGGER_DEADBAND")
  private String triggerDeadband = "0";
  @HopMetadataProperty(key = "trigger_publishing_interval_ms", injectionKey = "TRIGGER_PUBLISHING_INTERVAL_MS")
  private String triggerPublishingIntervalMs = "250";
  @HopMetadataProperty(key = "route_bad_status_to_error", injectionKey = "ROUTE_BAD_STATUS_TO_ERROR")
  private boolean routeBadStatusToError = false;
  @HopMetadataProperty(key = "route_uncertain_status_to_error", injectionKey = "ROUTE_UNCERTAIN_STATUS_TO_ERROR")
  private boolean routeUncertainStatusToError = false;
  @HopMetadataProperty(key = "report_capture_gaps", injectionKey = "REPORT_CAPTURE_GAPS")
  private boolean reportCaptureGaps = false;
  @HopMetadataProperty(key = "security_policy", injectionKey = "SECURITY_POLICY")
  private String securityPolicy = "None";
  @HopMetadataProperty(key = "security_mode", injectionKey = "SECURITY_MODE")
  private String securityMode = "None";
  @HopMetadataProperty(key = "username", injectionKey = "USERNAME")
  private String username = "";
  @HopMetadataProperty(key = "password", injectionKey = "PASSWORD", password = true)
  private String password = "";
  @HopMetadataProperty(key = "password_variable", injectionKey = "PASSWORD_VARIABLE")
  private boolean passwordVariable;
  @HopMetadataProperty(key = "server_certificate", injectionKey = "SERVER_CERTIFICATE")
  private String serverCertificate = "";
  @HopMetadataProperty(key = "trust_all_server_certificates", injectionKey = "TRUST_ALL_SERVER_CERTIFICATES")
  private boolean trustAllServerCertificates = false;
  @HopMetadataProperty(key = "reconnect_attempts", injectionKey = "RECONNECT_ATTEMPTS")
  private String reconnectAttempts = "0";
  public String getEndpoint() { return endpoint; }
  public void setEndpoint(String value) { endpoint = value; }
  public String getNamespaceUri() { return namespaceUri; }
  public void setNamespaceUri(String value) { namespaceUri = value; }
  public String getNodeIds() { return nodeIds; }
  public void setNodeIds(String value) { nodeIds = value; }
  public boolean isNodeIdsFromInput() { return nodeIdsFromInput; }
  public void setNodeIdsFromInput(boolean value) { nodeIdsFromInput = value; }
  public String getNodeIdField() { return nodeIdField; }
  public void setNodeIdField(String value) { nodeIdField = value; }
  public String getNamespaceUriField() { return namespaceUriField; }
  public void setNamespaceUriField(String value) { namespaceUriField = value; }
  public boolean isNamespaceIndexFromInput() { return namespaceIndexFromInput; }
  public void setNamespaceIndexFromInput(boolean value) { namespaceIndexFromInput = value; }
  public boolean isPollingEnabled() { return pollingEnabled; }
  public void setPollingEnabled(boolean value) { pollingEnabled = value; }
  public String getPollingIntervalMs() { return pollingIntervalMs; }
  public void setPollingIntervalMs(String value) { pollingIntervalMs = value; }
  public String getPollCount() { return pollCount; }
  public void setPollCount(String value) { pollCount = value; }
  public boolean isBatchReadEnabled() { return batchReadEnabled; }
  public void setBatchReadEnabled(boolean value) { batchReadEnabled = value; }
  public boolean isTriggerEnabled() { return triggerEnabled; }
  public void setTriggerEnabled(boolean value) { triggerEnabled = value; }
  public String getTriggerNodeId() { return triggerNodeId; }
  public void setTriggerNodeId(String value) { triggerNodeId = value; }
  public String getTriggerDeadband() { return triggerDeadband; }
  public void setTriggerDeadband(String value) { triggerDeadband = value; }
  public String getTriggerPublishingIntervalMs() { return triggerPublishingIntervalMs; }
  public void setTriggerPublishingIntervalMs(String value) { triggerPublishingIntervalMs = value; }
  public boolean isRouteBadStatusToError() { return routeBadStatusToError; }
  public void setRouteBadStatusToError(boolean value) { routeBadStatusToError = value; }
  public boolean isRouteUncertainStatusToError() { return routeUncertainStatusToError; }
  public void setRouteUncertainStatusToError(boolean value) { routeUncertainStatusToError = value; }
  public boolean isReportCaptureGaps() { return reportCaptureGaps; }
  public void setReportCaptureGaps(boolean value) { reportCaptureGaps = value; }
  public String getSecurityPolicy() { return securityPolicy; }
  public void setSecurityPolicy(String value) { securityPolicy = value; }
  public String getSecurityMode() { return securityMode; }
  public void setSecurityMode(String value) { securityMode = value; }
  public String getUsername() { return username; }
  public void setUsername(String value) { username = value; }
  public String getPassword() { return password; }
  public void setPassword(String value) { password = value; }
  public boolean isPasswordVariable() { return passwordVariable; }
  public void setPasswordVariable(boolean value) { passwordVariable = value; }
  public String getServerCertificate() { return serverCertificate; }
  public void setServerCertificate(String value) { serverCertificate = value; }
  public boolean isTrustAllServerCertificates() { return trustAllServerCertificates; }
  public void setTrustAllServerCertificates(boolean value) { trustAllServerCertificates = value; }
  public String getReconnectAttempts() { return reconnectAttempts; }
  public void setReconnectAttempts(String value) { reconnectAttempts = value; }

  @Override public void setDefault() {
    endpoint = "opc.tcp://127.0.0.1:4841/wii/";
    namespaceUri = "";
    nodeIds = "Sequence";
    nodeIdsFromInput = false;
    nodeIdField = "node_id";
    namespaceUriField = "namespace_uri";
    namespaceIndexFromInput = false;
    pollingEnabled = false;
    pollingIntervalMs = "1000";
    pollCount = "1";
    batchReadEnabled = false;
    triggerEnabled = false;
    triggerNodeId = "";
    triggerDeadband = "0";
    triggerPublishingIntervalMs = "250";
    routeBadStatusToError = false;
    routeUncertainStatusToError = false;
    reportCaptureGaps = false;
    securityPolicy = "None";
    securityMode = "None";
    username = "";
    password = "";
    passwordVariable = false;
    serverCertificate = "";
    trustAllServerCertificates = false;
    reconnectAttempts = "0";
  }

  @Override public void getFields(IRowMeta row, String origin, IRowMeta[] info,
      TransformMeta next, IVariables variables, IHopMetadataProvider provider) throws HopTransformException {
    String p = nodeIdsFromInput ? "opcua_" : "";
    String[] names = {"node_id", "value", "value_native", "value_type", "status",
        "source_timestamp", "source_time", "capture_id", "browse_name"};
    for (String name : names) {
      if (row.indexOfValue(p + name) >= 0) throw new HopTransformException("Duplicate output field: " + p + name);
      org.apache.hop.core.row.IValueMeta field = switch (name) {
        case "value_native" -> new ValueMetaJson(p + name);
        case "source_time" -> new ValueMetaDate(p + name);
        default -> new ValueMetaString(p + name);
      };
      field.setOrigin(origin);
      row.addValueMeta(field);
    }
    if (reportCaptureGaps) {
      for (String name : new String[] {"event_type", "event_code", "event_step_instance",
          "event_observed_at", "observed_outage_start", "observed_outage_end",
          "observed_outage_duration_ms", "dropped_trigger_count"}) {
        if (row.indexOfValue(p + name) >= 0) throw new HopTransformException("Duplicate output field: " + p + name);
        org.apache.hop.core.row.IValueMeta field = switch (name) {
          case "event_observed_at", "observed_outage_start", "observed_outage_end" -> new ValueMetaDate(p + name);
          case "observed_outage_duration_ms", "dropped_trigger_count" -> new ValueMetaInteger(p + name);
          default -> new ValueMetaString(p + name);
        };
        field.setOrigin(origin);
        row.addValueMeta(field);
      }
    }
  }

  @Override public boolean supportsErrorHandling() { return true; }
}
