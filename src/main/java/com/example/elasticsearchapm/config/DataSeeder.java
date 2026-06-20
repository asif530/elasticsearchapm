package com.example.elasticsearchapm.config;

import com.example.elasticsearchapm.model.Product;
import com.example.elasticsearchapm.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProductService productService;

    @Override
    public void run(String... args) {
        if (productService.count() == 0) {
            log.info("Seeding initial product data...");
            seedProducts();
            log.info("Data seeding completed successfully");
        } else {
            log.info("Data already exists, skipping seeding");
        }
    }

    private void seedProducts() {
        List<Product> products = Arrays.asList(
                Product.builder()
                        .name("MacBook Pro 16")
                        .description("Apple MacBook Pro 16-inch with M3 Pro chip")
                        .price(2499.99)
                        .category("Electronics")
                        .quantity(50)
                        .build(),
                Product.builder()
                        .name("iPhone 15 Pro")
                        .description("Apple iPhone 15 Pro with A17 Pro chip")
                        .price(999.99)
                        .category("Electronics")
                        .quantity(200)
                        .build(),
                Product.builder()
                        .name("Sony WH-1000XM5")
                        .description("Premium noise-canceling wireless headphones")
                        .price(349.99)
                        .category("Electronics")
                        .quantity(150)
                        .build(),
                Product.builder()
                        .name("Ergonomic Office Chair")
                        .description("Adjustable ergonomic chair with lumbar support")
                        .price(299.99)
                        .category("Furniture")
                        .quantity(75)
                        .build(),
                Product.builder()
                        .name("Standing Desk")
                        .description("Electric height-adjustable standing desk")
                        .price(599.99)
                        .category("Furniture")
                        .quantity(40)
                        .build(),
                Product.builder()
                        .name("Java Programming Book")
                        .description("Comprehensive guide to Java programming")
                        .price(49.99)
                        .category("Books")
                        .quantity(300)
                        .build(),
                Product.builder()
                        .name("Mechanical Keyboard")
                        .description("RGB mechanical keyboard with Cherry MX switches")
                        .price(149.99)
                        .category("Electronics")
                        .quantity(120)
                        .build(),
                Product.builder()
                        .name("4K Monitor")
                        .description("27-inch 4K UHD IPS monitor")
                        .price(449.99)
                        .category("Electronics")
                        .quantity(80)
                        .build(),
                Product.builder()
                        .name("Wireless Mouse")
                        .description("Ergonomic wireless mouse with precision tracking")
                        .price(79.99)
                        .category("Electronics")
                        .quantity(250)
                        .build(),
                Product.builder()
                        .name("USB-C Hub")
                        .description("Multi-port USB-C hub with HDMI and SD card reader")
                        .price(59.99)
                        .category("Electronics")
                        .quantity(180)
                        .build()
        );

        productService.saveAll(products);
    }
}
