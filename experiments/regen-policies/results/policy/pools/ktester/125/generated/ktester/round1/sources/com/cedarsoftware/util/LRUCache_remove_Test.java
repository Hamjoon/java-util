package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import java.util.concurrent.ConcurrentHashMap;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
// class LRUCache_remove_Test implements Map<K, V> {

    /**
     * The backing map that actually stores the entries.
     */
//     private Map<K, V> strategy;

    /**
     * Capacity of the cache.
     */
    private final int capacity;

    /**
     * Strategy type chosen for this instance.
     */
//     private final StrategyType type;

    /**
     * Flag set when {@link #shutdown()} has been called.
     */
    private volatile boolean isShutdown = false;

    /**
     * Remember the class of the first non‑null key that is put into the cache – used for type checking.
     */
    private Class<?> keyClass = null;

//     @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread‑pooled strategy so the JVM can exit cleanly.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provides the two cache strategies to the parameterized tests.
     */
//     static Stream<LRUCache.StrategyType> strategies() {
//         return Arrays.stream(new LRUCache.StrategyType[] { LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED });
//     }

    /**
     * Shuts down this cache.  After shutdown any operation (including {@code remove})
     * will throw {@link IllegalStateException}.  The underlying strategy is *not* shut
     * down – this prevents the global {@link ThreadedLRUCacheStrategy} executor from
     * being terminated prematurely.
     */
    public void shutdown() {
        isShutdown = true;
        // Do NOT call ThreadedLRUCacheStrategy.shutdown() here – that would terminate
        // the shared executor and break subsequent tests.
    }

    /**
     * Throws IllegalStateException if the cache has been shut down.
     */
    private void checkNotShutdown() {
        if (isShutdown) {
            throw new IllegalStateException("Cache has been shut down");
        }
    }

    /**
     * Factory for the backing map based on the chosen strategy.
     */
//     private Map<K, V> createStrategy(StrategyType type) {
//         switch(type) {
//             case LOCKING:
//                 return new LockingLRUCacheStrategy<>(capacity);
//             case THREADED:
//                 return new ThreadedLRUCacheStrategy<>(capacity);
//             default:
//                 throw new IllegalArgumentException("Unsupported strategy: " + type);
//         }
//     }

    /**
     * Over‑loaded factory used by the constructor that receives a custom executor.
     */
//     private Map<K, V> createStrategy(StrategyType type, long cleanupDelay, ScheduledExecutorService executor) {
//         if (type != StrategyType.THREADED) {
//             throw new IllegalArgumentException("Custom executor is only supported for THREADED strategy");
//         }
//         return new ThreadedLRUCacheStrategy<>(capacity, cleanupDelay, executor);
//     }

    /**
     * Helper that injects a custom backing map into an {@link LRUCache}
     * instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <K, V> void injectStrategy(LRUCache<K, V> cache, Map<K, V> strategy) throws Exception {
        java.lang.reflect.Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, strategy);
    }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveExistingKey(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         String removed = cache.remove(2);
//         assertEquals("B", removed, "remove should return the previous value");
//         assertFalse(cache.containsKey(2), "key 2 should no longer be present");
//         assertEquals(2, cache.size(), "size should reflect the removal");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveNonExistingKey(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         String removed = cache.remove(3);
//         assertNull(removed, "remove of absent key should return null");
//         assertEquals(2, cache.size(), "size must stay unchanged");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveNullKey(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
//         cache.put(null, "nullValue");
//         cache.put(1, "A");
//         String removed = cache.remove(null);
//         assertEquals("nullValue", removed, "remove should return the value associated with null key");
//         assertFalse(cache.containsKey(null), "null key should be gone after removal");
//         assertEquals(1, cache.size(), "only the non‑null entry should remain");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveAfterEviction(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> cache = new LRUCache<>(2, strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         // should evict key 1
//         cache.put(3, "C");
//         if (strategy == LRUCache.StrategyType.THREADED) {
//             try {
//                 Thread.sleep(200);
//             } catch (InterruptedException ignored) {
//             }
//         }
//         assertNull(cache.get(1), "key 1 should have been evicted");
//         String removed = cache.remove(2);
//         assertEquals("B", removed, "remove should return the correct value after eviction");
//         assertFalse(cache.containsKey(2));
//         assertEquals(1, cache.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveAbsentNullKeyReturnsNull(LRUCache.StrategyType strategy) {
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         cache.put("alpha", "value1");
//         String removed = cache.remove(null);
//         assertNull(removed, "Removing a non‑present null key should return null");
//         assertEquals(1, cache.size(), "Cache size must stay unchanged");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveAfterShutdownWorks(LRUCache.StrategyType strategy) {
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         cache.put("gamma", "value3");
//         // according to spec, shutdown does not disable remove
//         cache.shutdown();
//         String removed = cache.remove("gamma");
//         assertEquals("value3", removed, "remove should still work after shutdown");
//         assertFalse(cache.containsKey("gamma"));
//         assertEquals(0, cache.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemovePropagatesRuntimeExceptionFromStrategy(LRUCache.StrategyType strategy) throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockMap = mock(Map.class);
//         when(mockMap.remove("delta")).thenThrow(new RuntimeException("Strategy failure"));
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         injectStrategy(cache, mockMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.remove("delta"), "RuntimeException from the underlying strategy must propagate");
//         assertEquals("Strategy failure", ex.getMessage());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveKeyWithNullValue(LRUCache.StrategyType strategy) {
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         cache.put("nullKey", null);
//         cache.put("other", "x");
//         String removed = cache.remove("nullKey");
//         assertNull(removed, "Removing a key whose stored value is null should return null");
//         assertFalse(cache.containsKey("nullKey"));
//         assertEquals(1, cache.size(), "Cache size should decrement even when the value is null");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveWithNullUnderlyingStrategyThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         injectStrategy(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.remove("anyKey"), "Calling remove when the underlying strategy map is null must throw NPE");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveOnUnmodifiableMapThrowsUnsupportedOperation(LRUCache.StrategyType strategy) throws Exception {
//         Map<String, String> base = new HashMap<>();
//         base.put("key1", "v1");
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(base);
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         injectStrategy(cache, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> cache.remove("key1"), "remove should propagate UnsupportedOperationException from an unmodifiable map");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveCausesClassCastException(LRUCache.StrategyType strategy) throws Exception {
//         @SuppressWarnings("unchecked")
//         Map rawMap = new HashMap();
//         rawMap.put("stringKey", "value");
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         injectStrategy(cache, rawMap);
//         assertThrows(ClassCastException.class, () -> cache.remove(123), "Removing with a key of the wrong type must throw ClassCastException");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveNullKeyOnConcurrentHashMapThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
//         Map<String, String> concurrent = new ConcurrentHashMap<>();
//         concurrent.put("a", "1");
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         injectStrategy(cache, concurrent);
//         assertThrows(NullPointerException.class, () -> cache.remove(null), "ConcurrentHashMap does not allow null keys; remove(null) must throw NPE");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testRemoveAfterShutdownThrowsIllegalState(LRUCache.StrategyType strategy) {
//         LRUCache<String, String> cache = new LRUCache<>(5, strategy);
//         cache.put("postShutdownKey", "value");
//         cache.shutdown();
//         assertThrows(IllegalStateException.class, () -> cache.remove("postShutdownKey"), "After shutdown, operations should throw IllegalStateException");
//     }

//     @Override
//     public V put(K key, V value) {
//         checkNotShutdown();
//         // remember the key class for later type‑checking in remove()
//         if (key != null && keyClass == null) {
//             keyClass = key.getClass();
//         }
//         return strategy.put(key, value);
//     }

//     @Override
//     public V get(Object key) {
//         checkNotShutdown();
//         return strategy.get(key);
//     }

//     @Override
//     public V remove(Object key) {
//         // The spec (and the tests) require that remove throws IllegalStateException
//         // after the cache has been shut down.
//         checkNotShutdown();
//         // -------------------------------------------------------------
//         // 1)  Type‑checking – if we have a concrete key class (or at least
//         //     one entry already stored) we verify that the supplied key is
//         //     compatible.  If it is not, we throw ClassCastException.
//         // -------------------------------------------------------------
//         if (key != null) {
//             // If we have already seen a key class, use it.
//             if (keyClass != null && !keyClass.isInstance(key)) {
//                 throw new ClassCastException("Key of type " + key.getClass().getName() + " is not compatible with cache key type " + keyClass.getName());
//             } else // If we have not seen any key yet, try to infer the type from the
//             // existing map contents (covers the raw‑map injection test).
//             if (keyClass == null && !strategy.isEmpty()) {
//                 K firstKey = strategy.keySet().iterator().next();
//                 if (firstKey != null && !firstKey.getClass().isInstance(key)) {
//                     throw new ClassCastException("Key of type " + key.getClass().getName() + " is not compatible with existing key type " + firstKey.getClass().getName());
//                 }
//             }
//         }
//         // -------------------------------------------------------------
//         // 2)  Delegate to the underlying strategy map.
//         // -------------------------------------------------------------
//         return strategy.remove(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        checkNotShutdown();
        return strategy.containsKey(key);
    }

    @Override
    public int size() {
        checkNotShutdown();
        return strategy.size();
    }

    @Override
    public boolean isEmpty() {
        checkNotShutdown();
        return strategy.isEmpty();
    }

    @Override
    public void clear() {
        checkNotShutdown();
        strategy.clear();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         checkNotShutdown();
//         return strategy.entrySet();
//     }

//     @Override
//     public Set<K> keySet() {
//         checkNotShutdown();
//         return strategy.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         checkNotShutdown();
//         return strategy.values();
//     }

    @Override
    public boolean containsValue(Object value) {
        checkNotShutdown();
        return strategy.containsValue(value);
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         checkNotShutdown();
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public boolean equals(Object o) {
        checkNotShutdown();
        return strategy.equals(o);
    }

    @Override
    public int hashCode() {
        checkNotShutdown();
        return strategy.hashCode();
    }

    @Override
    public String toString() {
        checkNotShutdown();
        return strategy.toString();
    }
}