# Apache Hop OPC UA
Eigenständiges Plugin für industrielle Datenintegration mit Apache Hop. Der OPC UA Read-Transform verbindet sich über Eclipse Milo mit einem Server. Er unterstützt Node-Browsing, Vorschau, dynamische Eingaben, Polling, Trigger, Sicherheitskonfiguration und Wiederverbindung.

## Bauen
JDK 21 und Maven 3 verwenden.

```sh
mvn verify
```

Das JAR unter `target/` enthält den Hop-Annotationsindex. Für die lokale Installation die Skripte unter `scripts/` mit dem Verzeichnis der Hop-Installation aufrufen. Hop vorher schließen. Die Skripte verweigern das Überschreiben vorhandener Installationen.

## Orientierung
- [Read-Nachweise](docs/status/OPCUA-READ.md)
- [OPC UA Read und Hilfe](docs/opcua-read.md)
- [Status](docs/status/status.md)
- [Bestandsaufnahme und Übernahmematrix](docs/architecture/pdi-inventory.md)
- [Hop-Analyse und Zielarchitektur](docs/architecture/architecture.md)
- [Roadmap und Backlog](docs/roadmap/roadmap.md)
- [Entwicklung](docs/development/workflow.md)

Die Version 0.1.0-SNAPSHOT ist der vorgeschlagene initiale Entwicklungsstand. Eine Release-Freigabe steht aus.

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

Die Hilfe öffnet die GitHub-Seite des Feature-Branches. Nach einem Merge kann die JVM-Eigenschaft `hop.opcua.help.url` auf die Seite im Zielbranch gesetzt werden. Der Wert `offline` öffnet die eingebettete HTML-Hilfe.

[Hinweise zu gebündelten Bibliotheken](licenses/THIRD-PARTY.md)

- [HOP-001 Ergebnisbericht](docs/status/HOP-001.md)
