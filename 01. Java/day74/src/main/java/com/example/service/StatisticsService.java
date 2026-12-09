package com.example.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.example.domain.Order;
import com.example.domain.OrderItem;
import com.example.domain.OrderStatus;

public class StatisticsService {
    private final OrderService orderService;

    public StatisticsService(OrderService orderService) {
        this.orderService = orderService;
    }
    
    public long getTotalRevenue() {
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            return 0;
        }
        return orders.stream()
            .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
            .mapToLong(Order::getTotalPrice)
            .sum();
    }

    public int getTotalOrderCount() {
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            return 0;
        }
        return orders.size();
    }

    public long getCompleteOrderCount() {
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            return 0;
        }
        return orders.stream()
            .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
            .count();
    }

    public long getCancelledOrderCount() {
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            return 0;
        }
        return orders.stream()
            .filter(order -> order.getStatus() == OrderStatus.CANCELLED)
            .count();
    }

    public Optional<Integer> getBestSellingProduct() {
        List<Order> orders = orderService.getAllOrders();

        Map<Integer, Integer> sales = orders.stream()
            .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
            .map(Order::getOrderItems)
            .flatMap(List::stream)
            .collect(Collectors.groupingBy(
                OrderItem::getProductId,
                Collectors.summingInt(OrderItem::getQuantity)
            ));
        
        // 가장 많이 팔린 상품의 productId를 반환
        return sales.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey);
    }
}
