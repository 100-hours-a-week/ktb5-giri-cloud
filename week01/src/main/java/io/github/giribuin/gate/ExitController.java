package io.github.giribuin.gate;

import io.github.giribuin.parking.ParkingLot;
import io.github.giribuin.payment.PaymentMachine;

import java.time.LocalDateTime;

public class ExitController extends GateController {
    private final PaymentMachine paymentMachine;

    public ExitController(ParkingLot parkingLot, Barrier barrier, PaymentMachine paymentMachine) {
        super(parkingLot, barrier);
        this.paymentMachine = paymentMachine;
    }

    @Override
    protected GateDecision checkCondition(String plate, LocalDateTime now) {
        if (!parkingLot.isParked(plate)) {
            return GateDecision.NO_RECORD;
        }

        if (paymentMachine.getFee(plate, now) > 0) {
            return GateDecision.UNPAID;
        }

        return GateDecision.NORMAL;
    }

    @Override
    protected void onPassed(String plate, LocalDateTime now,
                            GateDecision decision) {
        if (decision == GateDecision.NO_RECORD) {
            return;
        }

        parkingLot.exit(plate, now);
    }
}