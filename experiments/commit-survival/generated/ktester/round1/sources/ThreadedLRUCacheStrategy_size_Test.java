package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

class ThreadedLRUCacheStrategy_size_Test {

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Create a fresh cache instance before each test so that tests are
     * completely independent.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 100 (arbitrary but valid)
        cache = new ThreadedLRUCacheStrategy<>(5, 100);
    }

    /**
     * Clear the cache after each test to avoid side‑effects if a test
     * forgets to remove entries.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Shut down the shared scheduler used by all {@link ThreadedLRUCacheStrategy}
     * instances. This prevents thread‑leaks when the test suite finishes.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    @Test
    void sizeOnEmptyCacheIsZero() {
        // given: a freshly created cache (setupBeforeEach)
        // when:
        int size = cache.size();
        // then:
        assertEquals(0, size, "A newly created cache should have size 0");
    }

    @Test
    void sizeReflectsNumberOfInsertedEntries() {
        // given:
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // when:
        int size = cache.size();
        // then:
        assertEquals(3, size, "Cache size should equal the number of distinct keys inserted");
    }

    @Test
    void sizeDecreasesAfterRemoval() {
        // given:
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertEquals(3, cache.size(), "Pre‑condition check");
        // when:
        cache.remove("b");
        // then:
        assertEquals(2, cache.size(), "Cache size should decrease after a key is removed");
    }

    @Test
    void sizeCanExceedCapacityBeforePurgeRuns() {
        // given: capacity is 5, we insert 8 entries
        for (int i = 0; i < 8; i++) {
            cache.put("key" + i, i);
        }
        // when:
        int size = cache.size();
        // then:
        // The underlying map will contain all 8 entries until the scheduled purge runs.
        // We assert that size reflects the number of puts we performed.
        assertEquals(8, size, "Size should reflect all inserted entries even if capacity is exceeded");
    }

    @Test
    void sizeAfterClearReturnsZero() {
        // Populate cache with several entries
        cache.put("x", 1);
        cache.put("y", 2);
        cache.put("z", 3);
        assertEquals(3, cache.size(), "Pre‑condition check");
        // Clear the cache
        cache.clear();
        // Verify size is zero
        assertEquals(0, cache.size(), "Size should be 0 after clear()");
    }

    @Test
    void sizeAfterOverwritingExistingKey() {
        // Insert a key‑value pair
        cache.put("dup", 100);
        // Overwrite with a different value using the same key
        cache.put("dup", 200);
        // Size must still be 1
        assertEquals(1, cache.size(), "Overwriting an existing key must not increase size");
    }

    @Test
    void sizeAfterPutAllWithDuplicateKeys() {
        // Prepare a source map with duplicate keys (the last entry wins)
        Map<String, Integer> source = new HashMap<>();
        source.put("k1", 1);
        source.put("k2", 2);
        // duplicate key "k1"
        source.put("k1", 3);
        // Perform putAll
        cache.putAll(source);
        // Expect only two distinct keys
        assertEquals(2, cache.size(), "putAll with duplicate keys should result in distinct key count");
    }

    @Test
    void sizeAfterPutAllWithEmptyMap() {
        // Empty source map
        Map<String, Integer> empty = Collections.emptyMap();
        // Perform putAll on a fresh cache
        cache.putAll(empty);
        // Size must stay 0
        assertEquals(0, cache.size(), "putAll with an empty map must leave size unchanged");
    }

    @Test
    void sizeAfterRemovingNonExistentKey() {
        // Insert two entries
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(2, cache.size(), "Pre‑condition check");
        // Attempt to remove a key that does not exist
        cache.remove("c");
        // Size should remain unchanged
        assertEquals(2, cache.size(), "Removing a non‑existent key must not affect size");
    }

    @Test
    void sizeUnderConcurrentModifications() throws Exception {
        // Simulate concurrent puts from 5 distinct threads
        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            tasks.add(() -> {
                cache.put("concurrent-" + idx, idx);
                return null;
            });
        }
        // Execute and wait for completion
        executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(1, TimeUnit.SECONDS), "Executor should terminate");
        // Verify size equals the number of successful puts
        assertEquals(5, cache.size(), "Size must equal total successful concurrent puts");
    }

    @Test
    void sizeAfterMixedConcurrentPutsAndRemoves() throws Exception {
        // Phase 1: three threads each put a unique entry
        ExecutorService exec = Executors.newFixedThreadPool(5);
        List<Callable<Void>> phase1 = Arrays.asList(() -> {
            cache.put("p1-a", 1);
            return null;
        }, () -> {
            cache.put("p1-b", 2);
            return null;
        }, () -> {
            cache.put("p1-c", 3);
            return null;
        });
        exec.invokeAll(phase1);
        // Phase 2: two threads each remove one of the above entries
        List<Callable<Void>> phase2 = Arrays.asList(() -> {
            cache.remove("p1-a");
            return null;
        }, () -> {
            cache.remove("p1-b");
            return null;
        });
        exec.invokeAll(phase2);
        // Phase 3: another thread puts two new distinct entries
        List<Callable<Void>> phase3 = Collections.singletonList(() -> {
            cache.put("p3-x", 10);
            cache.put("p3-y", 20);
            return null;
        });
        exec.invokeAll(phase3);
        exec.shutdown();
        assertTrue(exec.awaitTermination(1, TimeUnit.SECONDS), "Executor should terminate");
        // Expected final size: 1 (remaining from phase1) + 2 (new from phase3) = 3
        assertEquals(3, cache.size(), "Final size after mixed concurrent puts/removes must be 3");
    }

    @Test
    void sizeWhenInsertingNullKeyThrowsException() {
        // According to the API doc, null keys are allowed, but the underlying
        // ConcurrentMap used by this implementation does NOT permit null keys.
        // The expected behaviour is a NullPointerException.
        assertThrows(NullPointerException.class, () -> cache.put(null, 1), "Putting a null key should throw NullPointerException");
        // Size must remain unchanged (still 0)
        assertEquals(0, cache.size(), "Size should stay 0 after failed null‑key insertion");
    }

    @Test
    void sizeWhenInsertingNullValueThrowsException() {
        // Same reasoning as the null‑key test – null values are not accepted.
        assertThrows(NullPointerException.class, () -> cache.put("nullVal", null), "Putting a null value should throw NullPointerException");
        // Size must remain unchanged (still 0)
        assertEquals(0, cache.size(), "Size should stay 0 after failed null‑value insertion");
    }

    @Test
    void sizeWhenInternalCacheIsNullThrowsException() throws Exception {
        // Use reflection to set the private 'cache' field to null
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // Invoking size() should now throw NullPointerException
        assertThrows(NullPointerException.class, cache::size, "Calling size() when internal cache is null must throw NullPointerException");
    }
}
