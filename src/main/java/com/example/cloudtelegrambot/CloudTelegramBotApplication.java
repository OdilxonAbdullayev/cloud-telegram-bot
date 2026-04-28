package com.example.cloudtelegrambot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class CloudTelegramBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudTelegramBotApplication.class, args);
    }

}
