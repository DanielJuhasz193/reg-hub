package org.reghub.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppConfig(Cors cors) {
  public record Cors(String allowedOrigins) {}
}
