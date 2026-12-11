package com.example;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import com.example.service.*;

public class Main 
{
    private static final Scanner scanner = new Scanner(System.in);
    private static final FileService fileService = new FileService();
    private static final ProductService productService = new ProductService();
    private static final OrderService orderService = new OrderService(productService);
    private static final StatisticsService statisticsService = new StatisticsService(orderService);    
    private static final ShoppingMall shoppingMall = new ShoppingMall(
        productService, 
        orderService, 
        statisticsService, 
        fileService
    );
    
    public static void main(String[] args) {
        int menu = 0;
        try {
            shoppingMall.loadData();
        } catch (IOException e) {
            System.out.println(e.getMessage());
            scanner.close();
            return;
        }

        while (true) {    
            printMenu();
            System.out.print("메뉴를 선택하세요: ");
            menu = scanner.nextInt();

            switch (menu) {
                case (0):
                    try {
                        shoppingMall.saveData();
                        scanner.close();
                        return;
                    } 
                    catch (IOException e) {
                        System.out.println(e.getMessage());
                        break;
                    }
                case (1):
                    addProduct();
                    break;
                case (2):
                    showProducts();
                    break;
                case (3):
                    deleteProduct();
                    break;
                case (4):
                    changePrice();
                    break;
                case (5):
                    changeStock();
                    break;
                case (6):
                    createOrder();
                    break;
                case (7):
                    showOrders();
                    break;
                case (8):
                    cancelOrder();
                    break;
                case (9):
                    showStatistics();
                    break;
                default:
                    System.out.println("잘못된 입력입니다.");
                    break;
            }
        }
    }

    private static void addProduct() {
        System.out.print("ID: ");
        int productId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("이름: ");
        String name = scanner.nextLine();

        System.out.print("가격: ");
        int price = scanner.nextInt();

        System.out.print("재고 수량: ");
        int stock = scanner.nextInt();

        try {
            shoppingMall.addProduct(productId, name, price, stock);
            System.out.println("상품이 생성되었습니다.");
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showProducts() {
        System.out.println("ID  이름  가격  재고수량");
        shoppingMall.getProducts().forEach(product -> {
            System.out.println(product.getProductId() + " " + 
                product.getName() + " " + 
                product.getPrice() + " " +
                product.getStock()
            );    
        });
    }
    
    private static void deleteProduct() {
        System.out.print("삭제할 상품의 ID: ");
        try {
            shoppingMall.deleteProduct(scanner.nextInt());
            System.out.println("상품이 삭제되었습니다.");
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void changePrice() {
        System.out.println("바꿀 상품의 ID: ");
        int productId = scanner.nextInt();
        System.out.println("가격: ");
        int price = scanner.nextInt();
        
        try {
            shoppingMall.changePrice(productId, price);
            System.out.println("가격이 수정되었습니다.");
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void changeStock() {
        System.out.println("바꿀 상품의 ID: ");
        int productId = scanner.nextInt();
        System.out.println("재고: ");
        int stock = scanner.nextInt();

        try {
            shoppingMall.changeStock(productId, stock);
            System.out.println("재고가 수정되었습니다.");
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void createOrder() {
        Map<Integer, Integer> order = new HashMap<>();
        
        System.out.println("상품 입력을 모두 완료한 경우, ID로 -1를 입력");
        while (true) {
            System.out.println("주문할 상품의 ID: ");
            int productId = scanner.nextInt();
            if (productId == -1) {
                break;
            }
            System.out.println("주문할 수량: ");
            int quantity = scanner.nextInt();
            order.put(productId, quantity);
        }

        try {
            shoppingMall.createOrder(order);
            System.out.println("주문이 생성되었습니다.");
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showOrders() {
        shoppingMall.getOrders().forEach(order -> {
            System.out.println("ID 주문일           상태");
            System.out.println(order.getOrderId() + " " +
                order.getOrderDate() + " " +
                order.getStatus()
            );
            System.out.println("ID 이름  가격  수량  총가격");
            order.getOrderItems().forEach(orderItem -> {
                System.out.println(orderItem.getProductId() + " " + 
                    orderItem.getProductName() + " " + 
                    orderItem.getPrice() + " " +
                    orderItem.getQuantity() + " " +
                    orderItem.getTotalPrice()
                );    
            });
        });
    }

    private static void cancelOrder() {
        System.out.println("취소할 주문의 ID: ");
        int orderId = scanner.nextInt();

        try {
            shoppingMall.cancelOrder(orderId);
            System.out.println("주문이 취소되었습니다.");
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showStatistics() {
        StatisticsResult statisticsResult = shoppingMall.getStatistics();
        System.out.println("통계");
        System.out.println("총 매출: " + statisticsResult.totalRevenue());
        System.out.println("총 주문 수: " + statisticsResult.totalOrderCount());
        System.out.println("완료된 주문 수: " + statisticsResult.completeOrderCount());
        System.out.println("취소된 주문 수: " + statisticsResult.cancelledOrderCount());
        System.out.print("가장 잘 팔리는 상품: ");
        statisticsResult.bestSellingProduct().ifPresentOrElse(
            result -> System.out.println(result + "번 상품"),
            () -> System.out.println("생성된 주문이 없습니다.")
        );
    }

    private static void printMenu() {
        System.out.println("================================");
        System.out.println("쇼핑몰 관리 시스템");
        System.out.println("================================");
        System.out.println("1. 상품 등록");
        System.out.println("2. 상품 목록 조회");
        System.out.println("3. 상품 삭제");
        System.out.println("4. 상품 가격 변경");
        System.out.println("5. 상품 재고 변경");
        System.out.println("6. 주문 생성");
        System.out.println("7. 주문 목록 조회");
        System.out.println("8. 주문 취소");
        System.out.println("9. 매출 통계");
        System.out.println("0. 종료");
        System.out.println("===============================");
    }
}
