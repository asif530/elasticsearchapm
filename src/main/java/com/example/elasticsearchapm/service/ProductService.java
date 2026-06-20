package com.example.elasticsearchapm.service;

import com.example.elasticsearchapm.model.Product;
import com.example.elasticsearchapm.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        List<Product> products = new ArrayList<>();
        productRepository.findAll().forEach(products::add);
        log.info("Found {} products", products.size());
        return products;
    }

    public Optional<Product> getProductById(String id) {
        log.info("Fetching product with id: {}", id);
        return productRepository.findById(id);
    }

    public List<Product> searchByName(String name) {
        log.info("Searching products by name: {}", name);
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Product> getByCategory(String category) {
        log.info("Fetching products by category: {}", category);
        return productRepository.findByCategory(category);
    }

    public List<Product> getByPriceRange(Double minPrice, Double maxPrice) {
        log.info("Fetching products with price between {} and {}", minPrice, maxPrice);
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    public Product createProduct(Product product) {
        log.info("Creating product: {}", product.getName());
        return productRepository.save(product);
    }

    public Product updateProduct(String id, Product product) {
        log.info("Updating product with id: {}", id);
        product.setId(id);
        return productRepository.save(product);
    }

    public void deleteProduct(String id) {
        log.info("Deleting product with id: {}", id);
        productRepository.deleteById(id);
    }

    public void saveAll(List<Product> products) {
        log.info("Saving {} products", products.size());
        productRepository.saveAll(products);
    }

    public long count() {
        return productRepository.count();
    }
}
