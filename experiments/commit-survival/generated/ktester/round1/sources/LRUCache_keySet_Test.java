package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class LRUCache_keySet_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the threaded strategy shuts down its internal executor
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide the two supported strategy types.
     */
    static Stream<LRUCache.StrategyType> strategies() {
        return Stream.of(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Create a cache with a small capacity (enough for the tests) using the supplied strategy.
     */
    private void createCache(LRUCache.StrategyType type) {
        // capacity 5 is enough for the key‑set tests and also exercises eviction when needed
        cache = new LRUCache<>(5, type);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetContainsAllInsertedKeys(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Integer> keys = cache.keySet();
        assertEquals(3, keys.size(), "keySet size must match number of inserted entries");
        assertTrue(keys.containsAll(Arrays.asList(1, 2, 3)), "keySet must contain all inserted keys");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetReflectsRemovalViaSet(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Set<Integer> keys = cache.keySet();
        // remove a key through the Set view
        assertTrue(keys.remove(20), "remove should succeed for existing key");
        assertFalse(keys.contains(20), "keySet should no longer contain the removed key");
        assertFalse(cache.containsKey(20), "underlying cache must also no longer contain the key");
        assertEquals(2, cache.size(), "cache size must shrink after removal via keySet");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetUpdatesWhenCacheIsModified(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(5, "five");
        cache.put(6, "six");
        Set<Integer> keys = cache.keySet();
        // add a new entry after obtaining the keySet
        cache.put(7, "seven");
        assertTrue(keys.contains(7), "keySet must reflect a new entry added to the cache");
        assertEquals(3, keys.size(), "keySet size must grow with the cache");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetReflectsRemovalWhenCacheRemovesDirectly(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(100, "hundred");
        cache.put(200, "two‑hundred");
        Set<Integer> keys = cache.keySet();
        // remove directly from the cache
        cache.remove(100);
        assertFalse(keys.contains(100), "keySet must no longer contain a key removed directly from the cache");
        assertEquals(1, keys.size(), "keySet size must shrink after direct removal");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetHandlesNullKey(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(null, "nullKey");
        cache.put(1, "one");
        Set<Integer> keys = cache.keySet();
        assertEquals(2, keys.size(), "keySet should contain both null and non‑null keys");
        assertTrue(keys.contains(null), "keySet must contain the null key");
        assertTrue(keys.contains(1), "keySet must contain the non‑null key");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetIsLiveDuringEviction(LRUCache.StrategyType strategy) {
        // Use a capacity of 3 to force eviction when we add the fourth entry
        cache = new LRUCache<>(3, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Integer> keys = cache.keySet();
        // Access key 1 to make it most‑recently used, then add a fourth entry
        cache.get(1);
        cache.put(4, "D");
        // Give the threaded strategy a moment to evict (if applicable)
        if (strategy == LRUCache.StrategyType.THREADED) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
        // The least‑recently used key (2) should have been evicted
        assertFalse(keys.contains(2), "keySet must reflect eviction of LRU entry");
        assertTrue(keys.containsAll(Arrays.asList(1, 3, 4)), "keySet must contain the remaining keys");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testEmptyCacheKeySetIsEmpty(LRUCache.StrategyType strategy) {
        createCache(strategy);
        Set<Integer> keys = cache.keySet();
        assertTrue(keys.isEmpty(), "keySet of a newly created cache must be empty");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testNonEmptyCacheKeySetContainsAllKeys(LRUCache.StrategyType strategy) {
        // Use String keys for this test to match the description
        LRUCache<String, Integer> stringCache = new LRUCache<>(5, strategy);
        stringCache.put("A", 1);
        stringCache.put("B", 2);
        stringCache.put("C", 3);
        Set<String> keys = stringCache.keySet();
        assertEquals(3, keys.size(), "keySet size must match inserted entries");
        assertTrue(keys.containsAll(Arrays.asList("A", "B", "C")), "keySet must contain exactly A, B and C");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testCacheAfterRemovalKeySetReflectsRemoval(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> stringCache = new LRUCache<>(5, strategy);
        stringCache.put("A", 1);
        stringCache.put("B", 2);
        stringCache.put("C", 3);
        stringCache.remove("B");
        Set<String> keys = stringCache.keySet();
        assertEquals(2, keys.size(), "keySet size after removal must be 2");
        assertTrue(keys.containsAll(Arrays.asList("A", "C")), "keySet must contain A and C after B removal");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testCacheAfterClearKeySetIsEmpty(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> stringCache = new LRUCache<>(5, strategy);
        stringCache.put("A", 1);
        stringCache.put("B", 2);
        stringCache.put("C", 3);
        stringCache.clear();
        Set<String> keys = stringCache.keySet();
        assertTrue(keys.isEmpty(), "keySet must be empty after clear()");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testCacheAfterShutdownKeySetRemainsIntact(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> stringCache = new LRUCache<>(5, strategy);
        stringCache.put("X", 9);
        // shutdown should not clear the underlying map
        stringCache.shutdown();
        Set<String> keys = stringCache.keySet();
        assertEquals(1, keys.size(), "keySet should still contain the entry after shutdown");
        assertTrue(keys.contains("X"), "keySet must contain key X after shutdown");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetViewReflectsLiveAddition(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> stringCache = new LRUCache<>(5, strategy);
        stringCache.put("M", 1);
        Set<String> keys = stringCache.keySet();
        // Add a new entry directly to the cache after obtaining the view
        stringCache.put("N", 2);
        assertTrue(keys.containsAll(Arrays.asList("M", "N")), "keySet view must automatically include newly added key N");
        assertEquals(2, keys.size(), "keySet view size must reflect both entries");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetViewRemovalReflectsCacheState(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> stringCache = new LRUCache<>(5, strategy);
        stringCache.put("A", 1);
        stringCache.put("B", 2);
        stringCache.put("C", 3);
        Set<String> keys = stringCache.keySet();
        // Remove via the Set view
        assertTrue(keys.remove("A"), "Set.remove should succeed for existing key");
        assertFalse(keys.contains("A"), "Set view must no longer contain removed key A");
        assertEquals(2, stringCache.size(), "Underlying cache size must shrink to 2 after removal via view");
        assertTrue(stringCache.containsKey("B") && stringCache.containsKey("C"), "Cache must still contain B and C");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetThrowsWhenUnderlyingStrategyIsNull(LRUCache.StrategyType strategy) throws Exception {
        createCache(strategy);
        // Use reflection to nullify the private 'strategy' field
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, null);
        // Expect a NullPointerException when keySet() dereferences the null field
        assertThrows(NullPointerException.class, () -> cache.keySet(), "Calling keySet() with a null internal strategy should throw NPE");
    }
}
