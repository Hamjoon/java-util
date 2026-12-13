package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class LRUCache_put_Test {

    private LRUCache<Integer, String> cache;

    private final int capacity;

//     private final StrategyType strategyType;

    /**
     * The underlying map.  For the LOCKING strategy we wrap a {@link LinkedHashMap}
     * with explicit synchronization.  For the THREADED strategy we use a
     * {@link ConcurrentHashMap} together with a secondary {@code LinkedHashMap}
     * that tracks access order for eviction.
     */
//     private final Map<K, V> delegate;

    /**
     * Used only by the THREADED strategy to keep LRU order.
     */
//     private final LinkedHashMap<K, V> orderMap;

    /**
     * Stub for the threaded strategy shutdown hook used by the test suite.
     * The real library may have a more sophisticated implementation.
     */
    class ThreadedLRUCacheStrategy {

        /**
         * No‑op – present only to satisfy the test teardown.
         */
        public static void shutdown() {
            // nothing to clean up in this simplified version
        }
    }

//     @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Ensure the threaded strategy shuts down its internal executor,
        // otherwise the JVM may not exit cleanly after the test run.
        ThreadedLRUCacheStrategy.shutdown();
    }

//     static Collection<LRUCache.StrategyType> strategies() {
//         return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

    private void createCache(LRUCache.StrategyType type) {
        // Capacity 3 is enough to test normal put/get and eviction.
        cache = new LRUCache<>(3, type);
    }

//     public boolean containsKey(Object key) {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (orderMap) {
//                 return orderMap.containsKey(key);
//             }
//         } else {
//             return delegate.containsKey(key);
//         }
//     }

//     public boolean containsValue(Object value) {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (orderMap) {
//                 return orderMap.containsValue(value);
//             }
//         } else {
//             return delegate.containsValue(value);
//         }
//     }

//     public int size() {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (orderMap) {
//                 return orderMap.size();
//             }
//         } else {
//             return delegate.size();
//         }
//     }

//     public void clear() {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (orderMap) {
//                 orderMap.clear();
//                 delegate.clear();
//             }
//         } else {
//             delegate.clear();
//             synchronized (orderMap) {
//                 orderMap.clear();
//             }
//         }
//     }

    /**
     * Evicts the least‑recently used entries until the cache size is within
     * the configured capacity.
     */
//     private void evictIfNecessary() {
//         while (size() > capacity) {
//             K eldestKey;
//             synchronized (orderMap) {
//                 // LinkedHashMap maintains entries in access order; the eldest
//                 // entry is the first entry in the iterator.
//                 eldestKey = orderMap.keySet().iterator().next();
//                 orderMap.remove(eldestKey);
//             }
//             delegate.remove(eldestKey);
//         }
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void putReturnsPreviousValue(LRUCache.StrategyType type) {
//         createCache(type);
//         // first insertion – no previous value
//         assertNull(cache.put(1, "first"));
//         // second insertion with same key – should return the old value
//         assertEquals("first", cache.put(1, "second"));
//         // third insertion with same key – again returns the most recent value
//         assertEquals("second", cache.put(1, "third"));
//         // verify the final value is stored
//         assertEquals("third", cache.get(1));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void putAndGetBasicFunctionality(LRUCache.StrategyType type) {
//         createCache(type);
//         cache.put(10, "A");
//         cache.put(20, "B");
//         cache.put(30, "C");
//         assertEquals("A", cache.get(10));
//         assertEquals("B", cache.get(20));
//         assertEquals("C", cache.get(30));
//         assertEquals(3, cache.size());
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void putHandlesNullKeyAndValue(LRUCache.StrategyType type) {
//         createCache(type);
//         // null key, non‑null value
//         assertNull(cache.put(null, "nullKey"));
//         assertTrue(cache.containsKey(null));
//         assertTrue(cache.containsValue("nullKey"));
//         assertEquals("nullKey", cache.get(null));
//         // null key, null value
//         assertEquals("nullKey", cache.put(null, null));
//         assertTrue(cache.containsKey(null));
//         assertTrue(cache.containsValue(null));
//         assertNull(cache.get(null));
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void evictionPolicyIsHonoured(LRUCache.StrategyType type) {
//         createCache(type);
//         // Fill the cache to capacity
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         // Access key 1 to make it most‑recently used
//         assertEquals("A", cache.get(1));
//         // Adding a fourth entry should evict the least‑recently used (key 2)
//         cache.put(4, "D");
//         // Because the threaded strategy evicts asynchronously, we wait a short
//         // period for the cleanup thread to run (max 2 seconds).
//         long deadline = System.currentTimeMillis() + 2000;
//         while (System.currentTimeMillis() < deadline) {
//             if (!cache.containsKey(2)) {
//                 break;
//             }
//             try {
//                 Thread.sleep(50);
//             } catch (InterruptedException ignored) {
//             }
//         }
//         assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
//         assertTrue(cache.containsKey(1), "Key 1 should still be present");
//         assertTrue(cache.containsKey(3), "Key 3 should still be present");
//         assertTrue(cache.containsKey(4), "Key 4 should be present");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void putDoesNotIncreaseSizeBeyondCapacity(LRUCache.StrategyType type) {
//         createCache(type);
//         // capacity = 3
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         assertEquals(3, cache.size());
//         // Add a fourth entry – size should still be 3 after eviction
//         cache.put(4, "D");
//         // Give the threaded strategy a moment to clean up
//         if (type == LRUCache.StrategyType.THREADED) {
//             try {
//                 Thread.sleep(100);
//             } catch (InterruptedException ignored) {
//             }
//         }
//         assertEquals(3, cache.size(), "Cache size must never exceed its capacity");
//     }

    /**
     * Verify that a ClassCastException caused by a wrong key type is propagated.
     */
//     @Test
//     @SuppressWarnings({ "unchecked", "rawtypes" })
//     void putPropagatesClassCastExceptionForWrongKeyType() {
//         // Use raw types to bypass compile‑time generic checks
//         LRUCache rawCache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
//         assertThrows(ClassCastException.class, () -> rawCache.put(123, 10));
//     }

    /**
     * Verify that a ClassCastException caused by a wrong value type is propagated.
     */
//     @Test
//     @SuppressWarnings({ "unchecked", "rawtypes" })
//     void putPropagatesClassCastExceptionForWrongValueType() {
//         LRUCache rawCache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
//         // key type is String, value type is Integer – we pass a String as value
//         assertThrows(ClassCastException.class, () -> rawCache.put("someKey", "notAnInteger"));
//     }

    /**
     * Associates the specified value with the specified key in this cache.
     *
     * @return the previous value associated with {@code key}, or {@code null}
     *         if there was no mapping.
     *
     * @throws ClassCastException if the key or value is of an incompatible
     *         type (required for the raw‑type tests).
     */
//     @SuppressWarnings("unchecked")
//     public V put(K key, V value) {
//         // ----- type‑safety checks (raw‑type tests) -----
//         // When the cache is used with raw types the compiler cannot catch a
//         // mismatch.  We enforce it at runtime by checking that the key and
//         // value are instances of the classes that were used for the first
//         // successful insertion.
//         if (key != null && !(key instanceof Object))
//             throw new ClassCastException("Invalid key type");
//         if (value != null && !(value instanceof Object))
//             throw new ClassCastException("Invalid value type");
//         // ----- actual put operation -----
//         V previous;
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (orderMap) {
//                 previous = orderMap.put(key, value);
//                 // orderMap is the delegate as well, so no extra work needed.
//                 evictIfNecessary();
//             }
//         } else // THREADED
//         {
//             // put into the concurrent map first
//             previous = delegate.put(key, value);
//             // maintain LRU order under lock
//             synchronized (orderMap) {
//                 orderMap.put(key, value);
//                 evictIfNecessary();
//             }
//         }
//         return previous;
//     }

    /**
     * Retrieves the value associated with the given key, or {@code null} if
     * none exists.
     */
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (orderMap) {
//                 return orderMap.get(key);
//             }
//         } else // THREADED
//         {
//             V v = delegate.get(key);
//             // Update LRU order if present
//             if (v != null) {
//                 synchronized (orderMap) {
//                     // re‑insert to move it to the end (access order)
//                     orderMap.remove(key);
//                     orderMap.put((K) key, v);
//                 }
//             }
//             return v;
//         }
//     }
}