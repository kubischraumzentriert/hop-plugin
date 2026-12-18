package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.OpcUaScalarConverter;
import java.util.List;

final class OpcUaWriteValueConverter {
  static final List<String> DATA_TYPES = OpcUaScalarConverter.DATA_TYPES;
  private OpcUaWriteValueConverter() { }
  static Object convert(Object value, String type) { return OpcUaScalarConverter.convert(value, type); }
  static String canonicalType(String type) { return OpcUaScalarConverter.canonicalType(type); }
}
