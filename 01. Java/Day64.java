import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Gatherer.Integrator;

class Producer implements Runnable {
    private BlockingQueue<Integer> queue;
    public Producer(BlockingQueue<Integer> queue) {
        this.queue = queue;
    }

    @Override 
    public void run() {
        try {
            for (int i = 1; i <= 10; i++) {
                queue.put(i);
                System.out.println("생산: " + i);
                Thread.sleep(300);
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class Consumer implements Runnable {
    private BlockingQueue<Integer> queue;
    
    public Consumer(BlockingQueue<Integer> queue) {
        this.queue = queue;
    }

    @Override 
    public void run() {
        try {
            while (true) {
                int value = queue.take();
                System.out.println("소비: " + value);
                Thread.sleep(700);
            }
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

public class Day64 {
    public static void main(String[] args) throws InterruptedException {
        // Concurrent Collections
        // 여러 스레드가 동시에 컬렉션을 발생할 때 사용하는 문제와 이를 해결하기 위한 동시성 컬렉션

        // 일반 컬렉션은 멀티스레드에서 안전할까?
        // - 일반 컬렉션은 기본적으로 여러 스레드가 동시에 수정하는 상황에 대한
        // 안전성을 보장하지 않는다.

        // ArrayList의 내부 동작
        ArrayList<Integer> list = new ArrayList<>();
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                list.add(i);
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                list.add(i);
            }
        });
        t1.start(); t2.start();
        t1.join(); t2.join();
        // - 결과가 항상 20000이라는 보장이 없다.
        System.out.println(list.size());
        // - ArrayList는 내부적으로 배열, 데이터 개수, 배열의 용량을 사용한다.
        // - 1. Thread 1이 size를 읽었다 -> 3
        // - 2. 바로 이어서 Thread 2가 size를 읽었다 -> 3
        // - 3. 둘 다 3번 인덱스에 데이터를 저장한다.
        // - 즉, ArrayList가 데이터를 저장하는 과정이 원자적이지 않기 때문에
        // Race Condition이 발생할 수 있다.

        // Collections.synchronizedList()
        // - 일반 컬렉션을 안전하게 사용하도록 만드는 가장 간단한 방법이다.
        List<Integer> synchronizedList = Collections.synchronizedList(new ArrayList<>());
        // - List의 개별 메서드 호출이 동기화된다.
        // - 내부적으로 각 메서드 호출이 동기화 되었기 때문에, 여러 스레드에서 동시에
        // add를 실행하는 상황을 막을 수 있다.
        t1 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                synchronizedList.add(i);
            }
        });
        t2 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                synchronizedList.add(i);
            }
        });
        t1.start(); t2.start();
        t1.join(); t2.join();
        System.out.println(synchronizedList.size());
        System.out.println("===========================");
        // - 그럼에도 불구하고, 컬렉션의 개별 메서드를 결합한 작업은 여전히
        // 비원자적이기 때문에 유의하여야 한다.
        
        // ConcurrentHashMap
        // - 일반 HashMap은 여러 스레드가 동시에 수정하는 상황을 안전하게 처리하지 못한다.
        // - 그러면 전체 Map을 매번 synchronized를 잠그면? -> 효율이 떨어진다.
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
        
        // ConccurentHashMap의 특징
        // - 여러 스레드가 동시에 접근할 수 있다.
        // - 읽기와 수정 작업의 동시성이 높아졌다.
        // - 전체 Map을 하나의 거대한 Lock으로 잠그는 방식에 의존하지 않는다.
        // - 원자적인 Map 연산을 제공한다.
        // - null key와 null value를 허용하지 않는다.
        map.put("apple", 10);
        map.put("banana", 20);
        System.out.println(map.get("apple"));

        // ConcurrentHashMap 사용 시 주의사항
        // - 서버에서 사용자의 접속 횟수를 기록한다.
        ConcurrentHashMap<String, Integer> visitCount = new ConcurrentHashMap<>();
        // - 다음과 같은 코드는 Race Condition을 발생시킬 수 있다.
        // - 왜?: 원자적인 연산이 아니다.
        visitCount.put("user", 0);
        visitCount.put("user", visitCount.get("user") + 1);
        // - ConcurrentHashMap은 원자적인 Map 연산을 제공하기 때문에, 이를 활용해야 한다.
        Thread thread1 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                visitCount.merge("user1", 1, Integer::sum);
            }
        });
        Thread thread2 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                visitCount.merge("user2", 1, Integer::sum);
            }
        });
        Thread thread3 = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                visitCount.compute("user3", (key, value) -> 
                    value == null ? 1 : value + 1
                );
            }
        });
        thread1.start(); thread2.start(); thread3.start();
        thread1.join(); thread2.join(); thread3.join();
        System.out.println(visitCount.get("user1"));
        System.out.println(visitCount.get("user2"));
        System.out.println(visitCount.get("user3"));
        System.out.println("=========================");
        // 핵심: 여러 스레드가 처리하는 작업에서는 적절한 원자적 메서드를 활용해야 한다.

        // CopyOnWriteArrayList
        // - 데이터를 수정할 때 내부 배열을 복사하는 방식으로 동작하는 List
        // - 일반적인 ArrayList는 기존 배열을 직접 수정하지만,
        // CopyOnWriteArrayList는 새로운 배열을 만들어 변경사항을 적용한다.
        // - 다만, 기존 배열을 읽고 있는 스레드는 기존 배열을 계속 읽을 수 있다.
        // -> 즉, 작업 중 다른 스레드가 리스트를 수정해도 예외가 발생하지 않는다.
        CopyOnWriteArrayList<String> copyList = new CopyOnWriteArrayList<>();
        copyList.add("Java");
        copyList.add("Spring");
        copyList.add("SQL");
        for (String value: copyList ) {
            System.out.println(value);
            // 반복 중 리스트에 데이터를 넣어도 예외가 발생하지 않는다.
            // 단, Iterator는 자신이 생성된 시점의 배열을 보고 있기 때문에 Backend는 출력되지 않는다.
            copyList.add("Backend");
        }
        // 언제 사용할까?
        // - 이벤트 Listner 목록
        // - 서버 설정 목록
        // - 구독자 목록
        // - 즉, 읽기가 대부분인 공유 데이터 -> 매번 배열을 복사하기 때문에
        // 데이터 수정이 잦으면 비효율적이다.

        // BlockingQueue
        // - 여러 스레드 사이에서 작업을 전달하기 위한 Queue
        // - 일반 Queue와 다르게 특정 상황에서 스레드를 기다리게 할 수 있다.
        // - 핵심 동작:
        // - 1. Queue에 데이터가 있음: 데이터를 꺼냄
        // - 2. Queue가 비어있음: 데이터를 받을 때까지 기다림
        // - 3. Queue에 공간이 있음: 데이터를 넣음
        // - 4. 제한된 Queue가 가득 참: 공간이 생길 때까지 기다림
        // - 이러한 특징을 활용하여 Producer-Consumer 패턴을 구현할 수 있다.
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3);
        // put(): 데이터를 넣는다.
        // - 용량이 부족하면 공간이 생길때까지 기다린다.
        queue.put(100); 
        // take(): 데이터를 꺼낸다.
        // - Queue가 비어있으면 데이터가 들어올 때까지 기다린다.
        int value = queue.take();
        System.out.println(value);
        // 기타 메서드들 (Non-Blocking)
        // add(): 데이터를 넣는다
        // - Queue가 가득 찼을 때 예외가 발생한다.
        // offer(): 데이터를 넣는다.
        // - Queue가 가득 찼을 때 false를 반환한다.
        // remove(): 데이터를 꺼낸다.
        // - Queue가 비어 있을 때 예외가 발생한다.
        // poll(): 데이터를 꺼낸다.
        // - Queue가 비어 있을 때 null을 반환한다.

        // BlockingQueue의 종류
        // - ArrayBlockingQueue: 배열 기반, 고정 용량
        // - LinkedBlockingQueue: 연결 리스트 기반, 기본적으로 매우 큰 용량
        // - PriorityBlockingQueue: 우선순위에 따라 데이터 처리, 기본적으로 무제한
        // - SynchronousQueue: 저장 공간 없이 생산자와 소비자가 직접 전달

        // Producer-Consumer 패턴
        // - Producer가 BlockingQueue에 작업을 요청한다.
        // - Consumer는 BlockingQueue에서 요청을 가져와 처리한다.
        // - 작업이 없으면 Consumer는 기다리고, 작업이 생기면 다시 처리한다.
        // - 이러한 방식은 서버의 비동기 작업 처리에 중요한 구조다.

        // Producer-Consumer 예제
        // - Producer가 1~5의 데이터를 생산하고 Queue에 넣는다.
        Thread producer = new Thread(new Producer(queue));
        // - Consumer가 Queue에서 데이터를 가져온다.
        // - 소비 작업이 생산보다 느려도 Queue가 작업을 보관한다.
        Thread consumer = new Thread(new Consumer(queue));
        producer.start(); consumer.start();
        producer.join();
        // - Producer가 완료되면 Consumer에 interrupt를 보내 종료를 요청한다.
        consumer.interrupt(); consumer.join();
        // - BlockingQueue가 데이터 전달과 대기를 관리하기 때문에
        // 직접 synchronized와 wait()를 구현하지 않아도 된다.

        // 올바른 컬렉션 선택
        // 1. 여러 스레드가 동시에 사용자별 접속 횟수를 기록한다.
        // - 유저 이름과 접속 횟수를 key, value로 관리할 수 있는 ConcurrentHashMap이 좋다.
        // 2. 서버의 이벤트 Listener 목록은 읽기가 매우 많고 추가·삭제가 거의 없다.
        // - 수정이 거의 없는 경우 유용한 CopyOnWriteArrayList를 사용한다.
        // 3. 작업 스레드들이 서로 작업 데이터를 전달해야 한다.
        // - 생산자와 소비자가 직접 데이터를 주고받는 SynchronousQueue를 사용한다.
        // 4. 기존 ArrayList를 여러 스레드가 안전하게 수정할 수 있도록 만들고 싶다.
        // - 기존 컬렉션의 개별 메서드 호출을 동기화시켜주는 synchronizeList를 사용한다.
        // 5. 작업이 너무 많이 쌓이지 않도록 Queue의 용량을 제한하고 싶다.
        // - 직접 용량을 설정할 수 있는 ArrayBlockingQueue를 사용한다.

        // Q1. ArrayList는 왜 여러 스레드가 동시에 add()를 호출할 때 안전하지 않은가?
        // A1. add()가 원자적인 작업이 아니기 때문이다.
        // Q2. Collections.synchronizedList()는 무엇을 보장하며, 어떤 부분은 보장하지 않는가?
        // A2. 개별 메서드 호출의 동기화를 보장하며, 개별 메서드 호출이 합쳐진 작업의 동기화는
        // 보장하지 않는다.
        // Q3. synchronizedList를 반복할 때 외부 synchronized가 필요한 이유는?
        // A3. 반복 중 다른 스레드가 리스트를 수정하면 문제가 생길 수 있다.
        // Q4. ConcurrentHashMap은 일반 HashMap과 어떤 차이가 있는가?
        // A4. 여러 스레드가 HashMap을 안전하게 사용할 수 있또록, 그리고 효율적으로 사용할 수 있도록
        // 만들어준다.
        // Q5. ConcurrentHashMap을 사용해도 get() 후 put()을 하는 방식으로 값을 증가시키면 왜 위험한가?
        // A5. 원자적인 작업이 아니게 되었으므로 Race Condition에 취약해진다.
        // Q6. merge()와 compute()는 어떤 상황에서 활용할 수 있는가?
        // A6. 값을 증가시키거나 변경시키는 용도로 사용할 수 있다.
        // Q7. CopyOnWriteArrayList는 데이터를 수정할 때 어떻게 동작하는가? 단점은?
        // A7. 새로운 배열을 만들어서 수정 사항을 적용한다.
        // 단, 데이터 수정이 잦을 경우 비효율적이게 되는 단점이 있다.
        // Q8. BlockingQueue의 put()과 take()는 각각 어떤 상황에서 대기하는가?
        // A8. put()은 공간이 없을 경우 대기하고, take()는 데이터가 없을 경우 대기한다.
        // Q9. offer()와 poll()은 put()과 take()에 비해 어떤 차이가 있는가?
        // A9. Blocking 상황을 대기하지 않고 즉시 값을 반환한다.
        // Q10. Producer-Consumer 패턴에서 BlockingQueue를 사용하면 어떤 문제를 해결할 수 있는가?
        // A10. 직접 synchronized와 wait()를 구현해야하는 문제를 해결해준다.
    }   
}
