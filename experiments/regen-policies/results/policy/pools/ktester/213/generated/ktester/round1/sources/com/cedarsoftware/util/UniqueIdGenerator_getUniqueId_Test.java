package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import static com.cedarsoftware.util.UniqueIdGenerator.getUniqueId;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getUniqueId_Test {

    /**
     * Number of IDs to generate in the concurrency test.
     */
    private static final int CONCURRENT_IDS = 200_000;

    /**
     * Number of threads for the concurrency test.
     */
    private static final int THREAD_COUNT = 8;

    /**
     * Number of IDs generated concurrently in the lock‑correctness test.
     */
    private static final int CONCURRENT_CALLS = 2;

    /**
     * Reflection fields for the private static members.
     */
    private static Field countField;

    private static Field lastTimeMillisField;

    private static Field lastGeneratedIdField;

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        // Access the private static fields once for the whole test class.
        countField = UniqueIdGenerator.class.getDeclaredField("count");
        countField.setAccessible(true);
        lastTimeMillisField = UniqueIdGenerator.class.getDeclaredField("lastTimeMillis");
        lastTimeMillisField.setAccessible(true);
        lastGeneratedIdField = UniqueIdGenerator.class.getDeclaredField("lastGeneratedId");
        lastGeneratedIdField.setAccessible(true);
    }

    @AfterEach
    void resetStaticState() throws IllegalAccessException {
        // Restore the generator to a pristine state after each test.
        countField.setInt(null, 0);
        lastTimeMillisField.setLong(null, 0L);
        lastGeneratedIdField.setLong(null, 0L);
    }

    /**
     * Verify that {@code getUniqueId()} always returns an 18‑digit number.
     */
    @Test
    void testIdLength() {
        long id = getUniqueId();
        assertEquals(18, String.valueOf(id).length(), "Unique ID should be exactly 18 digits long");
    }

    /**
     * Verify that IDs generated sequentially are strictly increasing.
     */
    @Test
    void testMonotonicIncreasingSequential() {
        long previous = getUniqueId();
        for (int i = 0; i < 5_000; i++) {
            long current = getUniqueId();
            assertTrue(current > previous, "ID not increasing: previous=" + previous + ", current=" + current);
            previous = current;
        }
    }

    /**
     * Verify that IDs generated concurrently are unique and that the total number
     * of distinct IDs equals the number of generation attempts.
     */
    @Test
    void testConcurrentUniqueness() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        Set<Long> ids = Collections.newSetFromMap(new ConcurrentHashMap<>());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(CONCURRENT_IDS);
        for (int i = 0; i < CONCURRENT_IDS; i++) {
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    long id = getUniqueId();
                    ids.add(id);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads at once
        startLatch.countDown();
        // Wait for all tasks to finish (with a generous timeout)
        assertTrue(doneLatch.await(30, TimeUnit.SECONDS), "Timed out waiting for ID generation tasks to complete");
        executor.shutdownNow();
        assertEquals(CONCURRENT_IDS, ids.size(), "All generated IDs should be unique under concurrent load");
    }

    /**
     * Verify that the internal sequence counter rolls over correctly.
     * The generator allows up to 1 000 IDs per millisecond. By generating
     * more than that within a tight loop we force the implementation to
     * wait for the next millisecond. The test asserts that the IDs are still
     * strictly increasing after the rollover.
     */
    @Test
    void testSequenceRollover() {
        // Generate 1 200 IDs as fast as possible.
        // This exceeds the per‑millisecond limit (1 000) and forces a wait.
        long previous = getUniqueId();
        for (int i = 0; i < 1_200; i++) {
            long current = getUniqueId();
            assertTrue(current > previous, "ID not increasing after sequence rollover: previous=" + previous + ", current=" + current);
            previous = current;
        }
    }

    /**
     * Simple sanity check that the generator does not return negative values.
     */
    @Test
    void testIdIsPositive() {
        long id = getUniqueId();
        assertTrue(id > 0, "Generated ID should be positive");
    }

    /**
     * <b>Group:</b> Normal flow - first call
     *
     * <p>When the generator is invoked for the first time all static counters are at
     * their defaults. The method should return a positive long value and initialise
     * {@code lastTimeMillis} and {@code lastGeneratedId} accordingly.</p>
     */
    @Test
    void testFirstCallInitialisesState() throws IllegalAccessException {
        // Preconditions – ensure defaults (the @AfterEach already guarantees this,
        // but we assert for clarity).
        assertEquals(0, countField.getInt(null));
        assertEquals(0L, lastTimeMillisField.getLong(null));
        assertEquals(0L, lastGeneratedIdField.getLong(null));
        long id = getUniqueId();
        // The ID must be positive.
        assertTrue(id > 0, "First generated ID should be positive");
        // After the call the internal state must have been updated.
        assertEquals(0, countField.getInt(null), "Count must be reset to 0 after first call");
        assertEquals(id, lastGeneratedIdField.getLong(null), "lastGeneratedId must equal the returned ID");
        assertTrue(lastTimeMillisField.getLong(null) > 0, "lastTimeMillis must be set to the current time");
    }

    /**
     * <b>Group:</b> Clock went backwards
     *
     * <p>Simulate a system‑clock regression by setting {@code lastTimeMillis} to a
     * value in the future. The generator must replace the current time with the
     * stored {@code lastTimeMillis} and continue normally.</p>
     */
    @Test
    void testClockWentBackwardsUsesLastTime() throws IllegalAccessException {
        // Simulate a previous successful call.
        // 10 seconds ahead
        long future = System.currentTimeMillis() + 10_000;
        lastTimeMillisField.setLong(null, future);
        lastGeneratedIdField.setLong(null, 0L);
        countField.setInt(null, 0);
        long id = getUniqueId();
        // The generated ID must be based on the *future* timestamp, not the
        // actual (earlier) system clock.
        // because newId = (time*100000)+(count*100)+serverId
        long timestampPart = id / 100_000L;
        assertEquals(future, timestampPart, "ID timestamp should equal the stored lastTimeMillis when clock goes backwards");
    }

    /**
     * <b>Group:</b> Same millisecond – count increment
     *
     * <p>Force the generator to see the same millisecond as the previous call.
     * The static {@code count} should be incremented and reflected in the ID.</p>
     */
    @Test
    void testSameMillisecondCountIncrement() throws IllegalAccessException {
        long now = System.currentTimeMillis();
        // Initialise the generator as if a call just happened.
        lastTimeMillisField.setLong(null, now);
        // arbitrary non‑zero value
        countField.setInt(null, 5);
        lastGeneratedIdField.setLong(null, 0L);
        long id = getUniqueId();
        // Extract the count part: (newId % 100_000) / 100
        long countPart = (id % 100_000L) / 100L;
        assertEquals(6, countPart, "Count should have been incremented by one");
        assertEquals(now, id / 100_000L, "Timestamp part must stay the same");
    }

    /**
     * <b>Group:</b> Count overflow – wait for next millisecond
     *
     * <p>Set {@code count} to 999 and invoke the method while the system clock
     * has not advanced. The generator must wait for the next millisecond,
     * reset the counter to 0 and produce an ID based on the newer timestamp.</p>
     */
    @Test
    void testCountOverflowTriggersWaitForNextMillis() throws IllegalAccessException {
        long now = System.currentTimeMillis();
        lastTimeMillisField.setLong(null, now);
        // next call will make it 1000 -> overflow
        countField.setInt(null, 999);
        lastGeneratedIdField.setLong(null, 0L);
        long id = getUniqueId();
        // After overflow the count must be 0.
        long countPart = (id % 100_000L) / 100L;
        assertEquals(0, countPart, "Count must be reset to 0 after overflow");
        // Timestamp must be greater than the original 'now'.
        long timestampPart = id / 100_000L;
        assertTrue(timestampPart > now, "Timestamp must have advanced after waiting for next millisecond");
    }

    /**
     * <b>Group:</b> newId <= lastGeneratedId (monotonicity correction)
     *
     * <p>Force a situation where the calculated {@code newId} would be less than or
     * equal to {@code lastGeneratedId}. The method should correct this by returning
     * {@code lastGeneratedId + 1}.</p>
     */
    @Test
    void testMonotonicityCorrection() throws IllegalAccessException {
        // Choose a timestamp far in the past so that the computed newId is small.
        // 1 second after epoch
        long past = 1_000L;
        lastTimeMillisField.setLong(null, past);
        countField.setInt(null, 0);
        // Set lastGeneratedId to a huge value.
        long huge = 9_999_999_999_999_999L;
        lastGeneratedIdField.setLong(null, huge);
        long id = getUniqueId();
        assertEquals(huge + 1, id, "When newId <= lastGeneratedId the method must return lastGeneratedId+1");
    }

    /**
     * <b>Group:</b> Concurrent access – lock correctness
     *
     * <p>Two threads invoke {@code getUniqueId()} at the same time. The test asserts
     * that both receive distinct IDs and that no deadlock occurs (the test would
     * timeout otherwise).</p>
     */
    @Test
    void testConcurrentLockCorrectness() throws InterruptedException {
        ExecutorService exec = Executors.newFixedThreadPool(CONCURRENT_CALLS);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(CONCURRENT_CALLS);
        Set<Long> results = Collections.newSetFromMap(new ConcurrentHashMap<>());
        for (int i = 0; i < CONCURRENT_CALLS; i++) {
            exec.submit(() -> {
                try {
                    // synchronize start
                    start.await();
                    results.add(getUniqueId());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        // let both threads run
        start.countDown();
        assertTrue(done.await(5, TimeUnit.SECONDS), "Both threads should finish without deadlock");
        exec.shutdownNow();
        assertEquals(CONCURRENT_CALLS, results.size(), "Both concurrent calls must return distinct IDs");
    }
}
