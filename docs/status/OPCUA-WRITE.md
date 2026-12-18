# OPC UA Write – Nachweise

Stand 18.12.2026. Entwicklungskandidat 0.1.2.

## Umfang

Der Hop-Transform bildet den PDI-Write-Step mit Einzelknotenmodus und Eingabezeilenmodus ab. Er unterstützt Browse eines Zielknotens, optionale Namespace-Felder, explizite Datentypen, Statusausgabe und optionales Fortfahren nach schlechtem Status. Security, Passwortvariable und Zertifikatsprüfung verwenden die gemeinsame Verbindung. Ein Schreibaufruf mit unklarem Ausgang wird nicht wiederholt.

## Prüfungen

- Maven-Build mit Java 21, Konvertertests für Typen und Grenzwerte sowie XML-Roundtrip, Injection und Ausgabeschema.
- Linux Hop 2.20.0 gegen einen eigens gestarteten Loopback-Server. Einzelmodus schreibt 42, Eingabemodus überspringt einen abgelehnten Schreibstatus und schreibt 43 und 44. Der Zielwert wird separat vom Server gelesen.
- Der Test für Abbruch nach schlechtem Status prüft, dass spätere Zeilen nicht geschrieben werden.

## Grenzen

Sichere Live-Verbindungen, Windows und die manuelle SWT-Prüfung stehen aus. Die Tests schreiben ausschließlich auf den isolierten Testserver. Produktionsserver sind vor Einsatz separat zu qualifizieren.
