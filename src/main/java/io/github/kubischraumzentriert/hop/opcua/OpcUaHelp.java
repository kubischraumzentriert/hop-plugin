package io.github.kubischraumzentriert.hop.opcua;

import java.nio.file.Files;
import java.nio.file.Path;
import org.eclipse.swt.program.Program;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.SWT;

final class OpcUaHelp {
  static final String DOCUMENTATION_URL =
      "https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/opcua-read.md";
  static final String WRITE_DOCUMENTATION_URL =
      "https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/opcua-write.md";
  static final String SERVER_DOCUMENTATION_URL =
      "https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/opcua-server.md";
  static final String ANALYZE_DOCUMENTATION_URL =
      "https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/opcua-analyze.md";
  static final String MODEL_DOCUMENTATION_URL =
      "https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/opcua-model-server.md";
  private OpcUaHelp() { }

  static boolean hasAnalyzeOverride() { return System.getProperty("hop.opcua.analyze.help.url") != null; }
  static void openAnalyze(Shell shell) {
    open(shell, "hop.opcua.analyze.help.url", ANALYZE_DOCUMENTATION_URL, "opcua-analyze-help.html");
  }

  static boolean hasReadOverride() { return System.getProperty("hop.opcua.help.url") != null; }
  static boolean hasWriteOverride() { return System.getProperty("hop.opcua.write.help.url") != null; }
  static boolean hasServerOverride() { return System.getProperty("hop.opcua.server.help.url") != null; }

  static void openServer(Shell shell) {
    open(shell, "hop.opcua.server.help.url", SERVER_DOCUMENTATION_URL, "opcua-server-help.html");
  }

  static void open(Shell shell) {
    open(shell, false);
  }

  static void openWrite(Shell shell) {
    open(shell, true);
  }

  private static void open(Shell shell, boolean write) {
    open(shell, write ? "hop.opcua.write.help.url" : "hop.opcua.help.url",
        write ? WRITE_DOCUMENTATION_URL : DOCUMENTATION_URL,
        write ? "opcua-write-help.html" : "opcua-read-help.html");
  }

  private static void open(Shell shell, String property, String defaultUrl, String resource) {
    try {
      String url = System.getProperty(property, defaultUrl);
      if (url.isBlank() || "offline".equalsIgnoreCase(url)) {
        Path page = Files.createTempFile("hop-opcua-help-", ".html");
        page.toFile().deleteOnExit();
        try (var source = OpcUaHelp.class.getResourceAsStream("/" + resource)) {
          if (source == null) throw new IllegalStateException("Help page missing");
          Files.copy(source, page, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        url = page.toUri().toString();
      }
      if (!launch(url)) throw new IllegalStateException("Browser could not be opened");
    } catch (Exception e) {
      MessageBox message = new MessageBox(shell, SWT.ICON_WARNING | SWT.OK);
      message.setMessage("Help could not be opened. See the OPC UA documentation in the repository.");
      message.open();
    }
  }

  private static boolean launch(String url) {
    try {
      if (java.awt.Desktop.isDesktopSupported()
          && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
        java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
        return true;
      }
    } catch (Exception | LinkageError ignored) { }
    try { if (Program.launch(url)) return true; }
    catch (RuntimeException ignored) { }
    if (System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("linux")) {
      try {
        new ProcessBuilder("xdg-open", url).redirectErrorStream(true)
            .redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        return true;
      } catch (java.io.IOException ignored) { }
    }
    return false;
  }
}
