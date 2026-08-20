package com.example.preview;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PreviewLedgerApplication {
    public static void main(String[] args) {
        SpringApplication.run(PreviewLedgerApplication.class, args);
    }

    @Bean
    CommandLineRunner scenario(ScenarioService scenarioService) {
        return ignored -> System.out.println(scenarioService.run());
    }
}
