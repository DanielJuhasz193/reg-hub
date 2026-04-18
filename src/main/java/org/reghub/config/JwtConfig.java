package org.reghub.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.security.session-jwt")
@Getter
@Setter
public class JwtConfig {
  private String secret;
  private Long sessionTtlSeconds;
  private Long firstLoginTtlSeconds;
  private Long registrationTtlSeconds;
  private final String issuer = "reghub";
}
