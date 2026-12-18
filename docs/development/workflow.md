# Entwicklung und Veröffentlichung
Technische Arbeit erfolgt auf einem Feature-Branch. Vor Änderungen den Git-Status prüfen. Tests und Status an den tatsächlichen Umfang binden. Vor Commit und Push Gitleaks mit redigierter Ausgabe über Historie und Arbeitsbaum ausführen. Veröffentlichte Dateien vollständig auf lokale Pfade, Rechte und vertrauliche Daten prüfen.

```sh
mvn verify
gitleaks git . --redact=100
gitleaks dir . --redact=100
```

PRs nennen Zweck, Scope, Architekturbezug, Sicherheitsauswirkung, Plattformen, ausgeführte Prüfungen und offene Nachweise. Hohe Risiken wie Security, Reconnect und Nebenwirkungen erfordern vor Merge einen unabhängigen Review. Selbstprüfung gilt nicht als unabhängiger Review. Kostenpflichtige externe Reviews und Datenübermittlung bedürfen einer eigenen Freigabe.

Der optionale externe Agent Orchestrator ist keine Projektabhängigkeit. Vor Einsatz Version, CLI und Freigabe prüfen. Ein Review benötigt einen eingefrorenen Kandidaten mit Basis-Commit und SHA-256-Manifest. Delta-Reviews binden den unmittelbaren Vorgänger. Keine privaten Inhalte oder lokalen Toolkonfigurationen in dieses öffentliche Repository übernehmen.

## Begrenzter Reviewauftrag
Für den M0/M1-Kandidaten die Basis-Commit-ID und ein SHA-256-Manifest aller vorgesehenen Dateien einfrieren. Ein unabhängiger Reviewer prüft Core-/Adapter-Grenze, Injection und Roundtrip, Secret- und Veröffentlichungsgrenzen sowie Packaging und Nachweisbehauptungen. Der Aufwand wird auf einen Architekturreview mit anschließendem gezieltem Delta bei Befunden begrenzt. Kein kostenpflichtiger Lauf ohne Freigabe. Ein lokaler Orchestrator-Stand wurde für diesen Auftrag nicht eingerichtet. Ein Remote-README beschreibt Preflight und evidenzgebundene Reviews. CLI-Fähigkeiten und Version müssen vor einem Einsatz lokal geprüft werden.
