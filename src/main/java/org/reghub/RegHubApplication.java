package org.reghub;

import org.reghub.config.AppConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppConfig.class)
public class RegHubApplication {

  public static void main(String[] args) {
    SpringApplication.run(RegHubApplication.class, args);
  }
}
