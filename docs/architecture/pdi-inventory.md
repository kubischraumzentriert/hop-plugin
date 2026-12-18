# PDI-Bestandsaufnahme und Übernahmematrix

Referenz ist öffentliches PDI-main bei `f55cddafb882da904b0108e36e5a597e966c2283`. Die Pfade beziehen sich auf dieses Repository. Die Einstufung beschreibt die Übernahmestrategie. Den aktuellen Read- und Write-Stand dokumentieren die [Read-Nachweise](../status/OPCUA-READ.md) und [Write-Nachweise](../status/OPCUA-WRITE.md).

Java liegt unter `opc-ua-plugin/src/main/java/io/github/kubischraumzentriert/pdi/opcua/`. Tests liegen im gleichnamigen Test-Paket unter `src/test/java`, KTR- und CSV-Fixtures unter `src/test/resources/pdi`. Die folgenden Prüfnamen bezeichnen Referenztests und spätere Zielprüfungen.

| Funktion und Referenz | Kategorie | Ziel | Risiko und Prüfung | Meilenstein und Grund |
|---|---|---|---|---|
| Read: OpcUaReadStep, OpcUaReadMeta | REIMPLEMENT | Hop-Adapter | Lifecycle und native Zeilen; OpcUaReadMetaTest, OpcUaOutputSchemaTest | M2 – Hop-API und Feldschema |
| Polling, Capture und dynamische NodeIds: OpcUaInputRow, OpcUaReadDiagnostics | ADAPT | Core und Adapter | Lücken und Capture-Gruppen; OpcUaInputRowTest, OpcUaReadDiagnosticsTest, dynamic-input KTR | M2/M3 – keine atomare Anlagenaufnahme |
| Trigger: OpcUaTriggerReader, TriggerEventBuffer, TriggerSnapshot | ADAPT | Core | Subscription-Reihenfolge und Verlust; TriggerSnapshotTest, TriggerEventBufferTest, TriggerReaderIntegrationTest | M3 – Lifecycle isolieren |
| Reconnect: OpcUaReconnectPolicy | ADAPT | Core | Dauerfehler und Wiederanlauf; OpcUaReconnectPolicyTest, reconnect-gap KTR | M3 – keine endlosen Auth-Retries |
| NodeId und Namespace: NodeIdSpec | REUSE | Core | URI gegenüber Index; NodeIdSpecTest | M2 – weitgehend plattformunabhängig, Herkunft prüfen |
| Verbindung und Security: OpcUaConnection | ADAPT | Core | Endpoint-Auswahl, Zertifikate, Maskierung; OpcUaEndpointSelectionTest, OpcUaConnectionDiagnosticsTest | M2 – Milo beibehalten, Trust neu anbinden |
| Browse und Preview: OpcUaBrowseDialog, OpcUaBrowseNames, OpcUaPreviewDialog | REIMPLEMENT | Hop-UI und Core | Namespace und Leserechte; Read-Pipeline und GUI prüfen | M2 – SWT/Hop-Dialoge |
| Werte: OpcUaValueMapper, OpcUaOutputSchema | ADAPT | Core und Adapter | Locale, Status und Zeitstempel; OpcUaValueMapperTest, OpcUaWideReadFixtureTest | M2 – Hop ValueMeta |
| Write: OpcUaWriteStep, OpcUaWriteMeta, OpcUaWriteValueConverter | ADAPT | Core und Hop-Adapter | Unklarer Schreibausgang darf nicht wiederholt werden; OpcUaWriteMetaTest, OpcUaWriteValueConverterTest, write KTR | M4 – Seiteneffekte |
| Analyze Inventory: OpcUaAnalyzeInventory | ADAPT | Core | Tiefe, Zeit und Knotengrenzen; OpcUaAnalyzeTest, analyze-inventory KTR | M4 – Browsing im Core umgesetzt |
| Analyze Activity: OpcUaActivityMetrics, OpcUaAnalyzeStep | ADAPT | Core und Adapter | UNREADABLE, unzureichende Proben, unverändert; OpcUaAnalyzeTest | M4 – Ergebnisse als Hop-Zeilen umgesetzt |
| Server: OpcUaServerRuntime, OpcUaServerAddressSpace, OpcUaPublishedVariable | ADAPT | Core | Server-Start/Stop und Variablentypen; OpcUaServerRuntimeIntegrationTest | M5 – Milo-Lifecycle im Hop-Server umgesetzt |
| Server-Import und Typen: OpcUaServerVariableImporter, OpcUaServerValueConverter | ADAPT | Core und Adapter | Typfehler und leere Werte; OpcUaServerVariableImporterTest, OpcUaServerValueConverterTest | M5 – Hop-Typkonvertierung und Feld-/Read-Import umgesetzt |
| Mehrquellen und Frische: OpcUaSourceDiagnostic, OpcUaSourceFreshness | REUSE | Core | Timer/Eingangs-Race; OpcUaSourceFreshnessTest, OpcUaSourceDiagnosticTest | M5 – Synchronisierung pro Quelle übernommen |
| Model Server: OpcUaModelServerStep, OpcUaModelBinding | ADAPT | Core und Adapter | Mehrquellenbindung und unbekannte Ziele; OpcUaModelServerRuntimeIntegrationTest | M6 – Zeilen und Lifecycle an Hop |
| NodeSet: OpcUaModelNodeSet, OpcUaDiFunctionalGroupNamespace, OpcUaMachineryTypesNamespace | ADAPT | Core | XML-Sicherheit, Typen und Referenzen; OpcUaModelNodeSetTest | M6 – Modellrechte und unterstützten Teilumfang prüfen |
| Metadaten: alle *Meta und PdiXmlBoolean | REIMPLEMENT | Hop-Adapter | XML-Roundtrip und Injection; OpcUaReadTest und spätere Transform-Tests | M1–M7 – native Hop-Annotationen |
| Dialoge: alle *Dialog, OpcUaTableSelectionSnapshot, OpcUaStepHelp | REIMPLEMENT | Hop-UI | Auswahl, Speichern, Hilfe; OpcUaTableSelectionSnapshotTest, OpcUaStepHelpTest und GUI | M2–M6 – Hop-Dialogbasis |
| Quellvorschläge: OpcUaSourceNodeSuggestions | ADAPT | Hop-UI | Vorgängergraph und dynamische Werte; OpcUaSourceNodeSuggestionsTest | M6 – Hop-Transformgraph |
| Secrets und Diagnose: OpcUaConnection, local-setup.md | REPLACE | Hop-Adapter und Core | Native Secret-Funktion prüfen; keine Klartextmetadaten, ConnectionDiagnosticsTest | M2 – Hop-Speicherung prüfen |
| PDI-KTR-Fixtures und Pan-Runner | REIMPLEMENT | Integrationstests | Ergebnisvergleich mit HPL und hop-run; read/write, trigger, multi-source, model-server | M2–M7 – native Pipelines |
| Simulator opc-ua-server/src und tests/support | DEFER | Simulator/Testinfrastruktur | Python-Tests, getrennte Ports, Security und Lizenzprüfung | M2 – vorhandene öffentliche Simulatorlogik prüfen |
| Build scripts/build.sh, build.ps1, install-local; assembly | REIMPLEMENT | Packaging | Plugin-Index und keine Hop-JARs; JAR-Inhalt und Hop-Laufzeit | M1 – Hop-Erkennung |
| PDI SWT, Kettle-Metastore und RowMeta | DROP | keines | Keine PDI-Laufzeitabhängigkeit; Dependency Tree prüfen | M1 – Hop stellt eigene APIs |
| CI, Lizenztexte und Release-Regeln | ADAPT | Governance | Gitleaks, Lizenzinventar, CI; keine fremden Notices pauschal übernehmen | M1/M8 – neue Paketabhängigkeiten |
| Planung OData, Modbus und Gateway | DEFER | Backlog | Native Hop-Funktionen zuerst prüfen | M9+ – separate Aufträge |

## Ergänzende Quellen
- `AGENTS.md`, `README.md`, `opc-ua-plugin/README.md`, `pom.xml`, Status und Changelog beschreiben Build und geprüften Stand.
- ADR 001–010 behandeln Plattformpaketierung, Simulator, Zertifikate, Legacy-Policy, dynamische NodeIds, Sammellesen, Write, Server, Qualitätsrouting und Modellhierarchie.
- `docs/governance/` und `docs/adr/` halten Lizenz- und Evidenzgrenzen fest. `planning/` enthält weitere Schnittstellenideen.
- Bekannte Fehlerklassen sind Reconnect mit Datenlücken, veraltete Frische-Veröffentlichung, unklare Write-Ergebnisse, localeabhängige Dezimalzahlen, falsche Namespace-Indizes, XML-Boolean-Serialisierung und unvollständige Browse-Ergebnisse.
- Modellressourcen und Companion-NodeSets werden erst nach Prüfung der jeweiligen Lizenz und Herkunft übernommen. Es gibt keine pauschale Companion-Konformitätszusage.
