import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Day67 {
    private static final Object lock1 = new Object();
    private static final Object lock2 = new Object();
    private static final Lock reLock1 = new ReentrantLock();
    private static final Lock reLock2 = new ReentrantLock();
    private static boolean ready = false;
    public static void main(String[] args) throws InterruptedException {
        // Deadlock과 동시성 문제
        
        // 교착상태 (Deadlock)
        // - 두 개 이상의 스레드가 서로 상대방이 가진 자원을 기다리며
        // 영원히 진행하지 못하는 것
        // - Thread A와 Thread B를 생각해보자
        // - 1. Thread A는 Lock 1을 가지고 Lock 2를 기다리고 있다.
        // - 2. Thread B는 Lock 2를 가지고 Lock 1을 기다리고 있다.
        // - 두 스레드 모두 상대방이 가진 Lock이 풀리기를 기다리고 있기 때문에
        // 작업이 진행되지 않는다.

        // Deadlock이 발생할 위험이 있는 코드
        Thread thread1 = new Thread(() -> {
            synchronized(lock1) {
                System.out.println("Thread A: lock1 획득");
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e ) {
                    Thread.currentThread().interrupt();
                    return;
                }
                System.out.println("Thread A: lock2 대기");
                
                synchronized(lock2) {
                    System.out.println("Thread A: lock2 획득");
                }
            }
        });
        Thread thread2 = new Thread(() -> {
            synchronized(lock2) {
                System.out.println("Thread B: lock2 획득");
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e ) {
                    Thread.currentThread().interrupt();
                    return;
                }
                System.out.println("Thread B: lock1 대기");
                
                synchronized(lock1) {
                    System.out.println("Thread B: lock1 획득");
                }
            }
        });
        // Deadlock 발생시 JVM 종료를 막는다.
        thread1.setDaemon(true);
        thread2.setDaemon(true);
        // thread1.start(); thread2.start();
        // thread1.join(); thread2.join();

        // Deadlock이 발생하는 4가지 조건
        // - Deadlock이 발생하기 위한 4가지 조건을 Coffman Conditions이라고 부른다.
        // - 1. 상호 배제 (Mutual Exclusion): 
        // - 하나의 자원을 한 번에 하나의 스레드만 사용할 수 있다.
        // - 예를 들어, lock은 한 번에 하나의 스레드만 해당 들고있을 수 있다.
        // - 2. 점유 대기 (Hold and Wait):
        // - 스레드가 이미 하나의 자원을 점유한 상태에서 다른 자원을 기다린다.
        // - 예를 들어, lock1을 보유한 상태에서 lock2를 기다릴 수 있다.
        // - 3. 비선점 (No Preemption):
        // - 다른 스레드가 보유한 자원을 강제로 빼앗을 수 없다.
        // - 에를 들어, Thread A가 가진 lock을 Thread B가 뺏어갈 수 없다.
        // - 4. 순환대기 (Circular Wait):
        // - 스레드들이 서로가 보유한 자원을 순환적으로 기다린다.
        // - 예를 들어, Thread A가 Thread B가 가진 lock을 기다리는 동시에 
        // Thread B는 Thread A가 가진 lock을 기다린다.
        // 단, 네가지 조건 중 하나라도 깨지면 Deadlock을 방지할 수 있다.

        // Deadlock 예방 방법
        // - 실무에서는 애초에 발생하지 않도록 설계하는 것이 중요하다.
        // 1. Lock 획득 순서 통일
        // - 모든 스레드가 Lock을 동일하 순서로 획득하도록 만든다.
        // - 예를 들어, Thread A와 Thread B가 모두 lock1을 획득한 후 lock2를 획득할 수 있게 한다.
        // -> 순환 대기 조건을 깨뜨리게 된다.
        thread1 = new Thread(() -> {
            synchronized(lock1) {
                System.out.println("Thread A: lock1 획득");
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e ) {
                    Thread.currentThread().interrupt();
                    return;
                }
                System.out.println("Thread A: lock2 대기");
                
                synchronized(lock2) {
                    System.out.println("Thread A: lock2 획득");
                }
            }
        });
        thread2 = new Thread(() -> {
            synchronized(lock1) {
                System.out.println("Thread B: lock1 획득");
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e ) {
                    Thread.currentThread().interrupt();
                    return;
                }
                System.out.println("Thread B: lock1 대기");
                
                synchronized(lock2) {
                    System.out.println("Thread B: lock2 획득");
                }
            }
        });
        thread1.start(); thread2.start();
        thread1.join(); thread2.join();
        // 2. 중첩 Lock 최소화
        // - Lock을 여러 개 중첩해서 사용하지 않도록 한다.
        // - 이러한 상황 자체를 줄이면 Deadlock 발생 가능성도 낮아진다.
        // - 특히, Lock을 보유한 상태에서 다음 작업을 수행하는 것에 조심해야한다.
        // - 1. 외부 API 호출
        // - 2. 데이터베이스 요청
        // - 3. 파일 입출력
        // - 4. 오래 걸리는 작업
        // 3. tryLock() 사용
        // - 일정 시간 동안 Lock을 획득하지 못하면 기다리는 것을 포기하게 만든다.
        // - 단, 모든 동시성 문제가 자동으로 해결되는 것은 아니기 때문에,
        // 작업 포기 후 데이터 상태가 일관되게 유지되는지도 고려해야 한다.
        boolean first = false;
        boolean second = false;
        try {
            first = reLock1.tryLock(1, TimeUnit.SECONDS);
            if (!first) {
                return;
            }
            second = reLock2.tryLock(1, TimeUnit.SECONDS);
            if (!second) {
                return;
            }
            System.out.println("작업 수행");
        } finally {
            if (second) {
                reLock2.unlock();
            }
            if (first) {
                reLock1.unlock();
            }
        }

        // Deadlock과 비슷하지만 다른 문제들
        // - 1. Livelock: 스레드들이 계속 상태를 변경하거나 양보하지만 실제 작업은 완료하지
        // 못하는 상태
        // - 예: 두 스레드가 서로 양보하느라 계속 재시도하지만 작업을 수행하지 못함.
        // - 2. Starvation: 다른 스레드들이 계속 자원을 선점해서 특정 스레드가 작업할 기회를
        // 얻지 못하는 상황
        // - 예: 우선순위가 높은 스레드들이 계속 실행되어 낮은 우선순위 스레드가 실행되지 못함

        // Deadlock을 확인하는 방법
        // - 1. jps 명령으로 실행 중인 java 프로세스의 pid를 확인한다.
        // - 2. jstack <PID>로 해당 jvm 스레드 정보를 출력한다.
        // - 3. 출력 내용에서 다음과 같은 문구를 발견하면 데드락을 의심할 수 있다.
        // - Found one Java-level deadlock:
        // - 또한 Blocked 상태의 스레드가 어떤 Lock을 기다리고 있는지도 확인할 수 있다.

        // Q1. Deadlock이 발생하기 위한 Coffman 조건이 아닌 것은?
        // A1. 선점 가능
        // Q2. Thread A가 lock1을 보유하고 lock2를 기다리며, Thread B가 lock2를 보유하고 lock1을 기다린다. 무엇인가?
        // A2. Deadlock
        // Q3. 모든 스레드가 Lock을 lock1 → lock2 순서로 획득하도록 하면 주로 어떤 조건을 깨뜨리는가?
        // A3. 순환 대기
        // Q4. tryLock(1, TimeUnit.SECONDS)의 특징은?
        // A4. 1초 후에도 획득하지 못하면 실패한다.
        // Q5. Livelock에 대한 설명으로 옳은 것은?
        // A5. 스레드가 계속 움직이지만 작업이 진전되지 않는다
        // Q6. Starvation이란 무엇인가?
        // A6. 특정 스레드가 실행 기회를 장기간 얻지 못하는 상태
        // Q7. Java의 synchronized Lock을 다른 스레드가 강제로 빼앗을 수 있는가?
        // A7. 불가능하다
        // Q8. Thread Dump에서 BLOCKED는 주로 어떤 상태인가?
        // A8. 모니터 Lock 획득을 기다리는 상태
        // Q9. Lock을 획득한 상태에서 외부 API 호출이나 긴 파일 입출력을 수행하는 것이 위험한 이유는?
        // A9. Lock 보유 시간이 길어져 다른 스레드의 대기가 늘어날 수 있어서
        // Q10. tryLock을 사용하면 동시성 문제가 모두 해결되는가?
        // A10. 아니다. 실패 시 데이터 일관성과 재시도 정책도 고려해야 한다
    }
}
