package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.*;
import static com.cedarsoftware.util.UniqueIdGenerator.getUniqueId19;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getUniqueId19_Test {

    /**
     * Number of IDs generated per thread in the concurrency test.
     */
    private static final int IDS_PER_THREAD = 10_000;

    /**
     * Number of concurrent threads used in the concurrency test.
     */
    private static final int THREAD_COUNT = 8;

    // -------------------------------------------------------------------------
    private static void setStaticField(Class<?> clazz, String fieldName, Object value) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        // If the field is final we need to clear the FINAL flag.
        // This works on JDK 8‑11; on newer JDKs the "modifiers" field may be hidden,
        // in which case setAccessible is sufficient for non‑final fields.
        try {
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        } catch (NoSuchFieldException ignored) {
            // JDK 12+ hides the "modifiers" field – nothing to do.
        }
        f.set(null, value);
    }

    private static Object getStaticField(Class<?> clazz, String fieldName) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(null);
    }

    /**
     * Verify that the ID produced by {@code getUniqueId19()} is exactly 19 digits long.
     */
    @Test
    void idHasCorrectLength() {
        long id = getUniqueId19();
        assertEquals(19, String.valueOf(id).length(), "UniqueId19 should always be a 19‑digit number");
    }

    /**
     * Verify that two successive calls in the same millisecond produce increasing IDs.
     */
    @Test
    void idsAreMonotonicallyIncreasingWithinSameMillisecond() {
        long first = getUniqueId19();
        long second = getUniqueId19();
        assertTrue(second > first, "Second ID must be greater than the first");
        long diff = second - first;
        assertEquals(0, diff % 100, "Difference between IDs generated in the same millisecond must be a multiple of 100");
    }

    /**
     * Verify that a large batch of IDs contains no duplicates and is strictly increasing.
     */
    @Test
    void generateLargeBatch_UniqueAndIncreasing() {
        final int batchSize = 100_000;
        long previous = -1L;
        Set<Long> seen = new HashSet<>(batchSize);
        for (int i = 0; i < batchSize; i++) {
            long id = getUniqueId19();
            assertTrue(seen.add(id), "Duplicate ID detected at iteration " + i);
            assertTrue(id > previous, "IDs are not strictly increasing at iteration " + i);
            previous = id;
        }
        assertEquals(batchSize, seen.size(), "All generated IDs should be unique");
    }

    /**
     * Stress test the generator with many concurrent threads to ensure thread‑safety.
     */
    @Test
    void concurrentGeneration_NoCollisions() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        Set<Long> allIds = Collections.synchronizedSet(new HashSet<>(IDS_PER_THREAD * THREAD_COUNT));
        for (int t = 0; t < THREAD_COUNT; t++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < IDS_PER_THREAD; i++) {
                        long id = getUniqueId19();
                        assertTrue(allIds.add(id), "Duplicate ID detected in concurrent execution");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // release all workers
        startLatch.countDown();
        // wait for completion
        doneLatch.await();
        executor.shutdownNow();
        int expectedCount = IDS_PER_THREAD * THREAD_COUNT;
        assertEquals(expectedCount, allIds.size(), "All IDs generated concurrently should be unique");
    }

    /**
     * Normal ID generation (new millisecond) – first call after JVM start.
     *
     * <p>All static state is reset to its initial values (0). The method should:
     * <ul>
     *   <li>Read the current system time.</li>
     *   <li>Reset the sequence counter to {@code 0}.</li>
     *   <li>Compute the ID as {@code (currentTime * 1_000_000) + serverId}.</li>
     *   <li>Store the timestamp in {@code lastTimeMillis19} and the generated ID
     *   in {@code lastGeneratedId19}.</li>
     * </ul>
     */
    @Test
    void firstCallWhenStateIsZero_ProducesCorrectId() throws Exception {
        // 1. Reset static fields via reflection to simulate a fresh JVM start.
        setStaticField(UniqueIdGenerator.class, "lastTimeMillis19", 0L);
        setStaticField(UniqueIdGenerator.class, "lastGeneratedId19", 0L);
        setStaticField(UniqueIdGenerator.class, "count2", 0);
        int serverId = (int) getStaticField(UniqueIdGenerator.class, "serverId");
        // 2. Capture the system time before and after the call.
        long before = System.currentTimeMillis();
        long id = getUniqueId19();
        long after = System.currentTimeMillis();
        // 3. Decompose the returned ID.
        //    ID layout: [timestamp (13 digits)] [sequence (4 digits)] [serverId (2 digits)]
        long timestamp = id / 1_000_000L;
        long sequenceAndServer = id % 1_000_000L;
        long sequence = sequenceAndServer / 100L;
        long extractedServerId = sequenceAndServer % 100L;
        // 4. Assertions.
        assertEquals(0L, sequence, "The sequence part must be 0 on the first generation");
        assertEquals(serverId, extractedServerId, "The server‑id part of the ID must match the internal serverId constant");
        assertTrue(timestamp >= before && timestamp <= after, "Timestamp component should be within the call window [" + before + ", " + after + "]");
        // Verify that the internal static state mirrors the values we extracted.
        long lastTimeMillis19 = (long) getStaticField(UniqueIdGenerator.class, "lastTimeMillis19");
        int count2 = (int) getStaticField(UniqueIdGenerator.class, "count2");
        long lastGeneratedId19 = (long) getStaticField(UniqueIdGenerator.class, "lastGeneratedId19");
        assertEquals(timestamp, lastTimeMillis19, "lastTimeMillis19 should be updated to the timestamp used in the ID");
        assertEquals(0, count2, "count2 should be reset to 0 after the first generation");
        assertEquals(id, lastGeneratedId19, "lastGeneratedId19 must store the ID that was just generated");
    }
}
