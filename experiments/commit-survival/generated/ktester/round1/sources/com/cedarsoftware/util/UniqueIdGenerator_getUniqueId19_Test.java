package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getUniqueId19_Test {

    /**
     * Holds a reference to the private static map that tracks recent IDs.
     *  It is cleared after each test to avoid cross‑test interference.
     */
    private static Map<Long, Long> lastIdsFullMap;

    /**
     * Holds a reference to the private static lock.  It is replaced with a
     *  Mockito mock in the “lock release” test.
     */
    private static java.util.concurrent.locks.Lock originalLock;

    /**
     * Helper data holder for the duplicate‑handling parameterised test.
     */
    private static final class DuplicateScenario {

        final List<Long> preExistingIds;

        final List<Long> fullIdSequence;

        final long expectedId;

        final int expectedMapSize;

        DuplicateScenario(List<Long> preExistingIds, List<Long> fullIdSequence, long expectedId, int expectedMapSize) {
            this.preExistingIds = preExistingIds;
            this.fullIdSequence = fullIdSequence;
            this.expectedId = expectedId;
            this.expectedMapSize = expectedMapSize;
        }

        @Override
        public String toString() {
            return "pre‑populated=" + preExistingIds.size() + ", sequenceLength=" + fullIdSequence.size() + ", expected=" + expectedId;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain reference to the private static field “lastIdsFull”.
        Field f = UniqueIdGenerator.class.getDeclaredField("lastIdsFull");
        f.setAccessible(true);
        //noinspection unchecked
        lastIdsFullMap = (Map<Long, Long>) f.get(null);
        // Keep a reference to the original lock (used in the lock‑release test).
        Field lockField = UniqueIdGenerator.class.getDeclaredField("lock19");
        lockField.setAccessible(true);
        originalLock = (java.util.concurrent.locks.Lock) lockField.get(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is empty for the next test.
        if (lastIdsFullMap != null) {
            lastIdsFullMap.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original lock in case a test replaced it.
        Field lockField = UniqueIdGenerator.class.getDeclaredField("lock19");
        lockField.setAccessible(true);
        lockField.set(null, originalLock);
    }

    /* --------------------------------------------------------------------- */
    private static Stream<DuplicateScenario> duplicateScenarios() {
        return Stream.of(new DuplicateScenario(List.of(111111111L), List.of(111111111L, 222222222L), 222222222L, 2), new DuplicateScenario(List.of(100L, 200L), List.of(100L, 200L, 300L), 300L, 3), new DuplicateScenario(List.of(1111L, 2222L, 3333L, 4444L), List.of(1111L, 2222L, 3333L, 4444L, 5555L), 5555L, 5));
    }

    /* --------------------------------------------------------------------- */
    private static long invokeFullUniqueId() throws Exception {
        // This method is never called directly – it exists only so that
        // Mockito can create a method reference for the private static method.
        // The body will be replaced by the mock in the test cases.
        java.lang.reflect.Method m = UniqueIdGenerator.class.getDeclaredMethod("getFullUniqueId19");
        m.setAccessible(true);
        return (Long) m.invoke(null);
    }

    @Test
    void getUniqueId19ReturnsIncreasingUniqueValues() {
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();
        // The IDs must be different.
        assertNotEquals(first, second, "Two consecutive IDs should not be equal");
        // According to the library contract they are strictly increasing.
        assertTrue(first < second, () -> "Second ID (" + second + ") should be greater than first ID (" + first + ")");
    }

    @Test
    void getUniqueId19ProducesNoDuplicatesWithinManyCalls() {
        final int iterations = 5_000;
        Set<Long> seen = new HashSet<>(iterations);
        for (int i = 0; i < iterations; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            assertTrue(seen.add(id), "Duplicate ID detected: " + id);
        }
        // Verify that the internal map never grew beyond its configured limit (10 000).
        assertTrue(lastIdsFullMap.size() <= 10_000, "Internal map size should be capped at 10,000 but was " + lastIdsFullMap.size());
    }

    @Test
    void getUniqueId19IsThreadSafeAndKeepsUniqueness() throws Exception {
        final int threadCount = 20;
        final int idsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<Long> allIds = ConcurrentHashMap.newKeySet(threadCount * idsPerThread);
        CountDownLatch latch = new CountDownLatch(threadCount);
        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                for (int i = 0; i < idsPerThread; i++) {
                    long id = UniqueIdGenerator.getUniqueId19();
                    // If the set already contained the id, the test will fail.
                    assertTrue(allIds.add(id), "Duplicate ID generated concurrently: " + id);
                }
                latch.countDown();
            });
        }
        // Wait for all threads to finish (or timeout after 30 seconds).
        assertTrue(latch.await(30, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // Final sanity check: total number of unique IDs equals expected count.
        assertEquals(threadCount * idsPerThread, allIds.size(), "Unexpected number of unique IDs after concurrent execution");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getUniqueId19ReturnsValueWhenMapIsEmpty() throws Exception {
        // Mock the private static method to return a known constant.
        try (MockedStatic<UniqueIdGenerator> mocked = Mockito.mockStatic(UniqueIdGenerator.class, CALLS_REAL_METHODS)) {
            // Helper that invokes the private method via reflection.
            // The lambda is used only to give Mockito a method reference.
            mocked.when(() -> invokeFullUniqueId()).thenReturn(123456789L);
            long id = UniqueIdGenerator.getUniqueId19();
            assertEquals(123456789L, id, "The returned ID should be the mocked value");
            assertTrue(lastIdsFullMap.containsKey(123456789L), "The internal map must contain the generated ID");
            assertEquals(1, lastIdsFullMap.size(), "Exactly one entry should be present after the call");
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("duplicateScenarios")
    void getUniqueId19HandlesDuplicates(DuplicateScenario scenario) throws Exception {
        // 1️⃣ Pre‑populate the internal map.
        scenario.preExistingIds.forEach(id -> lastIdsFullMap.put(id, null));
        // 2️⃣ Mock the private static method to emit the desired sequence.
        try (MockedStatic<UniqueIdGenerator> mocked = Mockito.mockStatic(UniqueIdGenerator.class, CALLS_REAL_METHODS)) {
            // The iterator will be consumed each time the lambda is invoked.
            Iterator<Long> seq = scenario.fullIdSequence.iterator();
            mocked.when(() -> invokeFullUniqueId()).thenAnswer(invocation -> {
                if (!seq.hasNext()) {
                    fail("getFullUniqueId19() called more times than expected");
                }
                return seq.next();
            });
            long result = UniqueIdGenerator.getUniqueId19();
            assertEquals(scenario.expectedId, result, "The method should return the first unique value from the sequence");
            assertEquals(scenario.expectedMapSize, lastIdsFullMap.size(), "Map size after the call should match the number of distinct keys");
            assertTrue(lastIdsFullMap.containsKey(scenario.expectedId), "The map must contain the newly generated ID");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getUniqueId19EvictsEldestEntryWhenSizeExceedsLimit() throws Exception {
        // Fill the map with exactly 10 000 distinct IDs: 0 … 9 999
        for (long i = 0; i < 10_000L; i++) {
            lastIdsFullMap.put(i, null);
        }
        assertEquals(10_000, lastIdsFullMap.size(), "Pre‑condition: map must contain 10 000 entries");
        // Mock the private method to return the next ID (10 000)
        try (MockedStatic<UniqueIdGenerator> mocked = Mockito.mockStatic(UniqueIdGenerator.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> invokeFullUniqueId()).thenReturn(10_000L);
            long returned = UniqueIdGenerator.getUniqueId19();
            assertEquals(10_000L, returned, "Returned ID should be the mocked value");
            assertEquals(10_000, lastIdsFullMap.size(), "Map size must stay at the configured limit (10 000)");
            assertFalse(lastIdsFullMap.containsKey(0L), "The eldest entry (0) should have been evicted");
            assertTrue(lastIdsFullMap.containsKey(10_000L), "The newly added ID must be present");
        }
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getUniqueId19AlwaysUnlocksEvenWhenExceptionOccurs() throws Exception {
//         // Replace the real lock with a Mockito mock to observe unlock().
//         java.util.concurrent.locks.Lock mockLock = mock(java.util.concurrent.locks.Lock.class);
//         Field lockField = UniqueIdGenerator.class.getDeclaredField("lock19");
//         lockField.setAccessible(true);
//         lockField.set(null, mockLock);
//         // Replace the internal map with a mock that throws on put().
//         @SuppressWarnings("unchecked")
//         Map<Long, Long> throwingMap = mock(Map.class);
//         when(throwingMap.containsKey(anyLong())).thenReturn(false);
//         doThrow(new RuntimeException("simulated failure")).when(throwingMap).put(anyLong(), isNull());
//         // Swap the map via reflection.
//         Field mapField = UniqueIdGenerator.class.getDeclaredField("lastIdsFull");
//         mapField.setAccessible(true);
//         mapField.set(null, throwingMap);
//         // The private method can return anything – it will never be used because
//         // the put() throws first.  No need to mock it.
//         try {
//             UniqueIdGenerator.getUniqueId19();
//             fail("Expected RuntimeException to be propagated");
//         } catch (RuntimeException ignored) {
//             // expected
//         }
//         // Verify that unlock() was called exactly once (the finally block).
//         verify(mockLock, times(1)).unlock();
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void getUniqueId19ReturnsNegativeWhenFullIdIsNegative() throws Exception {
        try (MockedStatic<UniqueIdGenerator> mocked = Mockito.mockStatic(UniqueIdGenerator.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> invokeFullUniqueId()).thenReturn(-1L);
            long result = UniqueIdGenerator.getUniqueId19();
            assertEquals(-1L, result, "Method should return the mocked negative value");
            assertTrue(lastIdsFullMap.containsKey(-1L), "The map must contain the negative key after the call");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getUniqueId19HandlesLongMaxValue() throws Exception {
        try (MockedStatic<UniqueIdGenerator> mocked = Mockito.mockStatic(UniqueIdGenerator.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> invokeFullUniqueId()).thenReturn(Long.MAX_VALUE);
            long result = UniqueIdGenerator.getUniqueId19();
            assertEquals(Long.MAX_VALUE, result, "Returned value should be Long.MAX_VALUE");
            assertTrue(lastIdsFullMap.containsKey(Long.MAX_VALUE), "Map must contain Long.MAX_VALUE as a key");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mapSizeNeverExceedsLimitAfterManyCalls() throws Exception {
        // Pre‑populate with 10 000 IDs (0 … 9 999)
        for (long i = 0; i < 10_000L; i++) {
            lastIdsFullMap.put(i, null);
        }
        // Use an AtomicLong to generate deterministic sequential IDs starting at 10 000.
        AtomicLong seq = new AtomicLong(10_000L);
        try (MockedStatic<UniqueIdGenerator> mocked = Mockito.mockStatic(UniqueIdGenerator.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> invokeFullUniqueId()).thenAnswer(inv -> seq.getAndIncrement());
            // Call the method 20 001 times.
            for (int i = 0; i < 20_001; i++) {
                UniqueIdGenerator.getUniqueId19();
            }
        }
        assertEquals(10_000, lastIdsFullMap.size(), "Map size must stay capped at 10 000 after many insertions");
        // The smallest key now should be 10 001 (0 … 10 000 have been evicted).
        long smallest = Collections.min(lastIdsFullMap.keySet());
        assertEquals(10_001L, smallest, "The eldest 10 001 keys should have been removed, leaving the smallest key as 10 001");
    }
}