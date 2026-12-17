package com.pulsegate.gate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuotaBucketTest {

    @Test
    void allowsBurstUpToCapacity() {
        QuotaBucket bucket = new QuotaBucket(3, 0.1);

        assertTrue(bucket.consumeToken());
        assertTrue(bucket.consumeToken());
        assertTrue(bucket.consumeToken());
        assertEquals(0L, bucket.remainingTokens());
    }

    @Test
    void blocksWhenExhaustedAndReportsRetryAfter() {
        QuotaBucket bucket = new QuotaBucket(2, 0.5);

        assertTrue(bucket.consumeToken());
        assertTrue(bucket.consumeToken());
        assertFalse(bucket.consumeToken());
        assertEquals(0L, bucket.remainingTokens());
        assertTrue(bucket.secondsUntilNextToken() >= 1L);
    }

    @Test
    void refillsTokensOverTimeWithoutExceedingCapacity() throws InterruptedException {
        QuotaBucket bucket = new QuotaBucket(2, 20.0);

        assertTrue(bucket.consumeToken());
        assertTrue(bucket.consumeToken());
        assertFalse(bucket.consumeToken());

        Thread.sleep(150);

        assertTrue(bucket.remainingTokens() >= 1L);
        assertTrue(bucket.remainingTokens() <= 2L);
        assertEquals(0L, bucket.secondsUntilNextToken());
        assertTrue(bucket.consumeToken());
    }
}
