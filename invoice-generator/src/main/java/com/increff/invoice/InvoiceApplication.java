package com.increff.invoice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
@ComponentScan(basePackages = {"com.increff.invoice", "com.increff.invoice.config"})
public class InvoiceApplication {
    private static final Logger logger = LoggerFactory.getLogger(InvoiceApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Invoice Generator Application...");
        SpringApplication.run(InvoiceApplication.class, args);
        logger.info("Invoice Generator Application started successfully on port 8080");
    }
} 
//mvn clean package
//java -jar target/invoice-generator-1.0-SNAPSHOT-jar-with-dependencies.jar