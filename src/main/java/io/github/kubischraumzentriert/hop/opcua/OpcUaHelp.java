package io.github.kubischraumzentriert.hop.opcua;

import java.nio.file.Files;
import java.nio.file.Path;
import org.eclipse.swt.program.Program;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.SWT;

final class OpcUaHelp {
  private static final String DOCUMENTATION_URL =
      "https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/opcua-read.md";
  private OpcUaHelp() { }

  static void open(Shell shell) {
    try {
      String url = System.getProperty("hop.opcua.help.url", DOCUMENTATION_URL);
      if (url.isBlank() || "offline".equalsIgnoreCase(url)) {
        Path page = Files.createTempFile("hop-opcua-read-help-", ".html");
        page.toFile().deleteOnExit();
        try (var source = OpcUaHelp.class.getResourceAsStream("/opcua-read-help.html")) {
          if (source == null) throw new IllegalStateException("Help page missing");
          Files.copy(source, page, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        url = page.toUri().toString();
      }
      if (!Program.launch(url)) throw new IllegalStateException("Browser could not be opened");
    } catch (Exception e) {
      MessageBox message = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK);
      message.setMessage("Help could not be opened. See docs/opcua-read.md in the repository.");
      message.open();
    }
  }
}
