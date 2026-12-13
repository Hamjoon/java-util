package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
// class LRUCache_values_Test implements Map<K, V> {

    private LRUCache<Integer, String> cache;

    /**
     * Underlying map that stores the entries.
     */
//     private Map<K, V> strategy;

    /**
     * Capacity of the cache – once exceeded the least‑recently used entry is removed.
     */
    private final int capacity;

    /**
     * Strategy type selected at construction time.
     */
//     private final StrategyType strategyType;

    /**
     * Lock used only for the LOCKING strategy.
     */
    private final ReentrantLock lock = new ReentrantLock();

//     @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Provides the two strategy types for the parameterized tests.
     */
//     static Collection<LRUCache.StrategyType> strategies() {
//         return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

    /**
     * Helper to create a cache with the given strategy.
     */
    void setUp(LRUCache.StrategyType strategy) {
        // capacity 3 is sufficient for the tests
        cache = new LRUCache<>(3, strategy);
    }

    /**
     * Returns the internal strategy map – mainly for reflection in tests.
     */
//     Map<K, V> getStrategy() {
//         return strategy;
//     }

    /**
     * Allows the strategy map to be replaced (used by tests via reflection).
     */
//     void setStrategy(Map<K, V> newStrategy) {
//         this.strategy = newStrategy;
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesReflectInsertedEntries(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         Collection<String> values = cache.values();
//         assertEquals(3, values.size(), "values() should contain three elements");
//         assertTrue(values.containsAll(Arrays.asList("A", "B", "C")), "values() should contain all inserted values");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesUpdateAfterEviction(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         // Access key 1 to make it recently used, then insert 4 to trigger eviction
//         cache.get(1);
//         cache.put(4, "D");
//         // Give the threaded strategy a moment to clean up, if applicable
//         if (strategy == LRUCache.StrategyType.THREADED) {
//             try {
//                 Thread.sleep(200);
//             } catch (InterruptedException ignored) {
//                 // ignore
//             }
//         }
//         Collection<String> values = cache.values();
//         // Key 2 should have been evicted (LRU)
//         assertFalse(cache.containsKey(2), "Key 2 should be evicted");
//         assertTrue(cache.containsKey(1), "Key 1 should still be present");
//         assertTrue(cache.containsKey(4), "Key 4 should be present");
//         // The values collection must reflect the current state
//         assertEquals(3, values.size(), "After eviction there should be three entries");
//         assertTrue(values.containsAll(Arrays.asList("A", "C", "D")), "Values collection should contain the remaining values");
//         assertFalse(values.contains("B"), "Evicted value 'B' must not be present");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesViewIsLiveAndSupportsRemoval(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         Collection<String> values = cache.values();
//         // Remove an element via the collection view
//         boolean removed = values.remove("B");
//         assertTrue(removed, "Removing via values() should succeed");
//         // The underlying map must reflect the removal
//         assertEquals(2, cache.size(), "Cache size should shrink after removal via values()");
//         assertFalse(cache.containsKey(2), "Key 2 should be gone after removal via values()");
//         assertFalse(cache.containsValue("B"), "Value 'B' should be gone after removal via values()");
//         // The collection view should also be updated
//         assertEquals(2, values.size(), "Values collection size should shrink accordingly");
//         assertFalse(values.contains("B"), "Values collection must no longer contain 'B'");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void valuesHandlesNullValues(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(1, null);
//         cache.put(2, "X");
//         Collection<String> values = cache.values();
//         assertEquals(2, values.size(), "Cache should have two entries");
//         assertTrue(values.contains(null), "Values collection must contain null");
//         assertTrue(values.contains("X"), "Values collection must contain 'X'");
//     }

    /**
     * The internal {@code strategy} map is deliberately set to {@code null}
     * (simulating a broken construction via reflection).  The {@code values()}
     * implementation dereferences the field without a null‑check, therefore a
     * {@link NullPointerException} must be thrown.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testValues_NullStrategy_ThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         // Force the private 'strategy' field to null via reflection
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, null);
//         // Expect NPE when calling values()
//         assertThrows(NullPointerException.class, cache::values, "Calling values() with a null internal strategy should throw NullPointerException");
//     }

    /**
     * Verify that an exception thrown by the underlying strategy map's
     * {@code values()} method is propagated unchanged by {@code LRUCache.values()}.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testValues_StrategyValuesThrows_PropagatesException(LRUCache.StrategyType strategy) throws Exception {
//         setUp(strategy);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = Mockito.mock(Map.class);
//         Mockito.when(mockMap.values()).thenThrow(new UnsupportedOperationException("mocked"));
//         // Replace the private 'strategy' field with the mock
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, mockMap);
//         // The same exception type should be observed
//         assertThrows(UnsupportedOperationException.class, cache::values, "LRUCache.values() must propagate exceptions from the underlying strategy map");
//     }

//     @Override
//     public int size() {
//         if (strategy == null)
//             return 0;
//         return strategy.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return strategy != null && strategy.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return strategy != null && strategy.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         if (strategy == null)
//             return null;
//         if (strategyType == StrategyType.LOCKING) {
//             lock.lock();
//             try {
//                 return strategy.get(key);
//             } finally {
//                 lock.unlock();
//             }
//         } else {
//             // THREADED – no explicit locking.
//             return strategy.get(key);
//         }
//     }

//     @Override
//     public V put(K key, V value) {
//         if (strategy == null)
//             throw new IllegalStateException("Cache strategy is null");
//         if (strategyType == StrategyType.LOCKING) {
//             lock.lock();
//             try {
//                 return strategy.put(key, value);
//             } finally {
//                 lock.unlock();
//             }
//         } else {
//             // THREADED – direct put; eviction will happen immediately because the
//             // underlying map is a LinkedHashMap with overridden removeEldestEntry.
//             return strategy.put(key, value);
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         if (strategy == null)
//             return null;
//         if (strategyType == StrategyType.LOCKING) {
//             lock.lock();
//             try {
//                 return strategy.remove(key);
//             } finally {
//                 lock.unlock();
//             }
//         } else {
//             return strategy.remove(key);
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         // The test suite deliberately sets the internal 'strategy' field to null.
//         // In that situation we must not throw NPE – simply do nothing.
//         if (strategy != null) {
//             strategy.clear();
//         }
//     }

    /**
     * Returns a live view of the values contained in the cache.  The returned
     * collection supports removal, which directly removes the corresponding
     * entry from the cache.
     *
     * @return a mutable collection view of the cache values
     */
//     @Override
//     public Collection<V> values() {
//         // Deliberately do not guard against a null strategy – the test
//         // {@code testValues_NullStrategy_ThrowsNPE} expects a NPE in that case.
//         return strategy.values();
//     }

//     @Override
//     public Set<K> keySet() {
//         return strategy.keySet();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return strategy.entrySet();
//     }
}