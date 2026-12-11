package com.example.domain;

import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private final int orderId;
    private final List<OrderItem> orderItems;
    private final long totalPrice;
    private final LocalDateTime orderDate;
    private OrderStatus status;

    public Order(int orderId, List<OrderItem> orderItems, LocalDateTime orderDate, OrderStatus status) {
        if (orderId < 0) {
            throw new IllegalArgumentException("주문 ID가 음수입니다.");
        }
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("주문 항목이 없습니다.");
        }
        if (orderDate == null) {
            throw new IllegalArgumentException("주문 날짜가 올바르지 않습니다.");
        }
        if (status == null) {
            throw new IllegalArgumentException("주문 상태가 올바르지 않습니다.");
        }
        this.orderId = orderId;
        this.orderItems = List.copyOf(orderItems);
        this.orderDate = orderDate;
        this.status = status;
        this.totalPrice = orderItems.stream()
            .mapToLong(OrderItem::getTotalPrice)
            .sum();
    }

    public int getOrderId() {
        return orderId;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }
    
    public long getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void cancel() {
        if (status == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("이미 취소된 주문입니다");
        }
        this.status = OrderStatus.CANCELLED;
    }
}
