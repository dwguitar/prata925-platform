package com.prata925;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class Prata925Application {

    public static void main(String[] args) {
        SpringApplication.run(Prata925Application.class, args);
    }
}
