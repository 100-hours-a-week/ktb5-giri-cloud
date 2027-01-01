package io.github.giribuin.parking;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParkingLot {
    private final int capacity;
    private final List<ParkingRecord> records;
    private int parkedCount;

    public ParkingLot(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("주차 칸은 1개 이상이어야 합니다.");
        }

        this.capacity = capacity;
        this.records = new ArrayList<>();
        this.parkedCount = 0;
    }

    public void enter(String plate, LocalDateTime now) {
        if (isParked(plate)) {
            throw new IllegalStateException("이미 주차된 차량입니다.");
        }

        if (isFull()) {
            throw new IllegalStateException("만차입니다.");
        }

        this.records.add(new ParkingRecord(plate, now));
        this.parkedCount++;
    }

    public void exit(String plate, LocalDateTime now) {
        ParkingRecord record = requireActiveRecord(plate);

        record.exit(now);
        this.parkedCount--;
    }

    public void cancel(String plate) {
        ParkingRecord record = requireActiveRecord(plate);

        record.cancel();
        this.parkedCount--;
    }

    public boolean isFull() {
        return this.parkedCount >= this.capacity;
    }

    public boolean isParked(String plate) {
        return findActiveRecord(plate) != null;
    }

    public int getAvailableSpaces() {
        return this.capacity - this.parkedCount;
    }

    public Duration getParkingDuration(String plate, LocalDateTime now) {
        return requireActiveRecord(plate).getDuration(now);
    }

    public LocalDateTime getPaidAt(String plate) {
        return requireActiveRecord(plate).getPaidAt();
    }

    public int getPaidAmount(String plate) {
        return requireActiveRecord(plate).getPaidAmount();
    }

    public void recordPayment(String plate, int amount, LocalDateTime now) {
        requireActiveRecord(plate).recordPayment(amount, now);
    }

    private ParkingRecord findActiveRecord(String plate) {
        for (ParkingRecord record : records) {
            if (record.isSamePlate(plate) && record.isParked()) {
                return record;
            }
        }

        return null;
    }

    private ParkingRecord requireActiveRecord(String plate) {
        ParkingRecord record = findActiveRecord(plate);

        if (record == null) {
            throw new IllegalStateException("주차 중인 기록이 없습니다.");
        }

        return record;
    }
}