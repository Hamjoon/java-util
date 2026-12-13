package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getUniqueId_Test {

    /**
     * Number of IDs each thread will generate in the concurrency test.
     */
    private static final int IDS_PER_THREAD = 10_000;

    /**
     * Number of threads used in the concurrency test.
     */
    private static final int THREAD_COUNT = 8;

    /**
     * Reset the static fields of {@link UniqueIdGenerator} before the whole suite runs.
     * This makes the test suite deterministic even if other tests have already exercised the generator.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        resetStaticState();
    }

    /**
     * Reset the static fields before each test so that tests are isolated from each other.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        resetStaticState();
    }

    /**
     * Uses reflection to set the private static fields {@code count}, {@code lastTimeMillis},
     * and {@code lastGeneratedId} back to their initial values (0). The {@code serverId}
     * field is left untouched because it is computed once at class‑initialisation.
     */
    private static void resetStaticState() throws Exception {
        Class<?> cls = UniqueIdGenerator.class;
        Field countField = cls.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(null, 0);
        Field lastTimeField = cls.getDeclaredField("lastTimeMillis");
        lastTimeField.setAccessible(true);
        lastTimeField.setLong(null, 0L);
        Field lastIdField = cls.getDeclaredField("lastGeneratedId");
        lastIdField.setAccessible(true);
        lastIdField.setLong(null, 0L);
    }

    /**
     * Retrieves the private static final {@code serverId} field from
     * {@link UniqueIdGenerator} using reflection.
     *
     * @return the server identifier (0‑99)
     * @throws Exception if reflection fails
     */
    private static int getServerIdViaReflection() throws Exception {
        Field serverIdField = UniqueIdGenerator.class.getDeclaredField("serverId");
        serverIdField.setAccessible(true);
        return (int) serverIdField.get(null);
    }

    /**
     * Verify that the ID produced by {@code getUniqueId()} is exactly 18 digits long.
     */
    @Test
    void testIdLength() {
        long id = UniqueIdGenerator.getUniqueId();
        assertEquals(18, String.valueOf(id).length(), "UniqueIdGenerator.getUniqueId() should return an 18‑digit number");
    }

    /**
     * Verify that a sequence of IDs generated in a single thread is strictly monotonic.
     */
    @Test
    void testMonotonicIncreasing() {
        long previous = UniqueIdGenerator.getUniqueId();
        for (int i = 0; i < 5_000; i++) {
            long current = UniqueIdGenerator.getUniqueId();
            assertTrue(current > previous, "ID not monotonic: previous=" + previous + " current=" + current);
            previous = current;
        }
    }

    /**
     * Stress test the generator with many concurrent threads.
     * <p>
     * Each thread generates {@code IDS_PER_THREAD} IDs. After all threads finish,
     * we assert that:
     * <ul>
     *   <li>the total number of IDs equals {@code THREAD_COUNT * IDS_PER_THREAD}</li>
     *   <li>there are no duplicate IDs</li>
     *   <li>the global ordering (when IDs are sorted) is strictly increasing</li>
     * </ul>
     */
    @Test
    void testConcurrentGenerationProducesUniqueMonotonicIds() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        List<Set<Long>> threadResults = new ArrayList<>(THREAD_COUNT);
        for (int t = 0; t < THREAD_COUNT; t++) {
            Set<Long> bucket = Collections.synchronizedSet(new HashSet<>(IDS_PER_THREAD));
            threadResults.add(bucket);
            executor.submit(() -> {
                try {
                    // make all threads start at the same time
                    startLatch.await();
                    for (int i = 0; i < IDS_PER_THREAD; i++) {
                        bucket.add(UniqueIdGenerator.getUniqueId());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for completion
        doneLatch.await(30, TimeUnit.SECONDS);
        executor.shutdownNow();
        // ---- Validation -------------------------------------------------------
        int expectedTotal = THREAD_COUNT * IDS_PER_THREAD;
        Set<Long> allIds = new HashSet<>(expectedTotal);
        for (Set<Long> bucket : threadResults) {
            assertEquals(IDS_PER_THREAD, bucket.size(), "Each thread must generate the expected number of unique IDs");
            allIds.addAll(bucket);
        }
        assertEquals(expectedTotal, allIds.size(), "Combined set must contain exactly " + expectedTotal + " unique IDs");
        // Verify global monotonicity by sorting
        List<Long> sorted = new ArrayList<>(allIds);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue(sorted.get(i) > sorted.get(i - 1), "IDs are not globally monotonic at index " + i);
        }
    }

    /**
     * <b>Group:</b> Normal generation
     *
     * <p>First call after resetting static state.  The expected components are:
     * <ul>
     *   <li>timestamp ≈ {@code System.currentTimeMillis()}</li>
     *   <li>sequence = 0 (first ID in this millisecond)</li>
     *   <li>serverId = the internal {@code serverId} field</li>
     * </ul>
     *
     * <p>The test extracts the three components from the returned ID and asserts
     * they match the contract.
     */
    @Test
    void testNormalFirstGenerationComponents() throws Exception {
        // Ensure a clean static state (already done by @BeforeEach, but explicit for clarity)
        resetStaticState();
        long beforeCall = System.currentTimeMillis();
        long id = UniqueIdGenerator.getUniqueId();
        long afterCall = System.currentTimeMillis();
        // ---- Extract components ------------------------------------------------
        int serverId = getServerIdViaReflection();
        // high‑order part
        long timestamp = id / 100_000L;
        // low‑order part
        long sequenceAndServer = id % 100_000L;
        // three‑digit sequence
        long sequence = sequenceAndServer / 100L;
        int extractedServerId = (int) (sequenceAndServer % 100L);
        // ---- Assertions -------------------------------------------------------
        // Timestamp must be within the window of the call
        assertTrue(timestamp >= beforeCall && timestamp <= afterCall, "Timestamp part of ID should be the current system time");
        assertEquals(0L, sequence, "First ID in a fresh millisecond must have sequence 0");
        assertEquals(serverId, extractedServerId, "Server ID embedded in the generated ID does not match internal serverId");
    }

    /**
     * <b>Group:</b> Clock regression handling
     *
     * <p>Simulates a system clock moving backwards by setting {@code lastTimeMillis}
     * to a future value via reflection.  The generator must fall back to this
     * stored value, increment the sequence counter and still produce an ID that
     * is greater than any previously generated ID.
     */
    @Test
    void testClockRegressionUsesLastTimeMillis() throws Exception {
        // ---- Arrange -----------------------------------------------------------
        // 1. Put the generator in a known state.
        resetStaticState();
        // 2. Choose an artificial "future" timestamp.
        // 10 seconds ahead
        long futureTimestamp = System.currentTimeMillis() + 10_000L;
        // 3. Inject the future timestamp into the private static field.
        Class<?> cls = UniqueIdGenerator.class;
        Field lastTimeField = cls.getDeclaredField("lastTimeMillis");
        lastTimeField.setAccessible(true);
        lastTimeField.setLong(null, futureTimestamp);
        // 4. Ensure count is zero so the first call after regression will produce count=1.
        Field countField = cls.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(null, 0);
        // 5. Capture the serverId for later verification.
        int serverId = getServerIdViaReflection();
        // ---- Act ---------------------------------------------------------------
        long id = UniqueIdGenerator.getUniqueId();
        // ---- Extract components ------------------------------------------------
        long timestamp = id / 100_000L;
        long seqAndSrv = id % 100_000L;
        long sequence = seqAndSrv / 100L;
        int extractedServerId = (int) (seqAndSrv % 100L);
        // ---- Assert ------------------------------------------------------------
        // The generator must have used the stored future timestamp.
        assertEquals(futureTimestamp, timestamp, "When the system clock moves backwards the generator should fall back to lastTimeMillis");
        // Because the timestamp matches the stored value, the sequence should be 1
        // (it is incremented from 0 to 1 inside the method).
        assertEquals(1L, sequence, "Sequence should be incremented to 1 when the same millisecond is reused after regression");
        // Server ID must be correctly embedded.
        assertEquals(serverId, extractedServerId, "Embedded serverId must match the internal serverId field");
        // The generated ID must be greater than any previous ID (which was 0 after reset).
        assertTrue(id > 0, "Generated ID should be positive and greater than the initial lastGeneratedId (0)");
    }
}
