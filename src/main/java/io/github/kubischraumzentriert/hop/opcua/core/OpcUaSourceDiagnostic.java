package io.github.kubischraumzentriert.hop.opcua.core;

/** Per-source freshness policy for optional server diagnostics. */
public final class OpcUaSourceDiagnostic {
  private final String sourceId;
  private final long maxAgeMs;

  public OpcUaSourceDiagnostic(String sourceId, long maxAgeMs) {
    this.sourceId = sourceId == null ? "" : sourceId.trim();
    this.maxAgeMs = maxAgeMs;
  }

  public String getSourceId() { return sourceId; }
  public long getMaxAgeMs() { return maxAgeMs; }
}
