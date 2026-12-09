package com.example.domain;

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

    public String getProductName() {
        return productName;
    }

    public int getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getTotalPrice() {
        return quantity * price;
    }

    public int getProductId() {
        return productId;
    }
}
