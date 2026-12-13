package com.cedarsoftware.util;

import java.util.Arrays;
import java.util.Collection;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Hashtable;
import java.util.Map;
import java.util.TreeMap;

@ExtendWith(MockitoExtension.class)
class LRUCache_get_Test {

    private LRUCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // The concrete cache instance is created in each test via {@code setUpCache(...)}.
        cache = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache to aid GC and to avoid cross‑test contamination.
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Provides the two supported strategies for parameterised tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Instantiates the cache with a small capacity (3) using the supplied strategy.
     */
    private void setUpCache(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
    }

    /**
     * Replaces the private {@code strategy} field of the cache via reflection.
     */
    private void injectStrategy(Map<?, ?> map) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, map);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getReturnsValueWhenKeyExists(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        assertEquals("one", cache.get(1), "Cache should return the value associated with key 1");
        assertEquals("two", cache.get(2), "Cache should return the value associated with key 2");
        assertEquals("three", cache.get(3), "Cache should return the value associated with key 3");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getReturnsNullWhenKeyMissing(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        assertNull(cache.get(30), "Cache should return null for a key that was never added");
        assertNull(cache.get(null), "Cache should return null for a missing null key");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getHandlesNullKeyAndValue(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        // null key with a non‑null value
        cache.put(null, "nullKey");
        assertEquals("nullKey", cache.get(null), "Cache should retrieve the value stored under a null key");
        // null key with a null value
        cache.put(null, null);
        assertNull(cache.get(null), "Cache should retrieve null when the stored value is null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getDoesNotAlterCacheState(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        int sizeBefore = cache.size();
        // Perform a get – this must not change size or emptiness.
        cache.get(1);
        assertEquals(sizeBefore, cache.size(), "Calling get() must not modify the cache size");
        assertFalse(cache.isEmpty(), "Cache should still be non‑empty after get()");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getPropagatesRuntimeExceptionFromStrategy(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.get(eq("exceptionKey"))).thenThrow(new RuntimeException("boom"));
        injectStrategy(mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.get("exceptionKey"), "RuntimeException thrown by the underlying strategy must propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getPropagatesIllegalStateExceptionFromStrategy(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.get(eq("triggerKey"))).thenThrow(new IllegalStateException("illegal state"));
        injectStrategy(mockMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.get("triggerKey"), "IllegalStateException thrown by the underlying strategy must propagate unchanged");
        assertEquals("illegal state", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getPropagatesClassCastExceptionWhenKeyTypeMismatches(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        // TreeMap<Integer, String> enforces Integer keys and throws ClassCastException for other types.
        TreeMap<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(1, "one");
        injectStrategy(treeMap);
        assertThrows(ClassCastException.class, () -> cache.get("stringKey"), "A ClassCastException from the underlying map must propagate");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getPropagatesNullPointerExceptionWhenStrategyIsNull(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        // Force the private strategy field to null.
        injectStrategy(null);
        assertThrows(NullPointerException.class, () -> cache.get("anyKey"), "Calling get() with a null underlying strategy should throw NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getPropagatesNullPointerExceptionFromHashtableWhenKeyIsNull(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        // Hashtable does not allow null keys and throws NPE on get(null).
        Hashtable<Integer, String> hashtable = new Hashtable<>();
        hashtable.put(1, "one");
        injectStrategy(hashtable);
        assertThrows(NullPointerException.class, () -> cache.get(null), "Hashtable-backed cache must throw NullPointerException when get(null) is invoked");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void getReturnsNullWhenUnderlyingMapContainsNullValue(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.get(eq("nullValueKey"))).thenReturn(null);
        injectStrategy(mockMap);
        assertNull(cache.get("nullValueKey"), "If the underlying strategy maps the key to null, get should return null");
    }
}
