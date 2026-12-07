import java.util.List;
import java.util.Objects;

record RecordUser(String name, int age, List<String> hobbies) {

}

class ImmutableUser {
    private final String name;

    public ImmutableUser(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

class User {
    private final String name;
    private final int age;
    private List<String> hobbies;

    public User(String name, int age, List<String> hobbies) {
        this.name = name;
        this.age = age;
        this.hobbies = List.copyOf(hobbies);
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public List<String> getHobbies() {
        return hobbies;
    }
    
    public void setHobbies(List<String> hobbies) {
        this.hobbies = hobbies;
    }

    @Override 
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof User)) {
            return false;
        }
        User user = (User) obj;
        return (this.age == user.age) && Objects.equals(this.name, user.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name ,age);
    }
}

public class Day72 {
    public static void main(String[] args) {
        // Modern Java & 객체 설계 복습
        // - 지금까지 배운 Java 문법을 현대적인 Java 코드와 객체 설계 관점에서 정리

        // record
        // - 단순 데이터 전달 목적의 객체를 간결하게 표현한다.
        RecordUser user = new RecordUser("철수", 25, List.of("악기", "요리"));
        // - 기존의 클래스는 데이터를 전달하기 위해 생성자와 Getter를 계속 작성해야 했다.
        // - class 대신 record를 사용하는 것으로 다음 기능이 자동으로 제공된다
        // - 1. 생성자
        // - 2. 각 필드의 접근 메서드
        // - 3. equals()
        // - 4. hashCode()
        // - 5. toString()
        // - 필드명 메서드로 각 데이터에 접근할 수 있다. 
        System.out.println(user.name());
        System.out.println(user.age());
        System.out.println(user);
        // - record의 구성 요소는 기본적으로 final이기 때문에 수정이 불가능하다.
        // user.name = "영희"; // 컴파일 에러

        // - record는 다음과 같은 사례에서 활용할 수 있다.
        // - 1. 회원 정보 전달
        // - 2. 주문 정보 전달
        // - 3. API 응답 데이터
        // - 4. 데이터베이스 조회 결과 전달
        // - 반면, 지속적인 객체의 상태 변경이 필요한 경우 일반 클래스가 적합할 수 있다.

        // 불변 객체(Immutable Object)
        // - 객체가 생성된 이후 내부 상태가 변경되지 않는 객체
        ImmutableUser immutableUser = new ImmutableUser("영희");
        // - 생성 이후에는 name을 변경할 수 없다.
        System.out.println(immutableUser.getName());
        // - 단, final을 붙였다고 무조건 불변 객체가 되는 것은 아니다.
        // - 객체를 필드로 가지는 경우, 참조 변수만 final이면 내부 객체의 값이 변경될 수 있다.
        // - 따라서, 내부에 보관하는 가변 객체도 변경할 수 없는 형태로 관리해야 한다.

        // - 불변 객체의 장점
        // - 1. 객체의 상태를 예측하기 쉽다
        // - 2. 여러 스레드에서 공유할 때 동기화 부담을 줄일 수 있다.
        // - 3. 예상하지 못한 상태 변경을 방지할 수 있다.
        // - 4. 테스트와 디버깅이 쉬워진다.

        // final
        // - 세 가지 사용 방법을 확실하게 구분하자
        // 1. final 변수
        // - 한 번 값을 할당하면 다시 할당할 수 없다.
        final int age = 25;
        // age = 30; // 컴파일 에러
        // - 참조 변수에도 사용할 수 있다.
        final User finalUser = new User("철수", age, List.of("축구"));
        // user2 = new User("영희"); // 컴파일 에러
        // - 단, 참조하는 객체 자체가 불변이 되는 것은 아니다.
        // 2. final 메서드
        // - 자식 클래스에서 해당 메서드를 오버라이딩 할 수 없다.
        // 3. final 클래스
        // - 상속할 수 없는 클래스

        // equals()
        User user1 = new User("철수", 25, List.of("축구"));
        User user2 = new User("철수", 25, List.of("축구"));
        // - 두 참조 변수가 동일한 객체를 가리키는지 비교
        System.out.println(user1 == user2);
        // - 객체의 논리적 동등성을 비교
        // -> 직접 오버라이딩하지 않으면 기본적으로 객체의 참조를 비교한다.
        System.out.println(user1.equals(user2));
        
        // hashcode()
        // - HashMap과 HashSet 같은 Hash 기반 자료구조들은 객체를 찾을 때 hashCode()를 활용한다.
        // - 중요한 규칙: 두 객체가 equals() 기준으로 같다면, 반드시 같은 hashCode()를 반환해야 한다.
        // - 반대로, hashCode()가 같다고 해서 반드시 equals()도 true인 것은 아니다.
        // - 이러한 현상을 해시 충돌이라 하고, 서로 다른 두 객체가 우연히 같은 hashCode() 값을 가질 수 있다.

        // 리팩터링 (Refactoring)
        // - 프로그램의 외부 동작은 유지하면서, 내부 코드를 더 읽기 쉽고 관리하기 좋은 구조로
        // 개선하는 작업
        
        // 테스트 코드
        User user3 = new User(
            "철수",
            25,
            List.of("독서", "운동")
        );

        User user4 = new User(
            "철수",
            25,
            List.of("독서", "운동")
        );

        System.out.println(user3.equals(user4));
        System.out.println(user3.hashCode() == user4.hashCode());
        System.out.println(user3);

        // Q1. record와 일반 클래스의 차이는?
        // A1. record는 일반 클래스와 달리 직접 Getter와 생성자를 작성할 필요가 없다.
        // Q2. 불변 객체란 무엇인가?
        // A2. 생성 이후 내부 상태가 변경되지 않는 객체
        // Q3. final 참조 변수와 불변 객체는 어떤 차이가 있는가?
        // A3. final 참조 변수는 가리키는 객체를 바꿀 수 없는 것이다.
        // 객체 자체의 내부 상태가 변하지 않는 불변 객체와 애초부터 개념이 다르다.
        // Q4. final 메서드와 final 클래스의 의미는?
        // A4. final 메서드는 자식 클래스에서 오버라이딩 할 수 없고,
        // final 클래스는 다른 클래스가 상속할 수 없다.
        // Q5. equals()와 ==의 차이는?
        // A5. ==는 두 참조 변수가 동일한 객체를 가리키는지 비교하고
        // equals()는 두 객체의 논리적 동등성을 비교한다.
        // Q6. equals()를 재정의할 때 hashCode()도 함께 재정의해야하는 이유는?
        // A6. Hash 기반 자료구조가 값을 찾기 위해서는 equals가 같으면 hashCode도 같아야 한다.
        // Q7. hashCode()가 같으면 반드시 equals()도 true인가?
        // A7. 해시 충돌로 인해 같지 않을수도 있다.
        // Q8. 리팩터링이란 무엇인가?
        // A8. 프로그램의 외부 동작은 유지하면서, 내부 코드를 더욱 유지보수하기 쉽게 개선하는 것이다.
    }
}
