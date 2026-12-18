package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.NodeIdSpec;
import io.github.kubischraumzentriert.hop.opcua.core.OpcUaConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.hop.core.row.IRowMeta;
import org.apache.hop.core.row.IValueMeta;
import org.apache.hop.core.variables.IVariables;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;

final class ServerVariableImporter {
  private ServerVariableImporter() { }

  static List<ServerVariable> fromFields(IRowMeta fields) {
    if (fields == null || fields.isEmpty()) throw new IllegalArgumentException("Keine Vorgängerfelder vorhanden.");
    List<ServerVariable> result = new ArrayList<>();
    for (IValueMeta field : fields.getValueMetaList()) {
      if (field.getName() == null || field.getName().isBlank()) throw new IllegalArgumentException("Feld ohne Namen.");
      String type = switch (field.getType()) {
        case IValueMeta.TYPE_INTEGER -> "Int64";
        case IValueMeta.TYPE_NUMBER -> "Double";
        case IValueMeta.TYPE_DATE, IValueMeta.TYPE_TIMESTAMP -> "DateTime";
        case IValueMeta.TYPE_BOOLEAN -> "Boolean";
        case IValueMeta.TYPE_BINARY -> "ByteString";
        case IValueMeta.TYPE_UUID -> "Guid";
        default -> "String";
      };
      result.add(variable(field.getName(), type, field.getName(), ""));
    }
    return result;
  }

  static List<ServerVariable> fromRead(OpcUaReadMeta read, IVariables vars) throws Exception {
    if (read.isNodeIdsFromInput()) throw new IllegalArgumentException("Der Read-Transform benötigt eine feste NodeId-Liste.");
    List<ServerVariable> result = new ArrayList<>();
    try (OpcUaConnection connection = OpcUaConnection.create(vars.resolve(read.getEndpoint()),
        vars.resolve(read.getSecurityPolicy()), vars.resolve(read.getSecurityMode()),
        vars.resolve(read.getUsername()), vars.resolve(read.getPassword()),
        vars.resolve(read.getServerCertificate()), read.isTrustAllServerCertificates())) {
      var client = connection.getClient();
      client.connect().get(15, TimeUnit.SECONDS);
      client.readNamespaceTable();
      for (String part : vars.resolve(read.getNodeIds()).split(",")) {
        if (part.isBlank()) continue;
        NodeId node = NodeIdSpec.resolve(part.trim(), vars.resolve(read.getNamespaceUri()), client);
        var variable = client.getAddressSpace().getVariableNode(node);
        NodeId type = variable.getDataType();
        if (type.getNamespaceIndex().intValue() != 0) throw new IllegalArgumentException("Benutzerdefinierter Datentyp: " + type);
        String[] types = {"", "Boolean", "SByte", "Byte", "Int16", "UInt16", "Int32", "UInt32",
            "Int64", "UInt64", "Float", "Double", "String", "DateTime", "Guid", "ByteString"};
        int id = Integer.parseInt(type.getIdentifier().toString());
        if (id < 1 || id >= types.length) throw new IllegalArgumentException("Nicht unterstützter Datentyp: " + type);
        String name = variable.getBrowseName().getName();
        result.add(variable(name, types[id], "value_native", NodeIdSpec.display(part.trim(), node)));
      }
    }
    if (result.isEmpty()) throw new IllegalArgumentException("Keine festen NodeIds gefunden.");
    return result;
  }

  private static ServerVariable variable(String name, String type, String field, String sourceNode) {
    ServerVariable variable = new ServerVariable();
    variable.setNodeId(name); variable.setBrowseName(name); variable.setDataType(type);
    variable.setInputField(field); variable.setSourceNodeId(sourceNode);
    return variable;
  }
}
