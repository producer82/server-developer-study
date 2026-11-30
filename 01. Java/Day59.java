class Worker extends Thread{
    private volatile boolean running = true;

    public void run() {
        System.out.println("작업 스레드 시작");
        while (running) { 
            System.out.println("작업 중...");
        }
        System.out.println("작업 스레드 종료");
    }

    public void stopWork() {
        running = false;
    }
}

class Counter {
    private volatile int count = 0;

    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}

public class Day59 {
    public static void main(String[] args) throws InterruptedException {
        // volatile과 메모리 가시성
        // 한 스레드가 값을 변경했는데, 다른 스레드가 그 변경된 값을 제대로 보지 못한다.
        
        // 메모리 가시성(Memory Visibility) 문제란?
        // - 다음 상황을 가정해보자.
        // - Thread A: running = false
        // - Thread B: while (running) { 작업 }
        // - 다른 스레드가 running을 false로 바꾸더라도 Thread B가 이를 확인하지 못한다면?
        // -> Thraed B가 무한 루프에 빠진다.

        // 왜 이런 일이 발생할 수 있을까?
        // - 스레드는 실행 과정에서 값을 여러번 읽고 쓴다. 
        // - 하지만, Java의 메모리 모델에서는 모든 읽기와 쓰기가 
        // 즉시 다른 스레드에 관찰된다고 보장할 수 없다.
        // - 개념적으로는 Thread A에서 running = false로 변경되어도 
        // Thraed B가 게속 이전 값 true를 읽을 수 있다.
        // - 이러한 JVM의 동작에는 컴파일러, JIT 최적화, CPU 동작, 
        // Java Memory Model 규칙이 함께 관련되어있다.

        // 즉, 메모리 가시성 문제란...
        // Java에서는 별도의 동기화가 없는 공유 변수에 대해 한 스레드가 실행한 변경이
        // 다른 스레드에게 언제 보일지 보장되지 않을 수 있다.
        Day59 example = new Day59();
        // false를 읽지 못해 프로그램이 종료되지 않을 수도 있다.
        // example.startWork();

        // volatile: 해결 방법
        // - Java에서는 공유 변수에 volatile 키워드를 사용하여 
        // 메모리 가시성을 확보할 수 있다.
        example.startVolatileWork();
        // 즉, volatile = 공유 변수의 변경 사항을 다른 스레드가 관찰할 수 잇도록
        // 가시성을 보장하는 키워드

        // 정확히 volatile은 무엇을 보장할까?
        // - 가시성 보장: 
        // 한 스레드가 volatile 변수에 쓴 값을 다른 스레드가 읽을 때 
        // 변경된 값이 관찰되도록 보장한다.
        // - 특정 메모리 재정렬 방지:
        // volatile은 해당 변수에 대한 읽기/쓰기와 관련된 메모리 순서 규칙을 제공한다.
        
        // volatile vs synchronized
        // - 가시성: 둘 다 보장
        // - 원자성: 단일 읽기/쓰기 수준, 코드 영역의 연산
        // - Lock: 사용하지 않음, Monitor Lock 사용
        // - 동시 실행 제한: 제한하지 않음, 같은 Lock의 임계 영역은 한번에 한 스레드
        // - 용도: 상태 변경 알림, 여러 연산을 안전하게 묶을 때

        // volatile을 사용하기 좋은 경우
        // - 작업 종료 여부를 나타내는 Flag
        // - 실행 상태 변경
        // - 단순한 공유 상태 전달
        // - 한 스레드가 값을 설정하고 다른 스레드가 읽는 구조
        // synchronized를 사용하기 좋은 경우
        // - 여러 변수를 함께 변경
        // - 공유 데이터의 복합 연산을 보호해야하는 경우
        // - 여러 작업을 하나의 작업으로 묶어야하는 경우   
        
        // 1. volatile로 작업 종료시켜보기
        Worker worker = new Worker();
        worker.start();
        Thread.sleep(1);
        System.out.println("Main Thread: 종료 신호 전달");
        worker.stopWork();
        worker.join();
        System.out.println("Main Thread: Worker 종료 확인");

        // 2. volatile이 원자성을 보장하지 않는다는 것을 확인하기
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
        // synchronized를 사용했을때만 값이 정상적으로 나온다.
        System.out.println(counter.getCount());

        // 3. 종료 플래그와 카운터는 왜 다를까? 
        // 각각 왜 volatile을 사용하거나 사용하기에 부족한가?
        // - 종료 플래그는 스레드 A에서 변경한 값을 스레드 B가 읽어야 프로그램이 정상적으로
        // 종료되는 상황이기 때문에, 메모리 가시성을 보장하는 volatile을 사용하는 것이 적절하다.
        // - 하지만, 카운터는 메모리 가시성 이전에 작업의 비원자성으로 인한 Lost Update를 막아야하기 때문에 
        // volatile로는 충분하지 않고, synchronize를 사용하여 한 번에 한 스레드만 작업할 수 있도록 하는 것이 적절하다.

        // Q1. 메모리 가시성(Memory Visibility)이란 무엇이며, 멀티스레드 환경에서 왜 중요한가?
        // A1. 메모리 가시성은 한 스레드가 변경한 공유 자원의 값을 다른 스레드가 제대로 관찰하지 못할 수도 있다는 것이다.
        // 멀티스레드 환경에서는 이러한 문제로 프로그램이 무한 루프에 빠지는 등 의도대로 동작하지 않을 수 있다.
        // Q2. volatile을 사용하면 어떤 문제를 해결할 수 있는가? 두 가지 핵심 기능을 설명해 봐.
        // A2. 메모리 가시성을 확보할 수 있으며, 메모리 순서 규칙을 제공해 특정 메모리의 재정렬을 방지할 수 있다.
        // Q3. 다음 코드는 Thread Safe한가?
        // private volatile int count = 0;
        // public void increment() {
        //     count++;
        // }
        // A3. Thread Safe하지 않다. 이 코드에서는 count가 비원자적인 작업이기 때문에 volatile로 충분하지 않고,
        // synchronize를 추가로 사용해야 한다.
        // Q4. volatile가 synchronized의 차이를 가시성, 원자성, Lock 관점에서 설명하라.
        // A4. volatile은 개별 읽기/쓰기 단위에서 가시성을 보장하고, synchrnoized는 코드 영역 단위에서 Lock을 통해 보장한다.
        // volatile이 원자성은 보장하지 않는데, 이로 인해 발생하는 Lost Update는 synchronized의 Lock을 사용해
        // 한 번에 한 스레드만 작업할 수 있도록하여 해결해야 한다.
        // Q5. 다음 코드에서 volatile이 필요한 이유를 설명하라.
        // class Worker { }
        // A5. running이 volatile하지 않다면 Main Thread가 stop을 호출하여 종료 플래그의 값을 변경해도 
        // 작업 스레드가 그 값을 확인한다고 보장할 수 없기 때문에 무한 루프에 빠질 수도 있다.
        // Q6. 다음과 같이 synchronized가 각각 별개의 메서드에 적용되어 있을 때, 왜 전체 작업이 Thread Safe하지 않을 수 있을까?
        // public synchronized boolean hasEnoughMoney(int amount) {
        //     return balance >= amount;
        // }
        // public synchronized void withdraw(int amount) {
        //     balance -= amount;
        // }
        // A6. hasEnoughMoney는 withdraw 전에 무조건 실행되어야 하기 때문에, 둘은 논리적으로 하나의 작업이다.
        // 하지만 두 메서드로 나뉘어져 있기 때문에 원자성을 위반하였고 Race Condition이 발생할 수 있다.   
        
    }

    private boolean running = true;
    // volatile 키워드를 붙이면 변수가 volatile이 된다.
    private volatile boolean vRunning = true;

    public void startWork() {
        Thread worker = new Thread(() -> {
            System.out.println("작업 시작");
            while (running) { }
            System.out.println("작업 종료");
        });
        worker.start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        running = false;
        System.out.println("running을 false로 변경");
    }

    public void startVolatileWork() {
        Thread worker = new Thread(() -> {
            System.out.println("volatile 작업 시작");
            while (vRunning) { }
            System.out.println("volatile 작업 종료");
        });
        worker.start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        vRunning = false;
        System.out.println("vRunning을 false로 변경");
    }
}
