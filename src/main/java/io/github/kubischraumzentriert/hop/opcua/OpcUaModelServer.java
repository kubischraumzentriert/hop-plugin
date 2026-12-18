package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher;
import java.util.*;
import java.nio.file.Path;
import org.apache.hop.core.exception.HopException;
import org.apache.hop.pipeline.*;
import org.apache.hop.pipeline.transform.*;

public class OpcUaModelServer extends BaseTransform<OpcUaModelServerMeta, OpcUaModelServerData> {
  public OpcUaModelServer(TransformMeta t, OpcUaModelServerMeta m, OpcUaModelServerData d,
      int copy, PipelineMeta pm, Pipeline p) { super(t,m,d,copy,pm,p); }
  private String setting(String s) { return s == null ? "" : resolve(s).trim(); }
  private int field(String s) throws HopException {
    int i = getInputRowMeta() == null ? -1 : getInputRowMeta().indexOfValue(s);
    if (i < 0) throw new HopException("Input field not found: " + s);
    return i;
  }
  @Override public boolean processRow() throws HopException {
    try {
      if (isStopped()) { setOutputDone(); return false; }
      if (data.publisher == null) {
        if (getInputRowSets().isEmpty()) throw new HopException("Model Server requires input.");
        var bindings = new ArrayList<ModelPublisher.Binding>();
        for (var b : meta.getBindings()) bindings.add(new ModelPublisher.Binding(setting(b.getSourceId()),
            setting(b.getSourceNodeId()), setting(b.getInputField()), setting(b.getTargetNamespaceUri()), setting(b.getTargetNodeId())));
        data.publisher = new ModelPublisher(setting(meta.getModelFile()), bindings);
        int port = Integer.parseInt(setting(meta.getPort()));
        if (port < 1 || port > 65535) throw new HopException("Port must be between 1 and 65535.");
        String path = setting(meta.getPath());
        if (!path.startsWith("/")) path = "/" + path;
        if (!path.endsWith("/")) path += "/";
        String dir = setting(meta.getSecurityDirectory());
        data.publisher.start(setting(meta.getBindAddress()), setting(meta.getAdvertisedHost()), port, path,
            setting(meta.getSecurityPolicy()), setting(meta.getSecurityMode()), setting(meta.getUsername()),
            setting(meta.getPassword()), meta.isUsernameWithoutSecurity(), dir.isEmpty() ? null : Path.of(dir));
        logBasic("OPC UA Model Server listening on port " + port + path);
      }
      Object[] row = getRow();
      if (row != null) {
        if (data.fields.isEmpty()) {
          data.sourceIndex = field(setting(meta.getSourceIdField()));
          data.nodeIndex = field(setting(meta.getSourceNodeIdField()));
          for (String f : data.publisher.fields()) data.fields.put(f, field(f));
        }
        data.publisher.update(cell(row, data.sourceIndex), cell(row, data.nodeIndex), f -> row[data.fields.get(f)]);
        putRow(getInputRowMeta(), row); return true;
      }
      logBasic("Input ended. Model Server remains available until the pipeline is stopped.");
      while (!isStopped()) Thread.sleep(250);
      setOutputDone(); return false;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt(); setOutputDone(); return false;
    } catch (Exception e) {
      if (data.publisher != null) data.publisher.close();
      throw new HopException("OPC UA Model Server failed: " + e.getMessage(), e);
    }
  }
  private static String cell(Object[] row, int i) { return row[i] == null ? "" : String.valueOf(row[i]).trim(); }
  @Override public void dispose() { if (data.publisher != null) data.publisher.close(); super.dispose(); }
}
