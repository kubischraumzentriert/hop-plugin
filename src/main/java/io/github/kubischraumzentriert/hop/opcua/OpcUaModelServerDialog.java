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
public class OpcUaModelServerDialog extends BaseTransformDialog {
  private final OpcUaModelServerMeta input;
  private final Map<String, Text> fields = new LinkedHashMap<>();
  private Table bindingsTable;

  private Combo policy, mode;
  private Button insecureAuth;

  public OpcUaModelServerDialog(Shell parent, IVariables variables, OpcUaModelServerMeta meta, PipelineMeta pipeline) {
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
    table.addListener(SWT.MouseUp, event -> {
      TableItem item = table.getItem(new org.eclipse.swt.graphics.Point(event.x, event.y));
      if (item == null || !item.getBounds(1).contains(event.x, event.y)) return;
      table.setSelection(item);
      table.getDisplay().asyncExec(() -> { if (!item.isDisposed() && !shell.isDisposed()) browseSourceNode(item); });
    });
    table.addListener(SWT.MouseDoubleClick, event -> {
      TableItem item = table.getItem(new org.eclipse.swt.graphics.Point(event.x, event.y));
      if (item == null) return;
      int col = -1;
      for (int i = 0; i < table.getColumnCount(); i++)
        if (i != 1 && item.getBounds(i).contains(event.x, event.y)) { col = i; break; }
      if (col < 0) return;
      if (editor.getEditor() != null && !editor.getEditor().isDisposed()) editor.getEditor().dispose();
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
    createShell("OPC UA Model Server — " + PluginVersion.VERSION);
    TabFolder tabs = new TabFolder(shell, SWT.NONE);
    FormData area = new FormData(); area.left = new FormAttachment(0, margin);
    area.right = new FormAttachment(100, -margin); area.top = new FormAttachment(wSpacer, margin);
    area.bottom = new FormAttachment(90, 0); tabs.setLayoutData(area);
    Composite endpoint = page(tabs, "Modell und Endpoint");
    text(endpoint, "bind", "Bind-Adresse", input.getBindAddress(), false);
    text(endpoint, "host", "Veröffentlichter Host", input.getAdvertisedHost(), false);
    text(endpoint, "port", "Port", input.getPort(), false);
    text(endpoint, "path", "Endpoint-Pfad", input.getPath(), false);
    text(endpoint, "model", "NodeSet2-Datei oder classpath:", input.getModelFile(), false);
    text(endpoint, "source", "Quell-ID-Feld", input.getSourceIdField(), false);
    text(endpoint, "node", "Quell-NodeId-Feld", input.getSourceNodeIdField(), false);
    Composite mapping = page(tabs, "Zuordnungen");
    Label hint = new Label(mapping, SWT.WRAP);
    hint.setText("Source ID eingeben, dann auf Source NodeId klicken. Der Baum zeigt passende Read-Knoten. Ziele im Modellbaum auswählen.");
    hint.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
    bindingsTable = table(mapping, new String[] {"Source ID", "Source NodeId", "Eingabefeld", "Namespace URI", "Ziel-NodeId"});
    for (ModelBinding b : input.getBindings()) addBinding(b);
    Composite actions = new Composite(mapping, SWT.NONE);
    actions.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
    actions.setLayout(new RowLayout());
    Button browse = new Button(actions, SWT.PUSH); browse.setText("Ziel aus Modell browsen...");
    browse.addListener(SWT.Selection, e -> browseModel());
    Button manual = new Button(actions, SWT.PUSH); manual.setText("Freitext bearbeiten...");
    manual.addListener(SWT.Selection, e -> editBinding());
    Composite security = page(tabs, "Sicherheit");
    policy = combo(security, "Security Policy", new String[] {"None", "Basic256Sha256", "Aes128_Sha256_RsaOaep", "Aes256_Sha256_RsaPss"}, input.getSecurityPolicy());
    mode = combo(security, "Security Mode", new String[] {"None", "Sign", "SignAndEncrypt"}, input.getSecurityMode());
    text(security, "username", "Benutzername", input.getUsername(), false);
    text(security, "password", "Passwort oder Variable", input.getPassword(), true);
    insecureAuth = check(security, "Benutzeranmeldung ohne Transportverschlüsselung erlauben", input.isUsernameWithoutSecurity());
    text(security, "directory", "Sicherheitsverzeichnis (optional)", input.getSecurityDirectory(), false);
    var buttons = buildButtonBar().ok(e -> save());
    buttons.cancel(e -> { transformName = null; shell.dispose(); }).build();
    setSize(); shell.setSize(Math.max(shell.getSize().x, 900), Math.max(shell.getSize().y, 580));
    shell.open();
    while (!shell.isDisposed()) if (!shell.getDisplay().readAndDispatch()) shell.getDisplay().sleep();
    return transformName;
  }
  private void addBinding(ModelBinding b) {
    TableItem item = new TableItem(bindingsTable, SWT.NONE);
    item.setText(new String[] {b.getSourceId(), b.getSourceNodeId(), b.getInputField(), b.getTargetNamespaceUri(), b.getTargetNodeId()});
  }
  private void editBinding() {
    Shell dialog = new Shell(shell, SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL | SWT.RESIZE);
    dialog.setText("Zuordnung als Freitext bearbeiten");
    dialog.setLayout(new GridLayout(2, false));
    String[] labels = {"Source ID", "Source NodeId", "Eingabefeld", "Namespace URI", "Ziel-NodeId"};
    Text[] values = new Text[labels.length];
    int index = bindingsTable.getSelectionIndex();
    TableItem current = index < 0 ? null : bindingsTable.getItem(index);
    for (int i = 0; i < labels.length; i++) {
      new Label(dialog, SWT.NONE).setText(labels[i]);
      values[i] = new Text(dialog, SWT.BORDER);
      values[i].setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
      if (current != null) values[i].setText(current.getText(i));
    }
    Composite buttons = new Composite(dialog, SWT.NONE);
    buttons.setLayoutData(new GridData(SWT.RIGHT, SWT.CENTER, true, false, 2, 1));
    buttons.setLayout(new RowLayout());
    Button ok = new Button(buttons, SWT.PUSH); ok.setText("Übernehmen");
    ok.addListener(SWT.Selection, e -> {
      TableItem item = selectedOrNew();
      for (int i = 0; i < values.length; i++) item.setText(i, values[i].getText().trim());
      dialog.dispose();
    });
    Button cancel = new Button(buttons, SWT.PUSH); cancel.setText("Abbrechen");
    cancel.addListener(SWT.Selection, e -> dialog.dispose());
    dialog.setDefaultButton(ok); dialog.setSize(650, 250); dialog.open();
    while (!dialog.isDisposed()) if (!dialog.getDisplay().readAndDispatch()) dialog.getDisplay().sleep();
  }

  private TableItem selectedOrNew() {
    int index = bindingsTable.getSelectionIndex();
    if (index >= 0) return bindingsTable.getItem(index);
    TableItem item = new TableItem(bindingsTable, SWT.NONE);
    bindingsTable.setSelection(item);
    return item;
  }

  private void browseSourceNode(TableItem row) {
    String sourceId = variables.resolve(row.getText(0)).trim();
    if (sourceId.isEmpty()) {
      warn("Bitte zuerst die Source ID in dieser Zeile eintragen."); return;
    }
    var reads = new ArrayList<org.apache.hop.pipeline.transform.TransformMeta>();
    for (var read : pipelineMeta.getTransforms()) {
      if (!(read.getTransform() instanceof OpcUaReadMeta) || !pipelineMeta.findPrevious(transformMeta, read)) continue;
      for (var constant : pipelineMeta.getTransforms()) {
        if (!"Constant".equals(constant.getTransformPluginId())
            || !pipelineMeta.findPrevious(transformMeta, constant)
            || !(pipelineMeta.findPrevious(constant, read) || pipelineMeta.findPrevious(read, constant))) continue;
        try {
          String id = ModelSourceIds.constantValue(constant.getTransform().getXml(), value("source"));
          if (id != null && sourceId.equals(variables.resolve(id).trim())) { reads.add(read); break; }
        } catch (Exception ignored) { }
      }
    }
    if (reads.isEmpty()) {
      warn("Für Source ID '" + sourceId + "' wurde kein vorgelagerter Read mit passendem Constant-Feld gefunden. "
          + "Die Source NodeId kann im Freitext-Dialog eingegeben werden."); return;
    }
    Shell dialog = new Shell(shell, SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL | SWT.RESIZE);
    dialog.setText("Source NodeId · " + sourceId); dialog.setLayout(new GridLayout(1, false));
    Tree tree = new Tree(dialog, SWT.SINGLE | SWT.V_SCROLL | SWT.H_SCROLL | SWT.BORDER);
    tree.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
    for (var step : reads) {
      var read = (OpcUaReadMeta) step.getTransform();
      TreeItem branch = new TreeItem(tree, SWT.NONE);
      branch.setText(step.getName() + " · " + variables.resolve(read.getEndpoint()));
      try {
        for (var node : ServerVariableImporter.fromRead(read, variables)) {
          TreeItem leaf = new TreeItem(branch, SWT.NONE);
          leaf.setText(node.getBrowseName() + " [" + node.getSourceNodeId() + "]");
          leaf.setData(node.getSourceNodeId());
        }
        branch.setExpanded(true);
      } catch (Exception e) {
        branch.setText(step.getName() + " · " + io.github.kubischraumzentriert.hop.opcua.core.OpcUaConnection.describeFailure(e));
      }
    }
    Text manual = new Text(dialog, SWT.BORDER);
    manual.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
    manual.setMessage("NodeId als Freitext");
    manual.setText(row.getText(1));
    tree.addListener(SWT.Selection, e -> {
      if (tree.getSelectionCount() > 0 && tree.getSelection()[0].getData() instanceof String id) manual.setText(id);
    });
    Composite buttons = new Composite(dialog, SWT.NONE); buttons.setLayout(new RowLayout());
    Button ok = new Button(buttons, SWT.PUSH); ok.setText("NodeId übernehmen");
    Runnable accept = () -> { if (!manual.getText().isBlank()) { row.setText(1, manual.getText().trim()); dialog.dispose(); } };
    ok.addListener(SWT.Selection, e -> accept.run());
    tree.addListener(SWT.DefaultSelection, e -> { if (tree.getSelectionCount() > 0 && tree.getSelection()[0].getData() instanceof String) accept.run(); });
    Button cancel = new Button(buttons, SWT.PUSH); cancel.setText("Abbrechen");
    cancel.addListener(SWT.Selection, e -> dialog.dispose());
    dialog.setDefaultButton(ok); dialog.setSize(760, 460); dialog.open();
    while (!dialog.isDisposed()) if (!dialog.getDisplay().readAndDispatch()) dialog.getDisplay().sleep();
  }

  private void browseModel() {
    try {
      var vars = io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher.variables(variables.resolve(value("model")));
      var live = vars.stream().filter(v -> v.live()).toList();
      Shell dialog = new Shell(shell, SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL | SWT.RESIZE);
      dialog.setText("Modellvariable auswählen"); dialog.setLayout(new GridLayout(1, false));
      Tree tree = new Tree(dialog, SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL | SWT.BORDER);
      tree.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
      var branches = new java.util.HashMap<String, TreeItem>();
      for (var v : live) {
        String path = v.node().startsWith("s=") ? v.node().substring(2) : v.node();
        String[] parts = path.split("/");
        TreeItem parent = null;
        String key = "";
        for (int i = 0; i < parts.length - 1; i++) {
          key += "/" + parts[i];
          TreeItem branch = branches.get(key);
          if (branch == null) {
            branch = parent == null ? new TreeItem(tree, SWT.NONE) : new TreeItem(parent, SWT.NONE);
            branch.setText(parts[i]); branches.put(key, branch);
          }
          parent = branch;
        }
        TreeItem leaf = parent == null ? new TreeItem(tree, SWT.NONE) : new TreeItem(parent, SWT.NONE);
        leaf.setText(parts[parts.length - 1] + " [" + v.type() + "]");
        leaf.setData(v);
      }
      Runnable select = () -> {
        var selected = java.util.Arrays.stream(tree.getSelection())
            .map(TreeItem::getData)
            .filter(io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher.Variable.class::isInstance)
            .map(io.github.kubischraumzentriert.hop.opcua.core.ModelPublisher.Variable.class::cast).toList();
        if (selected.isEmpty()) return;
        for (int i = 0; i < selected.size(); i++) {
          var v = selected.get(i);
          TableItem item = i == 0 ? selectedOrNew() : new TableItem(bindingsTable, SWT.NONE);
          item.setText(3, v.uri()); item.setText(4, v.node());
        }
        dialog.dispose();
      };
      tree.addListener(SWT.DefaultSelection, e -> select.run());
      Button ok = new Button(dialog, SWT.PUSH); ok.setText("Ziele übernehmen"); ok.addListener(SWT.Selection, e -> select.run());
      dialog.setSize(760, 420); dialog.open();
      while (!dialog.isDisposed()) if (!dialog.getDisplay().readAndDispatch()) dialog.getDisplay().sleep();
    } catch (Exception e) { warn("NodeSet konnte nicht geladen werden: " + e.getMessage()); }
  }
  private void warn(String message) {
    MessageBox box = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK); box.setMessage(message); box.open();
  }
  private void save() {
    if (wTransformName.getText().isBlank()) return;
    if ("None".equals(policy.getText()) != "None".equals(mode.getText())) {
      warn("Security Policy und Mode passen nicht zusammen."); return;
    }
    var bindings = new ArrayList<ModelBinding>();
    for (TableItem item : bindingsTable.getItems()) bindings.add(new ModelBinding(item.getText(0), item.getText(1),
        item.getText(2), item.getText(3), item.getText(4)));
    input.setBindAddress(value("bind")); input.setAdvertisedHost(value("host")); input.setPort(value("port"));
    input.setPath(value("path")); input.setModelFile(value("model")); input.setSourceIdField(value("source"));
    input.setSourceNodeIdField(value("node")); input.setBindings(bindings);
    input.setSecurityPolicy(policy.getText()); input.setSecurityMode(mode.getText()); input.setUsername(value("username"));
    input.setPassword(fields.get("password").getText()); input.setSecurityDirectory(value("directory"));
    input.setUsernameWithoutSecurity(insecureAuth.getSelection());
    input.setChanged(); transformName = wTransformName.getText(); shell.dispose();
  }
}
