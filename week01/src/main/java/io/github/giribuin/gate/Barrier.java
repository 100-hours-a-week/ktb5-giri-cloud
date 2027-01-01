package io.github.giribuin.gate;

public class Barrier {
    private boolean isOpen;

    public void open() {
        this.isOpen = true;
    }

    public void close() {
        this.isOpen = false;
    }
}
