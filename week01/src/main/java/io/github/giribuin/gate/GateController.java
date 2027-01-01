package io.github.giribuin.gate;

import io.github.giribuin.parking.ParkingLot;

import java.time.LocalDateTime;

public abstract class GateController {
    protected final ParkingLot parkingLot;
    private final Barrier barrier;

    protected GateController(ParkingLot parkingLot, Barrier barrier) {
        this.parkingLot = parkingLot;
        this.barrier = barrier;
    }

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

    protected abstract GateDecision checkCondition(String plate, LocalDateTime now);

    protected abstract void onPassed(String plate, LocalDateTime now, GateDecision decision);
}