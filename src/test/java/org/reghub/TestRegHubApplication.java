package org.reghub;

import org.springframework.boot.SpringApplication;

public class TestRegHubApplication {

  public static void main(String[] args) {
    SpringApplication.from(RegHubApplication::main)
        .with(TestcontainersConfiguration.class)
        .run(args);
  }
}
