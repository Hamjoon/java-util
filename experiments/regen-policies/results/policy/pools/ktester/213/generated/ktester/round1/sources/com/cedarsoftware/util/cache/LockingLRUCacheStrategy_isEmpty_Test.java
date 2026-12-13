package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class LockingLRUCacheStrategy_isEmpty_Test {

    private LockingLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh cache for each test; default capacity 3 (>0) is sufficient for most scenarios
        cache = new LockingLRUCacheStrategy<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover state between tests
        cache = null;
    }

    static Stream<Arguments> nullKeyValueProvider() {
        return Stream.of(Arguments.of(null, 42, false, "null key with non‑null value"), Arguments.of("k", null, false, "non‑null key with null value"), Arguments.of(null, null, false, "null key/value pair inserted"));
    }

    @Test
    void isEmpty_OnNewCache_ReturnsTrue() {
        // Given: a newly created cache (already set up in @BeforeEach)
        // When
        boolean result = cache.isEmpty();
        // Then
        assertTrue(result, "A newly created cache should be empty");
    }

    @Test
    void isEmpty_AfterPut_ReturnsFalse() {
        // Given
        cache.put("key1", 10);
        // When
        boolean result = cache.isEmpty();
        // Then
        assertFalse(result, "Cache should not be empty after a put operation");
    }

    @Test
    void isEmpty_AfterClear_ReturnsTrue() {
        // Given
        cache.put("key1", 10);
        cache.put("key2", 20);
        cache.clear();
        // When
        boolean result = cache.isEmpty();
        // Then
        assertTrue(result, "Cache should be empty after clear()");
    }

    @Test
    void isEmpty_AfterRemovingAllEntries_ReturnsTrue() {
        // Given
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.remove("k1");
        cache.remove("k2");
        // When
        boolean result = cache.isEmpty();
        // Then
        assertTrue(result, "Cache should be empty after removing all entries");
    }

    @Test
    void isEmpty_AfterRemovingSomeEntries_ReturnsFalse() {
        // Given
        cache.put("k1", 1);
        cache.put("k2", 2);
        // one entry remains
        cache.remove("k1");
        // When
        boolean result = cache.isEmpty();
        // Then
        assertFalse(result, "Cache should not be empty when at least one entry remains");
    }

    @Test
    void isEmpty_AllowsNullKeyAndValue() {
        // Given
        cache.put(null, null);
        // When
        boolean result = cache.isEmpty();
        // Then
        assertFalse(result, "Cache should not be empty after inserting a null key/value pair");
    }

    @Test
    void isEmpty_WithZeroCapacity_EverEmpty() {
        // Cache with capacity 0 should never store entries
        LockingLRUCacheStrategy<String, Integer> zeroCapCache = new LockingLRUCacheStrategy<>(0);
        zeroCapCache.put("a", 1);
        zeroCapCache.put("b", 2);
        assertTrue(zeroCapCache.isEmpty(), "Cache with capacity 0 must remain empty even after put attempts");
    }

    @Test
    void isEmpty_AfterIncreasingCapacity_RemainsNonEmpty() throws Exception {
        // Start with capacity 1, put an entry, then increase capacity via reflection
        LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(1);
        smallCache.put("x", 100);
        assertFalse(smallCache.isEmpty(), "Cache should be non‑empty after first put");
        // Use reflection to locate a private field that stores capacity.
        // The actual field name may differ; we try common candidates.
        Field capacityField = null;
        for (String name : List.of("capacity", "maxSize", "maxCapacity")) {
            try {
                capacityField = LockingLRUCacheStrategy.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        assertNotNull(capacityField, "Unable to locate capacity field via reflection");
        capacityField.setAccessible(true);
        // enlarge capacity
        capacityField.setInt(smallCache, 10);
        // The cache already contains the entry, so isEmpty() must still be false
        assertFalse(smallCache.isEmpty(), "After increasing capacity, existing entries remain and isEmpty() stays false");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullKeyValueProvider")
    void isEmpty_NullKeyOrValueScenarios(String key, Integer value, boolean expectedEmpty, String description) {
        // Insert the provided key/value
        cache.put(key, value);
        boolean result = cache.isEmpty();
        assertEquals(expectedEmpty, result, "After inserting [" + description + "] isEmpty() should be " + expectedEmpty);
    }

    @Test
    void isEmpty_RemoveNullKeyValue_ResultsInEmpty() {
        // Insert a null key/value pair, then remove it
        cache.put(null, null);
        assertFalse(cache.isEmpty(), "Cache should not be empty after insertion");
        cache.remove(null);
        assertTrue(cache.isEmpty(), "Cache should be empty after removing the null entry");
    }

    @Test
    void isEmpty_RepeatedClear_OnEmptyCache() {
        // clear on an already empty cache, twice
        cache.clear();
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should stay empty after repeated clear() calls");
    }

    @Test
    void isEmpty_RepeatedClear_AfterPopulating() {
        // Populate, clear, verify, then clear again
        cache.put("a", 1);
        cache.put("b", 2);
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should be empty after first clear()");
        // second clear
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should remain empty after second clear()");
    }

    @Test
    void isEmpty_PutAll_WithEntries() {
        Map<String, Integer> source = Map.of("x", 10, "y", 20, "z", 30);
        cache.putAll(source);
        assertFalse(cache.isEmpty(), "Cache should not be empty after putAll with entries");
    }

    @Test
    void isEmpty_PutAll_WithEmptyMap() {
        cache.putAll(Collections.emptyMap());
        assertTrue(cache.isEmpty(), "Cache should stay empty after putAll with an empty map");
    }

    @Test
    void isEmpty_PutAll_OverwriteExistingKeys() {
        cache.put("k1", 1);
        cache.put("k2", 2);
        Map<String, Integer> overwrite = Map.of("k1", 10, "k2", 20);
        cache.putAll(overwrite);
        assertFalse(cache.isEmpty(), "Cache should remain non‑empty after overwriting existing keys");
        // Verify values were indeed overwritten (not required for isEmpty, but sanity check)
        assertEquals(10, cache.get("k1"));
        assertEquals(20, cache.get("k2"));
    }

    @Test
    void isEmpty_ConcurrentClear_OnInitiallyEmptyCache() throws Exception {
        int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Each thread will wait on startLatch, then call clear()
        for (int i = 0; i < threadCount; i++) {
            exec.submit(() -> {
                try {
                    startLatch.await();
                    cache.clear();
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // let all threads run
        startLatch.countDown();
        // wait for completion
        doneLatch.await();
        exec.shutdownNow();
        assertTrue(cache.isEmpty(), "Cache must stay empty after concurrent clear() calls");
    }

    @Test
    void isEmpty_ConcurrentPut_DistinctKeys() throws Exception {
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Each thread inserts a unique key/value
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            exec.submit(() -> {
                try {
                    startLatch.await();
                    cache.put("key-" + idx, idx);
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        doneLatch.await();
        exec.shutdownNow();
        assertFalse(cache.isEmpty(), "Cache should contain entries after concurrent puts");
        assertEquals(threadCount, cache.size(), "Cache size should equal number of distinct concurrent puts");
    }

    @Test
    void isEmpty_ConcurrentInsertRemove_MayObserveTrue() throws Exception {
        // One thread repeatedly puts and removes the same key.
        // Another thread repeatedly checks isEmpty().
        // The test only asserts that no exception occurs and that true can be observed.
        ExecutorService exec = Executors.newFixedThreadPool(2);
        final String sharedKey = "toggle";
        final int iterations = 1_000;
        // Thread 1: toggle the key
        Callable<Void> toggleTask = () -> {
            for (int i = 0; i < iterations; i++) {
                cache.put(sharedKey, i);
                cache.remove(sharedKey);
            }
            return null;
        };
        // Thread 2: repeatedly call isEmpty()
        Callable<Boolean> observeTask = () -> {
            boolean sawTrue = false;
            for (int i = 0; i < iterations; i++) {
                if (cache.isEmpty()) {
                    sawTrue = true;
                }
            }
            return sawTrue;
        };
        Future<Void> toggleFuture = exec.submit(toggleTask);
        Future<Boolean> observeFuture = exec.submit(observeTask);
        // wait for toggle thread to finish
        toggleFuture.get();
        // result from observer
        boolean sawTrue = observeFuture.get();
        exec.shutdownNow();
        // The exact timing is nondeterministic; we only require that true is a possible observation.
        assertTrue(sawTrue, "During rapid insert/remove, isEmpty() should at some point return true");
    }
}