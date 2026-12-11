import java.util.List;

class BankAccount {
    private final int accountId;
    private int balance = 0;
    
    public BankAccount(int accountId) {
        this.accountId = accountId;
    }

    public int getAccountId() {
        return accountId;
    }

    public int getBalance() {
        return balance;
    }

    public void withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("금액은 0보다 커야합니다.");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("잔액이 부족합니다.");
        }
        balance -= amount;
    }

    public void deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("금액은 0보다 커야합니다.");
        }
        balance += amount;
    }
}

public class Day75_3 {
    public static void main(String[] args) {
        // 3교시. 객체 설계와 코드 구현 (25점)
        
        // 문제 1. 객체 설계 (5점)
        // 다음 요구사항을 만족하는 BankAccount 클래스를 설계하라.
        // - 1. 계좌번호는 생성 후 변경할 수 없다.
        // - 2. 잔액은 외부에서 직접 변경할 수 없다.
        // - 3. 입금은 0보다 큰 금액만 허용한다.
        // - 4. 출금은 0보다 크고 잔액을 초과하지 않는 금액만 허용한다.
        // - 5. 잔액 조회 기능을 제공한다.

        // 문제 2. equals와 hashCode (5점)
        // - 2-1. equals()를 재정의했다면 hashCode()도 함께 재정의해야 하는 이유는?
        // - Hash 기반 자료구조에서는 hashCode()로 버킷을 찾은 후 eqauls()로 같은 객체인지 판단하기 때문에,
        // 두 함수를 함께 재정의하지 않으면 값을 제대로 찾지 못할 수도 있다.
        // - 2-2. 두 객체의 hashCode()가 같다면 반드시 equals()도 true일까?
        // - 그렇지 않다. 해시충돌이 발생할 수 있기 때문이다.
        // - 2-3. HashSet에 객체를 넣은 뒤 해당 객체의 비교 기준 필드를 변경하면
        // 어떤 문제가 발생할 수 있을까?
        // - HashSet은 저장 시점의 hashCode()를 계속 사용하기 때문에, 추후 조회나 삭제, 중복 검사 등이
        // 제대로 이루어지지 않을 수도 있다.

        // 문제 3. Generics와 설계 (5점)
        // 다음 메서드의 빈칸을 채워보자
        List<Integer> num = List.of(1, 2, 3, 4, 5);
        System.out.println(sum(num));
        // - 3-1. 이 코드가 List<Integer>와 List<Double>을 모두 받을 수 있는 이유는?
        // - 메서드가 List<? extends Number>를 받고있기 때문이다.
        // List<Number를 상속받는 객체>는 모두 넘겨줄 수 있다.

        // 문제 4. 예외와 불변성 (5점)
        // 다음 클래스의 문제점을 찾아 개선 방향을 설명해보자.
        // public class User {
        //     public String name;
        //     public List<String> roles;
        //     public User(String name, List<String> roles) {
        //         this.name = name;
        //         this.roles = roles;
        //     }
        // }
        // - 우선 Encapsulation이 필요하고, 바뀔 일이 없는 변수는 final로 선언하는 것도 고려해볼만 하다.
        // 추가로, List<String>은 현재 참조값을 받고 있기 때문에, 원래 List를 훼손하면 안될 경우
        // 깊은 복사를 고려해야 한다.

        // 문제 5. 실전 코드 작성 (5점)
        // 다음 주문 목록에서 완료된 주문만 골라 총매출을 계산하는 코드를 작성해보자.
        enum OrderStatus {
            COMPLETED, CANCELLED
        }
        record Order(int orderId, int totalPrice, OrderStatus status) {}
        // 임의의 주문이 있다고 가정
        List<Order> orders = List.of();
        orders.stream()
            .filter(order -> order.status() == OrderStatus.COMPLETED)
            .mapToLong(Order::totalPrice)
            .sum();
    }

    public static double sum(List<? extends Number> numbers) {
        double total = 0;

        for (Number number : numbers) {
            total += number.doubleValue();
        }

        return total;
    }
}
