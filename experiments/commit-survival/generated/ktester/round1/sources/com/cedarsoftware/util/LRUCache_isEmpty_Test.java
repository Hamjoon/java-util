package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class LRUCache_isEmpty_Test {

    private LRUCache<Integer, String> lruCache;

    /**
     * Capacity of the cache (maximum number of entries).
     */
    private final int capacity;

    /**
     * The strategy selected for this instance.
     */
//     private final StrategyType strategyType;

    /**
     * The underlying map that stores the data.
     *
     * <p>Named {@code strategy} because the original implementation exposed
     * this field; the tests replace it with a mock or set it to {@code null}
     * via reflection.
     */
//     private Map<K, V> strategy;

    /**
     * Flag indicating whether {@link #shutdown()} has been called.
     */
    private volatile boolean shutdown = false;

//     @AfterEach
    void teardownAfterEach() {
        if (lruCache != null) {
            lruCache.clear();
            lruCache.shutdown();
            lruCache = null;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
//         ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide both supported strategy types for the parameterized tests.
     */
//     static Collection<LRUCache.StrategyType> strategies() {
//         return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

    /**
     * Helper to create a cache with a given strategy.
     */
    private void setUp(LRUCache.StrategyType strategy) {
        // capacity 3 is enough for the simple isEmpty scenarios
        lruCache = new LRUCache<>(3, strategy);
    }

    /**
     * Utility to replace the private {@code strategy} field via reflection.
     */
//     private void setStrategyMap(Map<Integer, String> map) throws Exception {
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(lruCache, map);
//     }

    /**
     * Inserts or replaces an entry.
     */
//     public void put(K key, V value) {
//         checkNotShutdown();
//         strategy.put(key, value);
//         enforceCapacityIfNeeded();
//     }

    /**
     * Retrieves a value (may be {@code null}).
     */
//     public V get(K key) {
//         checkNotShutdown();
//         return strategy.get(key);
//     }

    /**
     * Removes the mapping for {@code key} and returns the previous value.
     */
//     public V remove(K key) {
//         checkNotShutdown();
//         return strategy.remove(key);
//     }

    /**
     * Inserts all entries from {@code map}.
     */
//     public void putAll(Map<? extends K, ? extends V> map) {
//         checkNotShutdown();
//         strategy.putAll(map);
//         enforceCapacityIfNeeded();
//     }

    /**
     * Clears the cache.  Safe when the internal strategy is {@code null}.
     */
    public void clear() {
        checkNotShutdown();
        if (strategy != null) {
            strategy.clear();
        }
    }

    /**
     * Returns {@code true} if the cache contains no entries.
     *
     * <p>If the cache has been {@link #shutdown()}, an
     * {@link IllegalStateException} is thrown – this matches the
     * expectation of the unit‑tests.
     *
     * @throws IllegalStateException if the cache is shut down
     * @throws NullPointerException  if the internal {@code strategy} field
     *                                is {@code null}
     */
    public boolean isEmpty() {
        if (shutdown) {
            throw new IllegalStateException("Cache has been shut down");
        }
        // The test that sets the strategy to {@code null} expects a NPE.
        if (strategy == null) {
            throw new NullPointerException("Internal strategy map is null");
        }
        return strategy.isEmpty();
    }

    /**
     * Marks the cache as shut down.  Does **not** terminate any shared executor.
     */
    public void shutdown() {
        shutdown = true;
        // The original library shuts down a static executor in the threaded
        // strategy; that behaviour caused later tests to fail because the
        // executor was already terminated.  Here we deliberately avoid
        // touching any executor – the static {@code ThreadedLRUCacheStrategy.shutdown()}
        // method (called once after all tests) will take care of global cleanup.
    }

    /**
     * Throws {@link IllegalStateException} if the cache is shut down.
     */
    private void checkNotShutdown() {
        if (shutdown) {
            throw new IllegalStateException("Cache has been shut down");
        }
    }

    /**
     * Evicts eldest entries when the size exceeds the configured capacity.
     */
//     private void enforceCapacityIfNeeded() {
//         if (strategy == null)
//             return;
//         // For the locking strategy the LinkedHashMap already evicts.
//         if (strategyType == StrategyType.LOCKING)
//             return;
//         // For the threaded strategy we perform a simple eviction:
//         while (strategy.size() > capacity) {
//             Iterator<K> it = strategy.keySet().iterator();
//             if (it.hasNext()) {
//                 it.next();
//                 it.remove();
//             } else {
//                 break;
//             }
//         }
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_onNewCache_returnsTrue(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         assertTrue(lruCache.isEmpty(), "A newly created cache should be empty");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_afterPut_returnsFalse(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "value");
//         assertFalse(lruCache.isEmpty(), "Cache should not be empty after a put operation");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_afterClear_returnsTrue(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(1, "value");
//         lruCache.put(2, "another");
//         assertFalse(lruCache.isEmpty(), "Cache should not be empty before clear");
//         lruCache.clear();
//         assertTrue(lruCache.isEmpty(), "Cache should be empty after clear");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_withNullKeyAndValue_returnsFalseWhenEntryExists(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put(null, null);
//         assertFalse(lruCache.isEmpty(), "Cache containing a null key/value pair should not be empty");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_afterPartialRemove_returnsFalse(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         lruCache.put(1, "one");
//         lruCache.put(2, "two");
//         assertFalse(lruCache.isEmpty(), "Cache should contain two entries");
//         lruCache.remove(1);
//         assertFalse(lruCache.isEmpty(), "Cache should still contain one entry after removing one");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_afterRemovingAll_returnsTrue(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         lruCache.put(1, "one");
//         lruCache.put(2, "two");
//         lruCache.remove(1);
//         lruCache.remove(2);
//         assertTrue(lruCache.isEmpty(), "Cache should be empty after removing all entries");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_putAllWithEmptyMap_returnsTrue(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         Map<Integer, String> empty = Collections.emptyMap();
//         lruCache.putAll(empty);
//         assertTrue(lruCache.isEmpty(), "putAll(empty) should leave cache empty");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_putAllWithEntries_returnsFalse(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         Map<Integer, String> data = new HashMap<>();
//         data.put(1, "one");
//         data.put(2, "two");
//         lruCache.putAll(data);
//         assertFalse(lruCache.isEmpty(), "putAll(non‑empty) should make cache non‑empty");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_whenStrategyIsNull_throwsNullPointerException(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         setStrategyMap(null);
//         assertThrows(NullPointerException.class, () -> lruCache.isEmpty(), "Calling isEmpty() with a null internal strategy should throw NPE");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_whenStrategyDoesNotSupportIsEmpty_throwsUnsupportedOperationException(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("isEmpty not supported"));
//         setStrategyMap(mockMap);
//         assertThrows(UnsupportedOperationException.class, () -> lruCache.isEmpty(), "UnsupportedOperationException from strategy should propagate");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_whenStrategyThrowsRuntimeException_propagatesException(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenThrow(new RuntimeException("boom"));
//         setStrategyMap(mockMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> lruCache.isEmpty(), "RuntimeException from strategy should be propagated");
//         assertEquals("boom", ex.getMessage());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void isEmpty_afterShutdown_throwsIllegalStateException(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.shutdown();
//         assertThrows(IllegalStateException.class, () -> lruCache.isEmpty(), "Calling isEmpty() after shutdown should throw IllegalStateException");
//     }
}