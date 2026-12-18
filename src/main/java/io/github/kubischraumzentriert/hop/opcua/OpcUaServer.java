package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.*;
import java.nio.file.Path;
import java.time.Instant;
import java.util.*;
import org.apache.hop.core.exception.HopException;
import org.apache.hop.pipeline.Pipeline;
import org.apache.hop.pipeline.PipelineMeta;
import org.apache.hop.pipeline.transform.BaseTransform;
import org.apache.hop.pipeline.transform.TransformMeta;

/** Long-running output transform. The server stays available until the pipeline is stopped. */
public class OpcUaServer extends BaseTransform<OpcUaServerMeta, OpcUaServerData> {
  public OpcUaServer(TransformMeta transformMeta, OpcUaServerMeta meta, OpcUaServerData data,
      int copyNr, PipelineMeta pipelineMeta, Pipeline pipeline) {
    super(transformMeta, meta, data, copyNr, pipelineMeta, pipeline);
  }

  private String setting(String text) { return text == null ? "" : resolve(text).trim(); }
  static String mappingKey(String source, String node) { return source + "\u0000" + node; }

  static void validate(List<ServerVariable> variables, List<ServerSource> sources,
      String nodeField, String sourceField, String stateField, boolean diagnostics) {
    if (variables == null || variables.isEmpty()) throw new IllegalArgumentException("Configure at least one variable.");
    if (!sourceField.isEmpty() && nodeField.isEmpty()) throw new IllegalArgumentException("Source ID requires a source NodeId field.");
    if (diagnostics && (sourceField.isEmpty() || sources == null || sources.isEmpty()))
      throw new IllegalArgumentException("Diagnostics require a source ID field and configured sources.");
    if (!stateField.isEmpty() && !diagnostics) throw new IllegalArgumentException("Source state requires diagnostics.");
    Set<String> ids = new HashSet<>(), mappings = new HashSet<>(), sourceIds = new HashSet<>();
    if (sources != null) for (ServerSource source : sources) {
      String id = source.getSourceId();
      if (id == null || id.isBlank() || !sourceIds.add(id)) throw new IllegalArgumentException("Source IDs must be unique and nonempty.");
      if (Long.parseLong(source.getMaxAgeMs()) < 0) throw new IllegalArgumentException("Maximum age must be nonnegative.");
    }
    for (ServerVariable v : variables) {
      if (v.getNodeId().isBlank() || v.getBrowseName().isBlank() || !ids.add(v.getNodeId()))
        throw new IllegalArgumentException("Node IDs and browse names are required. Node IDs must be unique.");
      OpcUaServerValueConverter.convertInitialValue(v.getInitialValue(), v.getDataType());
      if (!nodeField.isEmpty()) {
        if (v.getInputField().isBlank() || v.getSourceNodeId().isBlank())
          throw new IllegalArgumentException("Mapped variables require input field and source NodeId.");
        if (!sourceField.isEmpty() && v.getSourceId().isBlank())
          throw new IllegalArgumentException("Mapped variables require a source ID.");
        if (sourceField.isEmpty() && !v.getSourceId().isBlank())
          throw new IllegalArgumentException("Configure a source ID field for source ID mappings.");
        if (diagnostics && !sourceIds.contains(v.getSourceId()))
          throw new IllegalArgumentException("Mapped source is missing from diagnostics.");
        if (!mappings.add(mappingKey(v.getSourceId(), v.getSourceNodeId())))
          throw new IllegalArgumentException("Duplicate source mapping.");
      } else if (!v.getSourceNodeId().isBlank() || !v.getSourceId().isBlank()) {
        throw new IllegalArgumentException("Configure a source NodeId field for source mappings.");
      }
    }
  }

  private int field(String name) throws HopException {
    if (name.isEmpty()) return -1;
    if (getInputRowMeta() == null) throw new HopException("Configured fields require an upstream transform.");
    int index = getInputRowMeta().indexOfValue(name);
    if (index < 0) throw new HopException("Input field not found: " + name);
    return index;
  }

  private void initialize(boolean hasInput) throws Exception {
    List<ServerVariable> configured = new ArrayList<>();
    List<OpcUaPublishedVariable> definitions = new ArrayList<>();
    for (ServerVariable original : meta.getVariables()) {
      ServerVariable v = new ServerVariable();
      v.setNodeId(setting(original.getNodeId())); v.setBrowseName(setting(original.getBrowseName()));
      v.setDataType(setting(original.getDataType())); v.setInputField(setting(original.getInputField()));
      v.setInitialValue(setting(original.getInitialValue())); v.setSourceId(setting(original.getSourceId()));
      v.setSourceNodeId(setting(original.getSourceNodeId())); configured.add(v);
      definitions.add(new OpcUaPublishedVariable(v.getNodeId(), v.getBrowseName(), v.getDataType(),
          v.getInputField(), v.getInitialValue(), v.getSourceId(), v.getSourceNodeId()));
    }
    List<ServerSource> sources = new ArrayList<>();
    List<OpcUaSourceDiagnostic> diagnostics = new ArrayList<>();
    data.sources = new HashSet<>();
    for (ServerSource original : meta.getSources()) {
      ServerSource source = new ServerSource();
      source.setSourceId(setting(original.getSourceId())); source.setMaxAgeMs(setting(original.getMaxAgeMs()));
      sources.add(source); data.sources.add(source.getSourceId());
      diagnostics.add(new OpcUaSourceDiagnostic(source.getSourceId(), Long.parseLong(source.getMaxAgeMs())));
    }
    String nodeField = setting(meta.getSourceNodeIdField()), sourceField = setting(meta.getSourceIdField());
    String stateField = setting(meta.getSourceStateField());
    validate(configured, sources, nodeField, sourceField, stateField, meta.isDiagnosticsEnabled());
    if (!hasInput && (!nodeField.isEmpty() || !sourceField.isEmpty() || !stateField.isEmpty()
        || configured.stream().anyMatch(v -> !v.getInputField().isEmpty())))
      throw new HopException("Configured input fields require an upstream transform.");
    data.sourceNodeIndex = field(nodeField); data.sourceIndex = field(sourceField); data.stateIndex = field(stateField);
    for (ServerVariable v : configured) {
      if (!v.getInputField().isEmpty()) data.valueIndexes.put(v.getNodeId(), field(v.getInputField()));
      if (!nodeField.isEmpty()) data.mappings.put(mappingKey(v.getSourceId(), v.getSourceNodeId()), v);
    }
    int port = Integer.parseInt(setting(meta.getPort()));
    if (port < 1 || port > 65535) throw new HopException("Port must be between 1 and 65535.");
    String uri = setting(meta.getNamespaceUri());
    if (!(uri.startsWith("urn:") || uri.startsWith("http://") || uri.startsWith("https://")))
      throw new HopException("Namespace URI must start with urn:, http:// or https://.");
    String path = setting(meta.getPath());
    if (path.isEmpty()) path = "/hop/";
    if (!path.startsWith("/")) path = "/" + path;
    if (!path.endsWith("/")) path += "/";
    String directory = setting(meta.getSecurityDirectory());
    String policy = setting(meta.getSecurityPolicy());
    data.runtime = OpcUaServerRuntime.start(setting(meta.getBindAddress()), setting(meta.getAdvertisedHost()),
        port, path, uri, definitions, policy, setting(meta.getSecurityMode()), setting(meta.getUsername()),
        setting(meta.getPassword()), meta.isUsernameWithoutSecurity(),
        directory.isEmpty() ? null : Path.of(directory), meta.isDiagnosticsEnabled(), diagnostics);
    if ("None".equals(policy)) logBasic("SECURITY WARNING: OPC UA transport is unencrypted. Use only in a trusted test environment.");
    logBasic("OPC UA Server listening at opc.tcp://" + setting(meta.getAdvertisedHost()) + ":" + port + path);
    data.initialized = true;
  }

  private static String cell(Object[] row, int index) {
    return index < 0 || index >= row.length || row[index] == null ? "" : String.valueOf(row[index]).trim();
  }

  private static Object scalarInput(Object value, String type) {
    if (value instanceof com.fasterxml.jackson.databind.JsonNode json) {
      if (json.isNull()) return null;
      if (json.isNumber()) {
        if ("DateTime".equalsIgnoreCase(type)) return new Date(json.longValue());
        return json.numberValue();
      }
      if (json.isBoolean()) return json.booleanValue();
      if (json.isTextual()) return json.textValue();
      throw new IllegalArgumentException("Only scalar JSON values can be published.");
    }
    return value;
  }

  private void publish(String node, Object value, String type) {
    Object scalar = scalarInput(value, type);
    if (scalar != null) data.runtime.update(node, OpcUaServerValueConverter.convert(scalar, type));
  }

  private void update(Object[] row) throws HopException {
    if (data.sourceNodeIndex >= 0) {
      String source = cell(row, data.sourceIndex), node = cell(row, data.sourceNodeIndex);
      if (data.sourceIndex >= 0 && source.isEmpty()) throw new HopException("Incoming source ID is empty.");
      if (meta.isDiagnosticsEnabled() && !data.sources.contains(source)) throw new HopException("Unknown source ID: " + source);
      String state = cell(row, data.stateIndex);
      if (!state.isEmpty()) {
        state = state.toUpperCase(Locale.ROOT);
        if (!Set.of("CONNECTED", "DISCONNECTED", "UNKNOWN").contains(state)) throw new HopException("Invalid source state.");
        data.runtime.updateSourceState(source, state);
      }
      if (node.isEmpty() && !state.isEmpty()) return;
      ServerVariable variable = data.mappings.get(mappingKey(source, node));
      if (variable == null) throw new HopException("No mapping for source and NodeId: " + source + " / " + node);
      Object value = row[data.valueIndexes.get(variable.getNodeId())];
      if (value != null) {
        publish(variable.getNodeId(), value, variable.getDataType());
        if (meta.isDiagnosticsEnabled()) data.runtime.recordInput(source, new Date());
      }
    } else {
      for (var entry : data.valueIndexes.entrySet()) {
        Object value = row[entry.getValue()];
        if (value == null) continue;
        ServerVariable variable = dataVariables.get(entry.getKey());
        publish(entry.getKey(), value, variable.getDataType());
      }
    }
  }

  private final Map<String, ServerVariable> dataVariables = new HashMap<>();

  @Override public boolean processRow() throws HopException {
    try {
      if (isStopped()) { setOutputDone(); return false; }
      boolean hasInput = !getInputRowSets().isEmpty();
      Object[] row = hasInput ? getRow() : null;
      if (!data.initialized) {
        initialize(hasInput);
        for (ServerVariable variable : meta.getVariables()) {
          ServerVariable resolved = new ServerVariable();
          resolved.setDataType(setting(variable.getDataType()));
          dataVariables.put(setting(variable.getNodeId()), resolved);
        }
      }
      if (row != null) {
        update(row);
        putRow(getInputRowMeta(), row);
        return true;
      }
      logBasic("Input ended. OPC UA Server remains available until the pipeline is stopped.");
      while (!isStopped()) Thread.sleep(250);
      setOutputDone(); return false;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt(); setOutputDone(); return false;
    } catch (Exception e) {
      throw new HopException("OPC UA Server failed: " + e.getMessage(), e);
    }
  }

  @Override public void dispose() {
    if (data.runtime != null) { data.runtime.shutdown(); data.runtime = null; }
    super.dispose();
  }
}
