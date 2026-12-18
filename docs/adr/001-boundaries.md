# ADR 001: Hop-Adapter und OPC-UA-Core
Status: Entwurf zur Freigabe

Der Core soll unabhängig von ETL-Plattformen bleiben. Hop verwaltet Metadaten, Zeilen und Lifecycle. M1 startet mit einem Modul, M2 trennt den ersten echten Protokollcode in ein Core-Modul. Keine PDI-Abhängigkeit. Milo 0.6.16 bleibt zunächst die Referenz; ein Upgrade wird separat bewertet. Diese Entscheidung reduziert gleichzeitige Änderungen an Protokoll und Plattform.
