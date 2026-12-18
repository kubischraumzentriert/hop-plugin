# OPC UA Beispiele

Die Pipelines liegen unter `examples/opcua/`.

| Beispiel | Zweck |
|---|---|
| read-bootstrap, read-polling, read-dynamic, read-trigger, read-injection | Read, Eingaben, Polling, Trigger und Injection |
| write-single, write-input, write-bad-stop | Schreiben und Statusbehandlung |
| server-input | Eingabezeilen als Servervariablen veröffentlichen |
| analyze-inventory | Teilbaum mit Grenzen und Lesetest inventarisieren |
| analyze-limit | Teilscan bei erreichter Knotengrenze |
| analyze-activity | Änderungen einer expliziten Variablen beobachten |
| model-server-multi-source-read-script | Modellserver mit JavaScript-Routing und typisierten Feldern |
| model-server-multi-source-read | Zwei Quellen auf ein NodeSet2-Modell abbilden |
| multi-source | Zwei Read-Quellen mit gleicher Source NodeId auf einen Server abbilden |

## Lokaler Mehrquellen-Test

Die Beispiele Analyze und Multi Source verwenden zwei unabhängige Loopback-Quellen auf 4859 und 4860. Der veröffentlichte Server hört auf 4861. Die Quellen verwenden den Namespace `urn:hop:example:source` und die Variable `Sequence`. Das Beispiel verwendet SourceA und SourceB zur Unterscheidung gleichnamiger NodeIds.

Mit Python und installiertem `asyncua`, Java 21 und Hop 2.20.0:

```sh
OPCUA_TEST_PYTHON=python3 scripts/test-examples-hop.sh "$HOP_HOME"
```

Der Test prüft die Ports vor dem Start, startet zwei temporäre Quellen, führt die Multi-Source-Pipeline aus und liest beide Werte und ihre Freshness mit einem separaten Client. Danach laufen Inventory und Activity. Er beendet nur seine eigenen Prozesse.

Für eine interaktive Prüfung die Quellen in zwei Terminals starten:

```sh
python3 scripts/test-support/example-source.py 4859 1001
python3 scripts/test-support/example-source.py 4860 100001
```

Anschließend `multi-source.hpl` in Hop öffnen und starten. Unter `opc.tcp://127.0.0.1:4861/multi-source/` sind `SequenceA`, `SequenceB` und `Diagnose/SourceA` beziehungsweise `Diagnose/SourceB` browsebar. Die Pipeline läuft bis zum Stopp. Die Analyze-Beispiele können währenddessen gegen Quelle A ausgeführt werden. Für andere Quellen Endpoint, Namespace, NodeIds und Typen anpassen.

`server-input.hpl` und die Multi-Source-Pipeline bleiben nach Eingabeende aktiv. Für Write-Beispiele ausschließlich einen geeigneten Testserver verwenden.

[Model Server und Testanleitung](opcua-model-server.md).
