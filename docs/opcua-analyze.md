# OPC UA Analyze

Analyze ist ein lesender Hop-Input-Transform. Er erzeugt Ergebniszeilen und benötigt keinen Vorgänger. Es gibt zwei Modi.

## Inventory

Ohne Startknoten werden die angegebenen NodeIds geprüft. Mit Startknoten wird dessen hierarchischer Teilbaum durchsucht. Browse unterstützt Variablen und für den Start auch Objekte. Namespace-URIs sind stabiler als numerische Namespace-Indizes.

Die Grenzen sind Tiefe 0 bis 64, höchstens 100.000 Knoten und höchstens 3.600.000 ms. Die Laufzeitgrenze gilt für die Inventarisierung nach Verbindungsaufbau. Ergebnisse enthalten unter anderem NodeId, Pfad, BrowseName, NodeClass, Datentyp, Beschreibung und, sofern verfügbar, Engineering Unit. Der optionale Lesetest meldet READABLE, READABLE_UNCERTAIN, NO_READ_RIGHT, NOT_FOUND, UNREADABLE oder TYPE_MISMATCH. Ein Solltyp wird mit dem deklarierten OPC-UA-Datentyp verglichen. Ohne Lesetest werden ausschließlich Metadaten ermittelt.

Bei erreichten Grenzen oder Browse-Fehlern zeigen `scan_complete` und `analysis_status` den Teilstand an. Mögliche Status sind COMPLETE, LIMIT_DEPTH, LIMIT_NODE_COUNT, LIMIT_RUNTIME, BROWSE_FAILED und CANCELLED. Ein fehlgeschlagener einzelner Knoten-Lookup wird als eigene Ergebniszeile ausgegeben.

## Activity

Activity beobachtet ausschließlich explizit angegebene Variablen. Das Intervall liegt zwischen 1 und 60.000 ms, die Dauer zwischen 1 und 86.400.000 ms. Maximal werden die konfigurierten `max_nodes` akzeptiert. Die erste lesbare Probe bildet die Basis. Wertwechsel, Statuswechsel, Fortschritt des SourceTimestamp, fehlende Zeitstempel, nicht lesbare Proben und Beobachtungslücken werden getrennt gezählt.

`analysis_result` unterscheidet VALUE_CHANGED, UNCHANGED_IN_WINDOW, UNREADABLE, INSUFFICIENT_READABLE_SAMPLES und INCOMPLETE. Ungültige Ziele werden mit ihrem Lookup-Status ausgegeben. Ein unveränderter Wert gilt nur für das beobachtete Zeitfenster.

## Verbindung und Hilfe

Die Sicherheitsoptionen entsprechen Read. Trust-All ist für isolierte Tests gedacht. Bei sicheren Policies ist ein vertrauenswürdiges Serverzertifikat erforderlich. Passwörter können aus einer Hop-Variable stammen.

Der native Hop-Hilfebutton öffnet diese Seite. Mit `hop.opcua.analyze.help.url` erscheint zusätzlich **Eigene Hilfe**. Der Wert `offline` öffnet dort die eingebettete Hilfe.
