# OPC UA Write

Der Transform schreibt über Eclipse Milo einen skalaren Wert in eine OPC-UA-Variable. Der Server muss Schreibrechte für den Benutzer und den Zielknoten gewähren.

## Schreibmodus

**SINGLE** schreibt einmal pro Transform-Lauf. Ziel-NodeId als `ns=...` oder `nsu=<URI>|...` eingeben oder über Browse auswählen. Wert und Datentyp festlegen. Der Transform darf keinen Eingangs-Hopf haben.

**INPUT_FIELDS** schreibt einmal pro Eingabezeile. NodeId-, Wert- und Datentyp-Feld sind erforderlich. Das Namespace-Feld ist optional. Die Feldnamen müssen verschieden sein. Vollständige NodeIds benötigen kein separates Namespace-Feld.

Unterstützt werden Boolean, SByte, Byte, Int16, UInt16, Int32, UInt32, Int64, UInt64, Float, Double, String, DateTime, Guid und ByteString. Boolean akzeptiert true oder false. DateTime akzeptiert Java-Datumswerte und ISO-8601-Zeitstempel. ByteString benötigt ein binäres Eingabefeld. Zahlen werden auf Bereich und Ganzzahligkeit geprüft. Fließkommazahlen müssen endlich sein.

## Ergebnisse und Fehler

Die Ausgabe enthält die Eingabefelder und `opcua_write_node_id`, `opcua_write_data_type`, `opcua_write_status` und `opcua_write_success`. Im Einzelmodus werden nur die vier Ergebnisfelder ausgegeben.

Ein schlechter oder unsicherer Schreibstatus wird ausgegeben und stoppt standardmäßig den Transform. Im Eingabemodus kann „Bei schlechtem Status fortfahren“ aktiviert werden. Verbindungsfehler, ungültige Werte und Zeitüberschreitungen stoppen den Transform. Ein Write mit unklarem Ausgang wird niemals automatisch wiederholt.

## Sicherheit

Security Policy, Message Security Mode, Benutzername, Passwort beziehungsweise Hop-Variable und Serverzertifikat werden wie beim Read-Transform konfiguriert. Trust-All ist ausdrücklich für isolierte Tests vorgesehen. Schreibzugriffe müssen vor Einsatz auf Anlagen mit den zuständigen Verantwortlichen abgestimmt werden.

## Hilfe

Der native Hop-Hilfebutton öffnet die [GitHub-Seite auf dem Feature-Branch](https://github.com/kubischraumzentriert/hop-plugin/blob/feat/hop-bootstrap/docs/opcua-write.md). Mit der JVM-Eigenschaft `hop.opcua.write.help.url` erscheint zusätzlich **Eigene Hilfe** für eine andere URL oder `offline` für die eingebettete Hilfe.
