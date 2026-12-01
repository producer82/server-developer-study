import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Day61 {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // ExecutorService와 Thread Pool
        // 스레드를 효율적으로 관리하고 작업을 실행해보자
        // 실제 서버 개발에서 사용하는 작업 관리 방식

        // 지금까지 사용한 방식의 문제
        // - 작업마다 스레드를 할당하여 스레드를 무작정 많이 만들었다.
        // - 1. 스레드 생성과 종료에 비용 발생
        // - 2. 각 스레드가 메모리를 사용함
        // - 3. 너무 많은 스레드가 CPU를 점유하려 경쟁함
        // - 4. Context Switching이 과도해짐
        // - 5. 시스템 리소스가 부족해질 수 있음
        // - 6. 결론적으로 오히려 서비스가 느려질 수 있음
        // 결론은?: 작업의 개수와 스레드의 개수를 반드시 1:1로 만들 필요가 없다.

        // Thread Pool이란?
        // - 미리 생성하거나 필요에 따라 관리하는 스레드들을 모아두고,
        // 여러 작업을 효율적으로 처리하는 구조
        // 작업은 10개, Thread Pool의 스레드가 3개라고 가정해보자.
        // - 각 스레드가 할당된 작업을 끝내도 새로운 스레드를 만들지 않는다.
        // - 작업을 끝낸 스레드에는 다음 작업이 할당된다.
        // 즉, 작업은 10개지만, 실제 작업 실행은 3개의 스레드가 맡아서 한다.

        // Executor Framework란?
        // - Java는 스레드를 직접 관리하는 부담을 줄여주기 위해 Executor 계열 API를 제공한다.
        // - Executor의 ExecutorSerivce가 작업 제출, 실행 관리, Thread Pool 종료와 같은
        // 실질적인 기능을 제공한다.

        // 기존 방식
        // - 직접 Thread를 만들고 실행해야 한다.
        Thread thread = new Thread(() -> {
            System.out.println("작업 실행");
        });
        thread.start();
        thread.join();

        // ExecutorService 방식
        // - 직접 Thread를 생성하는 대신, Executor에 작업을 맡긴다.
        // - 개발자는 작업 내용에 집중하고, ExecutorService는 작업 실행과 스레드 관리에 집중한다.
        // Thread Pool 생성하기
        // - ExecutorService: 작업을 관리하는 객체
        // - Executors: ExecutorService를 생성하는 유틸리티 클래스
        // - newFixedThreadPool(3): 스레드 수를 3개로 제한한 Pool 생성
        ExecutorService executor = Executors.newFixedThreadPool(3);
        // - 동시에 최대 3개의 작업을 실행할 수 있다.
        // - 실행되지 못한 작업은 대기하고, 현재 작업이 끝나면 남은 작업들이 실행된다.
        // execute(): 단순 작업 실행시키기
        // - execute()는 Runnable 작업을 Executor에 제출한다.
        // - return이 없기 때문에 작업의 결과값을 직접 돌려받을 수 없다.
        // - 결과값이 필요 없는 작업, 로그 전송, 알림 처리, 단순 비동기 작업 등에 활용한다.
        executor.execute(() -> {
            System.out.println("작업 실행");
        });
        for (int i = 0; i < 10; i++) {
            int taskNumber = i;
            executor.execute(() -> {
                System.out.println(
                    "Task " + taskNumber + " 실행 - " + Thread.currentThread().getName()
                );
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    System.out.println("인터럽트 발생");
                    return;
                }
            });
        }
        // submit(): 작업을 제출하고 결과를 관리하기
        // - execute()와 비슷하지만, Future를 반환한다는 차이가 있다.
        // - Future는 제출한 작업의 진행 상태나 결과를 확인할 수 있는 객체다.
        // - Runnable이나 Callable을 제출할 수 있고, Callable은 결과값을 반환할 수 있다.
        Future<?> runnableFuture = executor.submit(() -> {
            System.out.println("작업 수행");
        });
        Callable<Integer> task = () -> { 
            Thread.sleep(1000);
            return 100;
        };
        Future<Integer> callableFuture = executor.submit(task);
        // get()으로 결과값을 받을 수 있다.
        // - get()을 호출하면 작업이 끝날 때까지 기다린다. (Blocking)
        // - Callable의 작업 결과를 get()으로 가져올 때는 
        // InterruptException과 ExecutionException에 대한 에외 처리가 필요하다.
        System.out.println(callableFuture.get());

        // Thread Pool의 생명 주기
        // - executor를 종료하지 않으면 Pool의 Thread들이 계속 살아서 새로운 작업을 기다릴 수 있다.
        // - 따라서, 작업을 모두 제출한 후에는 종료시켜야한다.
        // shutdown(): 정상적인 종료 요청
        // - 새로운 작업 제출을 거부한다.
        // - 이미 제출된 작업은 실행을 완료하도록 한다.
        // - 작업이 모두 완료되면 Thread Pool을 종료한다.
        // shutdownNow(): 즉시 중단 요청
        // - 새로운 작업 제출을 거부한다.
        // - 대기 중인 작업을 실행하지 않도록 반환하려고 시도한다.
        // - 실행 중인 작업에는 interrupt를 전달해 중단을 요청한다.
        // - interrupt를 사용한다 -> 즉, 스레드를 강제로 죽이는 기능은 아니다.
        // 우선 shutdown()으로 정상 종료를 시도하는 것이 좋다.
        // awaitTermination(): 종료될 때까지 기다리기
        // - shutdown()은 종료 요청을 전달하는 메서드고, Pool의 모든 작업이 끝났다는 의미가 아니다.
        // - 따라서, 종료 요청 후 종료될 때까지 기다리려면 awaitTermination()을 사용한다.
        // - 기다리는 메서드이기에 InterruptException이 발생할 수 있으므로 설계에 고려해야한다.
        for (int i = 0; i < 5; i++) {
            int num = i;
            executor.execute(() -> {
                System.out.println("작업 실행 " + num);
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    System.out.println("인터럽트 발생");
                    Thread.currentThread().interrupt();
                }
            });
        }
        executor.shutdown();
        try {
            if (executor.awaitTermination(5, TimeUnit.SECONDS)) {
                // 5초안에 종료되면 종료 완료를 출력
                System.out.println("Thread Pool 종료 완료");
            }
            else {
                // 5초 동안 종료되지 않으면 shutdownNow()로 중단 요청
                System.out.println("시간 초과 - 강제 종료 요청");
                executor.shutdownNow();
            }
        }
        catch (InterruptedException e) {
            // 기다리던 중 인터럽트가 발생하면 강제 종료 요청
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("============================");

        // 실전 예제: 주문 처리 작업 관리
        executor = Executors.newFixedThreadPool(3);
        for (int i = 1; i<= 10; i++) {
            int orderId = i;

            executor.execute(() -> {
                System.out.println("주문 " + orderId + " 처리 시작 - " +
                    Thread.currentThread().getName()
                );

                try {
                    Thread.sleep(1000);
                }
                catch (InterruptedException e) {
                    System.out.println("주문 처리 중 인터럽트");
                    Thread.currentThread().interrupt();
                    return;
                }

                System.out.println("주문 " + orderId + "처리 완료");
            });
        }
        executor.shutdown();
        System.out.println("Main: 모든 주문 작업 제출 완료");        
        
        // Thread Pool의 단점
        // - 작업 대기열이 제한 없이 커질 수 있다.
        // - 만약 서버에 작업이 계속 들어오는데, 처리 속도가 유입 속도를 따라가지 못한다면?
        // - 메모리 사용량 증가, 작업 지연 증가, 대기 시간 길어짐, 
        // 처리 성능 저하 등의 문제가 발생한다.
        // - 실제 서버에서는 Thread 수뿐만 아니라 여러가지를 고려해야 한다.

        // Q1. Thread Pool을 사용하는 이유는 무엇인가?
        // A1. 작업에 따라서 Thread를 계속 늘리지 않아도 되고, 스레드 관리를 Thread Pool에게 맡기면
        // 개발자는 작업 영역 개발에만 집중할 수 있게 된다.
        // Q2. ExecutorService는 어떤 역할을 담당하는 객체인가?
        // A2. 작업 제출, 실행 관리, Thread Pool 종료와 같은 스레드 관리를 맡는다.
        // Q3. newFixedThreadPool(3)은 어떤 의미인가? 작업 10개가 들어오면 어떻게 되는가?
        // A3. 스레드를 3개 사용하는 Thread Pool을 생성한다.
        // 작업 10개가 들어오면 우선 3개가 먼저 실행되고, 작업이 완료되는대로 남은 작업들이 실행된다.
        // Q4. execute()와 submit()의 가장 중요한 차이점은?
        // A4. submit()은 Future 형태의 반환값을 통해 작업의 상태와 결과를 받아볼 수 있다.
        // Q5. Future.get()을 호출하면 어떤 일이 발생할 수 있는가? 왜 Blocking이라 하는가?
        // A5. get()을 호출하면 작업이 종료될때까지 기다리게 된다.
        // 즉, 완료될때까지 다음으로 넘어갈 수 없으므로 BLocking이라고 한다.
        // Q6. shutdown()과 shutdownNow()의 차이는? shutdownNow()는 Thread를 무조건 죽이는가?
        // A6. shutdown()은 이미 제출된 작업은 완료하도록 허용하고,
        // shutdownNow()는 이미 실행중인 작업도 인터럽트 요청을 보내 종료하려 시도한다.
        // 하지만 shutdownNow()도 인터럽트 요청을 사용하기 때문에 스레드를 강제로 죽이지는 않는다.
        // Q7. 다음 코드에서 shutdown()을 호출했는데도 이미 제출된 작업들이 계속 실행될 수 있는 이유는 무엇인가?
        // A7. 이미 실행중인 작업에 대해 shutdown()은 실행을 완료하도록 허용한다.
    }
}
