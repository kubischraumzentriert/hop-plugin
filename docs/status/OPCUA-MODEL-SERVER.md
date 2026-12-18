# OPC UA Model Server 0.1.4

| Prüfung | Stand |
|---|---|
| Metadaten, XML-Roundtrip, Injection | Lokal mit JUnit geprüft |
| NodeSet2 und Zuordnungsvalidierung | Lokal mit JUnit geprüft |
| Milo-Integration | Linux mit unabhängigem Milo-Client geprüft, initialer Bad-Status, getrennte Quellen und Good-Updates |
| Hop-Pipeline | Linux Hop 2.20.0 mit zwei Loopback-Quellen und unabhängigem asyncua-Readback aller drei Ziele erfolgreich |
| JavaScript-Beispiel | Linux Hop 2.20.0 mit zwei laufenden Quellen, typisierten Feldern und unabhängigem Readback aller drei Ziele erfolgreich |
| Read-Import | Gegen lokale Casting-Testquelle mit zwei NodeIds geprüft |
| Source-ID-Erkennung | Hop-Constant-Metadaten und XML-Auswertung lokal geprüft |
| Hop GUI, Windows | GUI-Auswahl nicht unabhängig automatisiert geprüft. Windows offen |

Die lokale Integration ist mit `OPCUA_SERVER_INTEGRATION=true mvn verify` aktivierbar. Der Test bindet einen freien Loopback-Port. Die [Anleitung](../opcua-model-server.md) beschreibt den separaten Pipeline-Test.

Das JavaScript-Beispiel wurde auf einem separaten Modellport geprüft. Die bestehenden Quellserver wurden dabei nicht beendet.
