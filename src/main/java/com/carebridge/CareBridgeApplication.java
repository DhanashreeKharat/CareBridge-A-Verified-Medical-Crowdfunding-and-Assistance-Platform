package com.carebridge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CareBridgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareBridgeApplication.class, args);
        System.out.println("\n=======================================================");
        System.out.println(" CAREBRIDGE — SECURE MEDICAL ASSISTANCE PORTAL RUNNING ");
        System.out.println(" URL: http://localhost:8080");
        System.out.println("=======================================================\n");
    }
}
