package io.github.kubischraumzentriert.hop.opcua;

import org.apache.hop.core.annotations.Transform;
import org.apache.hop.core.exception.HopTransformException;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.core.row.value.ValueMetaString;
import org.apache.hop.core.row.value.ValueMetaBoolean;
import org.apache.hop.core.variables.IVariables;
import org.apache.hop.metadata.api.HopMetadataProperty;
import org.apache.hop.metadata.api.IHopMetadataProvider;
import org.apache.hop.pipeline.transform.BaseTransformMeta;
import org.apache.hop.pipeline.transform.TransformMeta;

@Transform(id = "KubischOpcUaWrite", documentationUrl = OpcUaHelp.WRITE_DOCUMENTATION_URL, name = "OPC UA Write", categoryDescription = "Output",
    description = "Write a configured OPC UA variable or values from input rows.", image = "opcua-write.svg")
public class OpcUaWriteMeta extends BaseTransformMeta<OpcUaWrite, OpcUaWriteData> {
  public static final String MODE_SINGLE = "SINGLE";
  public static final String MODE_INPUT_FIELDS = "INPUT_FIELDS";
  @HopMetadataProperty(key = "endpoint", injectionKey = "ENDPOINT")
  private String endpoint = "opc.tcp://127.0.0.1:4841/wii/";
  @HopMetadataProperty(key = "write_mode", injectionKey = "WRITE_MODE")
  private String writeMode = MODE_SINGLE;
  @HopMetadataProperty(key = "static_node_id", injectionKey = "STATIC_NODE_ID")
  private String staticNodeId = "";
  @HopMetadataProperty(key = "static_value", injectionKey = "STATIC_VALUE")
  private String staticValue = "";
  @HopMetadataProperty(key = "static_data_type", injectionKey = "STATIC_DATA_TYPE")
  private String staticDataType = "String";
  @HopMetadataProperty(key = "node_id_field", injectionKey = "NODE_ID_FIELD")
  private String nodeIdField = "node_id";
  @HopMetadataProperty(key = "namespace_field", injectionKey = "NAMESPACE_FIELD")
  private String namespaceField = "namespace_uri";
  @HopMetadataProperty(key = "value_field", injectionKey = "VALUE_FIELD")
  private String valueField = "value";
  @HopMetadataProperty(key = "data_type_field", injectionKey = "DATA_TYPE_FIELD")
  private String dataTypeField = "data_type";
  @HopMetadataProperty(key = "continue_on_bad_status", injectionKey = "CONTINUE_ON_BAD_STATUS")
  private boolean continueOnBadStatus = false;
  @HopMetadataProperty(key = "security_policy", injectionKey = "SECURITY_POLICY")
  private String securityPolicy = "None";
  @HopMetadataProperty(key = "security_mode", injectionKey = "SECURITY_MODE")
  private String securityMode = "None";
  @HopMetadataProperty(key = "username", injectionKey = "USERNAME")
  private String username = "";
  @HopMetadataProperty(key = "password", injectionKey = "PASSWORD", password = true)
  private String password = "";
  @HopMetadataProperty(key = "password_variable", injectionKey = "PASSWORD_VARIABLE")
  private boolean passwordVariable = false;
  @HopMetadataProperty(key = "server_certificate", injectionKey = "SERVER_CERTIFICATE")
  private String serverCertificate = "";
  @HopMetadataProperty(key = "trust_all_server_certificates", injectionKey = "TRUST_ALL_SERVER_CERTIFICATES")
  private boolean trustAllServerCertificates = false;
  public String getEndpoint() { return endpoint; }
  public void setEndpoint(String value) { endpoint = value; }
  public String getWriteMode() { return writeMode; }
  public void setWriteMode(String value) { writeMode = value; }
  public String getStaticNodeId() { return staticNodeId; }
  public void setStaticNodeId(String value) { staticNodeId = value; }
  public String getStaticValue() { return staticValue; }
  public void setStaticValue(String value) { staticValue = value; }
  public String getStaticDataType() { return staticDataType; }
  public void setStaticDataType(String value) { staticDataType = value; }
  public String getNodeIdField() { return nodeIdField; }
  public void setNodeIdField(String value) { nodeIdField = value; }
  public String getNamespaceField() { return namespaceField; }
  public void setNamespaceField(String value) { namespaceField = value; }
  public String getValueField() { return valueField; }
  public void setValueField(String value) { valueField = value; }
  public String getDataTypeField() { return dataTypeField; }
  public void setDataTypeField(String value) { dataTypeField = value; }
  public boolean isContinueOnBadStatus() { return continueOnBadStatus; }
  public void setContinueOnBadStatus(boolean value) { continueOnBadStatus = value; }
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

  public boolean isSingleWrite() { return !MODE_INPUT_FIELDS.equalsIgnoreCase(writeMode); }

  @Override public void setDefault() {
    endpoint = "opc.tcp://127.0.0.1:4841/wii/";
    writeMode = MODE_SINGLE;
    staticNodeId = "";
    staticValue = "";
    staticDataType = "String";
    nodeIdField = "node_id";
    namespaceField = "namespace_uri";
    valueField = "value";
    dataTypeField = "data_type";
    continueOnBadStatus = false;
    securityPolicy = "None";
    securityMode = "None";
    username = "";
    password = "";
    passwordVariable = false;
    serverCertificate = "";
    trustAllServerCertificates = false;

  }

  @Override public void getFields(IRowMeta row, String origin, IRowMeta[] info, TransformMeta next,
      IVariables variables, IHopMetadataProvider provider) throws HopTransformException {
    for (String name : new String[] {"opcua_write_node_id", "opcua_write_data_type",
        "opcua_write_status", "opcua_write_success"}) {
      if (row.indexOfValue(name) >= 0)
        throw new HopTransformException("Incoming field conflicts with OPC UA Write result: " + name);
      org.apache.hop.core.row.IValueMeta field = name.equals("opcua_write_success")
          ? new ValueMetaBoolean(name) : new ValueMetaString(name);
      field.setOrigin(origin);
      row.addValueMeta(field);
    }
  }
}
