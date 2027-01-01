package io.github.giribuin;

import io.github.giribuin.gate.*;
import io.github.giribuin.parking.ParkingLot;
import io.github.giribuin.payment.PaymentMachine;
import io.github.giribuin.simulation.SimulationClock;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final int FREE_MINUTES = 30;
    private static final int UNIT_MINUTES = 30;
    private static final int UNIT_FEE = 500;
    private static final int GRACE_MINUTES = 10;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        ParkingLot parkingLot = new ParkingLot(3);
        PaymentMachine paymentMachine = new PaymentMachine(parkingLot, FREE_MINUTES, UNIT_MINUTES, UNIT_FEE, GRACE_MINUTES);
        GateController entry = new EntryController(parkingLot, new Barrier());
        GateController exit = new ExitController(parkingLot, new Barrier(), paymentMachine);
        SimulationClock clock = new SimulationClock(LocalDateTime.of(2027, 1, 2, 9, 0));

        System.out.println("------- Parking Simulator -------");
        System.out.printf("첫 %d분 무료 | %d분당 %d원 | 정산 후 %d분 이내 출차(추가 요금 있음)%n", FREE_MINUTES, UNIT_MINUTES, UNIT_FEE, GRACE_MINUTES);

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                LocalDateTime now = clock.now();
                System.out.printf("%n%s | 남은 자리 %d칸%n", now.format(TIME_FORMAT), parkingLot.getAvailableSpaces());
                System.out.println("1. 입차   2. 요금 조회 및 정산   3. 출차   4. 시간 이동   0. 종료");
                System.out.print("선택하시오 >> ");

                try {
                    switch (scanner.nextLine().trim()) {
                        case "1" -> processGate(entry, readPlate(scanner), now, "입차");
                        case "2" -> settle(scanner, paymentMachine, readPlate(scanner), now);
                        case "3" -> processGate(exit, readPlate(scanner), now, "출차");
                        case "4" -> clock.advance(readNumber(scanner, "이동할 시간(분): "));
                        case "0" -> { return; }
                        default -> System.out.println("메뉴를 확인하고 다시 선택하시오.");
                    }
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println(e.getMessage());
                } catch (ArithmeticException e) {
                    System.out.println("주차 요금이 계산 가능한 범위를 초과했습니다.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("입력이 종료되었습니다.");
        }
    }

    private static void processGate(GateController gate, String plate, LocalDateTime now, String action) {
        GateDecision decision = gate.processVehicle(plate, now);
        String message = switch (decision) {
            case NORMAL -> action + " 완료";
            case FULL -> "만차입니다. 회차해 주세요.";
            case DUPLICATE -> "기존 기록을 취소하고 다시 기록했습니다.";
            case NO_RECORD -> "입차 기록이 없어 회차로 처리합니다.";
            case UNPAID -> "미납 요금이 있습니다. 2번에서 정산 후 다시 출차해 주세요.";
        };
        System.out.println(plate + " | " + message);
    }

    private static void settle(Scanner scanner, PaymentMachine paymentMachine, String plate, LocalDateTime now) {
        int fee = paymentMachine.getFee(plate, now);
        System.out.printf("정산할 요금: %,d원%n", fee);
        if (fee == 0) {
            return;
        }

        int amount = readNumber(scanner, "결제 금액(100원 단위, 0 취소): ");
        if (amount == 0) {
            return;
        }

        int change = paymentMachine.pay(plate, amount, now);
        System.out.printf("정산 완료 | 거스름돈 %,d원%n", change);
    }

    private static String readPlate(Scanner scanner) {
        System.out.print("차량 번호: ");
        String plate = scanner.nextLine().trim();
        if (!plate.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("차량 번호는 숫자 4자리여야 합니다.");
        }
        return plate;
    }

    private static int readNumber(Scanner scanner, String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("입력 가능한 범위의 정수를 입력하시오.");
        }
    }
}
