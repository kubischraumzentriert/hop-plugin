package io.github.kubischraumzentriert.hop.opcua.core;

import java.util.*;
import org.eclipse.milo.opcua.stack.core.types.builtin.LocalizedText;

/** Validates offline model identities and owns the model endpoint. */
public final class ModelPublisher implements AutoCloseable {
  public record Binding(String source, String node, String field, String uri, String target) { }
  public record Variable(String uri, String node, String name, String type, boolean live) { }
  public static final String DEFAULT_MODEL = "classpath:/models/model-server-example-v1.nodeset2.xml";
  public static final String MODEL_URI = OpcUaModelNodeSet.MODEL_URI;
  private final Map<List<String>, Binding> bindings = new HashMap<>();
  private final Map<List<String>, String> types = new HashMap<>();
  private OpcUaServerRuntime runtime;

  public static List<Variable> variables(String location) throws Exception {
    var model = OpcUaModelNodeSet.load(location);
    List<Variable> result = new ArrayList<>();
    for (var n : model.getNodes()) if ("UAVariable".equals(n.kind))
      result.add(new Variable(OpcUaModelNodeSet.namespaceUriFor(n.nodeId, model.getNamespaceUris()),
          OpcUaModelNodeSet.identifier(n.nodeId), n.displayName, OpcUaModelNodeSet.dataTypeName(n.dataType), n.value == null));
    return result;
  }

  public ModelPublisher(String location, List<Binding> configured) throws Exception {
    var model = OpcUaModelNodeSet.load(location);
    if (configured == null || configured.isEmpty()) throw new IllegalArgumentException("At least one model binding is required.");
    Set<List<String>> targets = new HashSet<>();
    for (var b : configured) {
      if (b.source().isBlank() || b.node().isBlank() || b.field().isBlank())
        throw new IllegalArgumentException("Source, source NodeId and input field are required.");
      var target = model.findNode(b.uri(), b.target());
      if (target == null || !"UAVariable".equals(target.kind) || target.value != null)
        throw new IllegalArgumentException("Target must be a live model variable: " + b.target());
      if (bindings.putIfAbsent(List.of(b.source(), b.node()), b) != null)
        throw new IllegalArgumentException("Duplicate source signal: " + b.source() + " / " + b.node());
      if (!targets.add(List.of(b.uri(), b.target()))) throw new IllegalArgumentException("Duplicate target: " + b.target());
      types.put(List.of(b.uri(), b.target()), OpcUaModelNodeSet.dataTypeName(target.dataType));
    }
    loaded = model;
  }
  private final OpcUaModelNodeSet loaded;

  public void start(String bind, String host, int port, String path, String policy, String mode,
      String user, String password, boolean insecure, java.nio.file.Path directory) throws Exception {
    runtime = OpcUaServerRuntime.start(bind, host, port, path, MODEL_URI, List.of(), policy, mode,
        user, password, insecure, directory, false, List.of(), loaded);
  }

  public void update(String source, String node, java.util.function.Function<String,Object> fields) {
    Binding b = bindings.get(List.of(source, node));
    if (b == null) throw new IllegalArgumentException("No binding for source and NodeId: " + source + " / " + node);
    Object value = fields.apply(b.field());
    if (value == null) return;
    String type = types.get(List.of(b.uri(), b.target()));
    Object converted = "LocalizedText".equals(type) ? LocalizedText.english(String.valueOf(value))
        : OpcUaServerValueConverter.convert(value, type);
    runtime.updateModelVariable(b.uri(), b.target(), converted);
  }
  public Set<String> fields() {
    Set<String> fields = new HashSet<>();
    bindings.values().forEach(b -> fields.add(b.field()));
    return fields;
  }
  @Override public void close() { if (runtime != null) { runtime.shutdown(); runtime = null; } }
}
