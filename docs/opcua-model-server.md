# OPC UA Model Server

Der Transform veröffentlicht eine lokale NodeSet2-Instanz über Eclipse Milo. Er ordnet eingehende Zeilen anhand von Source ID und Source NodeId jeweils genau einer Modellvariablen zu. Die Pipeline bleibt nach Eingabeende bis zum Stoppen aktiv.

## Einstellungen

- Bind-Adresse, veröffentlichter Host, Port und Endpoint-Pfad bestimmen den Server.
- **NodeSet2-Datei** akzeptiert einen lokalen Dateipfad oder eine `classpath:`-Ressource. Standard ist das gebündelte synthetische Modell.
- **Quell-ID-Feld** und **Quell-NodeId-Feld** benennen die Eingabespalten für das Routing.
- Unter **Zuordnungen** werden Source ID, Source NodeId, Eingabefeld, Ziel-Namespace-URI und typisierte Ziel-NodeId eingetragen. Source ID in der Zuordnungszeile eingeben und auf **Source NodeId** klicken. Der Baum zeigt die konfigurierten Knoten der Reads, deren vorgelagerte oder nachgelagerte Constant-Schritte die Source ID liefern. Es wird genau ein Knoten übernommen. Der Dialog erlaubt auch Freitext. Bei dynamisch berechneten Source IDs kann die Zuordnung nicht automatisch ermittelt werden. In diesem Fall die NodeId über **Freitext bearbeiten** setzen. Die Zielauswahl aus dem Modell unterstützt weiterhin Mehrfachauswahl.
- Die Sicherheitsseite konfiguriert Policy, Mode, Zugangsdaten und optional das Sicherheitsverzeichnis. Für produktive Umgebungen Zertifikate und Vertrauenslisten prüfen. `None` ist im Beispiel auf Loopback beschränkt.

Jede Quellkombination und jedes Ziel darf nur einmal vorkommen. Unbekannte Quellkombinationen führen zum Fehler. Null-Eingaben lassen den bisherigen Wert unverändert. Live-Ziele beginnen mit `Bad_WaitingForInitialData` und wechseln nach dem ersten Wert zu Good. Statische Modellwerte können nicht gebunden werden. Werte werden anhand des Zieltyps konvertiert.

## Modellumfang

Der Offline-Importer unterstützt UAObject und skalare UAVariable mit String, Boolean, Float, Double, Int32, UInt32 und statischem LocalizedText. Die Modell-URI des V1-Formats ist `urn:kubischraumzentriert:pdi:model-server:synthetic-v1`. Das Beispiel enthält die Arbeitsplätze 1.035 und 1.040. Die Machinery- und DI-Identifikationstypen werden als benötigte Teilmenge bereitgestellt. Eine vollständige Machinery-Konformität wird nicht beansprucht.

Die lokalen OPC-Foundation-NodeSets sind auf Core 1.05.07, DI 1.04.0, IA 1.01.4 und Machinery 1.04.2 festgelegt. Ihre ursprünglichen Lizenzhinweise bleiben erhalten. Quelle ist das [OPC Foundation NodeSet Repository](https://github.com/OPCFoundation/UA-Nodeset). Der Import deaktiviert DTDs und externe Entitäten und lädt keine Abhängigkeiten aus dem Netz. Die SHA-256-Prüfsummen stehen im [PDI-Modellbericht](https://github.com/kubischraumzentriert/pdi-plugin/blob/main/opc-ua-plugin/docs/model-server-v1.md).

## Multi Source Read

[Pipeline öffnen](../examples/opcua/model-server-multi-source-read.hpl). Zwei unabhängige Read-Transforms ergänzen jeweils eine feste Source ID. Der Server verwendet den Reader-Wert und konvertiert ihn zum Typ des zugeordneten Ziels.

| Quelle | NodeId | Ziel |
|---|---|---|
| filling-1035 | F1035_BKT_TRSP_NR | Workplace.1.035/BucketTransport/bucket_transport_id |
| casting-1040 | C1040_K01_MAT_KG | Workplace.1.040/CastingVessel/process_snapshot/amount_of_material/value |
| casting-1040 | C1040_SHOT_P1_FILL_MM | Workplace.1.040/CastingVessel/CurrentShot/MeasurementPosition1/fill_level |

Für den lokalen Test Python mit asyncua, Java 21 und Hop 2.20.0 verwenden.

```sh
OPCUA_TEST_PYTHON=python3 scripts/test-model-server-hop.sh "$HOP_HOME"
```

Der Test prüft die Ports 4859, 4860 und 4861 und startet nur eigene Prozesse. Für eine interaktive Prüfung in zwei Terminals `python3 scripts/test-support/model-source.py casting` und `python3 scripts/test-support/model-source.py filling` starten. Danach die Pipeline in Hop ausführen und unter `opc.tcp://127.0.0.1:4861/model/` browsen. Die Werte sind synthetisch. Für andere Quellen die Read-Endpoints und Zuordnungen anpassen.

Die Source NodeId muss der vom Read ausgegebenen NodeId entsprechen.

## Multi Source Read mit JavaScript

[Pipeline mit JavaScript](../examples/opcua/model-server-multi-source-read-script.hpl) entspricht dem Routing des PDI-Beispiels. Der Hop-Transform **Map source signal** prüft die Kombination aus `source_id` und `node_id` und befüllt entweder `value_string` oder `value_number`. Der Model Server verwendet je Bindung das passende Eingabefeld. Unbekannte Signale und ungültige Zahlen führen zu einem Fehler.

Für die interaktive Ausführung die beiden Testquellen wie oben starten und die neue Pipeline in Hop öffnen. Der separate Laufzeittest `scripts/test-model-script-hop.sh` benötigt die bereits laufenden Quellen auf 4859 und 4860 und verwendet Port 4862 für seinen eigenen Model Server. Er beendet nur seine eigene Pipeline.
