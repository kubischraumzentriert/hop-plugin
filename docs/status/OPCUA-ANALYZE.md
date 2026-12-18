# OPC UA Analyze Nachweise

Version 0.1.3 ergänzt Inventory und Activity als Hop-Quelltransform. Die Konfiguration und Grenzen stehen in der [Anleitung](../opcua-analyze.md). Die [Beispiele](../examples.md) enthalten eine Zwei-Quellen-Pipeline.

## Prüfungen

- Maven verify bestand mit 20 ausgeführten Tests und zwei übersprungenen opt-in Live-Tests.
- Unit-Tests prüfen Metadaten-Roundtrip, Injection, Ausgabeschema, Statusklassifikation, Aktivitätsmetriken und native Hilfeadressen.
- `scripts/test-examples-hop.sh` bestand für Multi Source, Inventory, Activity und den Limit-Fall mit zwei isolierten OPC-UA-Quellen und unabhängigem Readback.
- Der Anwender hat die Funktion des Variablen-Lesetests im Analyze-Dialog bestätigt. Weitere manuelle SWT-Prüfungen und Windows-Nachweise stehen aus.
