# Projektstatus

Stand 18.12.2026. Entwicklungskandidat 0.1.4 auf dem Feature-Branch. Der Umfang umfasst OPC UA Read, Write, Server und Analyze.

| Prüfung | Stand |
|---|---|
| Maven, Java 21, Hop 2.20.0 | Build und Unit-Tests über Maven |
| Linux Hop Engine | Read, Injection, Polling, dynamische Eingaben und Trigger geprüft |
| Write | Einzel- und Eingabezeilen-Schreibtests gegen separaten Loopback-Server |
| Server | Milo-Browse, Aktualisierung und Diagnose im lokalen Integrationstest |
| Analyze | Inventory und Activity lokal implementiert, Nachweise separat |
| XML und Injection | Roundtrip und Hop-Injektor geprüft |
| Sicherheit | Sichere Endpoints implementiert, Produktionsnachweise offen |
| GUI und Windows | Anwender bestätigt Server und Analyze-Variablen-Lesetest. Weitere GUI- und Windows-Nachweise offen |
| CI | Workflow vorbereitet, Ergebnis nach Push prüfen |
| Gitleaks | Vor Commit und Push Historie und Arbeitsbaum prüfen |

Details stehen im [Read-Nachweis](OPCUA-READ.md), [Write-Nachweis](OPCUA-WRITE.md) und [Server-Nachweis](OPCUA-SERVER.md). Der [HOP-001-Bericht](HOP-001.md) dokumentiert den historischen M0/M1-Stand.

Der Model Server ist lokal implementiert. Linux-Nachweise und offene Plattformprüfungen stehen im [Model-Server-Status](OPCUA-MODEL-SERVER.md). Ein Release ist nicht freigegeben.

Die Help-URLs werden über die Hop-Transform-Annotation registriert und per Regressionstest geprüft.

[Analyze-Nachweise](OPCUA-ANALYZE.md) und [Beispiele](../examples.md).
