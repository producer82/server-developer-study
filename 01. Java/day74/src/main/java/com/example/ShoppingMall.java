package com.example;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.domain.Order;
import com.example.domain.Product;
import com.example.service.*;

record StatisticsResult(long totalRevenue, int totalOrderCount, long completeOrderCount, 
    long cancelledOrderCount, Optional<Integer> bestSellingProduct) { }

public class ShoppingMall {
    private final ProductService productService;
    private final OrderService orderService;
    private final StatisticsService statisticsService;
    private final FileService fileService;

    public ShoppingMall(ProductService productService, OrderService orderService, StatisticsService statisticsService,
            FileService fileService) {
        this.productService = productService;
        this.orderService = orderService;
        this.statisticsService = statisticsService;
        this.fileService = fileService;
    }
    
    // 데이터 관리
    public void loadData() throws IOException {
        productService.loadProducts(fileService.loadProducts());
        orderService.loadOrders(fileService.loadOrders());
    }

    public void saveData() throws IOException {
        fileService.saveProducts(productService.getAllProducts());
        fileService.saveOrders(orderService.getAllOrders());
    }

    // 상품 관리
    public void addProduct(int productId, String name, int price, int stock) {
        productService.addProduct(new Product(productId, name, price, stock));
    }

    public List<Product> getProducts() {
        return productService.getAllProducts();
    }

    public void deleteProduct(int productId) {
        productService.deleteProduct(productId);
    }

    public void changePrice(int productId, int price) {
        productService.changePrice(productId, price);
    }

    public void changeStock(int productId, int stock) {
        productService.changeStock(productId, stock);
    }

    // 주문 관리
    public void createOrder(Map<Integer, Integer> order) {
        orderService.createOrder(order);
    }

    public List<Order> getOrders() {
        return orderService.getAllOrders();
    }

    public void cancelOrder(int orderId) {
        orderService.cancelOrder(orderId);
    }

    // 통계
    public StatisticsResult getStatistics() {
        return new StatisticsResult(
            statisticsService.getTotalRevenue(), 
            statisticsService.getTotalOrderCount(), 
            statisticsService.getCompleteOrderCount(), 
            statisticsService.getCancelledOrderCount(), 
            statisticsService.getBestSellingProduct()
        );
    }
}
