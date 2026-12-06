import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class Product {
    private final int productId;
    private final String name;
    private int stock;
    private final int price;

    public Product(int productId, String name, int stock, int price) {
        this.productId = productId;
        this.name = name;
        this.stock = stock;
        this.price = price;
    }

    // 상품 정보 조회
    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }
    
    public int getPrice() {
        return price;
    }
    
    // 재고 조회
    // - 쓰기가 synchronized면 읽기도 synchronized인게 좋다.
    public synchronized int getStock() {
        return stock;
    }
    
    // 재고 감소
    // - 재고 감소 메서드는 여러 스레드가 동시에 호출해도 안전해야 한다.
    // - 재고 부족 시 예외 발생
    public synchronized void decreaseStock(int stock) {
        if (stock <= 0) {
            throw new IllegalArgumentException("주문 수량은 1개 이상이어야 합니다.");
        }
        // 여러가지 로직을 보호해야한다 -> synchronized 사용
        if (this.stock < stock) {
            throw new IllegalArgumentException("재고가 부족합니다.");
        }
        this.stock -= stock;
    }
}

// 주문 정보 관리
class Order {
    private final int orderId;
    private final int productId;
    private final int quantity;
    private int totalPrice;
    private boolean status = false;
    
    public Order(int orderId, int productId, int quantity) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
    
    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return quantity + "개";
    }
}

// 주문 요청 처리
class OrderRequest {
    // 재고 확인 및 차감
    // - 주문 성공 또는 실패 처리
    // - 재고가 부족하다면 주문은 실패처리
    public Order processOrder(Order order, Product product) {
        try {
            product.decreaseStock(order.getQuantity());
            order.setTotalPrice(order.getQuantity() * product.getPrice());
            order.setStatus(true);
            return order;
        }
        catch (IllegalArgumentException e) {
            System.out.println(order.getOrderId() + "번 주문 " + e.getMessage());
            return order;
        }
    }
}

// 주문 통계 생성
class OrderStatistics {
    private final ConcurrentHashMap<Integer, Order> orderLog = new ConcurrentHashMap<>();
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicInteger failCount = new AtomicInteger(0);
    private final AtomicInteger requestQuantity = new AtomicInteger(0);
    private final AtomicInteger successQuantity = new AtomicInteger(0);
    private final AtomicInteger failQuantity = new AtomicInteger(0);
    private final AtomicLong totalRevenue = new AtomicLong(0);

    // 주문 결과 저장
    public void logging(Order order) {
        requestCount.incrementAndGet();
        requestQuantity.addAndGet(order.getQuantity());
        if (order.getStatus()) {
            successCount.incrementAndGet();
            successQuantity.addAndGet(order.getQuantity());
            totalRevenue.addAndGet(order.getTotalPrice());
        }
        else {
            failCount.incrementAndGet();
            failQuantity.addAndGet(order.getQuantity());
        }
        // orderId는 다른 객체에 의해 수정되지 않는다. 
        orderLog.put(order.getOrderId(), order);
    }

    public ConcurrentHashMap<Integer, Order> getOrderLog() {
        return orderLog;
    }

    public int getRequestCount() {
        return requestCount.get();
    }

    public int getSuccessCount() {
        return successCount.get();
    }

    public int getFailCount() {
        return failCount.get();
    }

    public long getTotalRevenue() {
        return totalRevenue.get();
    }

    public int getRequestQuantity() {
        return requestQuantity.get();
    }

    public int getSuccessQuantity() {
        return successQuantity.get();
    }

    public int getFailQuantity() {
        return failQuantity.get();
    }
}

// 동시 주문 처리
class OrderService {
    private final ExecutorService executor = Executors.newFixedThreadPool(5);
    private final OrderStatistics orderStatistics = new OrderStatistics();
    private final OrderRequest orderRequest = new OrderRequest();
    private final List<Product> products;

    public OrderService(List<Product> products) {
        this.products = products;
    }

    public void requestOrder(List<Order> orders) {
        List<Future<Order>> results = new ArrayList<>();
        try {
            for (Order order: orders) {
                Product product = findProductById(order.getProductId());
                Future<Order> result = executor.submit(() -> {
                    return orderRequest.processOrder(order, product);
                });
                results.add(result);
            }
            loggingOrder(results);
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        finally {
            executor.shutdown();
        }
    }

    private void loggingOrder(List<Future<Order>> results) {
        List<CompletableFuture<Void>> logs = new ArrayList<>();
        try {
            for (Future<Order> result : results) {
                Order order = result.get();
                CompletableFuture<Void> log = CompletableFuture.runAsync(() -> {
                    orderStatistics.logging(order);                    
                });
                logs.add(log);
                System.out.println(order.getOrderId() + "번 주문 처리 완료");
            }
            CompletableFuture.allOf(logs.toArray(new CompletableFuture[0])).join();
        } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(e);
        } catch (ExecutionException e) {
                System.out.println(e.getCause());
        }        
    }

    public Product findProductById(int productId) {
        return products.stream()
            .filter(product -> product.getProductId() == productId)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다."));
    }

    public OrderStatistics getOrderStatistics() {
        return orderStatistics;
    }
}

public class Day69 {
    public static void main(String[] args) {
        // 동시성 종합 프로젝트
        // - 멀티스레드 주문 처리 시스템을 만들어보자
        // - 학습의 핵심: 어떤 상황에서 어떤 동시성 기술을 선택해야 하는가?

        // 프로젝트 시나리오
        // - 온라인 쇼핑몰에서 한 상품의 재고가 100개 남아있다.
        // - 동시에 여러 사용자가 주문을 요청한다.
        // - 목표: 이 요청들을 멀티스레드로 안전하게 처리하기

        // 비즈니스 요구사항
        // 1. 상품 및 재고 관리
        // - 상품 정보 조회
        // - 재고 조회
        // - 재고 감소
        // - 재고 부족 시 예외 발생
        // 2. 주문 처리
        // - 주문 요청
        // - 재고 확인 및 차감
        // - 주문 금액 계산
        // - 주문 성공 또는 실패 처리
        // - 주문 결과 저장
        // 3. 동시 주문 처리
        // - ExecutorService의 Thread Pool 사용
        // - 여러 주문 작업을 동시에 제출
        // - Callable과 Future를 사용
        // - 모든 작업이 끝난 뒤 최종 결과 출력
        // - 사용한 ExecutorService는 안전하게 종료
        // 4. 주문 통계
        // - 총 주문 요청 수
        // - 주문 성공 수
        // - 주문 실패 수
        // - 총 판매 금액
        // 5. 주문 기록 저장
        // - 주문 ID를 키로, 주문 객체를 값으로 사용
        // 6. 주문 처리 이후 작업
        // - CompletableFuture 사용
        // - 주문 완료 알림
        // - 주문 내역 저장
        // - 매출 통계 반영

        // 테스트
        // - 초기 재고를 100개로 설정
        List<Product> products = List.of(
            new Product(0, "모니터", 100, 100000)
        );
        // - 여러 스래드에서 동시에 총 150개를 주문
        // - 1. 주문 A: 30
        // - 2. 주문 B: 20
        // - 3. 주문 C: 40
        // - 4. 주문 D: 25
        // - 5. 주문 E: 35
        List<Order> orders = List.of(
            new Order(0, 0, 30),
            new Order(1, 0, 20),
            new Order(2, 0, 40),
            new Order(3, 0, 25),
            new Order(4, 0, 35)
        );
        OrderService orderService = new OrderService(products);
        orderService.requestOrder(orders);
        // - 정상적인 결과라면 다음 조건을 만족해야 한다.
        OrderStatistics orderStatistics = orderService.getOrderStatistics();
        // - 1. 총 주문 수량은 150개
        System.out.println("총 주문: " + orderStatistics.getRequestCount());
        System.out.println("총 수량: " + orderStatistics.getRequestQuantity());
        // - 2. 주문 성공 수량
        System.out.println("성공한 주문: " + orderStatistics.getSuccessCount());
        System.out.println("성공한 수량: " + orderStatistics.getSuccessQuantity());
        // - 3. 주문 실패 수량
        System.out.println("실패한 주문: " + orderStatistics.getFailCount());
        System.out.println("실패한 수량: " + orderStatistics.getFailQuantity());
        // - 4. 최종 재고는 100개 - 성공 수량
        // - 통계의 성공, 실패 수가 실제 결과와 일치
        System.out.println("잔여 수량:" + products.get(0).getStock());
        // - 6. 판매 금액은 성공한 주문만 반영
        System.out.println("총매출: " + orderStatistics.getTotalRevenue());
        System.out.println("===================================");
        // - 전체 결과의 일관성이 보장되는지 확인
        for (int i = 0; i < 100; i++) {
            products = List.of(new Product(0, "모니터", 100, 100000));
            orders = List.of(
                new Order(0, 0, 30),
                new Order(1, 0, 20),
                new Order(2, 0, 40),
                new Order(3, 0, 25),
                new Order(4, 0, 35)
            );
            orderService = new OrderService(products);
            orderService.requestOrder(orders);
            orderStatistics = orderService.getOrderStatistics();

            if (products.get(0).getStock() < 0) {
                System.out.println("테스트 통과 실패, 재고가 음수");
                return;
            }
            if (products.get(0).getStock() != (100 - orderStatistics.getSuccessQuantity())) {
                System.out.println("테스트 통과 실패, 최종 재고 불일치");
                System.out.println(i + "번 테스트, " + products.get(0).getStock() + "," + (100 - orderStatistics.getSuccessQuantity()));
                return;
            }
            if ((orderStatistics.getSuccessQuantity() + orderStatistics.getFailQuantity()) != 150) {
                System.out.println("테스트 통과 실패, 총 요청 수량 불일치");
                System.out.println(i + "번 테스트, " + (orderStatistics.getSuccessQuantity() + orderStatistics.getFailQuantity()));
                return;
            }
        }
        System.out.println("100회 동시성 테스트 통과");


        // 도전 과제
        // 1. 작업 취소
        // - 주문 처리 작업에 일정 시간 제한을 둔다.
        // - 제한 시간을 초과하면 취소를 시도한다.
        // 2. 데드락 방지
        // - 상품 두 개의 재고를 동시에 차감하는 상황
        // - 두 개의 Lock을 사용하는 경우 데드락이 발생할 수 있는 구조를 생각
        // 3. 동시성 검증
        // - 동일한 테스트를 100회 반복한다.
        // - 모든 테스트에서 재고가 음수가 되지 않는지 확인
        // - 최종 재고와 성공한 주문의 수량 합계가 일치하는지 확인
    }
}
