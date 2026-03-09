package com.capgemini.warehouse;

import com.capgemini.warehouse.service.DataLoader;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@OpenAPIDefinition(
    info =
        @Info(
            title = "Warehouse API",
            version = "1.0",
            description = "API for managing warehouse products and sales"))
public class Application {
  private static final Logger log = LoggerFactory.getLogger(Application.class);

  public static void main(String[] args) {
    log.info("Starting Warehouse Application");
    SpringApplication.run(Application.class, args);
  }

  @Bean
  public CommandLineRunner runner(DataLoader loader) {
    return args -> {
      try {
        loader.clearDatabase();
        loader.loadInventory(new File("src/main/resources/inventory.json"));
        loader.loadProducts(new File("src/main/resources/products.json"));
      } catch (Exception e) {
        log.error("Failed to load data: {}", e.getMessage(), e);
      }
    };
  }
}
