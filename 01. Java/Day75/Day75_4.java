public class Day75_4 {
    public static void main(String[] args) {
        // 문제 1. Thread와 동기화 (5점)
        // - 1-1. Thread와 Runnable의 차이는?
        // - Thread는 상속받을 수 있는 클래스 형태고, Runnable은 인터페이스 형태다.
        // - 1-2. 여러 스레드가 동시에 다음 코드를 실행하면 어떤 문제가 발생할까?
        // class Counter {
        //     int count = 0;
        //     public void increment() {
        //         count++;
        //     }
        // }
        // - 작업의 비원자성으로 인해서 Lost Update와 Race Condition이 발생할 수 있다.
        // - 1-3. synchronized를 사용하면 이 문제를 어떻게 해결할 수 있을까?
        // - increment() 전체를 synchronized로 보호하면 한 번에 한 스레드만 메서드를 
        // 실행할 수 있다.

        // 문제 2. volatile과 AtomicInteger (5점)
        // - 2-1. volatile은 어떤 문제를 해결하기 위해 사용하는 키워드일까?
        // - 메모리 가시성 문제를 해결하기 위해 사용하는 키워드이다.
        // 메모리 가시성 문제는 한 스레드가 변경한 내용을 다른 스레드가 관측할 수 없는 문제이다.
        // - 2-2. 다음 코드는 volatile만으로 충분할까?
        // class Counter {
        //     volatile int count = 0;
        //     public void increment() {
        //         count++;
        //     }
        // }
        // - 이 코드는 근본적으로 메모리 가시성만이 문제가 아니기 때문에 충분하지 않다.
        // Race Condition을 해결하기 위해 synchornized를 사용하거나, 작업의 원자성 확보를 위해
        // AtomicInteger 사용을 고려해야한다.
        // - 2-3. AtomicInteger는 어떤 원리로 동시성 문제를 해결할까?
        // - CompareAndSet을 통하여 현재 스레드가 수행한 작업이 제대로 반영되었는지 확인한다.
        // 제대로 반영되지 않았을 경우 반영될 때까지 작업을 수행한다.

        // 문제 3. ExecutorService와 Future (5점)
        // - 3-1. 직접 new Thread()를 반복해서 생성하는 것보다 ExecutorService를 사용하는 장점은?
        // - new Thread()는 개발자가 직접 스레드를 관리해야하지만, ExecutorService는 알아서 스레드를
        // 관리하기 때문에 개발자가 작업 구현에만 집중할 수 있다.
        // - 3-2. execute()와 submit()의 차이는?
        // - execute()는 Runnable을 실행하고 반환값이 없으며,
        // submit()은 Runnable 또는 Callable을 실행하고 Future를 반환한다.
        // - 3-3. Future.get()을 호출하면 어떤 일이 발생하는가?
        // - 작업이 완료될 때까지 대기했다가 작업이 완료되면 값을 가져온다.
        
        // 문제 4. JVM과 메모리 (5점)
        // - 4-1. JVM의 주요 메모리 영역인 Heap, Stack, Method Area의 역할은?
        // - Heap은 객체가 저장되는 곳다. Stack은 지역변수가 저장되는 곳이다. Method Area는 클래스 구조가 저장되는 곳이다.
        // - 4-2. Garbage Collection은 어떤 객체를 수거할까?
        // - GCRoot에서 접근할 수 없는 객체를 수거한다.
        // - 4-3. 다음 코드에서 메모리 누수가 발생할 가능성이 있는 이유는 무엇일까?
        // - data 변수가 계속 객체를 가리키고 있기 때문에, GC가 byte[1024 * 1024] 객체를 회수할 수 없다.
    }
}
