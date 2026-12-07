package com.scaler.productcatalogserviceevening;

import com.scaler.productcatalogserviceevening.dtos.GroqChatResponseDto;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.resilience.annotation.EnableResilientMethods;

@EnableResilientMethods
@SpringBootApplication
public class ProductCatalogServiceEveningApplication {
    public static void main(String[] args) {
        System.out.println("Class path " + System.getProperty("java.class.path"));
        SpringApplication.run(ProductCatalogServiceEveningApplication.class, args);

    }

}
