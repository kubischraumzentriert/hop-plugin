package io.github.kubischraumzentriert.hop.opcua;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.hop.core.variables.IVariables;
import org.apache.hop.pipeline.PipelineMeta;
import org.apache.hop.ui.pipeline.transform.BaseTransformDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.TableEditor;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;

/** Configuration of the endpoint, published variables and source diagnostics. */
public class OpcUaServerDialog extends BaseTransformDialog {
  private final OpcUaServerMeta input;
  private final Map<String, Text> fields = new LinkedHashMap<>();
  private Table variablesTable, sourcesTable;
  private Button diagnostics, insecureAuth, passwordVariable;
  private Combo policy, mode;

  public OpcUaServerDialog(Shell parent, IVariables variables, OpcUaServerMeta meta, PipelineMeta pipeline) {
    super(parent, variables, meta, pipeline); input = meta;
  }

  private Composite page(TabFolder tabs, String name) {
    TabItem tab = new TabItem(tabs, SWT.NONE); tab.setText(name);
    Composite page = new Composite(tabs, SWT.NONE);
    page.setLayout(new GridLayout(2, false)); tab.setControl(page); return page;
  }

  private void text(Composite page, String key, String label, String value, boolean secret) {
    new Label(page, SWT.NONE).setText(label);
    Text field = new Text(page, SWT.BORDER | (secret ? SWT.PASSWORD : SWT.NONE));
    field.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    field.setText(value == null ? "" : value); fields.put(key, field);
  }

  private Button check(Composite page, String label, boolean value) {
    new Label(page, SWT.NONE);
    Button b = new Button(page, SWT.CHECK); b.setText(label); b.setSelection(value); return b;
  }

  private Combo combo(Composite page, String label, String[] choices, String value) {
    new Label(page, SWT.NONE).setText(label);
    Combo c = new Combo(page, SWT.DROP_DOWN | SWT.READ_ONLY); c.setItems(choices);
    c.select(Math.max(0, java.util.Arrays.asList(choices).indexOf(value)));
    c.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false)); return c;
  }

  private Table table(Composite page, String[] columns) {
    Table table = new Table(page, SWT.BORDER | SWT.FULL_SELECTION | SWT.V_SCROLL | SWT.H_SCROLL);
    GridData layout = new GridData(SWT.FILL, SWT.FILL, true, true, 2, 1);
    layout.heightHint = 210; table.setLayoutData(layout);
    table.setHeaderVisible(true); table.setLinesVisible(true);
    for (String name : columns) {
      TableColumn column = new TableColumn(table, SWT.NONE); column.setText(name); column.setWidth(125);
    }
    TableEditor editor = new TableEditor(table);
    editor.grabHorizontal = true; editor.minimumWidth = 80;
    table.addListener(SWT.MouseDoubleClick, event -> {
      TableItem item = table.getItem(new org.eclipse.swt.graphics.Point(event.x, event.y));
      if (item == null) return;
      int col = -1;
      for (int i = 0; i < table.getColumnCount(); i++)
        if (item.getBounds(i).contains(event.x, event.y)) { col = i; break; }
      if (col < 0) return;
      final int index = col;
      Text edit = new Text(table, SWT.SINGLE | SWT.BORDER);
      edit.setText(item.getText(index)); edit.selectAll(); editor.setEditor(edit, item, index);
      edit.addListener(SWT.Modify, e -> { if (!item.isDisposed()) item.setText(index, edit.getText()); });
      edit.addListener(SWT.Traverse, e -> { if (e.detail == SWT.TRAVERSE_RETURN || e.detail == SWT.TRAVERSE_ESCAPE) edit.dispose(); });
      edit.addListener(SWT.FocusOut, e -> { if (!edit.isDisposed()) edit.dispose(); });
      edit.setFocus();
    });
    Composite buttons = new Composite(page, SWT.NONE);
    buttons.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
    buttons.setLayout(new RowLayout());
    Button add = new Button(buttons, SWT.PUSH); add.setText("Hinzufügen");
    add.addListener(SWT.Selection, e -> { TableItem item = new TableItem(table, SWT.NONE); table.setSelection(item); });
    Button remove = new Button(buttons, SWT.PUSH); remove.setText("Entfernen");
    remove.addListener(SWT.Selection, e -> { if (table.getSelectionIndex() >= 0) table.remove(table.getSelectionIndex()); });
    return table;
  }

  private String value(String key) { return fields.get(key).getText().trim(); }

  @Override public String open() {
    createShell("OPC UA Server — " + PluginVersion.VERSION);
    TabFolder tabs = new TabFolder(shell, SWT.NONE);
    FormData area = new FormData(); area.left = new FormAttachment(0, margin);
    area.right = new FormAttachment(100, -margin); area.top = new FormAttachment(wSpacer, margin);
    area.bottom = new FormAttachment(90, 0); tabs.setLayoutData(area);
    Composite endpoint = page(tabs, "Endpoint");
    text(endpoint, "bind", "Bind-Adresse", input.getBindAddress(), false);
    text(endpoint, "host", "Veröffentlichter Host", input.getAdvertisedHost(), false);
    text(endpoint, "port", "Port", input.getPort(), false);
    text(endpoint, "path", "Endpoint-Pfad", input.getPath(), false);
    text(endpoint, "namespace", "Namespace-URI", input.getNamespaceUri(), false);
    text(endpoint, "nodeField", "Quell-NodeId-Feld (optional)", input.getSourceNodeIdField(), false);
    text(endpoint, "sourceField", "Quell-ID-Feld (optional)", input.getSourceIdField(), false);
    text(endpoint, "stateField", "Quellstatus-Feld (optional)", input.getSourceStateField(), false);
    Composite nodes = page(tabs, "Variablen");
    Label hint = new Label(nodes, SWT.WRAP); hint.setText("Zellen per Doppelklick bearbeiten. Eingabefelder sind optional für statische Werte.");
    hint.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
    variablesTable = table(nodes, new String[] {"NodeId", "BrowseName", "Datentyp", "Eingabefeld", "Startwert", "Source ID", "Source NodeId"});
    Composite imports = new Composite(nodes, SWT.NONE);
    imports.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
    imports.setLayout(new RowLayout());
    Button fromFields = new Button(imports, SWT.PUSH); fromFields.setText("Vorgängerfelder importieren");
    fromFields.addListener(SWT.Selection, e -> {
      try { replaceVariables(ServerVariableImporter.fromFields(pipelineMeta.getPrevTransformFields(variables, transformName))); }
      catch (Exception ex) { warn(ex.getMessage()); }
    });
    Button fromRead = new Button(imports, SWT.PUSH); fromRead.setText("OPC UA Read importieren...");
    fromRead.addListener(SWT.Selection, e -> {
      Menu menu = new Menu(shell, SWT.POP_UP);
      for (var candidate : pipelineMeta.getTransforms()) {
        if (candidate == transformMeta || !(candidate.getTransform() instanceof OpcUaReadMeta read)
            || !pipelineMeta.findPrevious(transformMeta, candidate)) continue;
        MenuItem item = new MenuItem(menu, SWT.PUSH); item.setText(candidate.getName());
        item.addListener(SWT.Selection, event -> {
          try { replaceVariables(ServerVariableImporter.fromRead(read, variables)); }
          catch (Exception ex) { warn("Read-Import fehlgeschlagen: " + ex.getClass().getSimpleName()); }
        });
      }
      if (menu.getItemCount() == 0) { menu.dispose(); warn("Kein vorgelagerter OPC UA Read-Transform gefunden."); }
      else { menu.setLocation(shell.getDisplay().getCursorLocation()); menu.setVisible(true); }
    });
    for (ServerVariable v : input.getVariables()) addVariable(v);
    Composite diag = page(tabs, "Diagnose");
    diagnostics = check(diag, "Quelldiagnose aktivieren", input.isDiagnosticsEnabled());
    sourcesTable = table(diag, new String[] {"Source ID", "Max. Alter (ms)"});
    for (ServerSource source : input.getSources()) {
      TableItem item = new TableItem(sourcesTable, SWT.NONE);
      item.setText(new String[] {source.getSourceId(), source.getMaxAgeMs()});
    }
    Composite security = page(tabs, "Sicherheit");
    policy = combo(security, "Security Policy", new String[] {"None", "Basic256Sha256", "Aes128_Sha256_RsaOaep", "Aes256_Sha256_RsaPss"}, input.getSecurityPolicy());
    mode = combo(security, "Security Mode", new String[] {"None", "Sign", "SignAndEncrypt"}, input.getSecurityMode());
    text(security, "username", "Benutzername", input.getUsername(), false);
    passwordVariable = check(security, "Passwort aus Hop-Variable", input.isPasswordVariable());
    text(security, "password", "Passwort", input.getPassword(), true);
    insecureAuth = check(security, "Benutzeranmeldung ohne Transportverschlüsselung erlauben", input.isUsernameWithoutSecurity());
    text(security, "directory", "Sicherheitsverzeichnis (optional)", input.getSecurityDirectory(), false);
    var buttons = buildButtonBar().ok(e -> save());
    if (OpcUaHelp.hasServerOverride()) buttons.custom("Eigene Hilfe", e -> OpcUaHelp.openServer(shell));
    buttons.cancel(e -> { transformName = null; shell.dispose(); }).build();
    setSize(); shell.setSize(Math.max(shell.getSize().x, 900), Math.max(shell.getSize().y, 580));
    shell.open();
    while (!shell.isDisposed()) if (!shell.getDisplay().readAndDispatch()) shell.getDisplay().sleep();
    return transformName;
  }

  private void warn(String message) {
    MessageBox box = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK);
    box.setMessage(message == null ? "Import fehlgeschlagen." : message); box.open();
  }

  private void addVariable(ServerVariable v) {
    TableItem item = new TableItem(variablesTable, SWT.NONE);
    item.setText(new String[] {v.getNodeId(), v.getBrowseName(), v.getDataType(), v.getInputField(),
        v.getInitialValue(), v.getSourceId(), v.getSourceNodeId()});
  }

  private void replaceVariables(java.util.List<ServerVariable> imported) {
    if (variablesTable.getItemCount() > 0) {
      MessageBox box = new MessageBox(shell, SWT.ICON_QUESTION | SWT.YES | SWT.NO);
      box.setMessage("Vorhandene Variablen durch importierte Felder ersetzen?");
      if (box.open() != SWT.YES) return;
    }
    variablesTable.removeAll();
    imported.forEach(this::addVariable);
  }

  private void save() {
    if (wTransformName.getText().isBlank()) return;
    ArrayList<ServerVariable> nodes = new ArrayList<>();
    for (TableItem item : variablesTable.getItems()) {
      ServerVariable v = new ServerVariable();
      v.setNodeId(item.getText(0)); v.setBrowseName(item.getText(1)); v.setDataType(item.getText(2));
      v.setInputField(item.getText(3)); v.setInitialValue(item.getText(4));
      v.setSourceId(item.getText(5)); v.setSourceNodeId(item.getText(6)); nodes.add(v);
    }
    ArrayList<ServerSource> sources = new ArrayList<>();
    for (TableItem item : sourcesTable.getItems()) {
      ServerSource source = new ServerSource(); source.setSourceId(item.getText(0));
      source.setMaxAgeMs(item.getText(1)); sources.add(source);
    }
    try {
      OpcUaServer.validate(nodes, sources, value("nodeField"), value("sourceField"), value("stateField"), diagnostics.getSelection());
      if ("None".equals(policy.getText()) != "None".equals(mode.getText()))
        throw new IllegalArgumentException("Security Policy und Mode passen nicht zusammen.");
    } catch (IllegalArgumentException e) {
      MessageBox box = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK); box.setMessage(e.getMessage()); box.open(); return;
    }
    input.setBindAddress(value("bind")); input.setAdvertisedHost(value("host")); input.setPort(value("port"));
    input.setPath(value("path")); input.setNamespaceUri(value("namespace"));
    input.setSourceNodeIdField(value("nodeField")); input.setSourceIdField(value("sourceField")); input.setSourceStateField(value("stateField"));
    input.setVariables(nodes); input.setSources(sources); input.setDiagnosticsEnabled(diagnostics.getSelection());
    input.setSecurityPolicy(policy.getText()); input.setSecurityMode(mode.getText()); input.setUsername(value("username"));
    input.setPassword(fields.get("password").getText()); input.setPasswordVariable(passwordVariable.getSelection());
    input.setUsernameWithoutSecurity(insecureAuth.getSelection()); input.setSecurityDirectory(value("directory"));
    input.setChanged(); transformName = wTransformName.getText(); shell.dispose();
  }
}
