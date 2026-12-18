package io.github.kubischraumzentriert.hop.opcua;

import java.util.*;
import io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher;
import org.apache.hop.core.annotations.Transform;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.metadata.api.HopMetadataProperty;
import org.apache.hop.pipeline.transform.BaseTransformMeta;

@Transform(id="KubischOpcUaModelServer", documentationUrl=OpcUaHelp.MODEL_DOCUMENTATION_URL,
    name="OPC UA Model Server", categoryDescription="Output",
    description="Publish a NodeSet2 model with explicit source bindings.", image="opcua-model-server.svg")
public class OpcUaModelServerMeta extends BaseTransformMeta<OpcUaModelServer, OpcUaModelServerData> {
  @HopMetadataProperty(key="bind_address", injectionKey="BIND_ADDRESS") private String bindAddress = "127.0.0.1";
  @HopMetadataProperty(key="advertised_host", injectionKey="ADVERTISED_HOST") private String advertisedHost = "127.0.0.1";
  @HopMetadataProperty(key="port", injectionKey="PORT") private String port = "4848";
  @HopMetadataProperty(key="path", injectionKey="PATH") private String path = "/model/";
  @HopMetadataProperty(key="model_file", injectionKey="MODEL_FILE") private String modelFile = ModelPublisher.DEFAULT_MODEL;
  @HopMetadataProperty(key="source_id_field", injectionKey="SOURCE_ID_FIELD") private String sourceIdField = "source_id";
  @HopMetadataProperty(key="source_node_id_field", injectionKey="SOURCE_NODE_ID_FIELD") private String sourceNodeIdField = "node_id";
  @HopMetadataProperty(key="security_policy", injectionKey="SECURITY_POLICY") private String securityPolicy = "Basic256Sha256";
  @HopMetadataProperty(key="security_mode", injectionKey="SECURITY_MODE") private String securityMode = "SignAndEncrypt";
  @HopMetadataProperty(key="username", injectionKey="USERNAME") private String username = "";
  @HopMetadataProperty(key="password", injectionKey="PASSWORD", password=true) private String password = "";
  @HopMetadataProperty(key="security_directory", injectionKey="SECURITY_DIRECTORY") private String securityDirectory = "";
  @HopMetadataProperty(key="username_without_security", injectionKey="USERNAME_WITHOUT_SECURITY") private boolean usernameWithoutSecurity;
  @HopMetadataProperty(key="binding", groupKey="bindings", listItemClass=ModelBinding.class) private List<ModelBinding> bindings = new ArrayList<>();
  public String getBindAddress() { return bindAddress; } public void setBindAddress(String s) { bindAddress=s; }
  public String getAdvertisedHost() { return advertisedHost; } public void setAdvertisedHost(String s) { advertisedHost=s; }
  public String getPort() { return port; } public void setPort(String s) { port=s; }
  public String getPath() { return path; } public void setPath(String s) { path=s; }
  public String getModelFile() { return modelFile; } public void setModelFile(String s) { modelFile=s; }
  public String getSourceIdField() { return sourceIdField; } public void setSourceIdField(String s) { sourceIdField=s; }
  public String getSourceNodeIdField() { return sourceNodeIdField; } public void setSourceNodeIdField(String s) { sourceNodeIdField=s; }
  public String getSecurityPolicy() { return securityPolicy; } public void setSecurityPolicy(String s) { securityPolicy=s; }
  public String getSecurityMode() { return securityMode; } public void setSecurityMode(String s) { securityMode=s; }
  public String getUsername() { return username; } public void setUsername(String s) { username=s; }
  public String getPassword() { return password; } public void setPassword(String s) { password=s; }
  public String getSecurityDirectory() { return securityDirectory; } public void setSecurityDirectory(String s) { securityDirectory=s; }
  public boolean isUsernameWithoutSecurity() { return usernameWithoutSecurity; } public void setUsernameWithoutSecurity(boolean b) { usernameWithoutSecurity=b; }
  public List<ModelBinding> getBindings() { return bindings; } public void setBindings(List<ModelBinding> b) { bindings=b; }
  @Override public void getFields(IRowMeta row, String origin, IRowMeta[] info,
      org.apache.hop.pipeline.transform.TransformMeta next, org.apache.hop.core.variables.IVariables variables,
      org.apache.hop.metadata.api.IHopMetadataProvider provider) { }
}
