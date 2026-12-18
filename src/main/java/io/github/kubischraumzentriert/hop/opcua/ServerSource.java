package io.github.kubischraumzentriert.hop.opcua;

import org.apache.hop.metadata.api.HopMetadataProperty;

public class ServerSource {
  @HopMetadataProperty(key = "source_id", injectionKey = "SOURCE_ID")
  private String sourceId = "";
  @HopMetadataProperty(key = "max_age_ms", injectionKey = "MAX_AGE_MS")
  private String maxAgeMs = "0";
  public String getSourceId() { return sourceId; }
  public void setSourceId(String value) { sourceId = value; }
  public String getMaxAgeMs() { return maxAgeMs; }
  public void setMaxAgeMs(String value) { maxAgeMs = value; }
}
