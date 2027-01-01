package io.github.giribuin.simulation;

import java.time.LocalDateTime;

public class SimulationClock {
    private LocalDateTime currentTime;

    public SimulationClock(LocalDateTime startTime) {
        this.currentTime = startTime;
    }

    public LocalDateTime now() {
        return this.currentTime;
    }

    public void advance(long minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("시간은 되돌릴 수 없습니다.");
        }

        this.currentTime = this.currentTime.plusMinutes(minutes);
    }
}
