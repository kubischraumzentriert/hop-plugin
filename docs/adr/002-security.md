# ADR 002: Umgang mit Zugangsdaten
Status: Entwurf zur Freigabe

Keine Klartext-Secrets in serialisierten Transform-Metadaten, Beispielen oder Logs. Vor dem ersten Verbindungs-Transform werden native Hop-Secret-Mechanismen und externe Referenzen auf Speicherung und Auflösung geprüft. Trust-All bleibt explizit und standardmäßig aus. Zertifikatsprüfung und sichere Endpoint-Auswahl müssen durch Integrationstests belegt werden.
