package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class LRUCache_keySet_Test {

    private LRUCache<Integer, String> cache;

    @AfterAll
    static void teardownAfterAll() {
        // Guarantees that the static thread‑pool used by ThreadedLRUCacheStrategy is closed.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provides the two supported strategy types for the parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Creates a cache with a small capacity (3) using the supplied strategy.
     */
    private void createCache(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
    }

    /**
     * Replaces the private `strategy` field of LRUCache with the supplied map.
     */
    private static void setInternalStrategy(LRUCache<?, ?> cache, Map<?, ?> map) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, map);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Provides a stream of map instances for the “basic behavior” group.
     */
    private static Stream<Map<String, Integer>> basicBehaviorMaps() {
        return Stream.of(new HashMap<>(), Map.of("a", 1, "b", 2));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetIsEmptyWhenCacheIsEmpty(LRUCache.StrategyType strategy) {
        createCache(strategy);
        Set<?> keys = cache.keySet();
        assertNotNull(keys, "keySet() should never return null");
        assertTrue(keys.isEmpty(), "keySet() of an empty cache must be empty");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetContainsAllInsertedKeys(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<?> keys = cache.keySet();
        assertEquals(3, keys.size(), "keySet() size must match number of entries");
        assertTrue(keys.containsAll(Arrays.asList(1, 2, 3)), "keySet() must contain all keys that were put into the cache");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetReflectsRemoval(LRUCache.StrategyType strategy) {
        createCache(strategy);
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        cache.remove(20);
        Set<?> keys = cache.keySet();
        assertEquals(2, keys.size(), "After removal, keySet() size should shrink");
        assertTrue(keys.contains(10));
        assertTrue(keys.contains(30));
        assertFalse(keys.contains(20), "Removed key must no longer appear in keySet()");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testKeySetUpdatesAfterEviction(LRUCache.StrategyType strategy) throws InterruptedException {
        // Use a capacity of 2 to force eviction quickly.
        cache = new LRUCache<>(2, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        // Access key 1 to make it most‑recently used.
        cache.get(1);
        // Insert a third entry – this should evict key 2.
        cache.put(3, "C");
        // For the threaded strategy eviction may be asynchronous, give it a moment.
        long deadline = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < deadline && cache.containsKey(2)) {
            Thread.sleep(50);
        }
        Set<?> keys = cache.keySet();
        assertTrue(keys.contains(1), "Key 1 should still be present");
        assertTrue(keys.contains(3), "Key 3 should be present after insertion");
        assertFalse(keys.contains(2), "Key 2 should have been evicted");
    }

    /**
     * Retrieves the private `strategy` map from the cache (used for direct manipulation).
     */
    @SuppressWarnings("unchecked")
    private static <K, V> Map<K, V> getInternalStrategy(LRUCache<K, V> cache) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            return (Map<K, V>) f.get(cache);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @MethodSource("basicBehaviorMaps")
    void testKeySetBasicBehavior(Map<String, Integer> underlying) {
        // Use any strategy – we will replace the internal map via reflection.
        createCache(LRUCache.StrategyType.LOCKING);
        // Replace the strategy with the supplied map (cast to raw Map for reflection).
        setInternalStrategy(cache, underlying);
        Set<?> keys = cache.keySet();
        assertNotNull(keys, "keySet() must never be null");
        if (underlying.isEmpty()) {
            assertTrue(keys.isEmpty(), "Empty underlying map should yield an empty keySet");
        } else {
            assertEquals(underlying.keySet(), keys, "keySet() must contain exactly the keys present in the underlying map");
        }
    }

    @Test
    void testKeySetReflectsLiveViewAfterRemoveViaMap() {
        createCache(LRUCache.StrategyType.LOCKING);
        Map<String, Integer> map = new HashMap<>();
        map.put("c", 3);
        map.put("d", 4);
        setInternalStrategy(cache, map);
        // remove directly from the underlying map
        map.remove("c");
        Set<?> keys = cache.keySet();
        assertEquals(Set.of("d"), keys, "keySet must reflect removal performed directly on the underlying map");
    }

    @Test
    void testKeySetViewSupportsRemovalOfKeys() {
        createCache(LRUCache.StrategyType.LOCKING);
        Map<String, Integer> map = new HashMap<>();
        map.put("e", 5);
        map.put("f", 6);
        setInternalStrategy(cache, map);
        Set<?> keys = cache.keySet();
        // The keySet view is mutable; remove a key through it.
        assertTrue(((Set<Object>) keys).remove("e"), "Removing a key via the keySet view should return true");
        // underlying map must also lose the entry
        assertFalse(map.containsKey("e"), "Underlying map must no longer contain the removed key");
        assertEquals(Set.of("f"), keys, "keySet view must now contain only the remaining key");
    }

    @Test
    void testKeySetAfterClearOperation() {
        createCache(LRUCache.StrategyType.LOCKING);
        Map<String, Integer> map = new HashMap<>();
        map.put("g", 7);
        map.put("h", 8);
        setInternalStrategy(cache, map);
        cache.clear();
        Set<?> keys = cache.keySet();
        assertTrue(keys.isEmpty(), "After clear(), keySet must be empty");
        assertTrue(map.isEmpty(), "Underlying map must also be empty after clear()");
    }

    @Test
    void testKeySetContainsNullKeyWhenAllowed() {
        createCache(LRUCache.StrategyType.LOCKING);
        cache.put(null, "42");
        Set<?> keys = cache.keySet();
        assertEquals(1, keys.size(), "keySet should contain exactly one entry");
        assertTrue(keys.contains(null), "keySet must contain null when null key is present");
    }

    @Test
    void testKeySetOrderConsistencyWithLinkedHashMap() {
        createCache(LRUCache.StrategyType.LOCKING);
        LinkedHashMap<String, Integer> linked = new LinkedHashMap<>();
        linked.put("i", 9);
        linked.put("j", 10);
        linked.put("k", 11);
        setInternalStrategy(cache, linked);
        Set<?> keys = cache.keySet();
        List<?> iterationOrder = new ArrayList<>(keys);
        assertEquals(List.of("i", "j", "k"), iterationOrder, "keySet view of a LinkedHashMap must preserve insertion order");
    }

    @Test
    void testKeySetWithNullStrategyThrowsNPE() {
        createCache(LRUCache.StrategyType.LOCKING);
        // Force the internal strategy reference to null
        setInternalStrategy(cache, null);
        assertThrows(NullPointerException.class, () -> cache.keySet(), "Calling keySet() when the internal strategy map is null must throw NPE");
    }
}
