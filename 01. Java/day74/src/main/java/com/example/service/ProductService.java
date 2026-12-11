package com.example.service;
import com.example.domain.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductService {
    private final Map<Integer, Product> products = new HashMap<>();
    
    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("올바르지 않은 상품입니다.");
        }
        if (products.containsKey(product.getProductId())) {
            throw new IllegalArgumentException("이미 존재하는 상품입니다.");
        }
        products.put(product.getProductId(), product);
    }

    public Product findProduct(int productId) {
        Product original = products.get(productId);
        if (original == null) {
            throw new IllegalArgumentException("존재하지 않는 상품입니다.");
        }
        Product product = new Product(
            original.getProductId(), 
            original.getName(), 
            original.getPrice(), 
            original.getStock()
        );
        return product;
    }
    
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        for (Product product : this.products.values()) {
            products.add(new Product(
                product.getProductId(),
                product.getName(),
                product.getPrice(),
                product.getStock()
            ));
        }
        return products;
    }

    public void deleteProduct(int productId) {
        if (products.remove(productId) == null) {
            throw new IllegalArgumentException("존재하지 않는 상품입니다.");
        }
    }

    public void changePrice(int productId, int price) {
        if (!products.containsKey(productId)) {
            throw new IllegalArgumentException("존재하지 않는 상품입니다.");
        }
        products.get(productId).changePrice(price);
    }

    public void changeStock(int productId, int quantity) {
        if (!products.containsKey(productId)) {
            throw new IllegalArgumentException("존재하지 않는 상품입니다.");
        }
        
        Product product = products.get(productId);
        if (quantity == 0) {
            throw new IllegalArgumentException("올바르지 않은 수량입니다.");
        }
        if (quantity > 0) {
            product.increaseStock(quantity);
        }
        if (quantity < 0) {
            product.decreaseStock(Math.abs(quantity));
        }
    }

    public void loadProducts(List<Product> products) {
        this.products.clear();

        products.forEach(product -> {
            this.products.put(product.getProductId(), product);
        });
    }
}
