package io.github.kubischraumzentriert.hop.opcua;

import io.github.kubischraumzentriert.hop.opcua.core.NodeIdSpec;
import io.github.kubischraumzentriert.hop.opcua.core.OpcUaConnection;
import java.util.concurrent.TimeUnit;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

/** Reads the configured nodes once without changing the transform. */
final class OpcUaPreviewDialog {
  private OpcUaPreviewDialog() { }

  static void open(Shell parent, String endpoint, String namespace, String nodes, String policy,
      String mode, String user, String password, String certificate, boolean trustAll) {
    Shell shell = new Shell(parent, SWT.DIALOG_TRIM | SWT.RESIZE | SWT.APPLICATION_MODAL);
    shell.setText("OPC UA Preview");
    shell.setLayout(new FillLayout());
    Text result = new Text(shell, SWT.MULTI | SWT.READ_ONLY | SWT.V_SCROLL | SWT.H_SCROLL);
    result.setText("Reading...");
    shell.setSize(700, 400);
    Display display = parent.getDisplay();
    shell.open();
    Thread reader = new Thread(() -> {
      String message;
      try (var connection = OpcUaConnection.create(endpoint, policy, mode, user, password, certificate, trustAll)) {
        var client = connection.getClient();
        client.connect().get(15, TimeUnit.SECONDS);
        StringBuilder text = new StringBuilder();
        for (String spec : nodes.split(",", -1)) {
          var node = NodeIdSpec.resolve(spec, namespace, client);
          var value = client.readValue(0, TimestampsToReturn.Both, node).get(15, TimeUnit.SECONDS);
          text.append(spec.trim()).append("\nValue: ").append(value.getValue())
              .append("\nStatus: ").append(value.getStatusCode())
              .append("\nSource time: ").append(value.getSourceTime()).append("\n\n");
        }
        message = text.toString();
      } catch (Exception e) {
        message = OpcUaConnection.describeFailure(e, user, password);
      }
      String output = message;
      if (!display.isDisposed()) display.asyncExec(() -> {
        if (!result.isDisposed()) result.setText(output);
      });
    }, "hop-opcua-preview");
    reader.setDaemon(true);
    reader.start();
    while (!shell.isDisposed()) if (!display.readAndDispatch()) display.sleep();
  }
}
