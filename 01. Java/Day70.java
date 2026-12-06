import java.util.ArrayList;
import java.util.List;

class Person {
    String name;

    Person(String name) {
        this.name = name;
    }
}

class Student {
    String name;

    Student(String name) {
        this.name = name;
    }
}

class Cache {
    private static final List<byte[]> cache = new ArrayList<>();

    public static void save() {
        cache.add(new byte[1024 * 1024]);
    }
}

public class Day70 {
    public static void main(String[] args) {
        // JVM, 메모리 구조, Garbage Collection
        // - Java는 내부적으로 메모리를 어떻게 사용하고 관리할까?
        
        // JVM(Java Virtual Machine)
        // - JVM(Java Virtual Machine)은 Java 바이트코드를 실행하는 가상머신
        // - Java 프로그램이 실행되는 과정은 다음과 같다.
        // - 1. Java 소스코드 작성
        // - 2. Java Compiler(javac)를 통해 바이트코드로 컴파일
        // - 3. Java Bytecode(.class) 생성
        // - 4. JVM이 클래스를 로딩하고 바이트코드 실행
        // - 5. 운영체제에서 프로그램 실행
        // - JVM은 운영체제에 맞게 구현되어 있기 때문에, 같은 바이트코드를 서로 다른 운영체제에
        // 에서 실행할 수 있다.

        // JVM의 주요 구성요소
        // 1. Class Loader
        // - 클래스 파일을 JVM에 로드
        // 2. Runtime Data Areas
        // - 프로그램 실행에 필요한 메모리 관리
        // 3. Execution Engine
        // - 바이트코드 실행
        // - 인터프리터와 JIT 컴파일러 등을 활용하여 코드 실행
        // 4. Garbage Collector
        // - 사용하지 않는 객체의 메모리 회수
        
        // JVM 메모리 구조
        // - JVM의 Runtime Data Areas를 자세히 살펴보자
        // - 1. Heap: 객체와 배열이 생성, 여러 스레드가 공유
        // - 2. Stack: 메서드 호출과 지역 변수 관리, 스레드별로 존재
        // - 3. Method Area: 클래스 메타데이터, 런타임 상수 풀 등 관리
        // - 4. PC Register: 각 스레드의 현재 실행 위치 관리
        // - 5. Native Method Stack: 네이티브 메서드 실행 관련 정보 관리
        
        // Stack과 Heap의 차이
        // - Stack과 Heap의 차이에 주목해야 한다.
        // - 다음 코드가 실행되면 개념적으로 다음과 같이 생각할 수 있다.
        // - 1. main() Stack 프레임에 age(25)와 person(객체 참조)이 생성된다.
        int age = 25;
        // - 2. Heap에 Person 객체가 생성된다.
        Person person = new Person("철수");
        // - 주목할 점:
        // - 1. age: 지역 변수, Stack 프레임에 저장
        // - 2. person: 객체를 가리키는 참조값 지역 변수, Stack 프레임에 저장
        // - 3. new Person(...): Heap에 객체 생성
        // - 4. name: 객체의 인스턴스 필드, 객체와 함께 관리
        // - 실제로는 JVM 구현과 최적화에 따라 달라질 수 있지만, 일반적인 개념 모델은 이러하다.

        // GC (Garbage Collector)
        // - Java는 개발자가 직접 객체 메모리를 해제하지 않아도 된다.
        // - JVM의 Garbage Collector가 더 이상 사용할 수 없는 객체를 찾아 메모리를 회수한다.
        person = null;
        // - 이 코드를 실행하면 객체를 가리키는 참조가 사라지기 때문에,
        // GC의 수거 대상이 될 수 있다.
        // - 주목할 점:
        // - 1. 참조가 사라졌다고 즉시 GC가 실행되는 것은 아님
        // - 2. GC의 실행 시점은 JVM이 결정함
        // - 3. System.gc()도 GC 실행을 보장하지 않음

        // GC의 기본 동작 원리
        // - GC는 일반적으로 다음 개념을 사용한다.
        // - 1. Reachability: GC Root에서 객체까지 도달할 수 있는지 판단
        // - 2. Mark: 살아 있는 객체를 표시
        // - 3. Sweep: 도달할 수 없는 객체의 메모리 회수
        // - 4. Compact: 필요한 경우 살아 있는 객체를 모아 메모리 단편화를 줄임
        // - 실제 알고리즘은 사용하는 Collector에 따라 달라진다.

        // GC가 회수하지 못하는 메모리 누수
        // - Java에서도 메모리 누수가 발생할 수 있다.
        // - 필요 없는 객체를 어떤 참조변수가 계속 참조하고 있는 경우, 
        // GC가 해당 객체들을 수거할 수 없을 수 있다.
        // - 이런 경우 메모리가 부족해지면 OutOfMemoryError가 발생할 수 있다.

        // 1. 객체 참조 이해
        // - a는 new Student의 객체를 가리키는 참조변수다.
        Student a = new Student("철수");
        // - b는 a가 가지고 있던 주소를 대입받았다.
        // - 이제 a와 b는 같은 객체를 가리킨다.
        Student b = a;
        b.name = "영희";
        // - 두 참조변수는 같은 객체를 가리키고 있다
        // - 따라서 출력값도 동일하다.
        System.out.println(a.name);
        System.out.println(b.name);
        // - a를 null로 만들어도 주소만 사라졌을 뿐 객체는 사리지지 않는다.
        // - b는 정상적으로 동작한다.
        a = null;
        System.out.println(b.name);
        
        // 2. GC 대상 이해
        Student c = new Student("철수");
        Student d = new Student("영희");
        Student e = c;
        // - 참조 변수를 모두 지워버렸으니 모든 객체에 접근할 방법이 사라졌다
        // - 따라서 철수와 영희 모두 회수 대상이다
        c = null;
        d = null;
        e = null;

        // 3. 메모리 누수
        // - static 변수 cache가 객체를 계속 가리키고 있으므로 GC가 회수할 수 없다.
        // - 따라서 OutOfMemory가 발생할 수 있다.
        // cache.save();

        // Q1. Stack과 Heap의 가장 큰 차이는 무엇인가?
        // A1. Stack에는 지역 변수가 생성되고, Heap에는 객체와 배열이 생성된다.
        // Q2. Java에서는 왜 개발자가 직접 객체 메모리를 해제하지 않아도 되는가?
        // A2. GC가 알아서 사용할 수 없는 객체를 수거한다.
        // Q3. 참조 변수를 null로 만들면 객체가 즉시 삭제되는가?
        // A3. 더이상 객체를 참조할 수 있는 변수가 없으면 GC에 의해 수거될 수 있으나,
        // 곧바로 수거되는 것은 아니다.
        // Q4. Java에서도 메모리 누수가 발생할 수 있는 이유는 무엇인가?
        // A4. 객체가 GC Root로부터 도달 가능한 상태로 계속 참조되고 있다면,
        // 더 이상 사용하지 않는 객체라도 GC가 수거하지 못할 수 있다.        
    }
}
