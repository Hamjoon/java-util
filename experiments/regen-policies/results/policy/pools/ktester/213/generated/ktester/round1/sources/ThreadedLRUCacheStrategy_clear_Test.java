package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_clear_Test {

    /**
     * Instance under test – a small cache so the background purge task does not interfere.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Common configuration for all tests.
     */
    private static final int CAPACITY = 5;

    private static final int CLEANUP_DELAY_MILLIS = 100;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test case.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        // Populate the cache with a few entries – enough to prove that clear() actually removes them.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test to avoid interference with the scheduler.
        if (cache != null) {
            cache.clear();
        }
    }

    @Test
    void clear_RemovesAllEntries_andCacheIsEmpty() {
        // Pre‑condition check – the cache should contain the entries added in @BeforeEach.
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three entries");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty");
        // ---- Given -----------------------------------------------------------
        // (All setup is performed in @BeforeEach; nothing else required here.)
        // ---- When ------------------------------------------------------------
        cache.clear();
        // ---- Then ------------------------------------------------------------
        assertEquals(0, cache.size(), "Cache size after clear() should be zero");
        assertTrue(cache.isEmpty(), "Cache should report empty after clear()");
        // Also verify that a lookup returns null (the Map contract for a missing key).
        assertNull(cache.get("one"), "Lookup after clear() should return null");
    }

    @Test
    void clear_OnAlreadyEmptyCacheDoesNotThrow() {
        // Empty the cache first.
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should be empty before invoking clear again");
        // Invoke clear again – should be a no‑op and must not throw.
        assertDoesNotThrow(() -> cache.clear(), "Calling clear on an already empty cache should not throw");
        assertTrue(cache.isEmpty(), "Cache should remain empty after second clear()");
    }

    @Test
    void clear_FollowedByPut_AllowsNormalOperation() {
        // make the cache empty
        cache.clear();
        assertTrue(cache.isEmpty());
        // put a fresh entry
        cache.put("newKey", 42);
        assertEquals(1, cache.size(), "Cache should contain exactly one entry after put");
        assertEquals(42, cache.get("newKey"));
        assertFalse(cache.isEmpty());
    }

    @Test
    void clear_ConcurrentPutsAndClear_NoExceptionsAndCacheEmpty() throws Exception {
        final int threadCount = 8;
        final int putsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Threads that continuously put entries.
        for (int i = 0; i < threadCount; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    // wait for the signal to start
                    startLatch.await();
                    for (int j = 0; j < putsPerThread; j++) {
                        cache.put("key-" + id + "-" + j, j);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Thread that invokes clear while puts are happening.
        Future<?> clearFuture = executor.submit(() -> {
            try {
                // start together with the putters
                startLatch.await();
                // Small random delay to increase interleaving chance
                Thread.sleep(10);
                cache.clear();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        // Release all threads.
        startLatch.countDown();
        // Wait for all putters to finish.
        doneLatch.await();
        // Wait for clear thread to finish (should already be done).
        clearFuture.get();
        // At this point no exception should have escaped any thread.
        assertEquals(0, cache.size(), "After concurrent puts and a clear, cache must be empty");
        assertTrue(cache.isEmpty(), "Cache should report empty");
        assertNull(cache.get("anyKey"));
        executor.shutdownNow();
    }

    @Test
    void clear_AfterLargeNumberOfEntries_EmptiesCache() {
        int largeCount = 10_000;
        for (int i = 0; i < largeCount; i++) {
            cache.put("k" + i, i);
        }
        assertTrue(cache.size() > 0, "Cache should contain many entries before clear");
        cache.clear();
        assertEquals(0, cache.size(), "Cache size must be zero after clear");
        assertTrue(cache.isEmpty(), "Cache must be empty after clear");
        assertNull(cache.get("k9999"), "Lookup of any previous key must return null");
        assertFalse(cache.containsKey("k0"));
    }

    @Test
    void clear_DoesNotAffectReportedCapacity() {
        int before = cache.getCapacity();
        cache.clear();
        int after = cache.getCapacity();
        assertEquals(before, after, "Cache capacity should remain unchanged after clear");
    }

    @Test
    void clear_EmptiesCollectionViews() {
        // Sanity check: views are non‑empty before clear.
        assertFalse(cache.keySet().isEmpty());
        assertFalse(cache.values().isEmpty());
        assertTrue(cache.entrySet().iterator().hasNext());
        cache.clear();
        assertEquals(0, cache.keySet().size(), "keySet() must be empty after clear");
        assertEquals(0, cache.values().size(), "values() must be empty after clear");
        assertFalse(cache.entrySet().iterator().hasNext(), "entrySet() iterator must have no elements after clear");
    }

    @Test
    void clear_IdempotentMultipleCalls() {
        // first clear – makes it empty
        cache.clear();
        assertTrue(cache.isEmpty());
        // Second clear must not throw and must keep the cache empty.
        assertDoesNotThrow(() -> cache.clear(), "Second clear should not throw");
        assertTrue(cache.isEmpty(), "Cache should still be empty after second clear");
        assertEquals(0, cache.size());
    }

    @Test
    void clear_WhenInternalCacheIsNull_ThrowsNullPointerException() throws Exception {
        // Use reflection to set the private 'cache' field to null.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // The clear method dereferences the field; we expect NPE.
        assertThrows(NullPointerException.class, () -> cache.clear(), "Calling clear when internal cache is null should throw NPE");
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 5, 20 })
    void clear_WithVariousCapacities_DoesNotAffectCapacity(int capacity) {
        ThreadedLRUCacheStrategy<String, Integer> localCache = new ThreadedLRUCacheStrategy<>(capacity, CLEANUP_DELAY_MILLIS);
        localCache.put("a", 1);
        localCache.put("b", 2);
        int before = localCache.getCapacity();
        localCache.clear();
        assertEquals(0, localCache.size());
        assertTrue(localCache.isEmpty());
        assertEquals(before, localCache.getCapacity(), "Capacity must stay the same for capacity=" + capacity);
    }
}
