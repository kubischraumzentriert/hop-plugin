package io.github.kubischraumzentriert.hop.opcua;

import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.hop.core.variables.IVariables;
import org.apache.hop.pipeline.PipelineMeta;
import org.apache.hop.ui.pipeline.transform.BaseTransformDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;

public class OpcUaReadDialog extends BaseTransformDialog {
  private final OpcUaReadMeta input;
  private final Map<String, Text> texts = new LinkedHashMap<>();
  private final Map<String, Button> checks = new LinkedHashMap<>();
  private final Map<String, Combo> combos = new LinkedHashMap<>();

  public OpcUaReadDialog(Shell parent, IVariables variables, OpcUaReadMeta meta, PipelineMeta pipeline) {
    super(parent, variables, meta, pipeline);
    input = meta;
  }

  private void text(Composite page, String key, String label, String value, boolean secret) {
    new Label(page, SWT.NONE).setText(label);
    Text field = new Text(page, SWT.BORDER | (secret ? SWT.PASSWORD : SWT.NONE));
    field.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    field.setText(value == null ? "" : value);
    texts.put(key, field);
  }

  private void check(Composite page, String key, String label, boolean value) {
    new Label(page, SWT.NONE);
    Button field = new Button(page, SWT.CHECK);
    field.setText(label);
    field.setSelection(value);
    checks.put(key, field);
  }

  private Composite page(TabFolder folder, String title) {
    TabItem item = new TabItem(folder, SWT.NONE);
    item.setText(title);
    org.eclipse.swt.custom.ScrolledComposite scroll = new org.eclipse.swt.custom.ScrolledComposite(folder, SWT.V_SCROLL | SWT.H_SCROLL);
    scroll.setExpandHorizontal(true);
    scroll.setExpandVertical(true);
    Composite page = new Composite(scroll, SWT.NONE);
    page.setLayout(new GridLayout(2, false));
    scroll.setContent(page);
    item.setControl(scroll);
    return page;
  }

  private String resolved(String key) {
    if (combos.containsKey(key)) return variables.resolve(combos.get(key).getText());
    Text text = texts.get(key);
    return text == null ? "" : variables.resolve(text.getText());
  }

  private Combo combo(Composite page, String key, String label, String[] choices, String value) {
    new Label(page, SWT.NONE).setText(label);
    Combo field = new Combo(page, SWT.DROP_DOWN | SWT.READ_ONLY);
    field.setItems(choices);
    int index = java.util.Arrays.asList(choices).indexOf(value);
    field.select(index < 0 ? 0 : index);
    field.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    combos.put(key, field);
    return field;
  }

  private boolean checked(String key) { return checks.get(key).getSelection(); }

  private void browse(boolean trigger) {
    String result = OpcUaBrowseDialog.open(shell, resolved("endpoint"), resolved("securityPolicy"),
        resolved("securityMode"), resolved("username"), resolved("password"), resolved("serverCertificate"),
        checked("trustAllServerCertificates"), !trigger);
    if (result == null || result.isBlank()) return;
    if (trigger) texts.get("triggerNodeId").setText(result);
    else {
      String current = texts.get("nodeIds").getText().trim();
      for (String id : result.split(",")) {
        String item = id.trim();
        if (java.util.Arrays.stream(current.split(",")).noneMatch(item::equals))
          current = current.isEmpty() ? item : current + "," + item;
      }
      texts.get("nodeIds").setText(current);
    }
  }

  @Override public String open() {
    createShell("OPC UA Read — " + PluginVersion.VERSION);
    TabFolder tabs = new TabFolder(shell, SWT.NONE);
    FormData area = new FormData();
    area.left = new FormAttachment(0, margin);
    area.right = new FormAttachment(100, -margin);
    area.top = new FormAttachment(wSpacer, margin);
    area.bottom = new FormAttachment(90, 0);
    tabs.setLayoutData(area);
    Composite connection = page(tabs, "Connection");
    text(connection, "endpoint", "Endpoint", input.getEndpoint(), false);
    text(connection, "namespaceUri", "Namespace URI", input.getNamespaceUri(), false);
    text(connection, "nodeIds", "NodeIds (comma separated)", input.getNodeIds(), false);
    check(connection, "nodeIdsFromInput", "NodeIds from input rows", input.isNodeIdsFromInput());
    text(connection, "nodeIdField", "NodeId field", input.getNodeIdField(), false);
    text(connection, "namespaceUriField", "Namespace field (optional)", input.getNamespaceUriField(), false);
    check(connection, "namespaceIndexFromInput", "Namespace is index", input.isNamespaceIndexFromInput());
    new Label(connection, SWT.NONE);
    Button browse = new Button(connection, SWT.PUSH);
    browse.setText("Browse / Preview...");
    browse.addListener(SWT.Selection, e -> browse(false));
    new Label(connection, SWT.NONE);
    Button preview = new Button(connection, SWT.PUSH);
    preview.setText("Preview configured nodes...");
    preview.addListener(SWT.Selection, e -> OpcUaPreviewDialog.open(shell, resolved("endpoint"),
        resolved("namespaceUri"), resolved("nodeIds"), resolved("securityPolicy"), resolved("securityMode"),
        resolved("username"), resolved("password"), resolved("serverCertificate"),
        checked("trustAllServerCertificates")));
    Runnable updateInput = () -> {
      boolean dynamic = checked("nodeIdsFromInput");
      texts.get("nodeIds").setEnabled(!dynamic);
      browse.setEnabled(!dynamic); preview.setEnabled(!dynamic);
      texts.get("nodeIdField").setEnabled(dynamic);
      texts.get("namespaceUriField").setEnabled(dynamic);
      checks.get("namespaceIndexFromInput").setEnabled(dynamic);
    };
    checks.get("nodeIdsFromInput").addListener(SWT.Selection, e -> updateInput.run());
    updateInput.run();
    Composite polling = page(tabs, "Polling / Zeitintervall");
    check(polling, "pollingEnabled", "Polling aktivieren", input.isPollingEnabled());
    text(polling, "pollingIntervalMs", "Polling-Intervall (ms)", input.getPollingIntervalMs(), false);
    text(polling, "pollCount", "Polling-Anzahl (0 = unbegrenzt)", input.getPollCount(), false);
    check(polling, "batchReadEnabled", "Alle NodeIds gesammelt lesen", input.isBatchReadEnabled());
    new Label(polling, SWT.NONE);
    new Label(polling, SWT.WRAP).setText(
        "Das Intervall liegt zwischen vollständigen Durchläufen aller NodeIds. "
        + "Für dauerhaftes Lesen Polling aktivieren und Anzahl 0 setzen.");

    Composite reading = page(tabs, "Trigger / Fehler");
    check(reading, "triggerEnabled", "Trigger-Subscription aktivieren", input.isTriggerEnabled());
    text(reading, "triggerNodeId", "Trigger-NodeId", input.getTriggerNodeId(), false);
    text(reading, "triggerDeadband", "Absolutes Toleranzband", input.getTriggerDeadband(), false);
    text(reading, "triggerPublishingIntervalMs", "Subscription-Intervall (ms)", input.getTriggerPublishingIntervalMs(), false);
    new Label(reading, SWT.NONE);
    new Label(reading, SWT.WRAP).setText("Die Anzahl wird im Register Polling / Zeitintervall eingestellt.");
    check(reading, "routeBadStatusToError", "Bad status to error", input.isRouteBadStatusToError());
    check(reading, "routeUncertainStatusToError", "Uncertain status to error", input.isRouteUncertainStatusToError());
    check(reading, "reportCaptureGaps", "Report capture gaps", input.isReportCaptureGaps());
    text(reading, "reconnectAttempts", "Reconnect attempts (0 = unlimited)", input.getReconnectAttempts(), false);
    new Label(reading, SWT.NONE);
    Button triggerBrowse = new Button(reading, SWT.PUSH);
    triggerBrowse.setText("Browse trigger...");
    triggerBrowse.addListener(SWT.Selection, e -> browse(true));
    Runnable updateModes = () -> {
      boolean trigger = checked("triggerEnabled");
      boolean pollingActive = checked("pollingEnabled");
      texts.get("pollingIntervalMs").setEnabled(pollingActive);
      texts.get("pollCount").setEnabled(pollingActive || trigger);
      checks.get("batchReadEnabled").setEnabled(!trigger);
      for (String key : new String[] {"triggerNodeId", "triggerDeadband", "triggerPublishingIntervalMs"})
        texts.get(key).setEnabled(trigger);
      triggerBrowse.setEnabled(trigger);
    };
    if (checked("triggerEnabled")) checks.get("pollingEnabled").setSelection(false);
    checks.get("pollingEnabled").addListener(SWT.Selection, e -> {
      if (checked("pollingEnabled")) checks.get("triggerEnabled").setSelection(false);
      updateModes.run();
    });
    checks.get("triggerEnabled").addListener(SWT.Selection, e -> {
      if (checked("triggerEnabled")) checks.get("pollingEnabled").setSelection(false);
      updateModes.run();
    });
    updateModes.run();
    Composite security = page(tabs, "Security");
    Combo policy = combo(security, "securityPolicy", "Security policy", new String[] {
        "None", "Basic128Rsa15", "Basic256Sha256", "Aes128_Sha256_RsaOaep", "Aes256_Sha256_RsaPss"}, input.getSecurityPolicy());
    Combo mode = combo(security, "securityMode", "Security mode", new String[] {"None", "Sign", "SignAndEncrypt"}, input.getSecurityMode());
    text(security, "username", "Username", input.getUsername(), false);
    check(security, "passwordVariable", "Passwort aus Hop-Variable", input.isPasswordVariable());
    text(security, "password", "Password or variable", input.getPassword(), true);
    text(security, "serverCertificate", "Trusted server certificate", input.getServerCertificate(), false);
    check(security, "trustAllServerCertificates", "Trust-All: unsicher, nur für Tests", input.isTrustAllServerCertificates());
    new Label(security, SWT.NONE);
    Button certificate = new Button(security, SWT.PUSH);
    certificate.setText("Select certificate...");
    certificate.addListener(SWT.Selection, e -> {
      FileDialog dialog = new FileDialog(shell, SWT.OPEN);
      String selected = dialog.open();
      if (selected != null) texts.get("serverCertificate").setText(selected);
    });
    Runnable updateSecurity = () -> {
      boolean secure = !"None".equals(policy.getText());
      if (!secure) mode.select(0);
      else if ("None".equals(mode.getText())) mode.select(2);
      mode.setEnabled(secure);
      checks.get("trustAllServerCertificates").setEnabled(secure);
      boolean strict = secure && !checked("trustAllServerCertificates");
      texts.get("serverCertificate").setEnabled(strict); certificate.setEnabled(strict);
    };
    policy.addListener(SWT.Selection, e -> updateSecurity.run());
    checks.get("trustAllServerCertificates").addListener(SWT.Selection, e -> {
      if (checked("trustAllServerCertificates")) {
        MessageBox warning = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK | SWT.CANCEL);
        warning.setMessage("Die Serveridentität wird nicht geprüft. Nur für kontrollierte Tests aktivieren?");
        if (warning.open() != SWT.OK) checks.get("trustAllServerCertificates").setSelection(false);
      }
      updateSecurity.run();
    });
    updateSecurity.run();
    for (TabItem item : tabs.getItems()) {
      var scroll = (org.eclipse.swt.custom.ScrolledComposite) item.getControl();
      scroll.setMinSize(scroll.getContent().computeSize(SWT.DEFAULT, SWT.DEFAULT));
    }
    var buttons = buildButtonBar().ok(e -> save());
    if (OpcUaHelp.hasReadOverride()) buttons.custom("Eigene Hilfe", e -> OpcUaHelp.open(shell));
    buttons.cancel(e -> { transformName = null; shell.dispose(); }).build();
    setSize();
    shell.setSize(Math.max(shell.getSize().x, 740), Math.max(shell.getSize().y, 560));
    shell.open();
    while (!shell.isDisposed()) {
      if (!shell.getDisplay().readAndDispatch()) shell.getDisplay().sleep();
    }
    return transformName;
  }

  private void save() {
    if (wTransformName.getText().trim().isEmpty()) return;
    String problem = null;
    if (checked("nodeIdsFromInput") && texts.get("nodeIdField").getText().isBlank())
      problem = "Für dynamische NodeIds ein NodeId-Feld auswählen.";
    else if (!checked("nodeIdsFromInput") && texts.get("nodeIds").getText().isBlank())
      problem = "Mindestens eine NodeId eingeben oder dynamische Eingabe aktivieren.";
    else if (checked("triggerEnabled") && texts.get("triggerNodeId").getText().isBlank())
      problem = "Für den Trigger-Modus eine Trigger-NodeId angeben.";
    else if (checked("passwordVariable") && !texts.get("password").getText().matches("\\$\\{[A-Za-z0-9_.-]+}"))
      problem = "Als Passwortvariable bitte eine Referenz wie ${OPCUA_PASSWORD} eintragen.";
    else if ("None".equals(combos.get("securityPolicy").getText()) && !texts.get("username").getText().isBlank())
      problem = "Benutzername erfordert eine sichere Security Policy.";
    else if (!"None".equals(combos.get("securityPolicy").getText()) && !checked("trustAllServerCertificates")
        && texts.get("serverCertificate").getText().isBlank())
      problem = "Für eine sichere Verbindung das Serverzertifikat auswählen.";
    try {
      if (checked("pollingEnabled") || checked("triggerEnabled")) {
        if (Long.parseLong(resolved("pollCount")) < 0) throw new NumberFormatException();
        String interval = checked("triggerEnabled") ? "triggerPublishingIntervalMs" : "pollingIntervalMs";
        if (Long.parseLong(resolved(interval)) < 1) throw new NumberFormatException();
      }
      if (checked("triggerEnabled")) {
        double deadband = Double.parseDouble(resolved("triggerDeadband"));
        if (!Double.isFinite(deadband) || deadband < 0) throw new NumberFormatException();
      }
    } catch (NumberFormatException e) {
      problem = "Anzahl und Toleranz müssen mindestens 0 sein, das Intervall mindestens 1 ms.";
    }
    if (problem != null) {
      MessageBox message = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK);
      message.setMessage(problem); message.open(); return;
    }
    input.setEndpoint(texts.get("endpoint").getText());
    input.setNamespaceUri(texts.get("namespaceUri").getText());
    input.setNodeIds(texts.get("nodeIds").getText());
    input.setNodeIdsFromInput(checked("nodeIdsFromInput"));
    input.setNodeIdField(texts.get("nodeIdField").getText());
    input.setNamespaceUriField(texts.get("namespaceUriField").getText());
    input.setNamespaceIndexFromInput(checked("namespaceIndexFromInput"));
    input.setPollingEnabled(checked("pollingEnabled"));
    input.setPollingIntervalMs(texts.get("pollingIntervalMs").getText());
    input.setPollCount(texts.get("pollCount").getText());
    input.setBatchReadEnabled(checked("batchReadEnabled"));
    input.setTriggerEnabled(checked("triggerEnabled"));
    input.setTriggerNodeId(texts.get("triggerNodeId").getText());
    input.setTriggerDeadband(texts.get("triggerDeadband").getText());
    input.setTriggerPublishingIntervalMs(texts.get("triggerPublishingIntervalMs").getText());
    input.setRouteBadStatusToError(checked("routeBadStatusToError"));
    input.setRouteUncertainStatusToError(checked("routeUncertainStatusToError"));
    input.setReportCaptureGaps(checked("reportCaptureGaps"));
    input.setReconnectAttempts(texts.get("reconnectAttempts").getText());
    input.setSecurityPolicy(combos.get("securityPolicy").getText());
    input.setSecurityMode(combos.get("securityMode").getText());
    input.setUsername(texts.get("username").getText());
    input.setPassword(texts.get("password").getText());
    input.setPasswordVariable(checked("passwordVariable"));
    input.setServerCertificate(texts.get("serverCertificate").getText());
    input.setTrustAllServerCertificates(checked("trustAllServerCertificates"));
    input.setChanged();
    transformName = wTransformName.getText();
    shell.dispose();
  }
}
