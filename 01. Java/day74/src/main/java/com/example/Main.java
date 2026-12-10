package com.example;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.domain.Order;
import com.example.domain.Product;
import com.example.service.FileService;
import com.example.service.OrderService;
import com.example.service.ProductService;

public class Main 
{
    public static void main( String[] args )
    {
        ProductService productService = new ProductService();
        productService.addProduct(new Product(
            0, "Monitor", 100000, 10
        ));

        FileService fileService = new FileService();

        try {
            fileService.saveProducts(productService.getAllProducts());
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println("상품 저장 중 오류 발생");
        }

        try {
            List<Product> products = fileService.loadProducts();
            products.forEach(product -> {
                System.out.println(product.getProductId() + " " + product.getName() + " " + product.getPrice() + " " + product.getStock());
            });
        }
        catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println("상품 불러오기 중 오류 발생");
        }

        OrderService orderService = new OrderService(productService);
        Map<Integer, Integer> requests = new HashMap<>();
        requests.put(0,2);
        orderService.createOrder(requests);
        orderService.cancelOrder(0);

        try {
            fileService.saveOrders(orderService.getAllOrders());
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println("주문 저장 중 오류 발생");
        }

        try {
            List<Order> orders = fileService.loadOrders();
            orders.forEach(order -> {
                System.out.println(order.getOrderId() + " " + order.getOrderDate() + " " + order.getStatus() + " " + order.getTotalPrice());
                System.out.println(order.getOrderItems());
            });
        } catch (IOException e) {
            System.out.println(e.getMessage());
            System.out.println("주문 불러오기 중 오류 발생");
        }
    }
}
