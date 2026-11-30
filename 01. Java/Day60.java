class Worker extends Thread {
    @Override
    public void run() {
        System.out.println("작업 스레드 시작");
        try {
            while (true) {
                System.out.println("작업 중...");
                Thread.sleep(500);
            }
        }
        catch (InterruptedException e) {
            System.out.println("Worker: 인터럽트 감지");
            System.out.println("작업 스레드 종료");
            return;
        }
    }
}

public class Day60 {
    public static void main(String[] args) throws InterruptedException {
        // interrupt()와 스레드 종료 제어
        // 스레드를 안전하게 종료하는 방법을 알아보자

        // interrupt()
        // - 다른 스레드에게 인터럽트 요청을 전달하는 메서드
        // - 해당 Thread에 인터럽트 상태를 설정하거나, 대기 상태에서 깨우는 동작을 할 수 있다.
        // 중요한 점: interrupt()는 스레드를 강제로 죽이지 않고, 중단 요청을 전달한다.
        // - 인터럽트를 받고 어떻게 행동할지는 해당 스레드가 작성된 코드에 달려있다.
        // - 스레드는 인터럽트를 감지하고 스스로 종료하거나, 작업 정리, 요청 무시 등의
        // 지정된 절차를 수행할 수 있다.
        Thread worker = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                System.out.println("작업중: " + i);
                System.out.println("인터럽트 상태: " + Thread.interrupted());
            }
        });
        worker.start();
        // interrupt()를 했다고 worker 스레드가 종료되지 않는다.
        // 아직 인터럽트를 확인하고 종료하는 로직이 없기 때문이다.
        worker.interrupt();
        worker.join();

        // 인터럽트 상태
        // - Java Thread는 인터럽트 상태를 가지고 있다.
        // - 기본적으로 false(요청 없음)와 true(요청 전달됨)로 구분되며, 
        // interrupt()를 호출하면 일반적으로 이 상태를 true로 설정한다.
        // - 인터럽트 상태는 대표적으로 두 가지 메서드로 확인할 수 있다.

        // isInterrupted()
        // - 해당 Thread의 인터럽트 상태를 확인한다.
        // - 상태를 초기화하지 않는다.
        worker.interrupt();
        System.out.println(worker.isInterrupted()); 
        System.out.println(worker.isInterrupted()); 
        System.out.println("=========================");

        // Thread.interrupted()
        // - 현재 실행중인 Thread의 인터럽트 상태를 확인하고 상태를 초기화한다.
        // - 처음 인터럽트 상태만 true가 뜨고, 이후에는 초기화 되어 false가 된다.

        // interrupt()와 Blocking 상태
        // - Thread가 무언가를 기다리는 상태에서 인터럽트를 던지면 어떻게 될까?
        // - 대표적인 Blocking 메서드에는 다음이 있다.
        // - 1. Thread.sleep()
        // - 2. Thread.join()
        // - 3. Object.wait()
        worker = new Thread(() -> {
            try {
                System.out.println("대기 시작");
                Thread.sleep(5000);
                System.out.println("대기 완료");
            }
            catch (InterruptedException e){
                // 인터럽트를 다시 설정한다.
                // Thread.currentThread().interrupt(); 
                // 인터럽트 상태를 확인해보면 예외가 발생했음에도 true라고 표시된다.
                System.out.println("인터럽트 발생!");
            }
        });
        worker.start();
        Thread.sleep(1000);
        // 원래는 5초를 기다려야 하지만, 인터럽트가 전달되면 대기가 깨지고
        // InterruptException이 발생한다.
        worker.interrupt();
        // Thread.sleep() 중 인터럽트가 발생하여 InterruptedException이 던져지면
        // 인터럽트 상태는 일반적으로 false로 초기화된다.
        worker.join();
        System.out.println(worker.isInterrupted());
        System.out.println("======================");

        // InterruptException의 처리 방법
        // - 인터럽트 발생 예외를 그냥 무조건 무시하면 안된다.
        // - 인터럽트 요청을 받은 이유에 따라 적절하게 처리해야 한다.
        // - 1. 작업을 종료하기:
        // 작업 종료가 목적이라면 인터럽트 발생 시 종료한다.
        // - 2. 인터럽트 상태를 복원하기:
        // 인터럽트를 요청한 코드가 인터럽트 상태를 확인하고 처리할 수 있도록 상태를 복원한다.
        // 인터럽트 예외가 발생하면 상태가 초기화되기 때문에, interrupt()를 다시 호출하여
        // 상태를 true로 만들어줘야 한다.
        // - 3. 기타
        // 필요한 상황에 따라 적절한 처리를 한다.

        // volatile 종료 플래그 vs interrupt()
        // - 이전에 배운 스레드 종료 방식과 인터럽트를 비교해보자.
        // 방식 A: volatile 플래그
        // - 장점: 구조가 간단함, 종료 조건이 명시적, 원하는 상태의 추가가 쉬움
        // - 단점: Blocking 상태에 빠져 있는 스레드의 대기를 직접 깨우지 못할수도 있음,
        // 별도의 종료 플래그를 관리해야함
        // 방식 B: interrupt()
        // - 장점: 표준 메커니즘 활용, 대기 중인 Thread를 깨울 수 있음, 별도 플래그 필요 없음
        // - 단점: 강제 종료가 아님, 처리 코드가 필요, 예외 처리가 정확해야함.

        // interrupt()로 Worker 종료시켜보기
        worker = new Worker();
        worker.start();
        System.out.println("Main Thread: 인터럽트 전달");
        worker.interrupt();
        worker.join();
        System.out.println("Main Thread: Worker 종료 확인");

        // Q1. interrupt()는 Thread를 강제 종료시키는 메서드인가?
        // A1. 아니다. interrupt()는 인터럽트 요청을 전달하고 스레드가 지정된 루틴을 수행하도록 명령한다.
        // Q2. Interrupt Flag란 무엇이며, interrupt()를 호출하면 어떤 변화가 발생하는가?
        // A2. 인터럽트 요청이 발생했는지를 판단하는 Flag이며, interrupt()를 발생하면 true로 설정된다.
        // Q3. isInterrupted()와 Thread.interrupted()의 차이는?
        // A3. 둘 다 인터럽트 상태를 확인하는 메서드지만, isInterrupted()는 인터럽트 상태를 변경하지 않는다.        
        // 반면, Thread.interrupted()는 인터럽트 상태를 확인한 후 초기회시킨다.
        // Q4. Thread가 Thread.sleep(10000)으로 대기 중일 때 다른 Thread가 interrupt()를 호출하면 어떤 일이 발생하는가?
        // A4. InterruptedException이 발생한다.
        // Q5. InterruptedException을 처리한 뒤 다음 코드가 실행되면 출력은 어떻게 될까?
        // try {
        //     Thread.sleep(5000);
        // } catch (InterruptedException e) {
        //     System.out.println(Thread.currentThread().isInterrupted());
        //     Thread.currentThread().interrupt();
        //     System.out.println(Thread.currentThread().isInterrupted());
        // }
        // A5. false가 출력된 후 true가 출력된다. InterruptedException이 발생하면 인터럽트 상태가 초기화 되어 
        // false가 출력되는데, 이후 인터럽트 상태를 재설하였으므로 true가 출력된다.
        // Q6. Day59에서 배운 volatile boolean running 방식과 오늘 배운 interrupt() 방식은 어떤 차이가 있을까?
        // A6. 종료 플래그를 사용하는 방식은 스레드가 Blocking 상태일 때 스레드를 깨울 수 없지만,
        // 인터럽트 방식은 스레드를 깨울 수 있다.
        // Q7. 다음 코드는 인터럽트 요청을 받더라도 종료되지 않을 가능성이 있다. 왜?
        // Thread worker = new Thread(() -> {
        //     while (true) {
        //         System.out.println("작업 중...");
        //     }
        // });
        // worker.start();
        // worker.interrupt();
        // A7. 인터럽트 요청에 대한 처리 루틴이 없다. 다음과 같이 수정해야 종료시킬 수 있다.
        // Thread worker = new Thread(() -> {
            // while (!Thread.currentThread().isInterrupted()) {
            //     System.out.println("작업 중...");
            // }
        // });
        // worker.start();
        // worker.interrupt();
    }
}  
