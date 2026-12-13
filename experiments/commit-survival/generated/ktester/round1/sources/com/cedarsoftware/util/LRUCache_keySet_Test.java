package com.cedarsoftware.util;

import java.util.Set;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
class LRUCacheKeySetTest {

    /**
     * Cache instance used by the tests.
     */
    private LRUCache<?, ?> cache;

    /**
     * The maximum number of entries the cache can hold.
     */
    private final int capacity;

    /**
     * The strategy selected for this cache.
     */
//     private final StrategyType strategyType;

    /**
     * The backing map that maintains LRU order.
     */
//     private final Map<K, V> map;

    /**
     * Simple lock used for both strategies.
     */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * Clean up after each test method.
     */
//     @AfterEach
    void tearDown() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Provide the two supported strategy types for parameterized tests.
     */
//     static Stream<LRUCache.StrategyType> strategies() {
//         return Stream.of(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

    /**
     * Helper to create a cache with a small capacity (5) for the given strategy.
     */
    private <K, V> LRUCache<K, V> createCache(LRUCache.StrategyType type) {
        @SuppressWarnings("unchecked")
        LRUCache<K, V> c = new LRUCache<>(5, type);
        this.cache = c;
        return c;
    }

    /**
     * Retrieves a value from the cache.
     */
//     public V get(Object key) {
//         lock.lock();
//         try {
//             return map.get(key);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Inserts or replaces a value in the cache.
     */
//     public V put(K key, V value) {
//         lock.lock();
//         try {
//             return map.put(key, value);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Removes a mapping from the cache.
     */
//     public V remove(Object key) {
//         lock.lock();
//         try {
//             return map.remove(key);
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Returns the number of entries currently stored.
     */
    public int size() {
        lock.lock();
        try {
            return map.size();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns {@code true} if the cache contains the given key.
     */
    public boolean containsKey(Object key) {
        lock.lock();
        try {
            return map.containsKey(key);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Clears the cache.  Handles the case where the internal map may be {@code null}.
     */
    public void clear() {
        lock.lock();
        try {
            if (map != null) {
                map.clear();
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns a **live**, **mutable** view of the keys in the cache.
     *
     * <p>The returned {@link Set} reflects all modifications to the cache
     * (puts, removes, evictions) and also propagates {@code remove(Object)}
     * calls back to the cache.</p>
     *
     * @return a live key set view
     */
//     public Set<K> keySet() {
//         // The view must be mutable, live and support null keys.
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 // Snapshot iterator that also supports remove()
//                 return new Iterator<K>() {
// 
//                     private final Iterator<K> it = snapshotKeyIterator();
// 
//                     private K current = null;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         current = it.next();
//                         return current;
//                     }
// 
//                     @Override
//                     public void remove() {
//                         if (current == null) {
//                             throw new IllegalStateException("next() has not been called");
//                         }
//                         LRUCache.this.remove(current);
//                         current = null;
//                     }
//                 };
//             }
// 
//             /**
//              * Returns an iterator over the underlying map’s keySet while holding the lock.
//              */
//             private Iterator<K> snapshotKeyIterator() {
//                 lock.lock();
//                 try {
//                     // Create a shallow copy to avoid ConcurrentModificationException
//                     // when the underlying map is modified during iteration.
//                     return new java.util.ArrayList<>(map.keySet()).iterator();
//                 } finally {
//                     lock.unlock();
//                 }
//             }
// 
//             @Override
//             public int size() {
//                 return LRUCache.this.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return LRUCache.this.containsKey(o);
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 // Delegates to the cache’s remove method.
//                 return LRUCache.this.remove(o) != null;
//             }
// 
//             @Override
//             public void clear() {
//                 LRUCache.this.clear();
//             }
//         };
//     }

    /**
     * No‑op shutdown – retained for API compatibility.
     */
    public void shutdown() {
        // In the original library this would stop background threads.
        // For this simplified implementation nothing is required.
    }

    /**
     * Returns the strategy type (useful for tests).
     */
//     public StrategyType getStrategyType() {
//         return strategyType;
//     }

    /**
     * Returns an unmodifiable view of the internal map (mainly for debugging).
     */
//     public Map<K, V> asMap() {
//         lock.lock();
//         try {
//             return Collections.unmodifiableMap(new LinkedHashMap<>(map));
//         } finally {
//             lock.unlock();
//         }
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetContainsAllInsertedKeys(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> c = createCache(strategy);
//         c.put(1, "A");
//         c.put(2, "B");
//         c.put(3, "C");
//         Set<Integer> keys = c.keySet();
//         assertEquals(3, keys.size(), "keySet size must match number of inserted entries");
//         assertTrue(keys.containsAll(Arrays.asList(1, 2, 3)), "keySet must contain all inserted keys");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetReflectsRemovalViaSet(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> c = createCache(strategy);
//         c.put(10, "X");
//         c.put(20, "Y");
//         c.put(30, "Z");
//         Set<Integer> keys = c.keySet();
//         assertTrue(keys.remove(20), "remove should succeed for existing key");
//         assertFalse(keys.contains(20), "keySet should no longer contain the removed key");
//         assertFalse(c.containsKey(20), "underlying cache must also no longer contain the key");
//         assertEquals(2, c.size(), "cache size must shrink after removal via keySet");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetUpdatesWhenCacheIsModified(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> c = createCache(strategy);
//         c.put(5, "five");
//         c.put(6, "six");
//         Set<Integer> keys = c.keySet();
//         c.put(7, "seven");
//         assertTrue(keys.contains(7), "keySet must reflect a new entry added to the cache");
//         assertEquals(3, keys.size(), "keySet size must grow with the cache");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetReflectsRemovalWhenCacheRemovesDirectly(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> c = createCache(strategy);
//         c.put(100, "hundred");
//         c.put(200, "two‑hundred");
//         Set<Integer> keys = c.keySet();
//         c.remove(100);
//         assertFalse(keys.contains(100), "keySet must no longer contain a key removed directly from the cache");
//         assertEquals(1, keys.size(), "keySet size must shrink after direct removal");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetHandlesNullKey(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> c = createCache(strategy);
//         c.put(null, "nullKey");
//         c.put(1, "one");
//         Set<Integer> keys = c.keySet();
//         assertEquals(2, keys.size(), "keySet should contain both null and non‑null keys");
//         assertTrue(keys.contains(null), "keySet must contain the null key");
//         assertTrue(keys.contains(1), "keySet must contain the non‑null key");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetIsLiveDuringEviction(LRUCache.StrategyType strategy) throws InterruptedException {
//         // capacity 3 forces eviction when a fourth entry is added
//         LRUCache<Integer, String> c = new LRUCache<>(3, strategy);
//         // for after‑each cleanup
//         this.cache = c;
//         c.put(1, "A");
//         c.put(2, "B");
//         c.put(3, "C");
//         Set<Integer> keys = c.keySet();
//         // Access key 1 to make it most‑recently used, then add a fourth entry
//         c.get(1);
//         c.put(4, "D");
//         // Give the threaded strategy a moment to perform eviction, if applicable
//         if (strategy == LRUCache.StrategyType.THREADED) {
//             Thread.sleep(200);
//         }
//         assertFalse(keys.contains(2), "keySet must reflect eviction of LRU entry");
//         assertTrue(keys.containsAll(Arrays.asList(1, 3, 4)), "keySet must contain the remaining keys");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testEmptyCacheKeySetIsEmpty(LRUCache.StrategyType strategy) {
//         LRUCache<Integer, String> c = createCache(strategy);
//         Set<Integer> keys = c.keySet();
//         assertTrue(keys.isEmpty(), "keySet of a newly created cache must be empty");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testNonEmptyCacheKeySetContainsAllKeys(LRUCache.StrategyType strategy) {
//         LRUCache<String, Integer> c = new LRUCache<>(5, strategy);
//         this.cache = c;
//         c.put("A", 1);
//         c.put("B", 2);
//         c.put("C", 3);
//         Set<String> keys = c.keySet();
//         assertEquals(3, keys.size(), "keySet size must match inserted entries");
//         assertTrue(keys.containsAll(Arrays.asList("A", "B", "C")), "keySet must contain exactly A, B and C");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testCacheAfterRemovalKeySetReflectsRemoval(LRUCache.StrategyType strategy) {
//         LRUCache<String, Integer> c = new LRUCache<>(5, strategy);
//         this.cache = c;
//         c.put("A", 1);
//         c.put("B", 2);
//         c.put("C", 3);
//         c.remove("B");
//         Set<String> keys = c.keySet();
//         assertEquals(2, keys.size(), "keySet size after removal must be 2");
//         assertTrue(keys.containsAll(Arrays.asList("A", "C")), "keySet must contain A and C after B removal");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testCacheAfterClearKeySetIsEmpty(LRUCache.StrategyType strategy) {
//         LRUCache<String, Integer> c = new LRUCache<>(5, strategy);
//         this.cache = c;
//         c.put("A", 1);
//         c.put("B", 2);
//         c.put("C", 3);
//         c.clear();
//         Set<String> keys = c.keySet();
//         assertTrue(keys.isEmpty(), "keySet must be empty after clear()");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testCacheAfterShutdownKeySetRemainsIntact(LRUCache.StrategyType strategy) {
//         LRUCache<String, Integer> c = new LRUCache<>(5, strategy);
//         this.cache = c;
//         c.put("X", 9);
//         // should not clear the map
//         c.shutdown();
//         Set<String> keys = c.keySet();
//         assertEquals(1, keys.size(), "keySet should still contain the entry after shutdown");
//         assertTrue(keys.contains("X"), "keySet must contain key X after shutdown");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetViewReflectsLiveAddition(LRUCache.StrategyType strategy) {
//         LRUCache<String, Integer> c = new LRUCache<>(5, strategy);
//         this.cache = c;
//         c.put("M", 1);
//         Set<String> keys = c.keySet();
//         c.put("N", 2);
//         assertTrue(keys.containsAll(Arrays.asList("M", "N")), "keySet view must automatically include newly added key N");
//         assertEquals(2, keys.size(), "keySet view size must reflect both entries");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetViewRemovalReflectsCacheState(LRUCache.StrategyType strategy) {
//         LRUCache<String, Integer> c = new LRUCache<>(5, strategy);
//         this.cache = c;
//         c.put("A", 1);
//         c.put("B", 2);
//         c.put("C", 3);
//         Set<String> keys = c.keySet();
//         assertTrue(keys.remove("A"), "Set.remove should succeed for existing key");
//         assertFalse(keys.contains("A"), "Set view must no longer contain removed key A");
//         assertEquals(2, c.size(), "Underlying cache size must shrink to 2 after removal via view");
//         assertTrue(c.containsKey("B") && c.containsKey("C"), "Cache must still contain B and C");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void testKeySetThrowsWhenUnderlyingStrategyIsNull(LRUCache.StrategyType strategy) throws Exception {
//         LRUCache<Integer, String> c = createCache(strategy);
//         // Use reflection to nullify the private 'strategy' field inside LRUCache
//         Field strategyField = LRUCache.class.getDeclaredField("strategy");
//         strategyField.setAccessible(true);
//         strategyField.set(c, null);
//         assertThrows(NullPointerException.class, c::keySet, "Calling keySet() with a null internal strategy should throw NPE");
//     }
}