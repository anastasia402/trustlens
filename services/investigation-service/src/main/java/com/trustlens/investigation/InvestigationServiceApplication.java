package com.trustlens.investigation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class InvestigationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            InvestigationServiceApplication.class,
            args
        );
    }
}
