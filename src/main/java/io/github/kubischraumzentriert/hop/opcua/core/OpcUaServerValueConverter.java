package io.github.kubischraumzentriert.hop.opcua.core;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.eclipse.milo.opcua.stack.core.types.builtin.ByteString;
import org.eclipse.milo.opcua.stack.core.types.builtin.DateTime;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.UByte;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.UInteger;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.ULong;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.UShort;

/** Value conversion for server variables, including readable Base64 initial ByteString values. */
public final class OpcUaServerValueConverter {
  private OpcUaServerValueConverter() { }

  public static Object convertInitialValue(String value, String dataType) {
    String canonical = OpcUaScalarConverter.canonicalType(dataType);
    if (value == null || value.trim().isEmpty()) return defaultValue(canonical);
    try {
      return convert(value, canonical);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid initial value for OPC UA type " + canonical
          + ": " + e.getMessage(), e);
    }
  }

  public static Object convert(Object value, String dataType) {
    String canonical = OpcUaScalarConverter.canonicalType(dataType);
    if ("ByteString".equals(canonical) && value instanceof ByteString) return value;
    if ("ByteString".equals(canonical) && !(value instanceof byte[])) {
      try {
        return ByteString.of(Base64.getDecoder().decode(String.valueOf(value).trim()));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("ByteString text values must be valid Base64.", e);
      }
    }
    return OpcUaScalarConverter.convert(value, canonical);
  }

  private static Object defaultValue(String type) {
    switch (type) {
      case "Boolean": return Boolean.FALSE;
      case "SByte": return (byte) 0;
      case "Byte": return UByte.valueOf(0);
      case "Int16": return (short) 0;
      case "UInt16": return UShort.valueOf(0);
      case "Int32": return 0;
      case "UInt32": return UInteger.valueOf(0);
      case "Int64": return 0L;
      case "UInt64": return ULong.valueOf(0);
      case "Float": return 0.0F;
      case "Double": return 0.0D;
      case "String": return "";
      case "DateTime": return new DateTime(Instant.EPOCH);
      case "Guid": return new UUID(0L, 0L);
      case "ByteString": return ByteString.of(new byte[0]);
      default: throw new IllegalArgumentException("No default value is defined for OPC UA type " + type + ".");
    }
  }
}
