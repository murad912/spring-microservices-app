package com.example.product;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching; // Enable caching
import org.springframework.cloud.openfeign.EnableFeignClients; // Enable Feign Clients

@SpringBootApplication
@EnableCaching // Enables Spring's caching abstraction
@EnableFeignClients(basePackages = "com.example.product.feign") // Specify base package for Feign clients
public class ProductApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
    }

}