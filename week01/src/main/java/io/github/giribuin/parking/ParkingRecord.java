package io.github.giribuin.parking;

import java.time.Duration;
import java.time.LocalDateTime;

public class ParkingRecord {
        private final String plate;
        private final LocalDateTime enteredAt;
        private LocalDateTime paidAt;
        private LocalDateTime exitedAt;
        private int paidAmount;
        private ParkingStatus status;

        public ParkingRecord(String plate, LocalDateTime now) {
            // 번호판하고 입차 시간은 변경 안되는 걸로 가정 -> final
            this.plate = plate;
            this.enteredAt = now;
            this.status = ParkingStatus.PARKED;
        }

        public boolean isParked() {
            return this.status == ParkingStatus.PARKED;
        }

        private void checkParked() {
            if (!isParked()) {
                throw new IllegalStateException("주차 중이 아닙니다. 상태: " + this.status);
            }
        }

        public void exit(LocalDateTime now) {
            checkParked();

            this.exitedAt = now;
            this.status = ParkingStatus.EXITED;
        }

        public void cancel() {
            checkParked();

            this.status = ParkingStatus.CANCELLED;
        }

        public void recordPayment(int amount, LocalDateTime now) {
            checkParked();

            if (amount < 0 ) {
                throw new IllegalArgumentException("정산 금액은 음수면 안됩니다.");
            }

            this.paidAmount += amount;
            this.paidAt = now;
        }

        public Duration getDuration(LocalDateTime now) {
            if (status == ParkingStatus.CANCELLED) {
                throw new IllegalStateException("이미 취소된 주차 기록입니다.");
            }

            LocalDateTime end = isParked() ? now : exitedAt;

            if (end.isBefore(enteredAt)) {
                throw new IllegalArgumentException(
                        "종료 시각이 입차 시각보다 빠를 수는 없습니다."
                );
            }

            return Duration.between(enteredAt, end);
        }

        public int getPaidAmount() {
            return paidAmount;
        }

        public LocalDateTime getPaidAt() {
            return paidAt;
        }

        public boolean isSamePlate(String plate) {
            return this.plate.equals(plate);
        }
}
