# OPC UA Server Nachweise

Der Hop-Transform veröffentlicht typisierte Variablen, verarbeitet Eingabezeilen und bleibt bis zum Pipeline-Stopp aktiv. Konfiguration, Quellzuordnung und optionale Frische-Diagnose sind in der [Anleitung](../opcua-server.md) beschrieben.

## Prüfungen

- Maven-Tests prüfen XML-Roundtrip, Metadaten-Injection, doppelte NodeIds, unvollständige Quellzuordnung und fehlende Sicherheitsdaten.
- Der opt-in Milo-Integrationstest bestand für Browse, Startwert, Aktualisierung und Diagnose mit einem separaten Client über Loopback.
- Die Linux-Hop-Engine-Prüfung mit `scripts/test-server-hop.sh` bestand. Ein separater asyncua-Client las beide veröffentlichten Werte zurück.
- Dialoge und Browserstart sind für manuelle GUI-Prüfung vorgesehen. Windows ist separat zu prüfen.

Sichere Endpoints erfordern zusätzliche Zertifikats- und Client-Nachweise für die jeweilige Produktionsumgebung.
