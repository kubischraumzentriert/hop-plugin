# OPC UA Server

Der Transform veröffentlicht konfigurierte Variablen über einen eingebetteten Eclipse-Milo-Server. Er bleibt nach Ende der Eingabe aktiv, bis die Pipeline gestoppt wird. Eingabezeilen werden unverändert weitergegeben. Ohne Vorgänger werden die Startwerte veröffentlicht.

## Endpoint und Variablen

Im Reiter **Endpoint** Bind-Adresse, veröffentlichten Host, Port, Pfad und Namespace-URI setzen. Standard ist `opc.tcp://127.0.0.1:4844/hop/` mit `urn:apache:hop:opcua:server`. Die Variablen liegen unter **Objects / Hop** und sind für Clients lesbar. Die NodeId in der Tabelle ist der String-Identifier innerhalb dieses Namespace.

Im Reiter **Variablen** Zellen doppelt anklicken. Jede Zeile enthält NodeId, BrowseName, Datentyp, optionales Eingabefeld und Startwert. Unterstützt werden Boolean, SByte, Byte, Int16, UInt16, Int32, UInt32, Int64, UInt64, Float, Double, String, DateTime, Guid und ByteString. ByteString-Startwerte werden als Base64 angegeben. Leere Startwerte erhalten den typgerechten Standardwert. Null-Eingaben lassen den bisherigen Wert unverändert.

**Vorgängerfelder importieren** erstellt Vorschläge aus dem Feldschema. **OPC UA Read importieren** liest die Typen eines vorgelagerten Read-Transforms mit fester NodeId-Liste vom Quellserver. Die Übernahme verwendet `value_native` und benötigt für die Zuordnung das eingehende Feld `node_id`. Bei dynamischen Read-Transforms heißen diese Felder `opcua_value_native` und `opcua_node_id` und müssen entsprechend eingetragen werden. Die Importfunktion ersetzt die Tabelle nach Bestätigung.

## Mehrere Quellen

Ohne Quell-NodeId-Feld aktualisiert jede Zeile alle zugeordneten Eingabefelder. Mit Quell-NodeId-Feld wird anhand der Source NodeId genau eine Variable ausgewählt. Ein zusätzliches Quell-ID-Feld ermöglicht die Zuordnung über das Paar aus Source ID und Source NodeId. Die Werte müssen den eingehenden Read-Feldern entsprechen. Doppelte Zuordnungen und unbekannte Quellen führen zum Fehler.

Optional im Reiter **Diagnose** Quellen und maximales Alter in Millisekunden eintragen. Unter **Objects / Diagnose / <Source ID>** erscheinen LastInputAt, SourceState und Freshness. Maximalalter 0 ergibt UNMONITORED, ansonsten UNKNOWN vor dem ersten Wert und FRESH oder STALE danach. Das optionale Quellstatus-Feld akzeptiert CONNECTED, DISCONNECTED und UNKNOWN. Zustandszeilen dürfen eine leere Source NodeId enthalten.

## Sicherheit

None erlaubt unverschlüsselten Zugriff und ist für lokale Tests vorgesehen. Benutzername/Passwort ohne Transportverschlüsselung muss ausdrücklich aktiviert werden und kann im Netzwerk mitgelesen werden. Für sichere Endpoints eine unterstützte Policy und Sign oder SignAndEncrypt sowie Benutzername und Passwort konfigurieren. Ein Passwort kann aus einer Hop-Variable stammen.

Bei sicherem Betrieb erzeugt der Server bei Bedarf eine persistente Identität im konfigurierten Sicherheitsverzeichnis, standardmäßig unter `~/.hop/opcua-server`. Zertifikat und privater Schlüssel müssen zusammen aufbewahrt werden. Vertrauenswürdige Client-Zertifikate werden über die Milo-Trust-Liste im Unterverzeichnis `trust-list` verwaltet. Clients müssen das Serverzertifikat vertrauen. Für einen geänderten Host ein neues Sicherheitsverzeichnis verwenden.

## Hilfe und Betrieb

Der native Hop-Hilfebutton öffnet diese Seite auf GitHub. Mit `hop.opcua.server.help.url` erscheint zusätzlich **Eigene Hilfe** für eine andere URL. `offline` öffnet dort die eingebettete Hilfe. Beim Stoppen der Pipeline wird der Server beendet. Für jeden Server ist eine eigene Portbindung erforderlich. Mehrere Transform-Kopien dürfen denselben Port nicht gleichzeitig belegen.
