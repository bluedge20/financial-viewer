package com.financial.viewer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FinancialViewerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(FinancialViewerApplication.class, args);
        System.out.println("====================================");
        System.out.println("Financial Viewer API Server Started!");
        System.out.println("Server running on: http://localhost:8080");
        System.out.println("====================================");
    }
}



