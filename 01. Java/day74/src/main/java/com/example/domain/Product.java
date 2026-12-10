package com.example.domain;

public class Product {
    private final int productId;
    private final String name;

    private int price;
    private int stock;
    
    public Product(int productId, String name, int price, int stock) {
        if (productId < 0) {
            throw new IllegalArgumentException("상품 ID가 음수입니다.");
        }    
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("상품 이름이 올바르지 않습니다.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("가격이 음수입니다.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("재고가 음수입니다.");
        }
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void changePrice(int price) {
        if (price < 0) {
            throw new IllegalArgumentException("가격이 음수입니다.");
        }
        this.price = price;
    }
    
    public void increaseStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("수량이 음수입니다.");
        }
        stock += quantity;
    }

    public void decreaseStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("수량이 음수입니다.");
        }
        if (stock < quantity) {
            throw new IllegalArgumentException("재고가 부족합니다.");
        }
        stock -= quantity;
    }

    @Override
    public String toString() {
        return name;
    }
}
