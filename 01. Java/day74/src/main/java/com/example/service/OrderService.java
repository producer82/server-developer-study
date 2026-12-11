package com.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.OrderStatus;
import com.example.domain.Product;

public class OrderService {
    private final ProductService productService;
    private final Map<Integer, Order> orders = new HashMap<>();
    private int orderId = 0;
    
    public OrderService(ProductService productService) {
        this.productService = productService;
    }

    public void createOrder(Map<Integer, Integer> order) {
        List<OrderItem> orderItems = new ArrayList<>();
        if (order == null || order.isEmpty()) {
            throw new IllegalArgumentException("올바르지 않은 주문입니다.");
        }

        // 주문 유효성 검사 및 OrderItem 생성
        order.forEach((productId, quantity) -> {
            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("올바르지 않은 수량입니다.");
            }
            // findProduct(): 상품이 없을 경우 예외 발생
            Product product = productService.findProduct(productId);
            if (quantity > product.getStock()) {
                throw new IllegalArgumentException("재고가 부족합니다.");
            }

            OrderItem orderItem = new OrderItem(product, quantity);
            orderItems.add(orderItem);
        });

        // 재고 변경
        order.forEach((productId, quantity) -> {     
            productService.changeStock(productId, quantity * -1);
        });
        
        orders.put(orderId, new Order(orderId, orderItems, LocalDateTime.now(), OrderStatus.COMPLETED));
        orderId++;
    }

    public void cancelOrder(int orderId) {
        if (!orders.containsKey(orderId)) {
            throw new IllegalArgumentException("존재하지 않는 주문입니다.");
        }
        Order order = orders.get(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("이미 취소된 주문입니다.");
        }

        // 재고 복구
        List<OrderItem> orderItems = order.getOrderItems();
        orderItems.forEach(orderItem -> {
            productService.changeStock(
                orderItem.getProductId(), 
                orderItem.getQuantity()
            );
        });

        order.cancel(); 
    }

    public Order findOrder(int orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("존재하지 않는 주문입니다.");
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders.values());
    }

    public void loadOrders(List<Order> orders) {
        this.orders.clear();

        orders.forEach(order -> {
            this.orders.put(order.getOrderId(), order);
        });

        OptionalInt lastId = orders.stream().mapToInt(Order::getOrderId).max();
        lastId.ifPresentOrElse(id -> orderId = id + 1, () -> orderId = 0);
    }
}
