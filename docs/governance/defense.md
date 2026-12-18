# Verteidigungsregister

| Entscheidung | Invariante | Nachweis | Grenze |
|---|---|---|---|
| Core/Adapter | Core importiert kein Hop oder PDI | Paketstruktur und Review | Gemeinsames Maven-Modul |
| Metadaten | Konfiguration bleibt beim XML-Roundtrip erhalten | OpcUaReadTest | Java-Test |
| Injection | Hop-Injektor setzt konfigurierte Werte | OpcUaReadTest, Hop-Pipeline | Pipeline separat ausführen |
| Security | Keine implizite Herabstufung, Zertifikat-Pinning bei sicherem Betrieb | OpcUaConnection, PinnedCertificateValidator, CoreTest | Sichere Live-Szenarien offen |
| Packaging | Hop-Klassen werden nicht gebündelt, Bibliotheken liegen unter lib | Assembly und Hop-Pipeline | Windows separat prüfen |
