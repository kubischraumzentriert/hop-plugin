# Arbeitsregeln
Zu Beginn README, Status, Roadmap und bei Bedarf die betroffenen ADRs lesen. Änderungen an bestehenden Dateien im Kontext prüfen. Fremde Änderungen erhalten.

- Hop 2.20.0 und Java 21 bilden die geprüfte Zielbasis. Versionsänderungen vorher mit dem Auftraggeber besprechen.
- Core bleibt frei von Hop-Abhängigkeiten. Hop-Metadaten und GUI liegen im Adapter.
- Metadata Injection, Serialisierung, Fehlerpfade und Ressourcenverantwortung bei jedem Transform prüfen.
- Tests ausführen und tatsächliche Nachweise im Status dokumentieren. Plattformen getrennt bewerten.
- Keine Secrets, privaten Schlüssel, produktiven Modelle, lokalen Pfade oder privaten Referenzinhalte veröffentlichen.
- Vor Commit und Push Gitleaks für Historie und Arbeitsbaum ausführen.
- Feature-Branches verwenden. Commit, Push, PR, Merge und Release nur nach ausdrücklichem Auftrag.
- Unabhängige Reviews bei hohen Risiken vor Merge einplanen. Keine kostenpflichtigen Agentenaufrufe ohne Freigabe.
