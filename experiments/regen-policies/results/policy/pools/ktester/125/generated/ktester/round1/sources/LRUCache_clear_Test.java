package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InOrder;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.*;

class LRUCache_clear_Test {

    private LRUCache<Integer, String> cache;

    @AfterAll
    static void teardownAfterAll() {
        // The threaded strategy creates a shared executor that must be shut down.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide the two strategy types used by the cache.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper to create a cache with a given strategy.
     */
    private void createCache(LRUCache.StrategyType strategy) {
        // capacity 3 is enough for the tests
        cache = new LRUCache<>(3, strategy);
    }

    /* --------------------------------------------------------------
     * Helper method to inject a mock strategy via reflection.
     * -------------------------------------------------------------- */
    private static void injectMockStrategy(LRUCache<?, ?> cache, Map<?, ?> mockStrategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockStrategy);
    }

    /**
     * Verify that calling clear on a populated cache empties it.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearRemovesAllEntries(LRUCache.StrategyType strategy) {
        createCache(strategy);
        // Populate the cache
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        assertEquals(3, cache.size(), "Cache should contain three entries before clear");
        assertFalse(cache.isEmpty(), "Cache should not be empty before clear");
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
        assertEquals("C", cache.get(3));
        // Invoke the method under test
        cache.clear();
        // Verify the cache is empty
        assertEquals(0, cache.size(), "Cache size should be zero after clear");
        assertTrue(cache.isEmpty(), "Cache should be empty after clear");
        assertNull(cache.get(1));
        assertNull(cache.get(2));
        assertNull(cache.get(3));
        assertFalse(cache.containsKey(1));
        assertFalse(cache.containsKey(2));
        assertFalse(cache.containsKey(3));
    }

    /**
     * Verify that calling clear on an already empty cache does not throw and leaves it empty.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearOnEmptyCacheIsNoOp(LRUCache.StrategyType strategy) {
        createCache(strategy);
        assertTrue(cache.isEmpty(), "Cache should start empty");
        assertEquals(0, cache.size());
        // No entries added – just clear
        cache.clear();
        // Still empty
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /**
     * After a clear, the cache should accept new entries normally.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearThenPutWorks(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "first");
        cache.put(2, "second");
        assertEquals(2, cache.size());
        cache.clear();
        assertTrue(cache.isEmpty());
        // Add new entries after clear
        cache.put(3, "third");
        cache.put(4, "fourth");
        assertEquals(2, cache.size());
        assertEquals("third", cache.get(3));
        assertEquals("fourth", cache.get(4));
    }

    /**
     * Ensure that clear also removes a null key/value entry if present.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearRemovesNullKeyAndValue(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(null, null);
        cache.put(1, "one");
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        cache.clear();
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey(null));
        assertFalse(cache.containsValue(null));
        assertNull(cache.get(null));
    }

    /**
     * Verify that the underlying strategy's clear() method is invoked exactly once.
     * We replace the private {@code strategy} field with a Mockito mock.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearInvokesStrategyExactlyOnce(LRUCache.StrategyType strategy) throws Exception {
        createCache(strategy);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        injectMockStrategy(cache, mockStrategy);
        cache.clear();
        verify(mockStrategy, times(1)).clear();
    }

    /**
     * After removing a specific entry, clear() should remove the rest as well.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearAfterRemovalEmptiesCache(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        cache.remove(2);
        assertEquals(2, cache.size());
        assertNull(cache.get(2));
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertNull(cache.get(1));
        assertNull(cache.get(3));
    }

    /**
     * putAll() followed by clear() empties the cache but does not affect the source map.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearAfterPutAllDoesNotAffectSourceMap(LRUCache.StrategyType strategy) {
        createCache(strategy);
        Map<Integer, String> source = new HashMap<>();
        source.put(10, "ten");
        source.put(20, "twenty");
        cache.putAll(source);
        assertEquals(2, cache.size());
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        // source map must stay unchanged
        assertEquals(2, source.size());
        assertEquals("ten", source.get(10));
        assertEquals("twenty", source.get(20));
    }

    /**
     * Invoking clear() twice in a row leaves the cache empty and does not throw.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void doubleClearIsIdempotent(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "first");
        cache.clear();
        // second clear
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /**
     * Iterator obtained before clear() should detect concurrent modification.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void iteratorDetectsClearModification(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        Iterator<Integer> it = cache.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        // clear the cache while iterator is still alive
        cache.clear();
        // The next call must throw CME according to the Map contract
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    /**
     * Iterators obtained after clear() operate on an empty collection.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void iteratorsAfterClearAreEmpty(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "one");
        cache.clear();
        assertFalse(cache.keySet().iterator().hasNext());
        assertFalse(cache.values().iterator().hasNext());
        assertFalse(cache.entrySet().iterator().hasNext());
    }

    /**
     * Multiple threads invoking clear() concurrently should leave the cache empty.
     */
    @Test
    void concurrentClearEndsEmpty() throws Exception {
        createCache(LRUCache.StrategyType.THREADED);
        // Fill the cache first
        for (int i = 0; i < 10; i++) cache.put(i, "v" + i);
        ExecutorService exec = Executors.newFixedThreadPool(5);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            tasks.add(() -> {
                cache.clear();
                return null;
            });
        }
        exec.invokeAll(tasks);
        exec.shutdown();
        exec.awaitTermination(5, TimeUnit.SECONDS);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /**
     * Concurrent clear() with concurrent puts should result in a consistent state.
     * The final size must be either 0 (if the last operation was clear) or equal
     * to the number of puts that occurred after the last clear. We only assert
     * that the size never exceeds the number of puts and that no exception occurs.
     */
    @Test
    void concurrentClearAndPutMaintainConsistency() throws Exception {
        createCache(LRUCache.StrategyType.LOCKING);
        final int putThreads = 4;
        final int clearThreads = 2;
        final int putsPerThread = 50;
        ExecutorService exec = Executors.newFixedThreadPool(putThreads + clearThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger totalPuts = new AtomicInteger(0);
        // put tasks
        for (int i = 0; i < putThreads; i++) {
            final int threadId = i;
            exec.submit(() -> {
                startLatch.await();
                for (int j = 0; j < putsPerThread; j++) {
                    int key = threadId * putsPerThread + j;
                    cache.put(key, "v" + key);
                    totalPuts.incrementAndGet();
                }
                return null;
            });
        }
        // clear tasks
        for (int i = 0; i < clearThreads; i++) {
            exec.submit(() -> {
                startLatch.await();
                cache.clear();
                return null;
            });
        }
        // start all threads
        startLatch.countDown();
        exec.shutdown();
        exec.awaitTermination(10, TimeUnit.SECONDS);
        // The size must be <= total puts and never negative.
        assertTrue(cache.size() >= 0 && cache.size() <= totalPuts.get(), "Cache size should be between 0 and total puts");
    }

    /**
     * If the underlying strategy's clear() throws a RuntimeException,
     * the same exception should propagate out of LRUCache.clear().
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearPropagatesRuntimeExceptionFromStrategy(LRUCache.StrategyType strategy) throws Exception {
        createCache(strategy);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        doThrow(new IllegalStateException("strategy failure")).when(mockStrategy).clear();
        injectMockStrategy(cache, mockStrategy);
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::clear);
        assertEquals("strategy failure", ex.getMessage());
    }

    /**
     * clear() after shutdown() must not throw and leaves the cache empty.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearAfterShutdownIsSafe(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "one");
        // may stop background threads
        cache.shutdown();
        // clear should be safe even after shutdown
        assertDoesNotThrow(cache::clear);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /**
     * OutOfMemoryError thrown by the strategy must propagate unchanged.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clearPropagatesOutOfMemoryError(LRUCache.StrategyType strategy) throws Exception {
        createCache(strategy);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        doThrow(new OutOfMemoryError("simulated OOM")).when(mockStrategy).clear();
        injectMockStrategy(cache, mockStrategy);
        OutOfMemoryError err = assertThrows(OutOfMemoryError.class, cache::clear);
        assertEquals("simulated OOM", err.getMessage());
    }
}
