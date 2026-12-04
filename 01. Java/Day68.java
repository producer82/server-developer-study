import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Day68 {
    public static void main(String[] args) {
        // CompletableFuture와 비동기 프로그래밍
        // - 여러 비동기 작업을 실행하고, 그 결과를 연결 조합하는 방법을 이해하자

        // 동기 vs 비동기
        // 1. 동기 방식:
        // - 작업 A가 끝나야 작업 B를 시작할 수 있다.
        // 2. 비동기 방식:
        // - 작업을 다른 스레드에 맡기고, 현재 스레드는 기다리지 않고 다음 작업을 진행한다.
        
        // CompletableFuture
        // - Java 8에서 도입된 비동기 작업 처리 도구
        // - 기존 Future와의 차이점: 
        // - 비동기 작업의 결과를 이어서 처리할 수 있다

        // supplyAsync()
        // - 결과를 반환하는 비동기 작업을 실행할 때 사용
        // - Supplier를 전달받아 작업을 실행하고 결과를 반환한다.
        CompletableFuture<String> supplyFuture = CompletableFuture.supplyAsync(() -> {
            System.out.println("작업 실행: " + Thread.currentThread().getName());
            return "회원 정보";
        });
        // - join()은 작업이 완료될 때까지 기다린 뒤 결과를 반환한다.
        // - get()과 비슷하지만 예외를 처리하는 방식이 다르다.
        System.out.println(supplyFuture.join());

        // runAsync()
        // - 결과를 반환하지 않는 비동기 작업을 실행할 때 사용
        // - Runnable을 전달받아 작업을 실행한다.
        CompletableFuture<Void> runFuture = CompletableFuture.runAsync(() -> {
            System.out.println("파일 저장 작업 실행");
        });
        runFuture.join();
        
        // thenApply()
        // - 비동기 작업이 완료된 후 그 결과를 가공하고 싶을 때 사용한다.
        supplyFuture = CompletableFuture.supplyAsync(() -> "Java")
            .thenApply(result -> result + " Backend");
        System.out.println(supplyFuture.join());
        // - 여러 작업을 연결할 수도 있다.
        supplyFuture = CompletableFuture.supplyAsync(() -> "Java")
            .thenApply(result -> result + " Backend")
            .thenApply(result -> result + " Spring");
        System.out.println(supplyFuture.join());

        // thenAccept()
        // - 이전 작업의 결과를 받아서 사용하지만, 새로운 결과는 반환하지 않는다.
        CompletableFuture<Void> supplyFuture2 = CompletableFuture.supplyAsync(() -> "주문 완료")
            // "주문 완료" String을 받아서 사용, 다만 결과를 반환 하지 않음
            .thenAccept(result -> {
                System.out.println(result);
            });
        supplyFuture2.join();
        
        // thenRun()
        // - 이전 작업의 결과를 사용하지 않고, 작업이 끝난 뒤 별도의 작업을 실행한다.
        supplyFuture2 = CompletableFuture.supplyAsync(() -> "주문 완료")
            // 이전 작업의 결과를 받을 수 없다. 다만, 작업이 끝나고 "알림 전송"을 출력한다.
            .thenRun(() -> {
                System.out.println("알림 전송");
            });
        supplyFuture2.join();

        // thenCompose()
        // - 이전 작업의 결과를 이용해서 새로운 CompletableFuture 작업을 연결할 때 사용
        // - 예를 들어, 회원 ID를 가져온 후 해당 ID로 주문 정보를 조회한다고 해보자
        CompletableFuture<String> userFuture = CompletableFuture.supplyAsync(() -> "user-100");
        CompletableFuture<String> orderFuture = userFuture.thenCompose(userId -> 
            // 해당 ID로 새로운 비동기 작업을 실행할 수 있다.
            CompletableFuture.supplyAsync(() -> userId + "의 주문 정보"));
        System.out.println(orderFuture.join());
        
        // thenApply()와 thenCompose()의 차이
        // - thenApply() 안에서 또 다른 CompletableFuture를 반환하면 중첩 구조가 생긴다.
        // -> 즉, Future 안에 Future가 들어가게 된다.
        // - thenCompose()는 중첩 구조를 평탄화하고, 비동기 작업을 이어붙인다.

        // thenCombine()
        // - 서로 독립적인 작업 두 개를 실행하고 결과를 합친다.
        // - 쇼핑몰에서 상품 정보와 회원 등급을 조회하는 경우를 생각해보자
        CompletableFuture<String> productFuture = CompletableFuture.supplyAsync(() -> "노트북");
        CompletableFuture<String> gradeFuture = CompletableFuture.supplyAsync(() -> "VIP");
        // - 두 작업이 모두 완료되면 thenCombine() 함수가 실행된다.
        CompletableFuture<String> resultFuture = productFuture.thenCombine(
            gradeFuture, 
            (product, grade) -> grade + " 회원의 구매 상품: " + product
        );
        System.out.println(resultFuture.join());
        // thenCompose()와 차이
        // - thenCompose() A가 끝나면 B를 시작하는 의존 관계
        // - thenCombine() A와 B를 독립적으로 실행한 후, 둘 다 끝나면 결과를 겨합

        // exceptionally()
        // - 예외가 발생했을 때 대체 결과를 반환한다.
        // - 예외가 발생하지 않으면 exceptionally()는 실행되지 않는다.
        // - 일반적인 try-catch만으로 비동기 작업에서 발생한 예외를 처리하기는 어렵기 때문에,
        // CompletableFuture의 에외 처리 메서드를 활용한다.
        CompletableFuture<Integer> priceFuture = CompletableFuture.supplyAsync(() -> {
            if (true) {
                throw new RuntimeException("상품 조회 실패");
            }
            return 5000;
        }).exceptionally(exception -> {
            System.out.println(exception.getMessage());
            return 0;
        });
        System.out.println(priceFuture.join() + "원");

        // handle()
        // - 정상적인 결과와 예외를 모두 처리할 때 사용한다.
        priceFuture = CompletableFuture.supplyAsync(() -> 5000)
            .handle((result, exception) -> {
                if (exception != null) {
                    return 0;
                }
                return result;
            });
        System.out.println(priceFuture.join() + "원");
        // exceptionally()와 차이
        // - handle(): 성공과 실패를 모두 처리한다.
        // - exceptioanlly(): 예외 발생 시 대체 결과를 반환한다.

        // CompletableFuture 작업의 실행 스레드
        // - 기본적으로 ForkJoinPool.commonPool()을 사용한다.
        // - 하지만, 실제 서버에서는 작업 특성에 따라 별도 Executor를 지정하는 것이 중요하다.
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            // executor를 지정한다.
            supplyFuture = CompletableFuture.supplyAsync(() -> {
                return "작업 실행";
            }, executor);
            System.out.println(supplyFuture.join());
        }
        finally {
            executor.shutdown();
        }
        // - thenApply()같은 비동기 접미사가 없는 후속 메서드는 실행 시점에 따라
        // 완료된 Future를 처리하는 스레드에서 실행될 수도 있다.
        // - 실행 위치를 명시하고 싶은 경우, thenApplyAsync()와 같이 Async가 붙은 메서드로
        // Executor 지정을 사용할 수 있다.

        // 비동기 쇼핑몰 주문 조회 시스템 만들어보기
        // 상품 가격 반환하기
        CompletableFuture<Integer> price = CompletableFuture.supplyAsync(() -> {
            return 3000;
        });
        CompletableFuture<Void> processOrder = CompletableFuture.runAsync(() -> {
            System.out.println(price.join() + "원 주문 완료");
        });
        processOrder.join();
        // 할인된 가격 계산하기
        CompletableFuture<Double> discountPrice = CompletableFuture.supplyAsync(() -> 100000)
            .thenApply(result -> result - (result * 0.2));
        System.out.println(discountPrice.join() + "원");
        
        // 비동기 작업 3개 연결해보기
        executor = Executors.newFixedThreadPool(3);
        try {
            CompletableFuture<String> name = CompletableFuture.supplyAsync(() -> "Park", executor);
            CompletableFuture<Integer> productPrice = CompletableFuture.supplyAsync(() -> 300000, executor);
            CompletableFuture<String> basicOrderInfo = name.thenCombine(
                productPrice,
                (result1, result2) -> result1 + "님의 주문은" + result2 + "원"
            );
            // Combine이 더 자연스럽다.
            CompletableFuture<String> totalOrderInfo = CompletableFuture.supplyAsync(() -> "VIP", executor)
                .thenApply(grade -> grade + "등급이신 " + basicOrderInfo.join());
            System.out.println(totalOrderInfo.join());
            CompletableFuture<Void> printOrderInfo = totalOrderInfo.thenCompose(grade -> 
                CompletableFuture.runAsync(() -> System.out.println(grade + "입니다."))
            );
            printOrderInfo.join();
        }   
        finally {
            executor.shutdown();
        }
        // Q1. supplyAsync()와 runAsync()의 가장 큰 차이는?
        // A1. 결과 반환 여부
        // Q2. thenApply()의 역할은?
        // A2. 이전 결과를 변환한다.
        // Q3. thenAccept()의 특징은?
        // A3. 결과를 소비하지만 새로운 값을 반환하지 않는다
        // Q4. thenRun()의 특징은?
        // A4. 이전 결과를 사용하지 않고 후속 작업을 실행한다
        // Q5. thenCompose()의 주요 목적은?
        // A5. 비동기 작업 연결과 중첩 Future 평탄화
        // Q6. thenCombine()은 어떤 상황에 적합한가?
        // A6. 독립적인 두 작업의 결과를 결합할 때
        // Q7. exceptionally()는 언제 실행되는가?
        // A7. 예외가 발생했을 때 실행된다
        // Q8. handle()의 특징은?
        // A8. 성공과 실패 모두 처리할 수 있다
        // A9. supplyAsync()의 기본 실행 환경은 일반적으로 무엇인가?
        // A9. ForkJoinPool.commonPool()
        // Q10. thenApplyAsync()와 thenApply()의 차이에 대한 설명으로 가장 적절한 것은?
        // A10. Async 버전은 비동기 실행을 위한 Executor를 사용할 수 있다
    }   
}
