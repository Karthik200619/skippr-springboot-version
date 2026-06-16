package com.skippr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SkipprApplication {
    public static void main(String[] args) {
        SpringApplication.run(SkipprApplication.class, args);
    }
}
