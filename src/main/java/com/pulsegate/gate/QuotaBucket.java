package com.pulsegate.gate;

public class QuotaBucket {

    private static final double NANOS_IN_SECOND = 1_000_000_000.0;

    private long capacity;
    private double refillPerSecond;
    private double availableTokens;
    private long lastRefillNanos;

    public QuotaBucket(long capacity, double refillPerSecond) {
        if (capacity <= 0 || refillPerSecond <= 0.0) {
            throw new IllegalArgumentException("Capacity and refill rate must be positive");
        }
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.availableTokens = capacity;
        this.lastRefillNanos = System.nanoTime();
    }

    public synchronized boolean consumeToken() {
        refill();
        if (availableTokens >= 1.0) {
            availableTokens -= 1.0;
            return true;
        }
        return false;
    }

    public synchronized long remainingTokens() {
        refill();
        return (long) Math.floor(availableTokens);
    }

    public synchronized long secondsUntilNextToken() {
        refill();
        if (availableTokens >= 1.0) {
            return 0L;
        }
        double missing = 1.0 - availableTokens;
        return Math.max(1L, (long) Math.ceil(missing / refillPerSecond));
    }

    public synchronized void syncLimits(long updatedCapacity, double updatedRefillPerSecond) {
        if (updatedCapacity <= 0 || updatedRefillPerSecond <= 0.0) {
            throw new IllegalArgumentException("Capacity and refill rate must be positive");
        }
        refill();
        this.capacity = updatedCapacity;
        this.refillPerSecond = updatedRefillPerSecond;
        this.availableTokens = Math.min(this.availableTokens, updatedCapacity);
    }

    public synchronized long getCapacity() {
        return capacity;
    }

    public synchronized double getRefillPerSecond() {
        return refillPerSecond;
    }

    private void refill() {
        long now = System.nanoTime();
        long elapsed = now - lastRefillNanos;
        if (elapsed > 0) {
            double accrued = (elapsed / NANOS_IN_SECOND) * refillPerSecond;
            availableTokens = Math.min(capacity, availableTokens + accrued);
            lastRefillNanos = now;
        }
    }
}
