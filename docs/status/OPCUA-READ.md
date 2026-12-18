# OPC UA Read – lokaler Entwicklungsstand

Stand 18.12.2026. Version 0.1.0-SNAPSHOT bleibt unverändert. Veröffentlichung und Release sind nicht erfolgt.

## Umfang

Der Read-Transform nutzt Eclipse Milo für Verbindung und Lesen. Der SWT-Dialog bietet Browse mit Suche und Mehrfachauswahl, Vorschau, Eingabefelder für dynamische NodeIds, Polling, Batch Read, Trigger, Deadband, Statusrouting, Capture-Gap-Meldungen, Security und Reconnect. Metadaten sind injizierbar. Der Hilfebutton öffnet die GitHub-Seite auf dem Feature-Branch. Die JVM-Eigenschaft `hop.opcua.help.url` kann eine andere URL oder `offline` für die eingebettete Hilfe setzen.

## Nachweise

- Maven mit Java 21 und Hop 2.20.0: sechs Tests bestanden, einschließlich Live-Browse und Read gegen den lokalen OPC-UA-Testserver.
- XML-Roundtrip und Metadata Injection im Java-Test geprüft. Zwei lokale Hop-Pipelines bestanden mit echtem Read und injizierter Konfiguration.
- Linux-Installation aktualisiert. Der installierte Transform-JAR stimmt per SHA-256 mit dem Build überein. Das Bootstrap-Plugin liegt außerhalb des Plugin-Suchpfads als Sicherung.
- Hop speichert value_native als JSON, damit gemischte OPC-UA-Werte in Ausführungsdaten serialisiert werden können.
- Unabhängiges Codex-Review durchgeführt. Korrekturen betreffen Zertifikat-Pinning, Trigger-Reconnect, Eingabestreaming und Browser-Lifecycle.
- Gitleaks für den Arbeitsbaum ohne Befund.

## Grenzen

Linux-SWT-Dialog und Windows wurden bisher nicht manuell geprüft. Sichere Verbindungen, Zertifikatstausch, Trigger und Wiederverbindung benötigen zusätzliche Live-Szenarien mit geeigneten Servern. Die Java-Liveprüfung allein deckt diese Fälle nicht ab. Der Read-Transform ist ein lokaler Entwicklungskandidat.

## Abgleich mit PDI Read

- Verbindung, Browse mit Suche und Mehrfachauswahl, Vorschau, Namespace-URI und Index, dynamische Eingabe mit optionalem Namespace-Feld.
- Polling mit Intervall und Anzahl, Batch Read sowie Trigger-Subscription mit Deadband und gemeinsamem Snapshot. Polling und Trigger schließen sich aus.
- Dynamische Eingabe sammelt die endliche Eingabemenge vor dem Lesen. Dadurch können auch diese Nodes gemeinsam per Trigger erfasst werden.
- Security Policy und Modus, Benutzername, Passwortvariable, Zertifikat, explizites Trust-All sowie Status- und Lückenrouting.
- Die letzte Aufnahme wird vollständig ausgegeben, auch wenn sie mehrere Nodes enthält.
- Hop verwendet für value_native den JSON-Typ, damit die Ausführungsdaten serialisierbar bleiben. Die PDI- und Hop-Zeilentypen unterscheiden sich hier.

## Hop-Laufzeittests

- Linux Hop 2.20.0 mit Wii-Simulator auf Port 4841: Polling mit zwei Nodes und drei vollständigen Aufnahmen, dynamische Eingaben mit zwei Nodes und zwei Aufnahmen sowie Trigger mit drei Aufnahmen bestanden.
- Der Trigger-Test verwendet die Wii-Nodes Sequence und AccelX. Die übrigen Fixtures können mit `OPCUA_TEST_ENDPOINT` auf andere Testserver zeigen.
- Die dynamischen Eingabezeilen werden auf die tatsächliche Feldanzahl begrenzt, bevor die OPC-UA-Ausgabefelder angehängt werden.
- Linux-Plugin nach erfolgreichem Build aktualisiert und vorherige Installation gesichert. SWT-Dialog, Windows und sichere Verbindungen bleiben separat zu prüfen.
