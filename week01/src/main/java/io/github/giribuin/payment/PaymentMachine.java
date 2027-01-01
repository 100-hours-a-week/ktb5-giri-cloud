package io.github.giribuin.payment;

import io.github.giribuin.parking.ParkingLot;

import java.time.Duration;
import java.time.LocalDateTime;

public class PaymentMachine {
    // 요금 정책 변경 못하는 걸로 가정
    private final ParkingLot parkingLot;
    private final int freeMinutes;
    private final int unitMinutes;
    private final int unitFee;
    private final int graceMinutes;

    public PaymentMachine(ParkingLot parkingLot, int freeMinutes, int unitMinutes, int unitFee, int graceMinutes) {
        if (freeMinutes < 0 || unitFee < 0 || graceMinutes < 0) {
            throw new IllegalArgumentException("요금 및 시간은 음수이면 안됩니다.");
        }

        if (unitMinutes <= 0) {
            throw new IllegalArgumentException("추가 단위는 1분 이상이어야 합니다.");
        }

        this.parkingLot = parkingLot;
        this.freeMinutes = freeMinutes;
        this.unitMinutes = unitMinutes;
        this.unitFee = unitFee;
        this.graceMinutes = graceMinutes;
    }

    public int getFee(String plate, LocalDateTime now) {
        Duration duration = parkingLot.getParkingDuration(plate, now);
        LocalDateTime paidAt = parkingLot.getPaidAt(plate);
        int paidAmount = parkingLot.getPaidAmount(plate);

        if (paidAt != null) {
            LocalDateTime deadline = paidAt.plusMinutes(graceMinutes);

            if (!now.isAfter(deadline)) {
                return 0;
            }
        }

        int totalFee = calculateFee(duration);

        return Math.max(0, totalFee - paidAmount);
    }

    public int pay(String plate, int amount, LocalDateTime now) {
        if (amount < 0) {
            throw new IllegalArgumentException("지불할 돈이 음수이면 안됩니다.");
        }

        if (amount % 100 != 0) {
            throw new IllegalArgumentException("100원 단위로 결제해야 합니다.");
        }

        int unPaidFee = getFee(plate, now);

        if (unPaidFee == 0) {
            return amount;
        }

        if (amount < unPaidFee) {
            throw new IllegalArgumentException("금액이 부족합니다.");
        }

        parkingLot.recordPayment(plate, unPaidFee, now);

        return amount - unPaidFee;
    }

    private int calculateFee(Duration duration) {
        long totalMinutes = duration.toMinutes();
        long validatedMinutes = totalMinutes - this.freeMinutes;

        if (validatedMinutes <= 0){
            return 0;
        }

        long units = (validatedMinutes + this.unitMinutes - 1) / this.unitMinutes;

        return Math.toIntExact(units * this.unitFee); // unit 횟수만큼 곱하면 총 요금나옴

    }
}
