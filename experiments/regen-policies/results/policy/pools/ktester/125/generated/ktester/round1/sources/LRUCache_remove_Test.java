package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_remove_Test {

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread‑pooled strategy so the JVM can exit cleanly.
        ThreadedLRUCacheStrategy.shutdown();
    }

    static Stream<LRUCache.StrategyType> strategies() {
        return Arrays.stream(new LRUCache.StrategyType[] { LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED });
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveExistingKey(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // remove a key that is present
        String removed = cache.remove(2);
        assertEquals("B", removed, "remove should return the previous value");
        assertFalse(cache.containsKey(2), "key 2 should no longer be present");
        assertEquals(2, cache.size(), "size should reflect the removal");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveNonExistingKey(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        // attempt to remove a key that was never added
        String removed = cache.remove(3);
        assertNull(removed, "remove of absent key should return null");
        assertEquals(2, cache.size(), "size must stay unchanged");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveNullKey(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(null, "nullValue");
        cache.put(1, "A");
        // remove the null key
        String removed = cache.remove(null);
        assertEquals("nullValue", removed, "remove should return the value associated with null key");
        assertFalse(cache.containsKey(null), "null key should be gone after removal");
        assertEquals(1, cache.size(), "only the non‑null entry should remain");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveAfterEviction(LRUCache.StrategyType strategy) {
        // This test ensures that remove works even after the cache has performed an eviction.
        LRUCache<Integer, String> cache = new LRUCache<>(2, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        // should trigger eviction of the least‑recently‑used entry (key 1)
        cache.put(3, "C");
        // give the threaded strategy a moment to clean up, if needed
        if (strategy == LRUCache.StrategyType.THREADED) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
        // At this point key 1 is expected to be evicted.
        assertNull(cache.get(1), "key 1 should have been evicted");
        // remove an existing key after eviction
        String removed = cache.remove(2);
        assertEquals("B", removed, "remove should return the correct value after eviction");
        assertFalse(cache.containsKey(2));
        assertEquals(1, cache.size());
    }

    /**
     * ----------  Helper to inject a custom strategy ---------- **
     */
    @SuppressWarnings("unchecked")
    private static <K, V> void injectStrategy(LRUCache<K, V> cache, Map<K, V> strategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, strategy);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveAbsentNullKeyReturnsNull(LRUCache.StrategyType strategy) throws Exception {
        // Cache permits null keys but the key is not present.
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        cache.put("alpha", "value1");
        String removed = cache.remove(null);
        assertNull(removed, "Removing a non‑present null key should return null");
        assertEquals(1, cache.size(), "Cache size must stay unchanged");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveAfterShutdownWorks(LRUCache.StrategyType strategy) {
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        cache.put("gamma", "value3");
        // according to spec, shutdown does not disable remove
        cache.shutdown();
        String removed = cache.remove("gamma");
        assertEquals("value3", removed, "remove should still work after shutdown");
        assertFalse(cache.containsKey("gamma"));
        assertEquals(0, cache.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemovePropagatesRuntimeExceptionFromStrategy(LRUCache.StrategyType strategy) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = mock(Map.class);
        when(mockMap.remove("delta")).thenThrow(new RuntimeException("Strategy failure"));
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        injectStrategy(cache, mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.remove("delta"), "RuntimeException from the underlying strategy must propagate");
        assertEquals("Strategy failure", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveKeyWithNullValue(LRUCache.StrategyType strategy) {
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        cache.put("nullKey", null);
        cache.put("other", "x");
        String removed = cache.remove("nullKey");
        assertNull(removed, "Removing a key whose stored value is null should return null");
        assertFalse(cache.containsKey("nullKey"));
        assertEquals(1, cache.size(), "Cache size should decrement even when the value is null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveWithNullUnderlyingStrategyThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        // force the delegate to be null
        injectStrategy(cache, null);
        assertThrows(NullPointerException.class, () -> cache.remove("anyKey"), "Calling remove when the underlying strategy map is null must throw NPE");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveOnUnmodifiableMapThrowsUnsupportedOperation(LRUCache.StrategyType strategy) throws Exception {
        Map<String, String> base = new HashMap<>();
        base.put("key1", "v1");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(base);
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        injectStrategy(cache, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> cache.remove("key1"), "remove should propagate UnsupportedOperationException from an unmodifiable map");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveCausesClassCastException(LRUCache.StrategyType strategy) throws Exception {
        @SuppressWarnings("unchecked")
        Map // raw (no generics)
        rawMap = new HashMap();
        rawMap.put("stringKey", "value");
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        // inject the raw map; the cache is typed <String,String>
        injectStrategy(cache, rawMap);
        // Passing an Integer key should cause a ClassCastException when the map
        // (which expects String) attempts to cast the key.
        assertThrows(ClassCastException.class, () -> cache.remove(123), "Removing with a key of the wrong type must throw ClassCastException");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveNullKeyOnConcurrentHashMapThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
        Map<String, String> concurrent = new ConcurrentHashMap<>();
        concurrent.put("a", "1");
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        injectStrategy(cache, concurrent);
        assertThrows(NullPointerException.class, () -> cache.remove(null), "ConcurrentHashMap does not allow null keys; remove(null) must throw NPE");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testRemoveAfterShutdownThrowsIllegalState(LRUCache.StrategyType strategy) {
        LRUCache<String, String> cache = new LRUCache<>(5, strategy);
        cache.put("postShutdownKey", "value");
        // after shutdown the internal map is expected to reject ops
        cache.shutdown();
        assertThrows(IllegalStateException.class, () -> cache.remove("postShutdownKey"), "After shutdown, operations should throw IllegalStateException");
    }
}
