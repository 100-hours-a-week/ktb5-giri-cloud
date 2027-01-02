# Parking Simulator

Java 기반 동기식 CLI 주차장 시뮬레이터

- 주차장
  - 만차 여부, 주차 가능 대수 관리
- 게이트 제어기
  - 입차/출차
  - 차단기 개폐
- 무인 정산기
  - 요금 조회 및 결제
  - 사전 정산 및 추가 요금
  
## 실행 영상
[![Parking Simulator 실행 영상](https://img.youtube.com/vi/96Q8BHh9KWk/hqdefault.jpg)](https://youtu.be/96Q8BHh9KWk)

- 정상 입차 및 만차 처리
- 중복 입차 및 회차 처리
- 무료 주차 및 정상 출차
- 미납 차량 출차 제한 및 사전 정산
- 유예 시간 및 추가 요금 정산
- 입력 예외 처리


## 설계

실제 주차장의 과정을 그림으로 정리

![전체 동작 흐름](./assets/flow1.png)

![입출차 및 정산 과정](./assets/flow2.png)

### 설계에서 가정

- 만차 → 차단기 개방 후 회차
- 중복 입차 → 기존 기록 취소 후 새로운 기록 생성
- 입차 기록 없는 차량 출차 → 회차 차량으로 간주
- 요금 미정산 → 차단기 개방하지 않고 정산 유도
- 사전 정산 이후 유예 시간 초과 → 요금 재계산

중복 입차의 경우 회차를 유도하는 것보다 새로운 기록을 만드는 편이 좋을 것 같다고 생각함.
이전 출차 기록이 누락된 것으로 가정하고 기존 기록은 취소하는 방향으로 진행

## 클래스 설계

### 객체별 상태와 동작

![클래스표](./assets/classtable.svg)

Barrier에서 고장, 열리는 중, 닫히는 중 등의 상태도 생각했음.

열리고 닫히는 과정에서 차량이 진입하는 상황도 고려할 수 있지만 일단 즉각적으로 열리고 닫히는 것으로 가정함.

### 구현 전 클래스 다이어그램

![구현 전 클래스 다이어그램](./assets/class.svg)

### 1차 과제 구현 후 클래스 다이어그램

![구현 후 클래스 다이어그램](./assets/class-1assign.svg)


### 구현하면서 변경된 부분

- GateDecision 추가
  - 차단기 개폐 여부만으로는 이후 처리 방법을 구분할 수 없어서 추가
- ExitController
  - 주차 여부는 상속받은 ParkingLot을 통해 확인
  - 미납 요금은 PaymentMachine을 통해 확인
- ParkingLot
  - 현재 주차 대수를 관리하기 위한 parkedCount 추가
  - 주차 기록에 접근하기 위한 위임 메서드 추가
- PaymentMachine
  - 결제 금액 검증 및 거스름돈 반환 기능 추가

## 클래스 간의 관계

### 상속 (Inheritance)

- EntryController → GateController
- ExitController → GateController

공통적인 상태와 처리 과정은 부모 클래스에서 관리하고, 통과 조건 판단과 통과 이후의 처리만 자식 클래스에서 구현

### 연관 (Association)

- GateController → ParkingLot
- GateController → Barrier
- ExitController → PaymentMachine
- PaymentMachine → ParkingLot

각 객체가 동작하는 과정에서 지속적으로 참조해야 하는 객체들을 필드로 가지고 있음

- GateController는 Barrier를 알아야 하지만 Barrier는 자신을 제어하는 GateController를 알 필요가 없음
- PaymentMachine과 ParkingLot도 마찬가지


### 합성 (Composition)

- ParkingLot ◆── ParkingRecord

ParkingLot 내부에서 ParkingRecord를 생성하고 관리함

- 하나의 주차 기록은 하나의 주차장에 귀속됨
- 주차 기록의 생명주기를 주차장에서 관리(합성 관계로 판단한 주 이유)
- 출차, 취소된 기록도 유지하기 때문에 1 : 0..* 관계

### 의존 (Dependency)

- GateController ⇢ GateDecision

필드로 가지고 있지는 않지만 통과 조건 판단 및 처리 과정에서 반환형, 매개변수, 지역 변수로 사용

## 회고

[Week 01 회고](./docs/retrospect.md)