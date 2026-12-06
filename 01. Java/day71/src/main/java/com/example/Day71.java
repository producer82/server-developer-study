package com.example;

import com.fasterxml.jackson.databind.ObjectMapper;

class User {
    public String name;
    public int age;

    public User() {
    }

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}

public class Day71 {
    public static void main(String[] args) throws Exception {
        // Maven - 프로젝트 빌드와 의존성 관리
        // 실제 백엔드 개발에서 프로젝트를 구성하고 외부 라이브러리를 관리하는 방법

        // Maven
        // - 지금까지는 Java 코드를 작성하고 실행할 때 IDE나 java 명령어를 이용했다.
        // - 그러나, 클래스가 수백 개, 외부 라이브러리도 여러 개 사용하는 실제
        // 서버 개발 프로젝트에서는?
        // - 라이브러리를 직접 다운로드하고, 버전을 관리하고, 연결하는 과정은 매우
        // 번거롭다.
        // - Maven은 이러한 작업들을 자동화해주는 빌드 도구다.
        // - Maven 외에도 Gradle이라는 빌드 도구를 자주 사용한다.
        
        // Maven의 역할
        // - 1. 외부 라이브러리 다운로드 및 관리
        // - 2. Java 코드 컴파일
        // - 3. 테스트 코드 실행
        // - 4. 실행 가능한 JAR 파일 생성
        // - 5. 프로젝트 빌드 과정 관리

        // Maven 프로젝트 디렉터리 구조
        // - Maven은 프로젝트 파일을 일정한 규칙에 따라 배치한다.
        // - 중요한 규칙은 다음과 같다.
        // - 1. 프로젝트/pom.xml: pom.xml
        // - 2. 프로젝트/src/main/java: 실제 서비스 코드 폴더
        // - 3. 프로젝트/src/test/java: 테스트 코드 폴더
        // - 4. 프로젝트/src/main/resources: 서비스 실행에 필요한 리소스
        // - 5. 프로젝트/target: Maven이 컴파일 및 빌드 결과물을 생성하는 위치

        // pom.xml
        // - Maven 프로젝트의 중심에는 pom.xml이라는 파일이 존재한다.
        // - POM은 Project Object Model의 약자로, 프로젝트 정보, Java 버전, 외부 라이브러리
        // 등을 작성한다.
        // - 주요 항목에는 다음과 같은 항목이 있다.
        // - 1. groupId: 프로젝트 그룹 또는 조직 식별자
        // - 2. artifactId: 프로젝트 이름
        // - 3. version: 프로젝트 버전
        // - 4. properties: Java 버전 등 공통 설정
        // - 5. modelVersion: Maven POm 모델 버전
        
        // Dependency (의존성)
        // - JSON을 처리하기 위해 Jackson이라는 라이브러리를 사용한다고 해보자.
        // - Maven에서는 pom.xml에 의존성을 선언하는 것으로 라이브러리를 연결할 수 있다.
        // <dependencies>
        //     <dependency>
        //         <groupId>com.fasterxml.jackson.core</groupId>
        //         <artifactId>jackson-databind</artifactId>
        //         <version>2.18.2</version>
        //     </dependency>
        // </dependencies>
        // - 의존성을 선언하면 Maven이 해당 라이브러리를 다운로드하고 프로젝트에서 사용할 수 있도록 
        // 관리한다.
        // - 해당 라이브러리가 필요로 하는 다른 라이브러리까지 함께 관리하는 기능이 있으며,
        // 이를 "전의적 의존성(Transitive Dependency)"라고 한다.

        // Maven 주요 명령어
        // - Maven은 명령어를 통해 프로젝트 작업을 수행한다.
        // - 1. mvn compile: 메인 Java 코드 컴파일
        // - 2. mvn test: 테스트 코드 실행
        // - 3. mvn package: JAR 또는 WAR 패키징
        // - 4. mvn clean: 이전 빌드 결과물 삭제
        // - 5. mvn install: 빌드 결과물을 로컬 Maven 저장소에 설치
        // - 일반적인 빌드 흐름은 다음과 같다:
        // - mvn clean -> mvn compile -> mvn test -> mvn package
        // - 보통 mvn package만 실행해도 필요한 단계가 순서대로 수행된다.
        ObjectMapper mapper = new ObjectMapper();
        User user = new User("철수", 25);

        // Java 객체를 JSON 문자열로 변환
        String json = mapper.writeValueAsString(user);
        System.out.println(json);

        // JSON 문자열을 Java 객체로 변환
        User restored = mapper.readValue(json, User.class);

        System.out.println(restored.name);
        System.out.println(restored.age);
    }
}
