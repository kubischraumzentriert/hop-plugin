# Zielarchitektur
Hop-Transform-Metadaten beschreiben Konfiguration und Injection-Schlüssel. Der Runtime-Adapter löst Variablen auf, validiert Eingaben und übersetzt später Milo-Ergebnisse in Hop-Zeilen. Die UI bearbeitet dieselben Metadaten. Das Paket core übernimmt Sessions, Security, Reconnect und Protokollkonvertierung ohne Hop- oder PDI-Imports. Browsing und Vorschau verwenden den Core aus dem SWT-Dialog.

M1 enthält ein Maven-Modul mit Transform, Metadaten, Datenzustand und Dialog. Der Core bleibt im selben Maven-Modul und ist als separates Java-Paket abgegrenzt. So bleibt die Grenze überprüfbar, ohne ein leeres Modul zu pflegen. Hop-Abhängigkeiten sind provided und werden nicht ausgeliefert. Jandex ermöglicht die Erkennung externer Transform-Annotationen.

## Plattform
Die [Downloadseite](https://hop.apache.org/download/) nennt 2.20.0 und Java 21. Die Release-Artefakte `org.apache.hop:hop-core`, `hop-engine` und `hop-ui` werden aus Maven Central aufgelöst. Die lokale Distribution meldet 2.20.0. Der geprüfte Quellcode stammt vom Tag 2.20.0-rc1, Commit f7b464dbf123de6832f79dc0e53a0673066c9d51. Die API wird zusätzlich gegen die veröffentlichten 2.20.0-JARs kompiliert.

- Transform-Lifecycle und Zeilen laufen über BaseTransform und BaseTransformMeta.
- @Transform registriert den Transform. BaseTransformMeta findet den gleichnamigen Dialog.
- @HopMetadataProperty bindet XML-Schlüssel und Injection-Schlüssel. Variablen werden zur Laufzeit mit resolve aufgelöst.
- Metadata Provider verwaltet Hop-Metadaten. Für zukünftige Verbindungsdefinitionen zunächst native Metadata-Plugins prüfen.
- Hop-Row-Metadaten und native Fehlerausgänge sind die Adaptergrenze. Fehlerbehandlung und Engine-spezifische Fähigkeiten werden mit jedem Transform geprüft.
- SWT-Dialoge verwenden BaseTransformDialog. Die native Engine ist das erste Ziel. Andere Engines sind ungeprüft.
- JAR-Index und separater Plugin-Ordner begrenzen die Classloader-Kopplung. Logging und Hop-Klassen liefert die Laufzeit.

## Konfiguration und Sicherheit
Endpoint und NodeId sind injizierbare Strings. Pipeline-Variablen werden erst bei Ausführung aufgelöst. Zeilendynamische NodeIds werden zur Laufzeit aus Eingabezeilen gelesen. Secrets werden künftig über Referenzen oder Hops geeignete geschützte Metadaten verwaltet. Keine Klartextpasswörter in XML oder Logs. Keine automatische Security-Herabstufung und kein implizites Trust-All. Permanente Authentifizierungsfehler beenden Wiederholungen.

## Quellen
- [Hop Plugin-Entwicklung](https://hop.apache.org/dev-manual/2.20.0/plugin-types/pipeline-workflow.html)
- [Metadata Injection](https://hop.apache.org/dev-manual/2.20.0/metadata-injection.html)
- [Quellstand](https://github.com/apache/hop/tree/f7b464dbf123de6832f79dc0e53a0673066c9d51)
- [Pipeline-Tests](https://hop.apache.org/manual/2.20.0/pipeline/pipeline-unit-testing.html)

## Weitere Plattformbefunde
Hop stellt Plugin-Typen für Transforms, Workflow-Aktionen und Metadata bereit. Für M1 genügt ein Transform. Die Registrierung erfolgt über den Jandex-Index des JARs. Die Laufzeit lädt Plugin-JARs aus den konfigurierten Plugin-Basisordnern.

Hop unterscheidet Variablenauflösung, Metadateninjektion vor der Ausführung und Zeileneingaben während der Ausführung. Der Bootstrap demonstriert die ersten beiden Ebenen. Die lokale Engine wird separat von GUI und anderen Engines geprüft. Für Fehlerausgänge sind Hops native Transform-Fehlerbehandlung und strukturierte Statusfelder vorzusehen. Ein fehlgeschlagener Schreibvorgang darf bei unklarem Ausgang nicht automatisch wiederholt werden.

Hop unterstützt die Kennzeichnung von Passwort-Eigenschaften über die Metadatenannotation. Diese Kennzeichnung allein ist kein Nachweis für sichere Speicherung. Vor Implementierung von Security sind Verschlüsselung, Schlüsselverwaltung, externe Secret-Referenzen und Log-Maskierung gesondert zu prüfen. Native Hop-Connection-Metadaten und deren Provider sind für spätere wiederverwendbare Verbindungsdefinitionen zu bewerten.

Milo 0.6.16 ist die PDI-Referenz. M2 prüft Java-21-Kompatibilität und die tatsächliche Netty-/SLF4J-Interaktion mit Hop. Ein Milo-Upgrade bleibt ein separater Entscheidungspunkt. Die Hop-Distribution enthält eigene Netty- und Logging-Bibliotheken. Ein konfliktfreier Konfigurations-Transform belegt noch keine Milo-Kompatibilität.
