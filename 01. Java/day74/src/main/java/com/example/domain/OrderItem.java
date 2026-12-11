package com.example.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class OrderItem {
    private final String productName;
    private final int productId;
    private final int price;
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("상품이 존재하지 않습니다");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("주문 수량은 양수여야 합니다.");
        }
        this.productName = product.getName();
        this.productId = product.getProductId();
        this.price = product.getPrice();
        this.quantity = quantity;
    }

    @JsonCreator
    public OrderItem(String productName, int productId, int price, int quantity) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("올바르지 않은 상품 이름입니다.");
        }
        if (productId < 0) {
            throw new IllegalArgumentException("올바르지 않은 상품 ID입니다.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("올바르지 않은 가격입니다.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("올바르지 않은 수량입니다.");
        }
        this.productName = productName;
        this.productId = productId;
        this.price = price;
        this.quantity = quantity;
    }

    public String getProductName() {
        return productName;
    }

    public int getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    @JsonIgnore
    public long getTotalPrice() {
        return quantity * price;
    }

    public int getProductId() {
        return productId;
    }
}
