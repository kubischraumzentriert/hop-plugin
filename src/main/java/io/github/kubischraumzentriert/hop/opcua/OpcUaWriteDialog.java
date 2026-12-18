package io.github.kubischraumzentriert.hop.opcua;

import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.hop.core.variables.IVariables;
import org.apache.hop.pipeline.PipelineMeta;
import org.apache.hop.ui.pipeline.transform.BaseTransformDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;

public class OpcUaWriteDialog extends BaseTransformDialog {
  private static final String SINGLE_LABEL = "Einzelknoten (Wert manuell)";
  private static final String INPUT_LABEL = "Felder aus Eingangszeilen";
  private final OpcUaWriteMeta input;
  private final Map<String, Text> texts = new LinkedHashMap<>();
  private final Map<String, Combo> combos = new LinkedHashMap<>();
  private final Map<String, Button> checks = new LinkedHashMap<>();

  public OpcUaWriteDialog(Shell parent, IVariables variables, OpcUaWriteMeta meta, PipelineMeta pipeline) {
    super(parent, variables, meta, pipeline);
    input = meta;
  }

  private Composite page(TabFolder folder, String title) {
    TabItem item = new TabItem(folder, SWT.NONE);
    item.setText(title);
    ScrolledComposite scroll = new ScrolledComposite(folder, SWT.V_SCROLL | SWT.H_SCROLL);
    scroll.setExpandHorizontal(true); scroll.setExpandVertical(true);
    Composite page = new Composite(scroll, SWT.NONE);
    page.setLayout(new GridLayout(2, false));
    scroll.setContent(page); item.setControl(scroll);
    return page;
  }

  private Text text(Composite page, String key, String label, String value, boolean secret) {
    new Label(page, SWT.NONE).setText(label);
    Text field = new Text(page, SWT.BORDER | (secret ? SWT.PASSWORD : SWT.NONE));
    field.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    field.setText(value == null ? "" : value);
    texts.put(key, field);
    return field;
  }

  private Combo combo(Composite page, String key, String label, String[] choices, String value) {
    new Label(page, SWT.NONE).setText(label);
    Combo field = new Combo(page, SWT.DROP_DOWN | SWT.READ_ONLY);
    field.setItems(choices);
    int index = java.util.Arrays.asList(choices).indexOf(value);
    field.select(Math.max(0, index));
    field.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    combos.put(key, field); return field;
  }

  private Button check(Composite page, String key, String label, boolean value) {
    new Label(page, SWT.NONE);
    Button field = new Button(page, SWT.CHECK);
    field.setText(label); field.setSelection(value); checks.put(key, field); return field;
  }

  private String value(String key) { return texts.get(key).getText(); }
  private String resolved(String key) { return variables.resolve(value(key)); }
  private boolean checked(String key) { return checks.get(key).getSelection(); }
  private String choice(String key) { return combos.get(key).getText(); }

  @Override public String open() {
    createShell("OPC UA Write — " + PluginVersion.VERSION);
    TabFolder tabs = new TabFolder(shell, SWT.NONE);
    FormData area = new FormData();
    area.left = new FormAttachment(0, margin); area.right = new FormAttachment(100, -margin);
    area.top = new FormAttachment(wSpacer, margin); area.bottom = new FormAttachment(90, 0);
    tabs.setLayoutData(area);
    Composite write = page(tabs, "Schreiben");
    text(write, "endpoint", "Endpoint", input.getEndpoint(), false);
    Combo mode = combo(write, "writeMode", "Schreibmodus",
        new String[] {SINGLE_LABEL, INPUT_LABEL}, input.isSingleWrite() ? SINGLE_LABEL : INPUT_LABEL);
    text(write, "staticNodeId", "Ziel-NodeId", input.getStaticNodeId(), false);
    new Label(write, SWT.NONE);
    Button browse = new Button(write, SWT.PUSH); browse.setText("Browse...");
    text(write, "staticValue", "Schreibwert", input.getStaticValue(), false);
    combo(write, "staticDataType", "Datentyp", OpcUaWriteValueConverter.DATA_TYPES.toArray(String[]::new), input.getStaticDataType());
    text(write, "nodeIdField", "NodeId-Feld", input.getNodeIdField(), false);
    text(write, "namespaceField", "Namespace-Feld (optional)", input.getNamespaceField(), false);
    text(write, "valueField", "Werte-Feld", input.getValueField(), false);
    text(write, "dataTypeField", "Datentyp-Feld", input.getDataTypeField(), false);
    check(write, "continueOnBadStatus", "Bei schlechtem Status mit nächster Zeile fortfahren", input.isContinueOnBadStatus());
    new Label(write, SWT.NONE);
    new Label(write, SWT.WRAP).setText("SINGLE schreibt einmal. INPUT_FIELDS schreibt pro Eingabezeile. "
        + "Ergebnisfelder enthalten NodeId, Datentyp, Status und Erfolg. Datentypen: "
        + String.join(", ", OpcUaWriteValueConverter.DATA_TYPES));
    Runnable updateMode = () -> {
      boolean single = SINGLE_LABEL.equals(choice("writeMode"));
      for (String key : new String[] {"staticNodeId", "staticValue"}) texts.get(key).setEnabled(single);
      combos.get("staticDataType").setEnabled(single); browse.setEnabled(single);
      for (String key : new String[] {"nodeIdField", "namespaceField", "valueField", "dataTypeField"})
        texts.get(key).setEnabled(!single);
      checks.get("continueOnBadStatus").setEnabled(!single);
    };
    mode.addListener(SWT.Selection, e -> updateMode.run()); updateMode.run();

    Composite security = page(tabs, "Sicherheit");
    Combo policy = combo(security, "securityPolicy", "Security policy", new String[] {
        "None", "Basic128Rsa15", "Basic256Sha256", "Aes128_Sha256_RsaOaep", "Aes256_Sha256_RsaPss"}, input.getSecurityPolicy());
    Combo messageMode = combo(security, "securityMode", "Security mode",
        new String[] {"None", "Sign", "SignAndEncrypt"}, input.getSecurityMode());
    text(security, "username", "Benutzername", input.getUsername(), false);
    check(security, "passwordVariable", "Passwort aus Hop-Variable", input.isPasswordVariable());
    text(security, "password", "Passwort oder Variable", input.getPassword(), true);
    text(security, "serverCertificate", "Serverzertifikat", input.getServerCertificate(), false);
    new Label(security, SWT.NONE);
    Button certificate = new Button(security, SWT.PUSH); certificate.setText("Zertifikat auswählen...");
    certificate.addListener(SWT.Selection, e -> {
      FileDialog dialog = new FileDialog(shell, SWT.OPEN);
      dialog.setFilterExtensions(new String[] {"*.der;*.cer;*.crt", "*"});
      String path = dialog.open();
      if (path != null) texts.get("serverCertificate").setText(path);
    });
    check(security, "trustAll", "Trust-All (unsicher, nur Tests)", input.isTrustAllServerCertificates());
    Runnable updateSecurity = () -> {
      boolean secure = !"None".equals(policy.getText());
      if (!secure) messageMode.select(0);
      else if ("None".equals(messageMode.getText())) messageMode.select(2);
      messageMode.setEnabled(secure); checks.get("trustAll").setEnabled(secure);
      boolean strict = secure && !checked("trustAll");
      texts.get("serverCertificate").setEnabled(strict); certificate.setEnabled(strict);
    };
    String[] previousPolicy = {policy.getText()};
    policy.addListener(SWT.Selection, e -> {
      if ("Basic128Rsa15".equals(policy.getText()) && !"Basic128Rsa15".equals(previousPolicy[0])) {
        MessageBox warning = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK | SWT.CANCEL);
        warning.setMessage("Basic128Rsa15 ist veraltet. Nur für erforderliche Kompatibilität verwenden. Trotzdem auswählen?");
        if (warning.open() != SWT.OK) policy.setText(previousPolicy[0]);
      }
      previousPolicy[0] = policy.getText();
      updateSecurity.run();
    });
    checks.get("trustAll").addListener(SWT.Selection, e -> {
      if (checked("trustAll")) {
        MessageBox warning = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK | SWT.CANCEL);
        warning.setMessage("Die Serveridentität wird nicht geprüft. Nur für kontrollierte Tests aktivieren?");
        if (warning.open() != SWT.OK) checks.get("trustAll").setSelection(false);
      }
      updateSecurity.run();
    });
    updateSecurity.run();
    browse.addListener(SWT.Selection, e -> {
      String selected = OpcUaBrowseDialog.open(shell, resolved("endpoint"), choice("securityPolicy"),
          choice("securityMode"), resolved("username"), resolved("password"), resolved("serverCertificate"),
          checked("trustAll"), false);
      if (selected != null && !selected.isBlank()) texts.get("staticNodeId").setText(selected);
    });
    for (TabItem item : tabs.getItems()) {
      ScrolledComposite scroll = (ScrolledComposite) item.getControl();
      scroll.setMinSize(scroll.getContent().computeSize(SWT.DEFAULT, SWT.DEFAULT));
    }
    var buttons = buildButtonBar().ok(e -> save());
    if (OpcUaHelp.hasWriteOverride()) buttons.custom("Eigene Hilfe", e -> OpcUaHelp.openWrite(shell));
    buttons.cancel(e -> { transformName = null; shell.dispose(); }).build();
    setSize(); shell.setSize(Math.max(shell.getSize().x, 740), Math.max(shell.getSize().y, 560));
    shell.open();
    while (!shell.isDisposed()) if (!shell.getDisplay().readAndDispatch()) shell.getDisplay().sleep();
    return transformName;
  }

  private void save() {
    if (wTransformName.getText().isBlank()) return;
    boolean single = SINGLE_LABEL.equals(choice("writeMode"));
    String problem = null;
    if (single) {
      String node = value("staticNodeId").trim();
      if (!node.startsWith("ns=") && !node.startsWith("nsu=")) problem = "Eine vollständige ns= oder nsu= NodeId auswählen.";
      else if (!value("staticValue").contains("${")) {
        try { OpcUaWriteValueConverter.convert(value("staticValue"), choice("staticDataType")); }
        catch (IllegalArgumentException e) { problem = e.getMessage(); }
      }
    } else {
      java.util.Set<String> fields = new java.util.HashSet<>();
      for (String key : new String[] {"nodeIdField", "valueField", "dataTypeField", "namespaceField"}) {
        String field = value(key).trim().toLowerCase(java.util.Locale.ROOT);
        if (field.isEmpty() && key.equals("namespaceField")) continue;
        if (field.isEmpty() || !fields.add(field)) problem = "Eingabefelder müssen angegeben und verschieden sein.";
      }
    }
    if ("None".equals(choice("securityPolicy")) && (!value("username").isBlank() || !value("password").isBlank()))
      problem = "Benutzername und Passwort benötigen eine sichere Policy.";
    if (!"None".equals(choice("securityPolicy")) && !checked("trustAll") && value("serverCertificate").isBlank())
      problem = "Serverzertifikat auswählen.";
    if (checked("passwordVariable") && !value("password").matches("\\$\\{[A-Za-z0-9_.-]+}"))
      problem = "Eine Passwortvariable wie ${OPCUA_PASSWORD} eintragen.";
    if (problem != null) {
      MessageBox box = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK);
      box.setMessage(problem); box.open(); return;
    }
    input.setEndpoint(value("endpoint").trim());
    input.setWriteMode(single ? OpcUaWriteMeta.MODE_SINGLE : OpcUaWriteMeta.MODE_INPUT_FIELDS);
    input.setStaticNodeId(value("staticNodeId").trim()); input.setStaticValue(value("staticValue"));
    input.setStaticDataType(choice("staticDataType")); input.setNodeIdField(value("nodeIdField").trim());
    input.setNamespaceField(value("namespaceField").trim()); input.setValueField(value("valueField").trim());
    input.setDataTypeField(value("dataTypeField").trim()); input.setContinueOnBadStatus(checked("continueOnBadStatus"));
    input.setSecurityPolicy(choice("securityPolicy")); input.setSecurityMode(choice("securityMode"));
    input.setUsername(value("username").trim()); input.setPassword(value("password"));
    input.setPasswordVariable(checked("passwordVariable")); input.setServerCertificate(value("serverCertificate").trim());
    input.setTrustAllServerCertificates(checked("trustAll")); input.setChanged();
    transformName = wTransformName.getText(); shell.dispose();
  }
}
