package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getUniqueId19_Test {

    @BeforeEach
    void beforeEach() {
        resetGeneratorState();
    }

    private static void resetGeneratorState() {
        try {
            setStaticField("count2", 0);
            setStaticField("lastTimeMillis19", 0L);
            setStaticField("lastGeneratedId19", 0L);
            setFinalStaticField("serverId", 0);
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset UniqueIdGenerator state", e);
        }
    }

    private static void setStaticField(String name, Object value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    private static void setFinalStaticField(String name, Object value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        // Remove the final modifier
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~Modifier.FINAL);
        f.set(null, value);
    }

//     private static void resetGeneratorState() {
//         try {
//             setStaticField("count2", 0);
//             setStaticField("lastTimeMillis19", 0L);
//             setStaticField("lastGeneratedId19", 0L);
//             setFinalStaticField("serverId", 0);
//         } catch (Exception e) {
//             throw new RuntimeException("Failed to reset UniqueIdGenerator state", e);
//         }
//     }

//     private static void setStaticField(String name, Object value) throws Exception {
//         Field f = UniqueIdGenerator.class.getDeclaredField(name);
//         f.setAccessible(true);
//         f.set(null, value);
//     }

//     private static void setFinalStaticField(String name, Object value) throws Exception {
//         Field f = UniqueIdGenerator.class.getDeclaredField(name);
//         f.setAccessible(true);
//         Field modifiers = Field.class.getDeclaredField("modifiers");
//         modifiers.setAccessible(true);
//         modifiers.setInt(f, f.getModifiers() & ~Modifier.FINAL);
//         f.set(null, value);
//     }

    @Test
    void generatedIdHasCorrectLengthAndIsIncreasing() {
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();
        // Length check – 19 digits
        assertEquals(19, String.valueOf(first).length(), "First generated ID should have 19 digits");
        assertEquals(19, String.valueOf(second).length(), "Second generated ID should have 19 digits");
        // Monotonic increase
        assertTrue(second > first, "Second ID should be greater than the first ID");
    }

    @Test
    void sequentialGenerationProducesUniqueAndMonotonicIds() {
        // well below the 10 000 per‑ms limit
        final int count = 20_000;
        long previous = -1L;
        Set<Long> seen = new HashSet<>(count);
        for (int i = 0; i < count; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            // Verify uniqueness
            assertTrue(seen.add(id), "Duplicate ID detected at iteration " + i);
            // Verify monotonic increase
            if (previous != -1L) {
                assertTrue(id > previous, "ID not increasing at iteration " + i + " (prev=" + previous + ", cur=" + id + ")");
            }
            previous = id;
        }
        assertEquals(count, seen.size(), "All generated IDs should be unique");
    }

    @Test
    void concurrentGenerationProducesNoDuplicates() throws InterruptedException {
        final int threads = 8;
        // total 40 000 IDs
        final int idsPerThread = 5_000;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        Set<Long> concurrentIds = ConcurrentHashMap.newKeySet();
        for (int t = 0; t < threads; t++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start at the same time
                    startLatch.await();
                    for (int i = 0; i < idsPerThread; i++) {
                        long id = UniqueIdGenerator.getUniqueId19();
                        // The concurrent set guarantees thread‑safe add
                        assertTrue(concurrentIds.add(id), "Duplicate ID detected in concurrent execution");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all worker threads
        startLatch.countDown();
        // Wait for completion (with a generous timeout to avoid test hangs)
        assertTrue(doneLatch.await(30, TimeUnit.SECONDS), "Timed out waiting for concurrent ID generation");
        executor.shutdownNow();
        // Verify total count matches expectation
        int expectedTotal = threads * idsPerThread;
        assertEquals(expectedTotal, concurrentIds.size(), "All concurrently generated IDs should be unique");
    }

    @Test
    void normalIdGeneration_FirstCallProducesPositive19DigitId() {
        long id = UniqueIdGenerator.getUniqueId19();
        assertTrue(id > 0, "ID must be positive");
        assertEquals(19, String.valueOf(id).length(), "ID must be exactly 19 digits long");
    }

    @Test
    void clockRegressionHandling_usesPreviousTimestamp() {
        long previousTs = 1_600_000_000_000L;
        setStaticField("lastTimeMillis19", previousTs);
        setStaticField("lastGeneratedId19", 0L);
        setStaticField("count2", 0);
        try (MockedStatic<System> mocked = Mockito.mockStatic(System.class)) {
            mocked.when(System::currentTimeMillis).thenReturn(previousTs - 1_000L);
            long id = UniqueIdGenerator.getUniqueId19();
            long expected = (previousTs * 1_000_000L) + 0L + 0L;
            assertEquals(expected, id, "When clock moves backwards the ID must be based on the previous timestamp");
        }
    }

    @Test
    void sameMillisecondCounterIncrement_DifferenceIsExactly100() {
        long fixedTs = System.currentTimeMillis();
        setStaticField("lastTimeMillis19", fixedTs);
        setStaticField("count2", 0);
        setStaticField("lastGeneratedId19", 0L);
        try (MockedStatic<System> mocked = Mockito.mockStatic(System.class)) {
            mocked.when(System::currentTimeMillis).thenReturn(fixedTs);
            long first = UniqueIdGenerator.getUniqueId19();
            long second = UniqueIdGenerator.getUniqueId19();
            assertEquals(100L, second - first, "IDs generated within the same millisecond must differ by exactly 100");
        }
    }

    @Test
    void counterOverflowForcesWaitForNextMillisecond() {
        long fixedTs = 1_500_000_000_000L;
        setStaticField("lastTimeMillis19", fixedTs);
        setStaticField("count2", 9_999);
        setStaticField("lastGeneratedId19", 0L);
        try (MockedStatic<System> mocked = Mockito.mockStatic(System.class)) {
            mocked.when(System::currentTimeMillis).thenReturn(fixedTs).thenReturn(fixedTs).thenReturn(fixedTs + 1);
            long id = UniqueIdGenerator.getUniqueId19();
            long timestampPart = id / 1_000_000L;
            assertTrue(timestampPart > fixedTs, "After overflow the timestamp part must be greater than the previous millisecond");
        }
    }

    @Test
    void fallbackIncrementWhenCalculatedIdNotGreater() {
        long hugePrev = 9_999_999_999_999_999L;
        setStaticField("lastGeneratedId19", hugePrev);
        setStaticField("lastTimeMillis19", 0L);
        setStaticField("count2", 0);
        try (MockedStatic<System> mocked = Mockito.mockStatic(System.class)) {
            mocked.when(System::currentTimeMillis).thenReturn(1L);
            long id = UniqueIdGenerator.getUniqueId19();
            assertEquals(hugePrev + 1, id, "When the computed ID is not greater than the previous one, the method must return previous+1");
        }
    }
}