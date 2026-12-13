package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LRUCache_equals_Test {

    /* --------------------------------------------------------------------- *
     *  Helper map that records calls to {@code equals(Object)} and can be
     *  configured to return a predetermined result.
     * --------------------------------------------------------------------- */
    private static class RecordingMap<K, V> extends HashMap<K, V> {

        private final boolean resultToReturn;

        boolean equalsCalled = false;

        Object lastArgument = null;

        RecordingMap(boolean resultToReturn) {
            this.resultToReturn = resultToReturn;
        }

        @Override
        public boolean equals(Object o) {
            equalsCalled = true;
            lastArgument = o;
            // Return the configured result irrespective of the actual content.
            return resultToReturn;
        }
    }

    /**
     * Replaces the private {@code strategy} field of the given cache with the
     * supplied map (used for Mockito‑based delegation tests). The field is
     * {@code final}, but reflection allows us to modify it for testing purposes.
     */
    private static <K, V> void setStrategyMap(LRUCache<K, V> cache, Map<K, V> newStrategy) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            // In modern JVMs the "modifiers" field no longer exists; setting the
            // field accessible is sufficient for a non‑static final field.
            f.set(cache, newStrategy);
        } catch (Exception e) {
            throw new AssertionError("Unable to set LRUCache.strategy field", e);
        }
    }

    /**
     * 1. Reflexivity – a cache must be equal to itself **
     */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_isReflexive(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        assertTrue(cache.equals(cache), "Cache should be equal to itself");
    }

    /**
     * 2. Null handling – a cache must not be equal to null **
     */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_nullIsNeverEqual(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        assertFalse(cache.equals(null), "Cache must not be equal to null");
    }

    /**
     * 3. Different type – a cache must not be equal to an object that is not a Map **
     */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_otherObjectNotMap(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        assertFalse(cache.equals("some string"), "Cache must not be equal to a non‑Map object");
    }

    /**
     * 4. Equality with another LRUCache having the same entries (same strategy) **
     */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_twoCachesSameStrategySameContent(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache1 = new LRUCache<>(3, strategy);
        LRUCache<Integer, String> cache2 = new LRUCache<>(3, strategy);
        cache1.put(1, "A");
        cache1.put(2, "B");
        cache2.put(1, "A");
        cache2.put(2, "B");
        assertTrue(cache1.equals(cache2), "Caches with identical entries should be equal");
        assertTrue(cache2.equals(cache1), "Equality must be symmetric");
    }

    /**
     * 5. Equality with another LRUCache having the same entries but different strategies **
     */
    @Test
    void equals_twoCachesDifferentStrategySameContent() {
        LRUCache<Integer, String> lockingCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        LRUCache<Integer, String> threadedCache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        lockingCache.put(10, "X");
        lockingCache.put(20, "Y");
        threadedCache.put(10, "X");
        threadedCache.put(20, "Y");
        assertTrue(lockingCache.equals(threadedCache), "Caches with different strategies but identical entries should be equal");
        assertTrue(threadedCache.equals(lockingCache), "Equality must be symmetric even across strategies");
    }

    /**
     * 6. Inequality when the underlying maps differ **
     */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_differentContent(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache1 = new LRUCache<>(3, strategy);
        LRUCache<Integer, String> cache2 = new LRUCache<>(3, strategy);
        cache1.put(1, "A");
        cache1.put(2, "B");
        cache2.put(1, "A");
        // different value
        cache2.put(2, "C");
        assertFalse(cache1.equals(cache2), "Caches with different entries must not be equal");
    }

    /**
     * 7. Equality with a standard java.util.Map implementation **
     */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_compareWithPlainMap(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(5, "five");
        cache.put(6, "six");
        Map<Integer, String> plainMap = new HashMap<>();
        plainMap.put(5, "five");
        plainMap.put(6, "six");
        assertTrue(cache.equals(plainMap), "LRUCache should be equal to a plain Map with the same entries");
    }

    /**
     * 8. Equality when both caches are empty **
     */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_bothEmptyCaches(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> empty1 = new LRUCache<>(3, strategy);
        LRUCache<Integer, String> empty2 = new LRUCache<>(3, strategy);
        assertTrue(empty1.equals(empty2), "Two empty caches should be equal");
    }

    /**
     * Retrieves the private {@code strategy} field from an {@link LRUCache}
     * instance using reflection.
     */
    @SuppressWarnings("unchecked")
    private static <K, V> Map<K, V> getStrategyMap(LRUCache<K, V> cache) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            return (Map<K, V>) f.get(cache);
        } catch (Exception e) {
            throw new AssertionError("Unable to access LRUCache.strategy field", e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  9. Delegation to the internal strategy map – same instance (should be true)
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_delegatesToInternalStrategy_sameInstance(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> cache = new LRUCache<>(3, strategy);
        cache.put("x", 10);
        cache.put("y", 20);
        Map<String, Integer> internal = getStrategyMap(cache);
        // The cache delegates to its internal map; passing that exact map must be true
        assertTrue(cache.equals(internal), "Equals should return true when the exact internal strategy map is supplied");
    }

    /* --------------------------------------------------------------------- *
     *  10. Delegation to the internal strategy map – different content (should be false)
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_delegatesToInternalStrategy_differentContent(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> cache = new LRUCache<>(3, strategy);
        cache.put("a", 1);
        cache.put("b", 2);
        // Create a different map instance with extra data.
        Map<String, Integer> other = new HashMap<>(getStrategyMap(cache));
        other.put("c", 3);
        assertFalse(cache.equals(other), "Equals must be false when the supplied map differs from the cache's internal entries");
    }

    /* --------------------------------------------------------------------- *
     *  11. Comparison with HashMap – identical entries (including null key/value)
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_compareWithHashMap_variousScenarios(LRUCache.StrategyType strategy) {
        // scenario 1: identical non‑null entries
        LRUCache<String, Integer> cache1 = new LRUCache<>(5, strategy);
        cache1.put("key1", 100);
        cache1.put("key2", 200);
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("key1", 100);
        map1.put("key2", 200);
        assertTrue(cache1.equals(map1), "Cache should equal a HashMap with the same entries");
        // scenario 2: same keys, different value
        LRUCache<String, Integer> cache2 = new LRUCache<>(5, strategy);
        cache2.put("key1", 100);
        cache2.put("key2", 200);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("key1", 100);
        map2.put("key2", 999);
        assertFalse(cache2.equals(map2), "Cache must not equal a HashMap when a value differs");
        // scenario 3: both empty
        LRUCache<String, Integer> emptyCache = new LRUCache<>(5, strategy);
        Map<String, Integer> emptyMap = new HashMap<>();
        assertTrue(emptyCache.equals(emptyMap), "Empty cache must equal an empty HashMap");
        // scenario 4: single entry with null value
        LRUCache<String, Integer> nullValueCache = new LRUCache<>(5, strategy);
        nullValueCache.put("onlyKey", null);
        Map<String, Integer> nullValueMap = new HashMap<>();
        nullValueMap.put("onlyKey", null);
        assertTrue(nullValueCache.equals(nullValueMap), "Cache with a null value should equal a matching HashMap");
        // scenario 5: null key and null value
        LRUCache<String, Integer> nullKeyCache = new LRUCache<>(5, strategy);
        nullKeyCache.put(null, null);
        Map<String, Integer> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, null);
        assertTrue(nullKeyCache.equals(nullKeyMap), "Cache with a null key/value should equal a matching HashMap");
        // scenario 6: map contains a null key but cache does not
        LRUCache<String, Integer> noNullKeyCache = new LRUCache<>(5, strategy);
        noNullKeyCache.put("k1", 1);
        Map<String, Integer> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put("k1", 1);
        mapWithNullKey.put(null, 2);
        assertFalse(noNullKeyCache.equals(mapWithNullKey), "Cache lacking a null key must not equal a map that contains one");
    }

    /* --------------------------------------------------------------------- *
     *  12. Comparison with another LRUCache instance that contains null entries
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_otherCacheWithNullEntry(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> cacheA = new LRUCache<>(4, strategy);
        LRUCache<String, Integer> cacheB = new LRUCache<>(4, strategy);
        cacheA.put(null, null);
        cacheB.put(null, null);
        assertTrue(cacheA.equals(cacheB), "Two caches each containing a null‑key/null‑value entry should be equal");
        assertTrue(cacheB.equals(cacheA), "Equality must be symmetric for null entries");
    }

    /* --------------------------------------------------------------------- *
     *  13. Delegation verification using a Mockito mock strategy map
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_delegatesToStrategy_usingMock_true(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> cache = new LRUCache<>(3, strategy);
        // Map that always returns true from equals and records the call
        RecordingMap<String, Integer> recordingMap = new RecordingMap<>(true);
        setStrategyMap(cache, recordingMap);
        Map<String, Integer> other = new HashMap<>();
        other.put("any", 42);
        assertTrue(cache.equals(other), "When the internal strategy reports true, equals should return true");
        assertTrue(recordingMap.equalsCalled, "Internal strategy's equals method should have been invoked");
        assertEquals(other, recordingMap.lastArgument, "Equals should have been called with the supplied map");
    }

    @ParameterizedTest
    @EnumSource(LRUCache.StrategyType.class)
    void equals_delegatesToStrategy_usingMock_false(LRUCache.StrategyType strategy) {
        LRUCache<String, Integer> cache = new LRUCache<>(3, strategy);
        // Map that always returns false from equals and records the call
        RecordingMap<String, Integer> recordingMap = new RecordingMap<>(false);
        setStrategyMap(cache, recordingMap);
        Map<String, Integer> other = new HashMap<>();
        other.put("any", 42);
        assertFalse(cache.equals(other), "When the internal strategy reports false, equals should return false");
        assertTrue(recordingMap.equalsCalled, "Internal strategy's equals method should have been invoked");
        assertEquals(other, recordingMap.lastArgument, "Equals should have been called with the supplied map");
    }
}
