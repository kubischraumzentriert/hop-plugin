# Projektstatus

Stand 18.12.2026. Entwicklungskandidat 0.1.0-SNAPSHOT auf dem Feature-Branch. Der aktuelle Umfang ist OPC UA Read.

## Nachweise

| Prüfung | Stand |
|---|---|
| Maven, Java 21, Hop 2.20.0 | Build erfolgreich, fünf Unit-Tests bestanden; optionaler LiveClientTest separat ausführbar |
| Linux Hop Engine | Einzel-Read, Metadata Injection, Polling, dynamische Eingaben und Trigger mit lokalem OPC-UA-Server geprüft |
| XML und Injection | Java-Roundtrip und Hop-Injektor geprüft |
| Sicherheit | Zertifikat-Pinning und explizites Trust-All implementiert, sichere Live-Szenarien offen |
| GUI und Windows | Manuelle GUI-Prüfung sowie Windows-Nachweise offen |
| CI | Workflow vorbereitet, Ergebnis nach Push prüfen |
| Gitleaks | Vor Commit und Push erneut Historie und Arbeitsbaum prüfen |

Details stehen im [Read-Nachweis](OPCUA-READ.md). Der [HOP-001-Bericht](HOP-001.md) dokumentiert den historischen M0/M1-Stand.

## Grenzen

Write, Analyze, Server und Model Server stehen in der [Roadmap](../roadmap/roadmap.md). Der Read-Transform ist ein Entwicklungskandidat. Ein Release ist nicht freigegeben. Die Versionsnummer bleibt 0.1.0-SNAPSHOT.
