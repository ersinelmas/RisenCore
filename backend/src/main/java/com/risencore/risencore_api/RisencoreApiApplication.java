package com.risencore.risencore_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RisencoreApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RisencoreApiApplication.class, args);
    }
}
