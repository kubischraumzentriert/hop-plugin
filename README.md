# Apache Hop OPC UA
Eigenständiges Plugin für industrielle Datenintegration mit Apache Hop. Der OPC UA Read-Transform verbindet sich über Eclipse Milo mit einem Server. Er unterstützt Node-Browsing, Vorschau, dynamische Eingaben, Polling, Trigger, Sicherheitskonfiguration und Wiederverbindung.

Der OPC UA Write-Transform unterstützt einzelne Zielknoten und typisierte Schreibwerte aus Eingabezeilen.

Der OPC UA Server veröffentlicht Eingabezeilen und statische Variablen mit optionaler Mehrquellen-Diagnose.

OPC UA Analyze bietet begrenztes Inventory und zeitbasierte Activity-Analyse.

Der OPC UA Model Server veröffentlicht NodeSet2-Modelle mit expliziten Quellen-Zuordnungen.

## Bauen
JDK 21 und Maven 3 verwenden.

```sh
mvn verify
```

Das JAR unter `target/` enthält den Hop-Annotationsindex. Für die lokale Installation die Skripte unter `scripts/` mit dem Verzeichnis der Hop-Installation aufrufen. Hop vorher schließen. Die Skripte verweigern das Überschreiben vorhandener Installationen.

## Orientierung
- [Read-Nachweise](docs/status/OPCUA-READ.md)
- [OPC UA Read und Hilfe](docs/opcua-read.md)
- [OPC UA Write und Hilfe](docs/opcua-write.md)
- [OPC UA Server und Hilfe](docs/opcua-server.md)
- [Server-Nachweise](docs/status/OPCUA-SERVER.md)
- [Write-Nachweise](docs/status/OPCUA-WRITE.md)
- [OPC UA Analyze und Hilfe](docs/opcua-analyze.md)
- [Analyze-Nachweise](docs/status/OPCUA-ANALYZE.md)
- [Beispiele einschließlich Multi Source](docs/examples.md)
- [OPC UA Model Server](docs/opcua-model-server.md)
- [Status](docs/status/status.md)
- [Bestandsaufnahme und Übernahmematrix](docs/architecture/pdi-inventory.md)
- [Hop-Analyse und Zielarchitektur](docs/architecture/architecture.md)
- [Roadmap und Backlog](docs/roadmap/roadmap.md)
- [Entwicklung](docs/development/workflow.md)

Die Plugin-Version ist 0.1.4. Ein GitHub-Release ist separat freizugeben.

## Laufzeitprüfung unter Linux
Mit installiertem Hop 2.20.0 und Java 21:

```sh
OPCUA_TEST_ENDPOINT="opc.tcp://localhost:4840" scripts/test-hop.sh "$HOP_HOME"
```

Der Test entpackt das Plugin in einen temporären Plugin-Pfad und prüft Einzel-Read, Metadata Injection, Polling und dynamische Eingaben. Die Hop-Installation bleibt unverändert. `HOP_JAVA_HOME` kann auf Java 21 zeigen.

Der zusätzliche Trigger-Test benötigt den Wii-Simulator mit den Nodes Sequence und AccelX.

```sh
OPCUA_TEST_ENDPOINT="opc.tcp://localhost:4841/wii/" HOP_TEST_FIXTURES=read-trigger scripts/test-hop.sh "$HOP_HOME"
```

Der native Hop-Hilfebutton öffnet die jeweilige GitHub-Dokumentation. Bei gesetzter JVM-Eigenschaft `hop.opcua.help.url`, `hop.opcua.write.help.url` oder `hop.opcua.server.help.url`, `hop.opcua.analyze.help.url` erscheint zusätzlich **Eigene Hilfe**. Der Wert `offline` öffnet dort die eingebettete HTML-Hilfe.

[Hinweise zu gebündelten Bibliotheken](licenses/THIRD-PARTY.md)

- [HOP-001 Ergebnisbericht](docs/status/HOP-001.md)

## Write-Laufzeitprüfung

Der Write-Test startet einen eigenen Loopback-Server auf Port 4857 und beendet nur diesen Prozess. Python mit `asyncua` und Hop 2.20.0 werden benötigt. Bei belegtem Port bricht der Test ab.

```sh
OPCUA_TEST_PYTHON=python3 scripts/test-write-hop.sh "$HOP_HOME"
```

Beide Dialoge zeigen die Plugin-Version in der Fensterleiste an.

## Server-Laufzeitprüfung

```sh
OPCUA_TEST_PYTHON=python3 scripts/test-server-hop.sh "$HOP_HOME"
```

Der Test verwendet ausschließlich den lokalen Port 4858 und beendet nur seine eigene Hop-Pipeline. Python benötigt asyncua. Der Milo-Integrationstest kann mit `OPCUA_SERVER_INTEGRATION=true mvn verify` aktiviert werden.
