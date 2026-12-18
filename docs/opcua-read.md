# OPC UA Read

## Connection
Enter an opc.tcp endpoint and a comma-separated list of NodeIds. Browse connects to the configured server, shows Objects, and lets you search, select variables and preview their current values. Selected NodeIds use namespace URIs. A NodeId may also use an explicit namespace index.

For dynamic input, select NodeIds from input rows and specify the NodeId and namespace field names. The namespace field can contain an index when the corresponding option is enabled.

## Reading
Single read is the default. Enable polling to set an interval and count. A count of zero runs until stopped. Batch read groups node reads in one service request. Trigger subscription captures a snapshot when the trigger changes. The initial subscription value is a baseline. A capture ID groups values and does not guarantee an atomic plant snapshot.

Im Register **Polling / Zeitintervall** aktiviert „Polling aktivieren“ die zyklische Erfassung. Das Intervall wird nach jedem vollständigen Durchlauf aller NodeIds gewartet. Die Standardanzahl ist 1. Für dauerhaftes Lesen die Anzahl auf 0 setzen. Polling und Trigger-Subscription schließen sich gegenseitig aus.

Bad and Uncertain status routing and capture-gap reporting require a Hop error hop. Reconnect attempts use a capped backoff. Zero permits unlimited retries for transient failures.

## Security
Choose the exact policy and mode offered by the server. Secure connections require a trusted server certificate. The client identity is stored under the configured `hop.opcua.security.dir` system property or the user's .hop/opcua directory. Trust All is for isolated tests only. Username authentication requires a secure endpoint. Prefer a Hop variable for passwords.

## Output
Rows contain node_id, value, value_native, value_type, status, source_timestamp, source_time, capture_id and browse_name. Dynamic input adds the opcua_ prefix to these fields. Capture-gap reporting adds event fields to error rows.

Hop stores value_native as JSON to support mixed OPC UA scalar and array types while allowing execution data to be serialized. value_type retains the OPC UA type name.

## Help location
The Help button opens this document on the feat/hop-bootstrap branch of the GitHub repository. After merging, set the JVM property `hop.opcua.help.url` to the desired branch URL, for example `https://github.com/kubischraumzentriert/hop-plugin/blob/main/docs/opcua-read.md`. Set it to `offline` to use the embedded HTML help.
