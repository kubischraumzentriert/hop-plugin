package io.github.kubischraumzentriert.hop.opcua;

import java.util.ArrayList;
import java.util.List;
import org.apache.hop.core.annotations.Transform;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.metadata.api.HopMetadataProperty;
import org.apache.hop.pipeline.transform.BaseTransformMeta;

@Transform(id = "KubischOpcUaServer", documentationUrl = OpcUaHelp.SERVER_DOCUMENTATION_URL, name = "OPC UA Server", categoryDescription = "Output",
    description = "Publish input fields as OPC UA variables.", image = "opcua-server.svg")
public class OpcUaServerMeta extends BaseTransformMeta<OpcUaServer, OpcUaServerData> {
  @HopMetadataProperty(key = "bind_address", injectionKey = "BIND_ADDRESS")
  private String bindAddress = "127.0.0.1";
  @HopMetadataProperty(key = "advertised_host", injectionKey = "ADVERTISED_HOST")
  private String advertisedHost = "127.0.0.1";
  @HopMetadataProperty(key = "port", injectionKey = "PORT")
  private String port = "4844";
  @HopMetadataProperty(key = "path", injectionKey = "PATH")
  private String path = "/hop/";
  @HopMetadataProperty(key = "namespace_uri", injectionKey = "NAMESPACE_URI")
  private String namespaceUri = "urn:apache:hop:opcua:server";
  @HopMetadataProperty(key = "source_node_id_field", injectionKey = "SOURCE_NODE_ID_FIELD")
  private String sourceNodeIdField = "";
  @HopMetadataProperty(key = "source_id_field", injectionKey = "SOURCE_ID_FIELD")
  private String sourceIdField = "";
  @HopMetadataProperty(key = "source_state_field", injectionKey = "SOURCE_STATE_FIELD")
  private String sourceStateField = "";
  @HopMetadataProperty(key = "security_policy", injectionKey = "SECURITY_POLICY")
  private String securityPolicy = "None";
  @HopMetadataProperty(key = "security_mode", injectionKey = "SECURITY_MODE")
  private String securityMode = "None";
  @HopMetadataProperty(key = "username", injectionKey = "USERNAME")
  private String username = "";
  @HopMetadataProperty(key = "password", injectionKey = "PASSWORD", password = true)
  private String password = "";
  @HopMetadataProperty(key = "security_directory", injectionKey = "SECURITY_DIRECTORY")
  private String securityDirectory = "";
  @HopMetadataProperty(key = "diagnostics_enabled", injectionKey = "DIAGNOSTICS_ENABLED")
  private boolean diagnosticsEnabled;
  @HopMetadataProperty(key = "username_without_security", injectionKey = "USERNAME_WITHOUT_SECURITY")
  private boolean usernameWithoutSecurity;
  @HopMetadataProperty(key = "password_variable", injectionKey = "PASSWORD_VARIABLE")
  private boolean passwordVariable;
  @HopMetadataProperty(key = "variable", groupKey = "variables", listItemClass = ServerVariable.class)
  private List<ServerVariable> variables = new ArrayList<>();
  @HopMetadataProperty(key = "source", groupKey = "sources", listItemClass = ServerSource.class)
  private List<ServerSource> sources = new ArrayList<>();
  public OpcUaServerMeta() { setDefault(); }
  @Override public void setDefault() {
    bindAddress = "127.0.0.1";
    advertisedHost = "127.0.0.1";
    port = "4844";
    path = "/hop/";
    namespaceUri = "urn:apache:hop:opcua:server";
    sourceNodeIdField = "";
    sourceIdField = "";
    sourceStateField = "";
    securityPolicy = "None";
    securityMode = "None";
    username = "";
    password = "";
    securityDirectory = "";
    diagnosticsEnabled = false;
    usernameWithoutSecurity = false;
    passwordVariable = false;
    variables = new ArrayList<>();
    ServerVariable sequence = new ServerVariable();
    sequence.setNodeId("Sequence"); sequence.setBrowseName("Sequence");
    sequence.setDataType("Int32"); sequence.setInitialValue("0");
    variables.add(sequence);
    sources = new ArrayList<>();
  }
  public String getBindAddress() { return bindAddress; }
  public void setBindAddress(String value) { bindAddress = value; }
  public String getAdvertisedHost() { return advertisedHost; }
  public void setAdvertisedHost(String value) { advertisedHost = value; }
  public String getPort() { return port; }
  public void setPort(String value) { port = value; }
  public String getPath() { return path; }
  public void setPath(String value) { path = value; }
  public String getNamespaceUri() { return namespaceUri; }
  public void setNamespaceUri(String value) { namespaceUri = value; }
  public String getSourceNodeIdField() { return sourceNodeIdField; }
  public void setSourceNodeIdField(String value) { sourceNodeIdField = value; }
  public String getSourceIdField() { return sourceIdField; }
  public void setSourceIdField(String value) { sourceIdField = value; }
  public String getSourceStateField() { return sourceStateField; }
  public void setSourceStateField(String value) { sourceStateField = value; }
  public String getSecurityPolicy() { return securityPolicy; }
  public void setSecurityPolicy(String value) { securityPolicy = value; }
  public String getSecurityMode() { return securityMode; }
  public void setSecurityMode(String value) { securityMode = value; }
  public String getUsername() { return username; }
  public void setUsername(String value) { username = value; }
  public String getPassword() { return password; }
  public void setPassword(String value) { password = value; }
  public String getSecurityDirectory() { return securityDirectory; }
  public void setSecurityDirectory(String value) { securityDirectory = value; }
  public boolean isDiagnosticsEnabled() { return diagnosticsEnabled; }
  public void setDiagnosticsEnabled(boolean value) { diagnosticsEnabled = value; }
  public boolean isUsernameWithoutSecurity() { return usernameWithoutSecurity; }
  public void setUsernameWithoutSecurity(boolean value) { usernameWithoutSecurity = value; }
  public boolean isPasswordVariable() { return passwordVariable; }
  public void setPasswordVariable(boolean value) { passwordVariable = value; }
  public List<ServerVariable> getVariables() { return variables; }
  public void setVariables(List<ServerVariable> value) { variables = value; }
  public List<ServerSource> getSources() { return sources; }
  public void setSources(List<ServerSource> value) { sources = value; }
  @Override public void getFields(IRowMeta row, String origin, IRowMeta[] info,
      org.apache.hop.pipeline.transform.TransformMeta next,
      org.apache.hop.core.variables.IVariables variables,
      org.apache.hop.metadata.api.IHopMetadataProvider provider) { }
}
