import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Day62 {
    public static void main(String[] args) throws InterruptedException, ExecutionException, TimeoutException {
        // Callable, Future, 작업 결과와 취소
        
        // Runnable vs Callable
        // 1. Runnable
        // - Runnable은 작업을 실행하지만 결과를 반환하지는 않는다.
        // - 결과를 전달하기 위해서는 별도의 변수나 객체를 공유해야 하는데,
        // 멀티스레드 환경에서는 공유 자원 문제가 생길 수 있다.
        // 2. Callable
        // - Callable은 작업을 실행하고 결과를 반환한다.
        // - Callable 또한 작업을 정의할 뿐, 실행하기 위해서는 ExecutorService에 
        // 제출해야 한다.
        
        // Future
        // - 미래에 완료될 작업의 결과를 다루는 객체
        // - Callable을 ExecutorService에 제출하면 Future를 반환받을 수 있다.
        // - 작업을 제출한 시점에는 아직 결과가 없을 수 있기 때문에, 다음 행동을 할 수 있다.
        // - 1. 결과가 나왔는지 확인
        // - 2. 결과 기다리기
        // - 3. 작업 취소하기
        // - 4. 작업이 취소되었는지 확인
        ExecutorService executor = Executors.newFixedThreadPool(3);
        Callable<Integer> task = () -> {
            System.out.println("작업 중인 스레드: " + Thread.currentThread().getName());
            Thread.sleep(2000);
            return 500;
        };
        Future<Integer> future = executor.submit(task);
        System.out.println("작업 제출 완료");
        // 결과가 나왔는지 확인: isDone()
        // - isDone()은 작업이 완료되었는지 확인한다.
        // - 작업이 정상적으로 취소되어도 isDone()은 true로 표시된다.
        System.out.println("작업이 끝났는가?: " + future.isDone());
        // 작업이 취소되었는지 확인:
        // - isCancelled()는 작업이 취소되었는지 확인한다.
        System.out.println("작업이 취소되었는가?: " + future.isCancelled());
        // 결과 기다리기: get()
        // - get()은 작업이 끝날 때까지 현재 스레드를 기다리게 한다. (Blocking)
        // - 따라서, Future를 사용한다고 무조건 비동기 처리가 되는 건 아니다.
        Integer result = future.get();
        System.out.println("결과: " + result);
        System.out.println("=======================");

        // - get()은 작업이 끝날때까지 무한 대기하는 것을 방지하기 위해 timeout을 설정할 수 있다.
        // - 시간이 초과되면 TimeoutException을 던진다.
        Future<String> future2 = executor.submit(() -> {
            Thread.sleep(5000);
            return "작업 완료";
        });
        try {
            String result2 = future2.get(2, TimeUnit.SECONDS);
            System.out.println(result2);
        }
        catch (TimeoutException e) {
            System.out.println("시간 초과: 아직 작업이 끝나지 않음");
        }  
        catch (InterruptedException e) {
            System.out.println("취소 신호 감지");
            Thread.currentThread().interrupt();
        }
        // - 하지만, TimeoutException이 발생했다고 해서 작업 자체가 자동으로
        // 취소되지는 않는다.
        // 작업 취소하기: cancel()
        // - Future의 작업을 취소하며, boolean 값을 전달할 수 있다.
        // - 인수에 따라 취소 요청 방식이 달라진다.
        System.out.println("작업 취소 요청");
        boolean isCancelled = future2.cancel(false);
        // - 아직 실행되지 않은 작업: 취소 가능
        // - 이미 실행 중인 작업: 인터럽트하지 않음
        // - 즉, 작업이 계속 실행될 수 있음
        future2.cancel(true);
        // - 아직 실행되지 않은 작업: 취소할 수 있음
        // - 이미 실행 중인 작업: 실행 중인 스레드에 interrupt를 요청함
        // - 작업이 interrupt에 반응한다면 종료할 수 있음
        // - 즉, 강제로 작업을 죽이지 않음.
        System.out.println("취소 요청 결과: " + isCancelled);
        // cacnel()이 true를 반환했다고 작업이 무조건 멈췄다는 뜻이 아니라,
        // Future 관점에서 취소 상태가 되었음을 의미한다는 사실을 유의해야 한다.
        // 실제 취소 여부는 인터럽트 루틴에 달려있다.

        // 취소된 작업에 get() 호출하기
        try {
            String result2 = future2.get();
            System.out.println(result2);
        }
        catch (CancellationException e) {
            System.out.println("작업이 취소됨");
        }
        // 즉, get()은 네 가지 상황을 고래해야 한다.
        // 1. 정상 완료: 결과 반환
        // 2. 작업 실패: ExecutionException
        // 3. 작업 취소: CancellationException
        // 4. 현재 스레드 인터럽트: InterruptedException
        // 5. 시간 제한 설정 + 시간 초과: TimeoutException    
        System.out.println("=======================");    

        // 작업 취소 예제
        Future<?> cancelTask = executor.submit(() -> {
            for (int i = 0; i < 100; i++) {
                System.out.println("반복 횟수: " + i);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println("취소 신호 감지");
                    return;
                }
            }
        });
        Thread.sleep(2000);
        cancelTask.cancel(true);
        System.out.println("작업 완료 상태: " + cancelTask.isDone());
        System.out.println("작업 취소 상태: " + cancelTask.isCancelled());
        System.out.println("=======================");
        
        // Future의 예외 처리
        // - Callable 작업 내부에서 예외가 발생하면, 그 예외를 Future에 기록한다.
        // - 이후 get()을 호출하면 ExecutionException을 통해 확인할 수 있다.
        future = executor.submit(() -> {
            throw new IllegalArgumentException("잘못된 입력");
        });
        try {
            result = future.get();
        }
        catch (ExecutionException e) {
            System.out.println("실행 중 예외 발생");
            System.out.println("원인: " + e.getCause());
        }
        // - 작업이 별도의 스레드에서 실행되기 때문에, 작업 스레드에서 발생한 예외를
        // 호출한 쪽에서 get()을 통해 확인할 수 있도록 Future가 전달해준다.

        // 실무의 관점에서는?
        // - 금융 서비스에서 계좌 정보를 조회한다고 가정해보자.
        // - Future를 활용하면 다음과 같은 흐름을 만들 수 있다.
        // - 1. 계좌 조회를 비동기 작업으로 제출
        // - 2. 다른 작업을 먼저 수행
        // - 3. 결과가 필요한 시점에 get()으로 받기
        // - 4. 응답이 너무 늦으면 timeout
        // - 5. 더이상 필요 없으면 cancel
        // - 6. 작업 실패 시 ExecutionException 처리
        // - 다만, get()을 무분별하게 호출하면 비동기의 이점이 줄어들 수 있다.
        executor.shutdown();

        // Q1. Runnable과 Callable의 가장 큰 차이점은 무엇인가?
        // A1. Callable은 Future 형태로 값을 반환할 수 있다. Runnable은 그렇지 않다.
        // Q2. Future는 어떤 역할을 하는 객체인가?
        // A2. Future는 미래에 완료될 작업의 결과를 다루는 객체다.
        // Q3. future.get()을 호출하면 작업이 끝나지 않은 경우 어떻게 되는가?
        // A3. 작업이 끝날때까지 대기한다. (Blocking)
        // Q4. isDone()이 true여도 작업이 실패했을 수 있는 이유는?
        // A4. isDone()이 반환하는 값은 Future 관점에서 완료되었다는 의미이기 때문이다.
        // 따라서, 정상 완료뿐만 아니라 예외 발생 또는 취소된 경우도 포함한다.
        // Q5. get(2, TimeUnit.SECONDS)에서 TimeoutException이 발생해도 작업이 계속 실행될 수 있는 이유는?
        // A5. TimeoutException이 발생했다고 작업이 취소되는 것은 아니기 때문이다.
        // Q6. cancel(false)와 cancel(true)의 차이는 무엇인가?
        // A6. cancel(false)는 이미 실행중인 작업에 대해 인터럽트를 하지 않고,
        // cancel(true)는 이미 실행중인 작업에 대해 인터럽트로 취소 요청을 보낸다.
        // Q7. cancel(true)는 작업을 강제 종료하는가? 그렇지 않다면 실제로 무엇을 하는가?
        // A7. 인터럽트 요청만 보낼 뿐이지, 작업을 강제 종료하지 않는다.
        // 작업이 실제로 종료되는 것은 인터럽트 루틴에 달려있다.
        // Q8. cancel()이 true를 반환했다는 것은 작업 스레드가 즉시 종료되었다는 뜻인가?
        // A8. 종료되지 않았을 수도 있다. cancel()이 반환하는 것은 Future 관점에서 취소되었다는
        // 의미이기 때문이다.
        // Q9. Callable 내부에서 에외가 발생하면 get()에서 어떤 예외를 확인하게 되는가?
        // 실제 예외는 어떻게 확인하는가?
        // A9. ExecutionException이 발생하고, 실제 예외는 getCause()를 통해 확인할 수 있다.
        // Q10. 이미 취소된 Future에 get()을 호출하면 어떤 예외가 발생하는가?
        // A10. CancellationException
    }
}
