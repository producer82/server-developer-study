package com.example.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.example.domain.Order;
import com.example.domain.Product;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class FileService {
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final Path orderPath = Paths.get("./01. Java/data/orders.json");
    private final Path productPath = Paths.get("./01. Java/data/products.json");

    public void saveProducts(List<Product> products) throws IOException {
        Files.createDirectories(productPath.getParent());
        objectMapper.writeValue(productPath.toFile(), products);
    }

    public List<Product> loadProducts() throws IOException {
        if (!Files.exists(productPath)) {
            return List.of();
        }
        
        return objectMapper.readValue(
            productPath.toFile(), 
            new TypeReference<List<Product>>() {}
        );
    }

    public void saveOrders(List<Order> orders) throws IOException {
        Files.createDirectories(orderPath.getParent());
        objectMapper.writeValue(orderPath.toFile(), orders);
    }

    public List<Order> loadOrders() throws IOException {
        if (!Files.exists(orderPath)) {
            return List.of();
        }

        return objectMapper.readValue(
            orderPath.toFile(), 
            new TypeReference<List<Order>>() {}
        );
    }
}
