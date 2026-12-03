import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class Counter {
    private int count = 0;
    private final Lock lock = new ReentrantLock();

    public void increment() {
        lock.lock();
        try {
            count++;
        }
        finally {
            lock.unlock();
        }
    }

    public int getCount() {
        lock.lock();
        try {
            return count;
        }
        finally {
            lock.unlock();
        }
    }
}

public class Day66 {
    private static final Lock lock = new ReentrantLock();
    private static final Condition condition = lock.newCondition();
    private static boolean ready = false;
    private static int value;
    
    public static void main(String[] args) throws InterruptedException {
        // Lock & ReentrantLock
        // synchronized와 Atomic, CAS로 해결하기 어려운 세밀한 락 제어
        
        // synchronized의 제약
        // - synchronized는 특정 메서드, 코드 블록에 락을 걸어서 한 번에 하나의 스레드만
        // 접근할 수 있도록 한다.
        // - 하지만, synchronized에는 여러가지 제약이 있다.
        // - 1. Lock 획득을 기다리는 스레드를 세밀하게 제어하기 어렵다.
        // - 2. 일정 시간만 기다리도록 설정하기 어렵다.
        // - 3. Lock을 획득하려고 시도했다가 실패하면 다른 작업을 수행하는
        // 방식이 제한적이다.
        // - 4. 여러 종류의 대기 조건을 직접 관리하기 어렵다.
        
        // Lock 인터페이스
        // - synchronized의 제약사항을 보완하기 위해 Lock 기능을 더욱 유연하게 제공한다.
        // - 대표적인 구현체로 ReentrantLock을 사용한다.
        
        // 재진입(Reentrant)
        // - 이미 락을 획득한 스레드가 같은 락을 다시 획득하는 것
        // - methodB를 호출하는 methodA를 가정해보자.
        // - 1. Thread A가 methodA에 진입하여 lock을 획득한다.
        // - 2. methodB를 호출하여 Thread A가 metohdB로 진입한다.
        // - 3. Thread A는 methodB에서 같은 lock을 다시 획득한다.
        // - 4. 이후 method들이 종료되면 lock을 차례대로 반납한다.
        // - 즉, 재진입할 경우 락을 획득한 횟수만큼 반납해줘야한다.
        methodA();

        // ReentrantLock의 주요 메서드
        // - lock(): 락 획득, 다른 스레드가 보유 중이면 대기
        // - unlock(): 락 해제
        // - tryLock(): 기다리지 않고 락 획득 시도
        // - tryLock(time, unit): 지정한 시간 동안 락 획득 시도
        // - isLocked(): 락이 점유중인지 확인
        // - isHeldByCurrentThread(): 현재 스레드가 락을 보유중인지 확인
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

        // unlock()을 finally에서 호출해야하는 이유
        // - 코드를 실행하던 중 예외가 발생하면 어떻게 될까?
        // - 중간에서 실행이 멈춰 unlock()까지 실행되지 않을 수 있다.
        // -> 다른 스레드가 해당 Lock을 계속 획득하지 못하고 프로그램 전체가 멈춰버릴 수 있다.
        // 즉, 예외가 발생하더라도 반드시 실행되는 finally에서 Lock을 해제한다.

        // tryLock()
        // - 락 획득에 실패하면 다른 작업을 할 수 있다.
        // - 락을 획득할 수 있으면 true, 그렇지 않으면 false를 반환한다.
        thread1 = new Thread(() -> {
            if (lock.tryLock()) {
                try {
                    System.out.println("스레드1 락 획득 성공");
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } 
                finally {
                    lock.unlock();
                }
            }
            else {
                System.out.println("스레드1 락 획득 실패");
            }
        });
        thread2 = new Thread(() -> {
            if (lock.tryLock()) {
                try {
                    System.out.println("스레드2 락 획득 성공");
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } 
                finally {
                    lock.unlock();
                }
            }
            else {
                System.out.println("스레드2 락 획득 실패");
            }
        });
        thread1.start(); thread2.start();
        thread1.join(); thread2.join();
        // - Lock 획득 시도에 시간 제한을 둘 수 있다.
        // - 3초 안에 락을 획득하면 true, 그렇지 않으면 false를 반환한다.
        // - 단, 시간 제한이 있는 경우에는 InterruptedException을 발생시킬 수 있다.
        if (lock.tryLock(3, TimeUnit.SECONDS)) {
            try {
                System.out.println("락 획득 성공");
            } 
            finally {
                lock.unlock();
            }
        }
        else {
            System.out.println("락 획득 실패");
        }
        // tryLock()이 유용한 상황
        // - 특정 작업을 일정 시간 안에 처리해야 하는 경우
        // - 락 획득에 실패하면 다른 작업을 수행해야 하는 경우
        // - 여러 개의 락을 획득할 때 교착 상태 위험을 줄고 싶은 경우
        // - 인자를 사용하지 않는 tryLock()은 공정성 설정과 관계없이 Lock을 즉시 획득할 수 있다.

        // ReentrantLock의 공정성(Fairness)
        // - 공정한 락은 일반적으로 락을 오래 기다린 스레드가 먼저 락을 획득하도록
        // 대기 순서를 관리한다.
        // - 즉, 공정한 락(Fair Lock): 대기 순서를 고려하여 락 제공
        // - 공정하지 않은 락(Non-Fair Lock): 대기 순서를 보장하지 않음
        // - ReentrantLock은 락을 생성할 때 공정성 여부를 설정할 수 있다.
        // - 설정하지 않을 경우, 기본값은 false로 설정된다.
        // - 공정한 락을 만들고 싶은 경우 다음과 같이 할 수 있따.
        Lock fairLock = new ReentrantLock(true);
        // 무조건 공정한 락이 좋은가?
        // - 공정한 락은 대기 순서를 관리하는 비용이 발생하여 성능이 떨어질 수 있다.
        // - 따라서, 공정성이 반드시 필요한 상황이 아니라면 Non-Fair Lock을
        // 사용하는 경우도 많다.
        // - 시간 제한이 없는 tryLock()은 공정성과 관계없이 락을 즉시 획득하기 때문에,
        // 공정한 락을 사용할 경우에는 시간 제한이 있는 tryLock()을 고려해야 한다.
        
        // Condition
        // - 스레드가 특정 조건을 만족할 때까지 기다리거나, 다른 스레드에게
        // 대기 중인 작업을 진행하도록 알리는 기능
        // - Object의 wait(), notify(), notifyAll()과 비슷한 역할을 하지만,
        // Lock을 사용한다는 차이가 있다.
        // - 특정 조건이 충족될 때까지 스레드를 대기시키고, 다른 스레드가 조건을 만족시킨 경우
        // 다시 깨워주는 패턴을 자주 사용한다.
        thread1 = new Thread(() -> {
            producer(5);    
        });
        thread2 = new Thread(() -> {
            try {
                consumer();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        thread2.start();
        Thread.sleep(1000);
        thread1.start();

        // synchronized vs ReentrantLock
        // - 간단한 임계 영역 보호: synchronized
        // - 락 획득을 세밀하게 제어: ReentrantLock
        // - 조건에 따라 여러 스레드의 대기를 관리: Condition

        // Q1. ReentrantLock에서 Reentrant가 의미하는 것은?
        // A1. 같은 스레드가 동일한 락을 다시 획득할 수 있다
        // Q2. ReentrantLock의 lock()은 어떤 동작을 할까?
        // A2. 락을 획득할 때까지 대기할 수 있다
        // Q3. unlock()을 finally에서 호출하는 가장 중요한 이유는?
        // A4. 예외 발생 여부와 관계없이 락 해제를 보장하기 위해
        // Q4. tryLock()의 기본 동작은?
        // A4. 즉시 락 획득을 시도하고 성공 여부를 반환
        // Q5. ReentrantLock(true)의 의미는?
        // A5. 공정한 락을 사용한다.
        // Q6. ReentrantLock의 기본 생성자는 공정성을 어떻게 설정할까?
        // A6. 기본값 false
        // Q7. Condition의 await()가 호출되면?
        // A7. 대기하면서 락을 해제하고, 다시 진행할 때 락을 재획득한다
        // Q8. Condition의 signal()은 무엇을 할까?
        // A8. 대기 중인 스레드 하나를 깨울 수 있도록 신호를 보낸다
        // Q9. Condition에서 await()를 while문으로 감싸는 이유는?
        // A9. 깨어난 후에도 조건이 만족되지 않을 수 있기 때문에
        // Q10. synchronized와 ReentrantLock에 대한 설명으로 옳은 것은?
        // A10. ReentrantLock은 unlock()을 직접 관리해야 한다
    }
    
    // 특정 조건이 충족될때까지 스레드를 대기시키기
    public static void consumer() throws InterruptedException {
        lock.lock();
        try {
            // 조건이 만족되었는지 확인한다.
            // while을 사용하는 이유
            // - await에서 깨어났다나면 반복문에 의해 다시 조건이 확인딘다.
            // -> await에서 깨어났다고 해서 반드시 조건이 만족되었다는 보장이 없기 때문
            // - 다른 스레드가 조건을 다시 변경했거나, Spuirious Wakeup이 발생했을 수도 있다.
            while (!ready) {
                // 스레드를 대기시키고 락을 해제
                // -> 락을 해제시키지 않으면 다른 스레드가 조건을 만족시킬 수 없다.
                condition.await();
            }
            System.out.println("소비자 깨어남, 읽은 값: " + value);
            ready = false;
        }
        finally {
            lock.unlock();
        }
    }

    // 다른 스레드가 조건을 만족시키면 대기중인 스레드를 깨운다.
    public static void producer(int num) {
        lock.lock();
        try {
            // 공유 자원이 비어있으면 값을 채우고 스레드를 꺠운다.
            value = num;
            ready = true;
            System.out.println("생산자가 생산한 값: " + value);
            condition.signal();
        }
        finally {
            lock.unlock();
        }
    }

    public static void methodA() {
        lock.lock();
        try {
            System.out.println("methodA 실행");
            methodB();
        } finally {
            lock.unlock();
        }
    }

    public static void methodB() {
        lock.lock();

        try {
            System.out.println("methodB 실행");
        } finally {
            lock.unlock();
        }
    }
}
