package com.laesago.backend;

import org.springframework.boot.SpringApplication;

public class TestLaesaGoApplication {

  public static void main(String[] args) {
    SpringApplication.from(LaesaGoApplication::main)
        .with(TestcontainersConfiguration.class)
        .run(args);
  }
}
