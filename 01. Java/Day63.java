import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Day63 {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // ScheduledExecutorService
        // 서버에서 주기적으로 상태를 확인하거나, 특정 시간 후 작업을 실행하는 등
        // 장기적인 데이터 작업을 수행할 때 활용하는 개념

        // ScheduledExecutorService란?
        // - ExecutorService를 확장한 인터페이스다.
        // - 특정 시간 뒤 한 번 실행, 일정 시간 간격으로 반복 실행,
        // 일정 주기로 반복 실행 등의 예약 기능을 제공한다.
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        
        // schedule(): 일정 시간 후 한 번 실행하기
        Runnable task = () -> {
            System.out.println("2초 후 작업 실행");
            System.out.println(Thread.currentThread().getName());
        };
        // - 2초 뒤에 작업을 실행한다.
        // - 단, 2초 뒤에 실행하라는 뜻이지 정확히 2초에 실행된다는 보장은 없다.
        scheduler.schedule(task, 2, TimeUnit.SECONDS);
        System.out.println("예약 완료");
        Thread.sleep(4000);

        // scheduleAtFixedRate(): 일정 간격으로 반복 실행
        task = () -> {
            System.out.println("실행 시각: " + System.currentTimeMillis());
            try {
                Thread.sleep(500);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        };
        // - 1초 기다린 후, 3초 간격으로 task를 반복 실행한다.
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(task, 1, 2, TimeUnit.SECONDS);
        Thread.sleep(8000);
        future.cancel(false);
        
        // - 만약 작업 실행 시간이 반복 주기보다 길다면 어떻게 될까?
        Runnable delayTask = () -> {
            try {
                Thread.sleep(5000);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            System.out.println("작업 완료");
        };
        // - 작업이 오래걸려도 다음 실행과 이전 실행이 동시에 수행되지는 않는다.
        // - 이전 실행이 끝나야 다음 실행이 진행되므로, 반복은 2초지만 실제로는 가능한 시점에 다음 작업이 시작된다.
        // - 즉, Fixed Rate는 주기적인 실행 시작 시점을 기준으로 스케줄링할 뿐이지 
        // 작업 시작 시점을 보장하지는 않는다.
        future = scheduler.scheduleAtFixedRate(delayTask, 0, 2, TimeUnit.SECONDS);
        Thread.sleep(13000);
        // - 일정한 주기 유지가 중요한 작업에 적합하다.
        future.cancel(true);

        // scheduleWithFixedDelay(): 작업 완료 후 일정 시간 기다리기
        // - 첫 작업은 1초 뒤에 시작하고, 작업이 끝난 후 3초 대기하고 반복한다.
        // - Fixed Rate와 비슷하지만, Fixed Delay는 기준이 작업 완료 후이다.
        future = scheduler.scheduleWithFixedDelay(task, 1, 2, TimeUnit.SECONDS);
        Thread.sleep(8000);
        // - 작업 간 충분한 휴식이 필요한 작업에 적합하다.
        future.cancel(false);

        // ScheduledExecutorService도 Future를 반환한다.
        // - 예약 메서드들은 ScheduledFuture를 반환한다.
        // - ScheduluedFuture는 기존 Future를 확장한 인터페이스이기 때문에,
        // 기존의 결과, 취소, 상태 확인 기능을 사용할 수 있다.

        // Callable과 schedule()
        // - 3초 뒤 계산 작업을 실행하고 결과 100을 반환한다.
        Callable<Integer> callableTask = () -> {
            System.out.println("계산 작업 실행");
            return 100;
        };
        ScheduledFuture<Integer> integerFuture = scheduler.schedule(callableTask, 3, TimeUnit.SECONDS);
        System.out.println(integerFuture.get());

        // 예약된 작업 취소하기
        future = scheduler.schedule(task, 10, TimeUnit.SECONDS);
        // - 10초가 지나기 전에 취소하면 실행되지 않을 수 있다.
        // - 이미 실행 중인 작업을 취소하려면 cancel(true)와 인터럽트를 사용할 수 있다.
        future.cancel(false);

        // 반복 작업에서의 예외
        Runnable catchExceptionTask = () -> {
            try {
                System.out.println("예외 처리 작업 실행");
            }
            catch (Exception e) {
                throw new RuntimeException("오류 발생");
            }
        };
        // - 예외가 발생하면 해당 반복 이후의 실행이 억제된다.
        future = scheduler.scheduleAtFixedRate(catchExceptionTask, 0, 1, TimeUnit.SECONDS);
        // - 따라서, 반복 작업을 안정적으로 운영하기 위해서는 내부 에외 처리를
        // 고려해야 한다.
        Thread.sleep(4000);
        future.cancel(false);
        // 예외 발생시켜보기
        AtomicInteger count = new AtomicInteger(0);
        Runnable exceptionTask = () -> {
            if (count.incrementAndGet() >= 3) {
                throw new RuntimeException("오류 발생");
            }
            System.out.println("예외 작업 실행");
        };
        future = scheduler.scheduleAtFixedRate(exceptionTask, 0, 1, TimeUnit.SECONDS);
        Thread.sleep(4000);
        future.cancel(false);

        // ScheduledExecutorService 종료
        // - 주기적으로 반복되는 작업에서 shutdown은 어떨까?
        // - 예약된 반복 작업이 shutdown() 이후에도 계속 실행될지 여부는
        // ScheduledThreadPoolExecutor의 종료 정책에 따라 달라질 수도 있다.
        // 기본적으로는 기존 주기 작업이 계속 실행되지 않도록 처리된다.
        future = scheduler.scheduleAtFixedRate(task, 0, 1, TimeUnit.SECONDS);
        future.cancel(false);
        // - 따라서 종료 시 shutdown() 호출 외에도, 예약된 작업의 Future를 직접 취소하거나
        // 종료 정책을 명확히 설정하는 것이 안전하다.

        // 예제: 주기적인 서버 상태 점검
        // - 백엔드 서버에서 주기적으로 상태를 점검하는 상황을 가정해보자
        Runnable healthCheck = () -> {
            try {
                System.out.println("서버 상태 확인: " + Thread.currentThread().getName());
            }
            catch (Exception e) {
                System.out.println("점검 중 예외 발생: " + e.getMessage());
            }
        };
        future = scheduler.scheduleAtFixedRate(healthCheck, 2, 3, TimeUnit.SECONDS);
        Thread.sleep(7000);
        future.cancel(false);
        scheduler.shutdown();
        System.out.println("스케줄러 종료 요청");

        // Q1. ScheduledExecutorService는 기존 ExecutorSErvice와 어떤 차이가 있나?
        // A1. 예약 및 반복적인 작업을 수행할 수 있으며, 장기적인 관리에 사용한다.
        // Q2. schedule()은 어떤 기능을 수행하는가?
        // A2. 지정한 시간 이후에 작업을 한 번 실행한다.
        // Q3. scheduleAtFixedRate()에서 initialDelay와 period는 각각 무엇을 의미하는가?
        // A3. initialDelay 이후 최초로 작업이 시작되고, 
        // 작업 시작 기준 period만큼 대기한 후 작업을 반복한다.
        // Q4. scheduleAtFixedRate()와 scheduleWithFixedDelay()의 가장 중요한 차이는 무엇인가?
        // A4. FixedRate는 작업 시작 기준으로 반복하고, FixedDelay는 작업 종료 기준으로 반복한다.
        // Q5. 작업이 반복 주기보다 오래 걸리면 scheduleAtFixedRate()는 어떻게 동작하는가?
        // A5. 한 작업이 완료될때까지 다음 작업을 실행하지 않으며, 실행 시간이 오래걸리는 만큼 주기가 늘어날 수 있다.
        // Q6. 동일한 주기 작업이 이전 작업이 끝나기 전에 동시에 실행될 수 있는가?
        // A6. 이전 작업이 끝나기 전까지 다음 작업은 실행되지 않는다.
        // Q7. 반복 작업에서 예외가 발생하면 이후 예약된 실행은 어떻게 되는가?
        // A7. 예외가 발생되면 해당 반복 이후의 실행이 억제된다.
        // Q8. ScheduledFuture는 어떤 기능을 제공하는가?
        // A8. 기존 Future와 비슷하게 결과, 취소, 상태 확인 기능을 제공한다.
        // Q9. 예약된 작업을 중간에 취소하려면 어떤 메서드를 사용할 수 있는가?
        // A9. cancel()을 사용할 수 있다.
        // Q10. shutdown()을 호출하면 현재 실행 중인 작업을 강제 종료하는가?
        // A10. shutdown()은 현재 실행 중인 작업을 강제로 종료하지 않으며,
        // 실행중인 작업은 완료되도록 허용한다.
    }
}
