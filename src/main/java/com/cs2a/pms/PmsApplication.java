package com.cs2a.pms;

import com.cs2a.pms.service.QueueService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(PmsApplication.class, args);
    }

    // Register QueueService as a bean
    @Bean
    public QueueService queueService() {
        return new QueueService();
    }
}
