import java.util.concurrent.atomic.AtomicInteger;

class Counter {
    private AtomicInteger count = new AtomicInteger(0);

    public void increment() {
        // incrementAndGet이 원자적으로 값을 증가시킨다.
        // -> 여러 스레드가 동시에 호출해도 Lost Update가 발생하지 않는다.
        count.incrementAndGet();
    }

    public int getCount() {
        return count.get();
    }
}

public class Day65 {
    public static void main(String[] args) throws InterruptedException {
        // Atomic Class와 CAS(Compare-And-Set)
        // 멀티스레드 환경에서 공유 변수의 값을 안전하게 변경해보자

        // 왜 Atomic 클래스가 필요한가?
        // - 기존 변수의 연산은 하나의 원자적 연산이 아닌 경우가 존재한다.
        // -> Lost Update와 같은 문제가 발생할 수 있다.
        // - 이런 문제를 해결하는 방법 중 하나가 Atomic 클래스다.

        // Atomic 클래스란?
        // - 특정 변수에 대한 연산을 원자적으로 수행할 수 있도록 도와준다.
        // - 1. AtomicInteger: 원자적인 int 연산
        // - 2. AtomicLong: 원자적인 long 연산
        // - 3. AtomicBoolean: 원자적인 boolean 연산
        // - 4. AtomicReference: 객체 참조의 원자적 변경
        AtomicInteger number = new AtomicInteger(10);
        // 자주 사용하는 메서드
        // - 1. get(): 현재 값 반환
        // - 2. set(value): 값 설정
        // - 3. incrementAndGet(): 1 증가 후 반환
        // - 4. getAndIncrement(): 반환 후 1 증가
        // - 5. decrementAndGet(): 1 감소 후 반환
        // - 6. getAndAdd(value): 현재 값 반환 후 지정한 값만큼 증가
        // - 7. addAndGet(value): 저장한 값만큼 증가 후 반환
        // - 8. compareAndSet(expect, update): 현재 값이 예상값과 같으면 변경
        System.out.println(number.incrementAndGet());
        System.out.println(number.getAndIncrement());
        System.out.println(number.addAndGet(5));
        System.out.println(number.getAndAdd(5));
        // 반환 시점의 차이가 중요하다.

        // CAS(Compare-And-Set)
        // - 현재 값이 내가 예상한 값과 같다면 새로운 값으로 변경한다.
        number.set(10);
        // - 현재 값이 10인지 확인하고, 10이면 20으로 변경한다.
        // - 반환에 성공하면 true를 반환한다.
        System.out.println(number.compareAndSet(10, 20));
        System.out.println(number.get());
        System.out.println(number.compareAndSet(10, 30));
        System.out.println(number.get());
        
        // CAS의 특징
        // - CAS는 일반적으로 다음 세 가지를 하나의 원자적 연산으로 처리한다.
        // - 1. 현재 값 확인
        // - 2. 예상값과 비교
        // - 3. 새로운 값으로 변경
        // - 따라서 여러 스레드가 동시에 접근해도 Lost Update가 발생하지 않는다.

        // CAS 재시도 루프
        // - Lock을 걸지 않고 스레드 2개가 동시에 값을 변경하는 상황을 생각해보자.
        // - Thread A와 Thread B는 각자 어떤 공유 변수의 값을 1 증가시키려고 하고 있다.
        // - 어떻게 구현할 수 있을까?
        // - 1. Thread A와 Thread B가 현재 값(10)을 확인한다.
        // - 2. Thread A가 CAS(10, 11)을 시도하여 성공한다.
        // - 3. Thread B가 동시에 CAS(10, 11)을 시도하였지만 실패한다.
        // - 4. Thread B는 현재 값을 다시 확인하고 CAS(11, 12)에 성공한다.
        // - 이런 방식으로 값을 변경하는 것을 CAS 재시도 루프라고 한다.
        number.set(10);
        while (true) {
            // 지금 값을 불러오고
            int current = number.get();
            // 변경하고자 하는 값을 계산한다.
            int next = current + 1;
            // 해당 스레드가 값을 변경하는데 성공했다면 탈출한다.
            if (number.compareAndSet(current, next)) {
                break;
            }
        }
        System.out.println(number);

        // volatile과 Atomic의 차이
        // - volatile은 메모리 가시성과 읽기/쓰기의 원자성을 보장하지만, 
        // 연산의 원자성까지 보장하지는 않는다.
        // - Atomic은 가시성과 원자적 읽기/쓰기에 더불어 연산의 원자성도 보장한다.
        
        // Atomic과 synchronized의 차이
        // - 두 방식은 해결하려는 문제의 범위가 다르다.
        // - Atomic은 특정 변수의 연산을 보호하지만, synchronized는 코드 블록 또는 메서드를 보호한다.
        // - 따라서, synchronized는 전체 작업을 보호하는 방식에 적합하고
        // Atomic은 특정 변수를 보호하려는 경우에 적합하다.

        // Atomic 클래스의 한계
        // - 1. 여러 변수 사이의 일관성을 자동으로 보장하지 않는다.
        // - 2. CAS를 반복해서 실패하면 재시도가 계속 발생할 수 있다.
        // - 3. 복잡한 비즈니스 로직 전체를 보호하기에는 적합하지 않다.
        // - 4. 여러 연산을 하나의 트랜잭션처럼 묶어주지 않아.
        // - 에를 들어, 잔액과 거래 횟수를 각각 Atomic을 선언한다고
        // 두 값의 변경이 하나의 원자적 작업이 되지는 않는다.

        // AtomicInteger 테스트 해보기
        AtomicInteger number2 = new AtomicInteger(0);
        System.out.println(number2.incrementAndGet());
        System.out.println(number2.incrementAndGet());
        System.out.println(number2.incrementAndGet());
        System.out.println(number2.getAndIncrement());
        System.out.println(number2.getAndIncrement());
        System.out.println(number2.addAndGet(10));
        System.out.println(number2);

        // 멀티스레드 Counter 만들어보기
        Counter counter = new Counter();
        Thread thread1 = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                counter.increment();
            }
        });
        Thread thread2 = new Thread(() -> {
            for (int i = 0; i < 100000; i++) {
                counter.increment();
            }
        });
        thread1.start(); thread2.start();
        thread1.join(); thread2.join();
        System.out.println(counter.getCount());

        // Q1. count++가 원자적 연산이 아닌 가장 정확한 이유는?
        // A1. 읽기·증가·저장 과정이 분리되어 있기 때문에
        // Q2. AtomicInteger의 incrementAndGet()은 무엇을 반환할까?
        // A2. 증가한 후 값
        // Q3. getAndIncrement()의 동작으로 올바른 것은?
        // A3. 현재 값을 반환한 후 증가
        // Q4. compareAndSet(10, 20)이 성공하는 조건은?
        // A4. 현재 값이 10일 때
        // Q5. CAS에서 비교에 실패하면 일반적으로 어떻게 해야 할까?
        // A5. 최신 값을 다시 읽고 재시도
        // Q6. volatile int count에서 count++가 안전하지 않은 이유는?
        // A6. volatile은 가시성만 보장하고 복합 연산의 원자성은 보장하지 않기 때문에
        // Q7. AtomicInteger가 특히 적합한 상황은?
        // A7. 단순한 공유 숫자 카운터 증가
        // Q8. AtomicInteger와 synchronized의 차이에 대한 설명으로 옳은 것은?
        // A8. Atomic은 특정 변수의 원자적 연산에 적합하고 synchronized는 코드 영역을 보호할 수 있다
        // Q9. AtomicInteger의 getAndAdd(5)가 실행되면?
        // A9. 현재 값을 반환한 뒤 5 증가
        // Q10. Atomic 클래스를 사용해도 여러 변수 사이의 일관성이 자동 보장되지 않는 이유는?
        // A10. 각 Atomic 연산은 개별 변수 단위의 원자성을 제공하기 때문에
    }
}
