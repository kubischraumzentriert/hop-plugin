package io.github.kubischraumzentriert.hop.opcua;

/** Extracts a source ID value from a Hop Constant transform's XML. */
final class ModelSourceIds {
  private ModelSourceIds() { }
  static String constantValue(String xml, String fieldName) throws Exception {
    var factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
    factory.setFeature(javax.xml.XMLConstants.FEATURE_SECURE_PROCESSING, true);
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    factory.setXIncludeAware(false);
    factory.setExpandEntityReferences(false);
    var root = factory.newDocumentBuilder().parse(new org.xml.sax.InputSource(
        new java.io.StringReader("<transform>" + xml + "</transform>"))).getDocumentElement();
    var fields = root.getElementsByTagName("field");
    for (int i = 0; i < fields.getLength(); i++) {
      var field = (org.w3c.dom.Element) fields.item(i);
      var names = field.getElementsByTagName("name");
      var values = field.getElementsByTagName("nullif");
      if (names.getLength() > 0 && values.getLength() > 0
          && fieldName.equalsIgnoreCase(names.item(0).getTextContent().trim()))
        return values.item(0).getTextContent();
    }
    return null;
  }
}
