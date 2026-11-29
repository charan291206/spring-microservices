package com.kl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class CropMoniteringServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CropMoniteringServiceApplication.class, args);
    }
}