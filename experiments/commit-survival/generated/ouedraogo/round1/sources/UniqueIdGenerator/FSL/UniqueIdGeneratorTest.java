package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class UniqueIdGeneratorTest {

    /**
     * Verify that two consecutive calls to {@code getUniqueId()} return different values,
     * that the values are strictly increasing and that the last two digits are the
     * server identifier (the same for all generated IDs in this JVM).
     */
    @Test
    public void testGetUniqueId_basicProperties() {
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();

        // Different values
        assertNotEquals("Two IDs must differ", first, second);

        // Strictly increasing
        assertTrue("Second ID must be greater than first", second > first);

        // The server id is stored in the last two decimal digits (mod 100)
        long serverId = first % 100;
        assertEquals("Server id must stay constant", serverId, second % 100);
    }

    /**
     * Generate a large number of IDs and verify that each is greater than the previous one.
     * This also indirectly checks that the internal counter rolls over correctly without
     * breaking the monotonic guarantee.
     */
    @Test
    public void testGetUniqueId_monotonicIncreasingManyCalls() {
        long previous = UniqueIdGenerator.getUniqueId();

        // Generate enough IDs to cross the internal 1 000‑per‑ms counter boundary.
        // 2 500 iterations give us a comfortable margin.
        for (int i = 0; i < 2500; i++) {
            long current = UniqueIdGenerator.getUniqueId();
            assertTrue("IDs must be strictly increasing", current > previous);
            previous = current;
        }
    }

    /**
     * Verify that {@code getDate(long)} extracts the millisecond timestamp correctly.
     * The method divides the unique ID by 100 000, therefore the resulting {@code Date}
     * should be within a few milliseconds of the current system time.
     */
    @Test
    public void testGetDate_extraction() {
        long id = UniqueIdGenerator.getUniqueId();
        Date derived = UniqueIdGenerator.getDate(id);
        long expectedMillis = id / 100_000;

        assertEquals("Date should represent the embedded millisecond timestamp",
                expectedMillis, derived.getTime());

        // The extracted timestamp must be close to the real current time.
        long now = System.currentTimeMillis();
        assertTrue("Extracted time must not be far in the future",
                derived.getTime() <= now + 5);
        assertTrue("Extracted time must not be far in the past",
                derived.getTime() >= now - 1000);
    }

    /**
     * Similar to {@link #testGetDate_extraction()} but for the 19‑digit version.
     * The divisor is 1 000 000.
     */
    @Test
    public void testGetDate19_extraction() {
        long id19 = UniqueIdGenerator.getUniqueId19();
        Date derived = UniqueIdGenerator.getDate19(id19);
        long expectedMillis = id19 / 1_000_000;

        assertEquals("Date19 should represent the embedded millisecond timestamp",
                expectedMillis, derived.getTime());

        long now = System.currentTimeMillis();
        assertTrue("Extracted time must not be far in the future",
                derived.getTime() <= now + 5);
        assertTrue("Extracted time must not be far in the past",
                derived.getTime() >= now - 1000);
    }

    /**
     * Verify that the 19‑digit API also yields strictly increasing IDs and that the
     * server identifier (last two digits) stays constant.
     */
    @Test
    public void testGetUniqueId19_basicProperties() {
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();

        assertNotEquals("Two 19‑digit IDs must differ", first, second);
        assertTrue("Second 19‑digit ID must be greater than first", second > first);
        assertEquals("Server id must stay constant for 19‑digit IDs", first % 100, second % 100);
    }

    /**
     * Generate many 19‑digit IDs and ensure they are strictly increasing.
     * The loop runs enough iterations to test the internal 10 000‑per‑ms counter.
     */
    @Test
    public void testGetUniqueId19_monotonicIncreasingManyCalls() {
        long previous = UniqueIdGenerator.getUniqueId19();

        for (int i = 0; i < 12_000; i++) {
            long current = UniqueIdGenerator.getUniqueId19();
            assertTrue("19‑digit IDs must be strictly increasing", current > previous);
            previous = current;
        }
    }

    /**
     * Stress test the generator from multiple threads to ensure no duplicate IDs are produced.
     * Each thread generates a number of IDs; after all threads complete we verify that the
     * total number of distinct IDs equals the total number of generated IDs.
     */
    @Test
    public void testConcurrentGenerationNoDuplicates() throws Exception {
        final int threadCount = 4;
        final int idsPerThread = 500;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final Set<Long> allIds = java.util.Collections.synchronizedSet(new HashSet<>());
        final AtomicInteger duplicateCounter = new AtomicInteger(0);

        for (int t = 0; t < threadCount; t++) {
            new Thread(() -> {
                try {
                    startLatch.await(); // wait for the go‑signal
                    for (int i = 0; i < idsPerThread; i++) {
                        long id = UniqueIdGenerator.getUniqueId();
                        if (!allIds.add(id)) {
                            duplicateCounter.incrementAndGet();
                        }
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();

        int expectedTotal = threadCount * idsPerThread;
        assertEquals("All generated IDs must be unique", expectedTotal, allIds.size());
        assertEquals("No duplicate IDs should have been observed", 0, duplicateCounter.get());
    }

    /**
     * Verify that the internal counters wrap correctly after reaching their maximum.
     * We force the wrap by invoking the generator enough times to exceed the limits.
     * The test checks that after a wrap the next ID is still greater than the previous
     * one (i.e., the millisecond component has advanced).
     */
    @Test
    public void testCounterWrapBehaviour() {
        // Force wrap for the 1‑000‑per‑ms counter
        long lastBeforeWrap = 0;
        for (int i = 0; i < 1050; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            if (i == 999) {
                lastBeforeWrap = id;
            }
        }
        long afterWrap = UniqueIdGenerator.getUniqueId();
        // The timestamp part must have moved forward because the counter wrapped.
        assertTrue("Timestamp must advance after counter wrap",
                (afterWrap / 100_000) > (lastBeforeWrap / 100_000));

        // Force wrap for the 10 000‑per‑ms counter
        long lastBeforeWrap19 = 0;
        for (int i = 0; i < 10_500; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            if (i == 9_999) {
                lastBeforeWrap19 = id;
            }
        }
        long afterWrap19 = UniqueIdGenerator.getUniqueId19();
        assertTrue("Timestamp must advance after 19‑digit counter wrap",
                (afterWrap19 / 1_000_000) > (lastBeforeWrap19 / 1_000_000));
    }
}
