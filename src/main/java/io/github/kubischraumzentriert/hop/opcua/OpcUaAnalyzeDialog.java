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

public class OpcUaAnalyzeDialog extends BaseTransformDialog {
  private final OpcUaAnalyzeMeta input;
  private final Map<String, Text> texts = new LinkedHashMap<>();
  private final Map<String, Combo> combos = new LinkedHashMap<>();
  private final Map<String, Button> checks = new LinkedHashMap<>();

  public OpcUaAnalyzeDialog(Shell parent, IVariables variables, OpcUaAnalyzeMeta meta, PipelineMeta pipeline) {
    super(parent, variables, meta, pipeline); input = meta;
  }
  private Composite page(TabFolder folder, String title) {
    TabItem item = new TabItem(folder, SWT.NONE); item.setText(title);
    ScrolledComposite scroll = new ScrolledComposite(folder, SWT.V_SCROLL | SWT.H_SCROLL);
    scroll.setExpandHorizontal(true); scroll.setExpandVertical(true);
    Composite page = new Composite(scroll, SWT.NONE); page.setLayout(new GridLayout(2, false));
    scroll.setContent(page); item.setControl(scroll); return page;
  }
  private Text text(Composite page, String key, String label, String value, boolean secret) {
    new Label(page, SWT.NONE).setText(label);
    Text field = new Text(page, SWT.BORDER | (secret ? SWT.PASSWORD : SWT.NONE));
    field.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    field.setText(value == null ? "" : value); texts.put(key, field); return field;
  }
  private Combo combo(Composite page, String key, String label, String[] choices, String value) {
    new Label(page, SWT.NONE).setText(label);
    Combo field = new Combo(page, SWT.DROP_DOWN | SWT.READ_ONLY); field.setItems(choices);
    field.select(Math.max(0, java.util.Arrays.asList(choices).indexOf(value)));
    field.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false)); combos.put(key, field); return field;
  }
  private Button check(Composite page, String key, String label, boolean value) {
    new Label(page, SWT.NONE);
    Button b = new Button(page, SWT.CHECK); b.setText(label); b.setSelection(value); checks.put(key, b); return b;
  }
  private String value(String key) { return texts.get(key).getText().trim(); }
  private String resolved(String key) { return variables.resolve(value(key)); }
  private String choice(String key) { return combos.get(key).getText(); }
  private boolean checked(String key) { return checks.get(key).getSelection(); }

  private void browse(boolean start) {
    String selected = start ? OpcUaBrowseDialog.openForStartNode(shell, resolved("endpoint"), choice("policy"),
        choice("securityMode"), resolved("username"), resolved("password"), resolved("certificate"), checked("trustAll"))
        : OpcUaBrowseDialog.open(shell, resolved("endpoint"), choice("policy"), choice("securityMode"),
            resolved("username"), resolved("password"), resolved("certificate"), checked("trustAll"), true);
    if (selected == null || selected.isBlank()) return;
    if (start) texts.get("start").setText(selected);
    else {
      var ids = new java.util.LinkedHashSet<>(java.util.Arrays.asList(OpcUaAnalyze.splitNodes(value("nodes"))));
      ids.addAll(java.util.Arrays.asList(OpcUaAnalyze.splitNodes(selected)));
      texts.get("nodes").setText(String.join(",", ids));
    }
  }

  @Override public String open() {
    createShell("OPC UA Analyze — " + PluginVersion.VERSION);
    TabFolder tabs = new TabFolder(shell, SWT.NONE);
    FormData area = new FormData(); area.left = new FormAttachment(0, margin);
    area.right = new FormAttachment(100, -margin); area.top = new FormAttachment(wSpacer, margin);
    area.bottom = new FormAttachment(90, 0); tabs.setLayoutData(area);
    Composite scan = page(tabs, "Analyse");
    Combo mode = combo(scan, "mode", "Modus", new String[] {"Inventory", "Activity"}, input.getMode());
    text(scan, "endpoint", "Endpoint", input.getEndpoint(), false);
    text(scan, "namespace", "Namespace URI (Fallback)", input.getNamespaceUri(), false);
    text(scan, "nodes", "NodeIds (kommagetrennt)", input.getNodeIds(), false);
    new Label(scan, SWT.NONE);
    Button browse = new Button(scan, SWT.PUSH); browse.setText("Variablen browsen...");
    browse.addListener(SWT.Selection, e -> browse(false));
    text(scan, "start", "Startknoten (Inventory, optional)", input.getStartNodeId(), false);
    new Label(scan, SWT.NONE);
    Button start = new Button(scan, SWT.PUSH); start.setText("Startknoten browsen...");
    start.addListener(SWT.Selection, e -> browse(true));
    text(scan, "depth", "Maximale Tiefe", input.getMaxDepth(), false);
    text(scan, "count", "Maximale Knoten", input.getMaxNodes(), false);
    text(scan, "runtime", "Inventory-Laufzeit (ms)", input.getMaxRuntimeMs(), false);
    check(scan, "readTest", "Variablen-Lesetest", input.isReadTest());
    text(scan, "expected", "Solltyp (optional)", input.getExpectedType(), false);
    text(scan, "interval", "Activity-Intervall (ms)", input.getSampleIntervalMs(), false);
    text(scan, "duration", "Activity-Dauer (ms)", input.getObservationDurationMs(), false);
    Runnable update = () -> {
      boolean inventory = "Inventory".equals(choice("mode"));
      for (String key : new String[] {"start", "depth", "runtime", "expected"}) texts.get(key).setEnabled(inventory);
      start.setEnabled(inventory); checks.get("readTest").setEnabled(inventory);
      texts.get("interval").setEnabled(!inventory); texts.get("duration").setEnabled(!inventory);
    };
    mode.addListener(SWT.Selection, e -> update.run()); update.run();
    Composite security = page(tabs, "Sicherheit");
    Combo policy = combo(security, "policy", "Security Policy",
        new String[] {"None", "Basic128Rsa15", "Basic256Sha256", "Aes128_Sha256_RsaOaep", "Aes256_Sha256_RsaPss"}, input.getSecurityPolicy());
    Combo securityMode = combo(security, "securityMode", "Security Mode",
        new String[] {"None", "Sign", "SignAndEncrypt"}, input.getSecurityMode());
    text(security, "username", "Benutzername", input.getUsername(), false);
    check(security, "passwordVariable", "Passwort aus Hop-Variable", input.isPasswordVariable());
    text(security, "password", "Passwort", input.getPassword(), true);
    text(security, "certificate", "Serverzertifikat", input.getServerCertificate(), false);
    check(security, "trustAll", "Trust-All (nur Tests)", input.isTrustAllServerCertificates());
    policy.addListener(SWT.Selection, e -> {
      if ("None".equals(policy.getText())) securityMode.select(0);
      else if ("None".equals(securityMode.getText())) securityMode.select(2);
    });
    for (TabItem item : tabs.getItems()) {
      ScrolledComposite scroll = (ScrolledComposite) item.getControl();
      scroll.setMinSize(scroll.getContent().computeSize(SWT.DEFAULT, SWT.DEFAULT));
    }
    var buttons = buildButtonBar().ok(e -> save());
    if (OpcUaHelp.hasAnalyzeOverride()) buttons.custom("Eigene Hilfe", e -> OpcUaHelp.openAnalyze(shell));
    buttons.cancel(e -> { transformName = null; shell.dispose(); }).build();
    setSize(); shell.setSize(Math.max(740, shell.getSize().x), Math.max(560, shell.getSize().y));
    shell.open();
    while (!shell.isDisposed()) if (!shell.getDisplay().readAndDispatch()) shell.getDisplay().sleep();
    return transformName;
  }

  private void save() {
    if (wTransformName.getText().isBlank()) return;
    try {
      boolean inventory = "Inventory".equals(choice("mode"));
      if (value("nodes").isEmpty() && (!inventory || value("start").isEmpty()))
        throw new IllegalArgumentException("NodeIds oder einen Inventory-Startknoten angeben.");
      if (inventory) {
        range("depth", 0, 64); range("count", 1, 100000); range("runtime", 1, 3600000);
      } else {
        range("count", 1, 100000); range("interval", 1, 60000); range("duration", 1, 86400000);
      }
      if ("None".equals(choice("policy")) != "None".equals(choice("securityMode")))
        throw new IllegalArgumentException("Security Policy und Mode passen nicht zusammen.");
      if (checked("passwordVariable") && !value("password").matches("\\$\\{[A-Za-z0-9_.-]+}"))
        throw new IllegalArgumentException("Passwortvariable wie ${OPCUA_PASSWORD} angeben.");
    } catch (IllegalArgumentException e) {
      MessageBox box = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK); box.setMessage(e.getMessage()); box.open(); return;
    }
    input.setMode(choice("mode")); input.setEndpoint(value("endpoint")); input.setNamespaceUri(value("namespace"));
    input.setNodeIds(String.join(",", OpcUaAnalyze.splitNodes(value("nodes")))); input.setStartNodeId(value("start"));
    input.setMaxDepth(value("depth")); input.setMaxNodes(value("count")); input.setMaxRuntimeMs(value("runtime"));
    input.setReadTest(checked("readTest")); input.setExpectedType(value("expected"));
    input.setSampleIntervalMs(value("interval")); input.setObservationDurationMs(value("duration"));
    input.setSecurityPolicy(choice("policy")); input.setSecurityMode(choice("securityMode")); input.setUsername(value("username"));
    input.setPassword(texts.get("password").getText()); input.setPasswordVariable(checked("passwordVariable"));
    input.setServerCertificate(value("certificate")); input.setTrustAllServerCertificates(checked("trustAll"));
    input.setChanged(); transformName = wTransformName.getText(); shell.dispose();
  }
  private void range(String key, long min, long max) {
    if (value(key).contains("${")) return;
    long n;
    try { n = Long.parseLong(value(key)); } catch (NumberFormatException e) { throw new IllegalArgumentException(key + " ist ungültig."); }
    if (n < min || n > max) throw new IllegalArgumentException(key + " muss zwischen " + min + " und " + max + " liegen.");
  }
}
