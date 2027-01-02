# Week 01 회고

## 시작

Java 동기 CLI 프로그램 제작

- 상속, 객체지향 프로그램

- 다형성, 추상화

- 쓰레드, 2차 상속



객체의 역할과 책임(상태와 기능) 정의하고 잘 설계하는 능력 기르기



## Parking Simulator

프로그램 흐름먼저 생각하고 그림 그리면서 설계



많은 동작에 대해서 가정이 필요했음

- 만차 -> 개방 후 회차

- 중복 입차 -> 기존 기록 취소 후 새로운 기록 생성

- 입차 기록 없는 차량 출차 -> 회차 차량으로 간주

- 요금 미정산 -> 차단기 개방 하지 않고, 정산 유도

- 사전 정산 이후에 출차 안하면 -> 유예 시간 이후 요금 다시 계산



## 클래스 설계 및 구현

- 상속: 부모와 자식 클래스의 특징을 어떻게 고려해야 하나?

- 뭘 클래스로 만들어야 하나?

- 어떤 필드와 메서드를 가져야 하나?

- 클래스를 분리해야하나?



### GateController

- Entry/Exit Controller의 부모 클래스

- 입차/출차 클래스를 분리한 이유

  - 분리하지 않는다면 어떻게 될 지 생각

    - 부모 클래스에서 입차/출차 구분해야 함

    - 즉, 각각의 조건/처리 방법을 모두 알고 있어야 함

  - 분리하고 상속은?

    - 부모클래스는 입/출차 구분할 필요 없음

      - 각각의 자식클래스는 자신의 동작만 구현



```java
public final GateDecision processVehicle(String plate, LocalDateTime now) {
    GateDecision decision = checkCondition(plate, now);

    if (decision == GateDecision.UNPAID) {
        return decision;
    }

    barrier.open();

    try {
        onPassed(plate, now, decision);
    } finally {
        barrier.close();
    }

    return decision;
}

protected abstract GateDecision checkCondition(
        String plate, LocalDateTime now
);

protected abstract void onPassed(
        String plate, LocalDateTime now, GateDecision decision
);
```

이 구현 방식이 템플릿 메서드 패턴이라고 함

- 부모 클래스: 전체 흐름 정의

- 일부 구현을 자식 클래스에서

  - 전체적인 처리 순서는 바뀌지 않으면서 세부 동작만 달라짐

`processVehicle()`은 자식클래스에서 변경 못하게 final

*interface*로 하면 되지 않나?

- parkingLot과 barrier 상태(필드)도 가지고 있어서 abstract class를 사용했음. 인터페이스는 필드와 생성자 가질 수 없으니까



### Barrier

어느 주차장에 있는지 알아야 하나?

- 필드로 주차장을 가져야 하나?

- 실제로는 주차장에 속해있어서 맨 처음에는 상태를 가져야 하나 했는데

- 내 설계에서는 열기/닫기만 수행하고 있고, 이미 GateController가 어느 차단기를 제어해야하는지 알고 있기 때문에(GateController의 필드이기 때문에) 없어도 된다고 판단



### ParkingLot, ParkingRecord

분리한 이유

- 분리하지 않는다면? 이런 질문이겠지 ParkingLot에서 다 관리하면 되지 않나?

- 동일 차량 여러 번 입차, 입/출 등 기록 유지

- 차량 하나가 주차 기록 하나일까? 그건 아닐 수도



### PaymentMachine

어느 주차장에 있는지 알아야 하나?

- ExitController가 parkingLot을 필드로 가지니까(상속) 여기서 정보 제공해주면 정산에 필요한 정보 넘길 수 있는데,

- 사전 정산을 고려 했으니까, ExitController를 거치지 않고(출차하지 않아도) 정보를 조회할 수 있어야 해서 필드로 가져야겠다고 판단

- 요금 정책쪽이 2차 상속으로 발전할 수 있다고 생각

  - 현재는 하나의 정책인데 여러 정책 적용하면(평일, 주말, 야간, 이용권, 할인 등) 하면 분리하고 2차 상속 쪽으로 구현할 듯



### 캡슐화

캡슐화: 필드와 메서드를 하나로 묶고, 외부에서 내부 상태를 함부로 바꾸지 못하게 숨기는 거

상속: 부모 클래스의 필드와 메서드를 자식 클래스가 재사용

다형성: 오버라이딩(재정의), 오버로딩(매개변수 달리해서 여러 개 정의)

추상화: 세부 구현 감추고, 공통 행동 모델링



Entry/Exit는 다른 차단기를 가지고 있고, 같은 주차장을 참조

- 왜? 입차할 때 생긴 기록을 출차와 정산기에서 조회할 수 있어야 하니까



#### ParkingRecord의 접근 범위

PaymentMachine에서 요금 정산하려면 -> 특정 차량의 주차 기록 필요

- ParkingLot에서 해당 차량의 Record 반환하는 메서드 만들면 되지 않을까?

  - 이러면 PaymentMachine에서 취소나 출차 처리까지 가능해짐

  - 그래서 ParkingLot에서 ParkingRecord 메서드를 호출하는 위임 메서드 추가하는 식으로 했음

- **Q&A** 이게 좋은 설계인가? 해서 질문드렸음

  - 위임 메서드가 잘못된 설계는 아니다

  - 해당 메서드가 클래스의 책임에 부합하는지 판단해야 한다

  - 정산에 필요한 기능만 정의한 인터페이스도 고려해볼 수 있다

  - 구현해보고 문제가 발생하는 시점에 리팩토링해볼 수도 있다

    - 그래서 일단 ParkingLot을 통해 record에 접근하도록 구현



- 구현했을 때

```java
Duration duration = parkingLot.getParkingDuration(plate, now);
LocalDateTime paidAt = parkingLot.getPaidAt(plate);
int paidAmount = parkingLot.getPaidAmount(plate);
```

- 3번의 record를 다시 검색하게 되어서 리팩토링 대상이 되긴 함(동일한 주차 리스트 3번 순회)

  - 정산에 필요한 정보만 불변 객체로 반환하던가, Map으로 관리하던가 조회 횟수를 줄이는 방식 고려해야 할 듯



### 구현

개념적으로는 알고 있었는데, 구현하려고 하니까 쉽지 않았다

- static: 같은 변수 공유하는 걸로 대표적인 합 예시(객체 여러개 만들고) 해봤었는데 싱글톤이라 차이 헷갈림

  - static: 클래스 멤버, 싱글톤: 객체의 생성을 하나로 제한

- final: 객체 자체가 불변이 되는 것은 아니다

- enum: 고정 상수 집합 표현

- record: 불변 데이터 객체 간결하게 만드는 클래스



처음 써보는 것

- LocalDatetime

  - 불변 객체

  - plus() 호출해도 기존 객체 시간은 바뀌지 않음. 반환받은 값을 재할당 해야 함

  - 시각 사이 차이 계산할 때는? Duration

### 그 외

- 중복 입차: 기존 주차 기록 취소라서 미납 요금도 취소(시스템상 출차 했는데 에러로 출차 안된 걸로 가정이라서)

- 주차 기록 검색: List로 관리해서 검색 조회 시간 복잡도 O(n) -> 자료구조 뭘 해야할 지 고민해야할 듯

- 설계 시간: 항상 프로젝트할 때마다 설계에 투자를 좀 많이 하는 편인데, 막상 구현에서 다시 설계해야하고, 예외생각하거나 가정해야하는 상황이 많다보니 끝도 없고 꼬이기도 해서 어떻게 해야할지 개선해야할지 가장 큰 고민

- 클래스 설계 쉽지 않다

  - 객체 책임(이 객체에 필요한 정보, 이 객체가 처리해야하나?, 클래스 분리해야하나? 다른 객체에서의 접근은, 어디까지 고려해야하나?)

  - 많은 도메인, 플젝 반복이 답일 듯
