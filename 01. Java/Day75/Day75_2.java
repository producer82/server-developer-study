import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Day75_2 {
    public static void main(String[] args) {
        // 2교시. 컬렉션과 함수형 프로그래밍 (20점)

        // 문제 1. List와 Set (4점)
        // 1-1. ArrayList와 LinkedList의 내부 구조 차이는 무엇일까?
        // - ArrayList는 요소를 배열로 저장하고, LinkedList는 노드 형태로 저장한다.
        // 따라서 인덱스로 접근해야할 경우 ArrayList는 인덱스를 통해 금방 접근할 수 있지만,
        // LinkedList는 노드를 찾기 위해 비교적 많은 시간이 필요하다.
        // 1-2. HashSet은 중복을 어떻게 판단할까?
        // - equals()와 hashCode()를 통해 중복을 판단한다.
        // 1-3. HashMap에서 Key로 사용할 객체가 equals()와 hashCode()를 구현해야하는 이유는?
        // - equals()와 hashCode()로 값과 중복을 찾아내기 때문이다.
        // 이러한 이유로 equals()가 같다고 판단하는 객체는 hashCode()도 같은 결과가 나오도록 
        // 메서드를 구현해야 한다.
        
        // 문제 2. Generics (4점)
        // 2-1. ? extends Number와 ? super Integer의 차이는?
        // - ? extends Number는 Number를 상속받는 모든 객체를 표현하는 것이고,
        // - ? super Integer는 Integer 위에 있는 모든 객체를 표현하는 것이다.
        // 2-2. PECS 원칙이란?
        // - Producer-Extends, Consumer-Super의 줄임말이다.
        // 생산자 역할을 하는 함수는 extends를 사용하고, 
        // 소비자 역할을 하는 함수는 super를 사용하는 것이 좋다는 원칙이다.

        // 문제 3. Stream API (6점)
        // 다음 데이터가 있다고 가정한다.
        record Product(String name, String category, int price) {}
        List<Product> products = List.of(
            new Product("모니터", "전자제품", 300000),
            new Product("키보드", "전자제품", 100000),
            new Product("마우스", "전자제품", 50000),
            new Product("책상", "가구", 200000),
            new Product("의자", "가구", 150000)
        );
        // - 3-1. 가격이 100,000원 이상인 상품만 추출해서 상품명 목록을 만들어보자
        products.stream()
            .filter(product -> product.price() >= 100000)
            .map(Product::name)
            .toList();
        // - 3-2. 카테고리별 상품 개수를 구하는 Stream 코드를 작성해보자.
        products.stream()
            .collect(Collectors.groupingBy(
                Product::category,
                Collectors.counting()
            ));
        // - 3-3. 전체 상품 가격의 합계를 구하는 코드를 작성해보자.
        products.stream()
            .mapToInt(Product::price)
            .sum();
        
        // 문제 4. Lambda와 Optional (6점)
        // - 4-1. Lambda를 사용하면 좋은 점은 무엇일까? 
        // 함수형 인터페이스와 어떤 관계가 있을까?
        // - Lambda는 함수형 인터페이스를 구현하기 위한 방법 중 하나이다.
        // Lambda를 사용하면 일일히 클래스를 만들지 않아도 가독성 좋게 함수형 인터페이스를 구현할 수 있다.
        // - 4-2. 다음 코드의 문제점은?
        // Optional<String> name = Optional.ofNullable(null);
        // System.out.println(name.get());
        // - null을 적절한 처리없이 get으로 가져오면 예외가 발생한다.
        // - 4-3. map()과 flatMap()의 차이는?
        // - map은 1:1 변환에 사용하지만, flatMap()은 1:N 변환이 가능하고 데이터를 평탄화한다.
    }
}
