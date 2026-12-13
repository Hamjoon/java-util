package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;

@ExtendWith(MockitoExtension.class)
class LRUCache_equals_Test {

    private LRUCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Use the locking strategy for deterministic behaviour in unit tests.
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache so that each test starts with a fresh instance.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure any background threads created by the threaded strategy are stopped.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /* -------------------------------------------------------------
     *  Helper to replace the private final 'strategy' field via reflection.
     * ------------------------------------------------------------- */
    private static void setStrategy(LRUCache<?, ?> target, Map<?, ?> newStrategy) throws Exception {
        Field field = LRUCache.class.getDeclaredField("strategy");
        field.setAccessible(true);
        // Directly set the field; for instance final fields this works on modern JVMs.
        field.set(target, newStrategy);
    }

    @Test
    void equalsSelf() {
        assertTrue(cache.equals(cache), "Cache should be equal to itself");
    }

    @Test
    void equalsNull() {
        assertFalse(cache.equals(null), "Cache should not be equal to null");
    }

    @Test
    void equalsDifferentType() {
        assertFalse(cache.equals("not a map"), "Cache should not be equal to an object of another type");
    }

    @Test
    void equalsEmptyCachesDifferentStrategies() {
        LRUCache<Integer, String> other = new LRUCache<>(5, LRUCache.StrategyType.THREADED);
        // both are empty => should be equal
        assertTrue(cache.equals(other), "Two empty caches with different strategies should be equal");
        assertTrue(other.equals(cache), "Symmetry: other cache should also consider the first equal");
    }

    @Test
    void equalsSameContentDifferentInstances() {
        cache.put(1, "A");
        cache.put(2, "B");
        LRUCache<Integer, String> other = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        other.put(1, "A");
        other.put(2, "B");
        assertTrue(cache.equals(other), "Caches with identical entries should be equal");
        assertTrue(other.equals(cache), "Equality should be symmetric");
    }

    @Test
    void equalsDifferentContent() {
        cache.put(1, "A");
        cache.put(2, "B");
        LRUCache<Integer, String> other = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        other.put(1, "A");
        // different value for key 2
        other.put(2, "C");
        assertFalse(cache.equals(other), "Caches with different values should not be equal");
    }

    @Test
    void equalsAgainstStandardMap() {
        cache.put(10, "X");
        cache.put(20, "Y");
        Map<Integer, String> map = new HashMap<>();
        map.put(10, "X");
        map.put(20, "Y");
        assertTrue(cache.equals(map), "Cache should be equal to a regular Map with the same entries");
        assertTrue(map.equals(cache), "Standard Map should also consider the cache equal");
    }

    @Test
    void equalsWithNullKeyAndNullValue() {
        cache.put(null, null);
        LRUCache<Integer, String> other = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        other.put(null, null);
        assertTrue(cache.equals(other), "Caches containing a null key and null value should be equal");
        assertTrue(other.equals(cache), "Symmetry with null key/value entries");
    }

    @Test
    void equalsWhenOtherMapIsEmpty() {
        // cache is empty by default
        Map<Integer, String> emptyMap = new HashMap<>();
        assertTrue(cache.equals(emptyMap), "Empty cache should be equal to an empty standard map");
    }

    @Test
    void equalsWhenCacheIsEmptyButOtherHasEntries() {
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "A");
        assertFalse(cache.equals(other), "Empty cache should not be equal to a non‑empty map");
    }

    @Test
    void equalsWithRealMapSameEntries() {
        cache.put(1, "A");
        cache.put(2, "B");
        Map<Integer, String> realMap = new HashMap<>();
        realMap.put(2, "B");
        // different insertion order
        realMap.put(1, "A");
        assertTrue(cache.equals(realMap), "Cache should be equal to a real map with the same entries");
    }

    @Test
    void equalsWithRealMapDifferentEntries() {
        cache.put(1, "A");
        cache.put(2, "B");
        Map<Integer, String> realMap = new HashMap<>();
        realMap.put(1, "A");
        // different value
        realMap.put(2, "C");
        assertFalse(cache.equals(realMap), "Cache should not be equal when a value differs");
    }

    @Test
    void equalsWithRealMapSameEntriesDifferentOrder() {
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Map<Integer, String> realMap = new LinkedHashMap<>();
        realMap.put(30, "Z");
        realMap.put(10, "X");
        realMap.put(20, "Y");
        assertTrue(cache.equals(realMap), "Map equality is order‑independent");
    }

    @Test
    void equalsWithRealMapContainingNullKeyAndValueMatching() {
        cache.put(null, null);
        cache.put(1, "A");
        Map<Integer, String> realMap = new HashMap<>();
        realMap.put(1, "A");
        realMap.put(null, null);
        assertTrue(cache.equals(realMap), "Null key/value should be handled correctly");
    }

    @Test
    void equalsWithRealMapContainingNullKeyMismatching() {
        cache.put(null, "value");
        cache.put(1, "A");
        Map<Integer, String> realMap = new HashMap<>();
        // mismatching value
        realMap.put(null, null);
        realMap.put(1, "A");
        assertFalse(cache.equals(realMap), "Mismatching null‑value entry should cause inequality");
    }

    @Test
    void equalsWhenOtherIsExactlyTheStrategyMapReference() throws Exception {
        // Obtain the real strategy map via reflection
        Field field = LRUCache.class.getDeclaredField("strategy");
        field.setAccessible(true);
        Map<Integer, String> strategyMap = (Map<Integer, String>) field.get(cache);
        // Populate both cache and the strategy map (they are the same instance)
        cache.put(5, "five");
        // Equality against the exact same map instance should be true
        assertTrue(cache.equals(strategyMap), "Passing the internal strategy map itself must return true");
    }

    @Test
    void equalsWithTreeMapHavingSameEntries() {
        // Replace strategy with a TreeMap (ordered, no null keys by default)
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        try {
            setStrategy(cache, treeMap);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        cache.put(2, "B");
        cache.put(1, "A");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "A");
        other.put(2, "B");
        assertTrue(cache.equals(other), "TreeMap with same entries should be equal to a HashMap");
    }

    @Test
    void equalsThrowsNullPointerExceptionWhenStrategyIsNull() throws Exception {
        // Force the internal strategy to null
        setStrategy(cache, null);
        Map<Integer, String> dummy = new HashMap<>();
        dummy.put(1, "A");
        assertThrows(NullPointerException.class, () -> cache.equals(dummy), "Calling equals with a null internal strategy must throw NPE");
    }

    @Test
    void equalsThrowsNullPointerExceptionWhenTreeMapComparingNullKey() throws Exception {
        // Use a TreeMap as strategy (does not allow null keys)
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(1, "one");
        setStrategy(cache, treeMap);
        // Map containing a null key
        Map<Integer, String> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, "null");
        assertThrows(NullPointerException.class, () -> cache.equals(mapWithNullKey), "TreeMap.equals should throw NPE when the other map contains a null key");
    }

    @Test
    void equalsThrowsClassCastExceptionWhenTreeMapKeyTypesDiffer() throws Exception {
        // TreeMap<Integer, String> as strategy
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(1, "one");
        setStrategy(cache, treeMap);
        // Other map with a String key (incompatible with Integer)
        Map<String, String> mismatchedKeyMap = new HashMap<>();
        mismatchedKeyMap.put("one", "one");
        assertThrows(ClassCastException.class, () -> cache.equals(mismatchedKeyMap), "TreeMap.equals should throw ClassCastException when key types are incompatible");
    }
}
