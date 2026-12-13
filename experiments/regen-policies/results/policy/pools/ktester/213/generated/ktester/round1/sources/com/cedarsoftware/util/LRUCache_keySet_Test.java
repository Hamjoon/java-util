package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LRUCache_keySet_Test {

    private LRUCache<Integer, String> cache;

    /**
     * Default capacity for most tests – can be overridden per‑test.
     */
    private int capacity = 10;

//     @AfterEach
    void teardownAfterEach() {
        // Help the GC and ensure no cross‑test contamination
        cache = null;
    }

    /**
     * Strategies to be exercised for every test.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper that creates a cache with the supplied strategy.
     */
//     void setUp(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(customCapacity, strategy);
//     }

    /**
     * Convenience method to create a Set from var‑args (used for assertions).
     */
    private static Set<Object> set(Object... elements) {
        return new HashSet<>(Arrays.asList(elements));
    }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetContainsAllInsertedKeys(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put("one", "A");
//         cache.put("two", "B");
//         cache.put("three", "C");
//         Set<Object> keys = cache.keySet();
//         assertEquals(3, keys.size(), "keySet size should match number of entries");
//         assertTrue(keys.containsAll(Arrays.asList("one", "two", "three")), "keySet should contain all inserted keys");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetReflectsRemovalViaSetRemove(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(10, "X");
//         cache.put(20, "Y");
//         cache.put(30, "Z");
//         Set<Object> keys = cache.keySet();
//         assertTrue(keys.remove(20), "Removing existing key via keySet should return true");
//         assertFalse(cache.containsKey(20), "Cache must no longer contain the removed key");
//         assertEquals(2, keys.size(), "keySet size must shrink after removal");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetReflectsRemovalViaIterator(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(5, "P");
//         cache.put(6, "Q");
//         cache.put(7, "R");
//         Set<Object> keys = cache.keySet();
//         var iterator = keys.iterator();
//         while (iterator.hasNext()) {
//             Object k = iterator.next();
//             if (Objects.equals(k, 6)) {
//                 // remove via iterator
//                 iterator.remove();
//                 break;
//             }
//         }
//         assertFalse(cache.containsKey(6), "Cache must not contain key removed via iterator");
//         assertFalse(keys.contains(6), "keySet must not contain the removed key");
//         assertEquals(2, keys.size(), "keySet size must be updated after iterator removal");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetIsLiveViewWhenAddingNewEntries(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(100, "Alpha");
//         cache.put(200, "Beta");
//         Set<Object> keys = cache.keySet();
//         assertEquals(2, keys.size());
//         // Add a new entry after obtaining the keySet view
//         cache.put(300, "Gamma");
//         assertEquals(3, keys.size(), "keySet must reflect newly added entries");
//         assertTrue(keys.contains(300), "keySet must contain the newly added key");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetIsEmptyWhenCacheIsEmpty(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         assertTrue(cache.isEmpty(), "Cache should start empty");
//         Set<Object> keys = cache.keySet();
//         assertTrue(keys.isEmpty(), "keySet of an empty cache must be empty");
//     }

//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetHandlesNullKey(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put(null, "nullValue");
//         cache.put("one", "1");
//         Set<Object> keys = cache.keySet();
//         assertEquals(2, keys.size());
//         assertTrue(keys.contains(null), "keySet must contain the null key");
//         assertTrue(keys.contains("one"));
//     }

    /**
     * Eviction test – capacity 2, three puts should evict the LRU entry.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetAfterEviction(LRUCache.StrategyType strategy) {
//         // capacity 2 forces eviction after the third put
//         setUp(strategy, 2);
//         cache.put("one", 1);
//         cache.put("two", 2);
//         // should evict "one"
//         cache.put("three", 3);
//         // For the threaded strategy eviction may be asynchronous; give it a moment
//         if (strategy == LRUCache.StrategyType.THREADED) {
//             try {
//                 TimeUnit.MILLISECONDS.sleep(100);
//             } catch (InterruptedException ignored) {
//                 Thread.currentThread().interrupt();
//             }
//         }
//         Set<Object> keys = cache.keySet();
//         Set<Object> expected = new HashSet<>(Arrays.asList("two", "three"));
//         assertEquals(expected, keys, "After eviction the keySet must contain only the two most‑recent keys");
//     }

    /**
     * Removal via Map.remove(Object) should be reflected in keySet.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetAfterRemovalViaMapRemove(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put("a", 1);
//         cache.put("b", 2);
//         cache.put("c", 3);
//         cache.remove("b");
//         Set<Object> keys = cache.keySet();
//         Set<Object> expected = new HashSet<>(Arrays.asList("a", "c"));
//         assertEquals(expected, keys, "keySet must reflect removal performed via Map.remove");
//     }

    /**
     * After calling clear() the keySet must be empty.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetAfterClear(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put("x", 10);
//         cache.put("y", 20);
//         cache.put("z", 30);
//         cache.clear();
//         Set<Object> keys = cache.keySet();
//         assertTrue(keys.isEmpty(), "keySet must be empty after cache.clear()");
//     }

    /**
     * Updating the value of an existing key must not change the keySet.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetAfterUpdatingExistingKey(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         cache.put("x", 1);
//         cache.put("y", 2);
//         // update value for existing key
//         cache.put("x", 99);
//         Set<Object> keys = cache.keySet();
//         Set<Object> expected = new HashSet<>(Arrays.asList("x", "y"));
//         assertEquals(expected, keys, "Updating a value must not affect the set of keys");
//     }

    /**
     * Live view test – obtain keySet before any entries, then put a new entry.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void keySetLiveViewAfterExternalPut(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         // empty view
//         Set<Object> keys = cache.keySet();
//         assertTrue(keys.isEmpty(), "Initially the keySet must be empty");
//         cache.put("newKey", 42);
//         assertEquals(1, keys.size(), "keySet must reflect the newly added entry");
//         assertTrue(keys.contains("newKey"), "keySet must contain the newly added key");
//     }
}