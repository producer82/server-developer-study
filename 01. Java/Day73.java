import java.time.LocalDateTime;
import java.util.List;

class Product {
    // 필드와 메서드 설계해보기
    private final int productId;
    private final String name;
    private int price;
    private int stock;

    public Product(int productId, String name, int price, int stock) {
        this.productId = productId;
        this.name = name;
        // 가격이 음수면 예외
        this.price = price;
        // 재고가 음수면 예외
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

    public void decreaseStock(int quantity) {
        // 재고 음수면 예외 발생
        // 재고 부족하면 예외 발생
    }
}

class OrderItem {
    // 필드와 메서드 설계해보기
    private final Product product;
    private final int orderPrice;
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.orderPrice = product.getPrice();
        // quantity가 음수면 예외 발생
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getOrderPrice() {
        return orderPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}

class Order {
    //
    private final int orderId;
    private final List<OrderItem> orderItems;
    private final int totalPrice;
    private final LocalDateTime orderDate;
    enum status {
        COMPLETED,
        CANCELLED
    }

    public Order(int orderId, List<OrderItem> orderItems) {
        this.orderId = orderId;
        this.orderItems = List.copyOf(orderItems);
        this.totalPrice = orderItems.stream()
            .mapToInt(orderItem -> orderItem.getProduct().getPrice() * orderItem.getQuantity())
            .sum();
        this.orderDate = LocalDateTime.now();
    }

    public int getOrderId() {
        return orderId;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }
}

public class Day73 {
    public static void main(String[] args) {
        // 최종 프로젝트 설계
        
        // 콘솔 기반 쇼핑몰 주문 관리 시스템
        // - 상품을 등록하고, 재고를 관리하고, 주문을 처리하며, 매출 통계를 확인하는
        // 프로그램을 만들어보자.

        // 프로젝트 목표
        // - 지금까지 배운 Java 개념을 실제 프로그램의 구조 안에서 활용해보자
        // - 본 프로젝트에서는 다음과 같은 질문에 답할 수 있어야 한다.
        // - 1. 어떤 클래스를 만들어야 할까?
        // - 2. 각 클래스는 어떤 책임을 가져야 할까?
        // - 3. 객체들은 어떻게 협력해야 할까?
        // - 4. 데이터는 어디에 저장하고 어떻게 관리할까?
        // - 5. 잘못된 입력이나 예외 상황은 어떻게 처리할까?
        
        // 프로젝트 요구사항
        // 1. 필수 기능
        // - 상품 관리: 상품 등록, 조회, 삭제
        // - 재고 관리: 재고 확인, 변경
        // - 주문 처리: 상품 선택, 수량 입력, 주문 생성
        // - 주문 조회: 주문 내역 확인
        // - 주문 취소: 주문 취소, 재고 복구
        // - 매출 통계: 총매출, 주문 건수, 인기 상품 확인
        // - 파일 저장: 상품 및 주문 데이터 저장과 불러오기
        // 2. 선택 기능
        // - 멀티스레드 기반 동시 주문 처리
        // - CompletableFuture를 활용한 비동기 후처리
        // - 상품 검색 및 카테고리별 통계
        // - 할인 및 쿠폰 기능
        // 단일 사용자 콘솔 프로그램의 핵심 기능부터 정확하게 구현하자

        // 클래스 설계
        // 1. 사용자 영역
        // - Main: 프로그램 시작 및 실행
        // - ShoppingMall: 전체 기능 연결 및 메뉴 관리
        // 2. 서비스 영역
        // - ProductService: 상품 등록, 조회, 삭제
        // - OrderService: 주문 생성, 취소
        // - StatisticService: 매출 및 주문 통계
        // 3. 레파지토리 영역
        // - FileService: 파일 입출력
        // 4. 도메인 영역
        // - Product: 상품 정보와 재고 수량 관리
        // - Order: 주문 정보와 주문 상태 관리
        // - OrderItem: 주문에 포함된 상품과 수량, 주문 당시 가격 관리

        // 설계 원칙
        // - OrderItem은 주문 당시의 상품 정보를 보존하기 위해서 사용한다.
        // - 하나의 Order는 여러 OrderItem을 가질 수 있다.
        // - 하나의 OrderItem은 하나의 Product를 참조한다.
        // - OrderService는 ProductService를 이용해 상품과 재고를 관리한다.
        
        // 주문 처리 과정 설계
        // 1. 사용자가 상품을 선택한다.
        // 2. 주문 수량을 입력한다.
        // 3. 상품이 존재하는지 확인한다
        // 4. 재고가 충분한지 확인한다.
        // 5. 주문을 생성한다.
        // 6. 재고를 차감한다.
        // 8. 주문 내역을 저장한다.
    }
}
