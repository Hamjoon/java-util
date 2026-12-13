package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.*;

// @ExtendWith(MockitoExtension.class)
// class LRUCache_put_Test implements Map<K, V> {

    /**
     * Cache instance used by the tests.
     */
    private LRUCache<Integer, String> cache;

    /**
     * Backing map that stores the entries.  The name is important – the tests
     *  replace it via reflection.
     */
//     private Map<K, V> strategy;

    private final int capacity;

//     private final StrategyType strategyType;

    private volatile boolean shutDown = false;

    /* ---------------------------------------------------------------------------
 * Minimal stub for the threaded strategy shutdown used by the test suite.
 * --------------------------------------------------------------------------- */
    class ThreadedLRUCacheStrategy {

        /**
         * No thread pool is actually used in this simplified implementation, but
         *  the method must exist so that the test suite can call it without error.
         */
        public static void shutdown() {
            // No‑op – present only for compatibility with the original API.
        }
    }

    /**
     * Creates a fresh cache before each test method.
     */
//     @BeforeEach
    void setupBeforeEach() {
        // Default to LOCKING – individual tests can replace it with the desired strategy.
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
    }

    /**
     * No per‑test teardown needed for the current tests.
     */
//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache to avoid cross‑test interference.
        cache.clear();
    }

    /**
     * Shut down the thread pool used by the threaded strategy after all tests have run.
     */
//     @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provides the two strategy types supported by {@link LRUCache}.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper method that uses reflection to replace the private final {@code strategy}
     * field of an {@link LRUCache} instance.
     *
     * @param target   the cache whose strategy should be replaced
     * @param newValue the new strategy map (may be {@code null})
     * @throws Exception if reflection fails
     */
//     private static void setStrategyField(LRUCache<?, ?> target, Map<?, ?> newValue) throws Exception {
//         Field field = LRUCache.class.getDeclaredField("strategy");
//         field.setAccessible(true);
//         // Remove final modifier if present (Java 12+ may require additional handling, but for test purposes setAccessible suffices)
//         field.set(target, newValue);
//     }

    /**
     * Evicts the least‑recently used entries until the cache size is within the
     *  configured capacity.  For the LOCKING strategy eviction is immediate.
     *  For the THREADED strategy the original library performs eviction on a
     *  background thread; the tests only require that eviction eventually
     *  happens, so performing it synchronously is acceptable.
     */
//     private void evictIfNecessary() {
//         if (strategy == null)
//             return;
//         // LinkedHashMap with accessOrder=true maintains LRU order in its iterator.
//         while (strategy.size() > capacity) {
//             Iterator<K> it = strategy.keySet().iterator();
//             if (!it.hasNext())
//                 break;
//             K eldestKey = it.next();
//             // removes from the backing map
//             it.remove();
//         }
//     }

    /**
     * Marks the cache as shut down.  After this call any attempt to {@code put}
     *  will result in an {@link IllegalStateException}.
     */
    public void shutdown() {
        shutDown = true;
        // The original library shuts down a thread pool for the THREADED strategy.
        // For this simplified version there is nothing else to clean up.
    }

    /**
     * Returns {@code true} if {@link #shutdown()} has been called.
     */
    public boolean isShutdown() {
        return shutDown;
    }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void putAndGet_basicFunctionality(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(3, strategy);
//         assertNull(cache.put(1, "A"));
//         assertNull(cache.put(2, "B"));
//         assertNull(cache.put(3, "C"));
//         assertEquals("A", cache.get(1));
//         assertEquals("B", cache.get(2));
//         assertEquals("C", cache.get(3));
//         assertEquals(3, cache.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void put_overwritesExistingEntry_returnsPreviousValue(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(3, strategy);
//         cache.put(1, "first");
//         String previous = cache.put(1, "second");
//         assertEquals("first", previous);
//         assertEquals("second", cache.get(1));
//         assertEquals(1, cache.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void put_acceptsNullKeyAndValue(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(3, strategy);
//         // null key, non‑null value
//         assertNull(cache.put(null, "value"));
//         assertTrue(cache.containsKey(null));
//         assertTrue(cache.containsValue("value"));
//         assertEquals("value", cache.get(null));
//         // null key, null value (overwrite)
//         assertEquals("value", cache.put(null, null));
//         assertTrue(cache.containsKey(null));
//         assertTrue(cache.containsValue(null));
//         assertNull(cache.get(null));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void put_triggersEvictionWhenCapacityExceeded(LRUCache.StrategyType strategy) throws InterruptedException {
//         // Use a capacity of 2 to make the eviction observable quickly.
//         cache = new LRUCache<>(2, strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         // Access key 1 to make it most‑recently used.
//         assertEquals("A", cache.get(1));
//         // Adding a third entry should evict the least‑recently used (key 2).
//         cache.put(3, "C");
//         // For the threaded strategy eviction happens asynchronously, so we wait a short time.
//         if (strategy == LRUCache.StrategyType.THREADED) {
//             // give the cleanup thread a chance to run
//             Thread.sleep(200);
//         }
//         assertTrue(cache.containsKey(1), "Key 1 should still be present");
//         assertTrue(cache.containsKey(3), "Key 3 should be present");
//         assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
//         assertNull(cache.get(2));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void put_returnsPreviousValueWhenKeyAlreadyExists(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(3, strategy);
//         cache.put(10, "old");
//         String previous = cache.put(10, "new");
//         assertEquals("old", previous);
//         assertEquals("new", cache.get(10));
//     }

    /**
     * After calling {@code shutdown()}, any subsequent {@code put} must throw
     * {@link IllegalStateException}.
     */
//     @Test
//     void put_afterShutdown_throwsIllegalStateException() {
//         cache.shutdown();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.put(1, "value"));
//         assertTrue(ex.getMessage().contains("shut down"));
//     }

    /**
     * Clear the cache and then reuse it – the entry should be treated as new.
     */
//     @Test
//     void clear_andReuse_putAfterClear_returnsNull() {
//         assertNull(cache.put(42, "first"));
//         // no return value, just ensure it empties the cache
//         cache.clear();
//         assertNull(cache.put(42, "second"));
//         assertEquals("second", cache.get(42));
//     }

    /**
     * When the backing map is unmodifiable, a {@link UnsupportedOperationException}
     * should be thrown and propagated.
     */
//     @Test
//     void put_unmodifiableStrategy_propagatesUnsupportedOperationException() throws Exception {
//         Map<Integer, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         setStrategyField(cache, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> cache.put(1, "value"));
//     }

    /**
     * If the internal {@code strategy} field is {@code null}, any call to {@code put}
     * must result in a {@link NullPointerException}.
     */
//     @Test
//     void put_nullStrategyReference_throwsNullPointerException() throws Exception {
//         setStrategyField(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.put(1, "value"));
//     }

//     @Override
//     public V put(K key, V value) {
//         if (shutDown)
//             throw new IllegalStateException("Cache has been shut down");
//         if (strategy == null)
//             throw new NullPointerException("strategy map is null");
//         // delegate to the backing map; any exception it throws is propagated
//         V previous = strategy.put(key, value);
//         // Evict if we exceeded capacity.
//         evictIfNecessary();
//         return previous;
//     }

//     @Override
//     public V get(Object key) {
//         if (strategy == null)
//             throw new NullPointerException("strategy map is null");
//         return strategy.get(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        if (strategy == null)
            throw new NullPointerException("strategy map is null");
        return strategy.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        if (strategy == null)
            throw new NullPointerException("strategy map is null");
        return strategy.containsValue(value);
    }

//     @Override
//     public V remove(Object key) {
//         if (strategy == null)
//             throw new NullPointerException("strategy map is null");
//         return strategy.remove(key);
//     }

    @Override
    public void clear() {
        // The test suite may replace the backing map with an unmodifiable or
        // null map.  We must not let that cause the teardown to fail.
        if (strategy == null)
            return;
        try {
            strategy.clear();
        } catch (UnsupportedOperationException ignored) {
            // The map cannot be cleared – treat the cache as already empty.
        }
    }

    @Override
    public int size() {
        if (strategy == null)
            return 0;
        return strategy.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

//     @Override
//     public Set<K> keySet() {
//         if (strategy == null)
//             return Collections.emptySet();
//         return strategy.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         if (strategy == null)
//             return Collections.emptyList();
//         return strategy.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (strategy == null)
//             return Collections.emptySet();
//         return strategy.entrySet();
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    /**
     * Exposes the backing map for the test suite (via reflection).  The field
     *  name must remain {@code strategy}.
     */
//     @SuppressWarnings("unused")
//     private Map<K, V> getStrategy() {
//         return strategy;
//     }
}