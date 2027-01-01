package io.github.giribuin.gate;

import io.github.giribuin.parking.ParkingLot;

import java.time.LocalDateTime;

public class EntryController extends GateController {

    public EntryController(ParkingLot parkingLot, Barrier barrier) {
        super(parkingLot, barrier);
    }

    @Override
    protected GateDecision checkCondition(String plate, LocalDateTime now) {
        if (parkingLot.isParked(plate)) {
            return GateDecision.DUPLICATE;
        }

        if (parkingLot.isFull()) {
            return GateDecision.FULL;
        }

        return GateDecision.NORMAL;
    }

    @Override
    protected void onPassed(String plate, LocalDateTime now, GateDecision decision) {
        if (decision == GateDecision.FULL) {
            return;
        }

        if (decision == GateDecision.DUPLICATE) {
            parkingLot.cancel(plate);
        }

        parkingLot.enter(plate, now);
    }
}