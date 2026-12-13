package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_put_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the threaded strategy shuts down its internal executor,
        // otherwise the JVM may not exit cleanly after the test run.
        ThreadedLRUCacheStrategy.shutdown();
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void createCache(LRUCache.StrategyType type) {
        // Capacity 3 is enough to test normal put/get and eviction.
        cache = new LRUCache<>(3, type);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void putReturnsPreviousValue(LRUCache.StrategyType type) {
        createCache(type);
        // first insertion – no previous value
        assertNull(cache.put(1, "first"));
        // second insertion with same key – should return the old value
        assertEquals("first", cache.put(1, "second"));
        // third insertion with same key – again returns the most recent value
        assertEquals("second", cache.put(1, "third"));
        // verify the final value is stored
        assertEquals("third", cache.get(1));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void putAndGetBasicFunctionality(LRUCache.StrategyType type) {
        createCache(type);
        cache.put(10, "A");
        cache.put(20, "B");
        cache.put(30, "C");
        assertEquals("A", cache.get(10));
        assertEquals("B", cache.get(20));
        assertEquals("C", cache.get(30));
        assertEquals(3, cache.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void putHandlesNullKeyAndValue(LRUCache.StrategyType type) {
        createCache(type);
        // null key, non‑null value
        assertNull(cache.put(null, "nullKey"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue("nullKey"));
        assertEquals("nullKey", cache.get(null));
        // null key, null value
        assertEquals("nullKey", cache.put(null, null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void evictionPolicyIsHonoured(LRUCache.StrategyType type) {
        createCache(type);
        // Fill the cache to capacity
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 to make it most‑recently used
        assertEquals("A", cache.get(1));
        // Adding a fourth entry should evict the least‑recently used (key 2)
        cache.put(4, "D");
        // Because the threaded strategy evicts asynchronously, we wait a short
        // period for the cleanup thread to run (max 2 seconds).
        long deadline = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < deadline) {
            if (!cache.containsKey(2)) {
                break;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
        }
        assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
        assertTrue(cache.containsKey(1), "Key 1 should still be present");
        assertTrue(cache.containsKey(3), "Key 3 should still be present");
        assertTrue(cache.containsKey(4), "Key 4 should be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void putDoesNotIncreaseSizeBeyondCapacity(LRUCache.StrategyType type) {
        createCache(type);
        // capacity = 3
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        assertEquals(3, cache.size());
        // Add a fourth entry – size should still be 3 after eviction
        cache.put(4, "D");
        // Give the threaded strategy a moment to clean up
        if (type == LRUCache.StrategyType.THREADED) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
            }
        }
        assertEquals(3, cache.size(), "Cache size must never exceed its capacity");
    }

    /**
     * Verify that a NullPointerException thrown by the underlying strategy
     * when a null key is supplied is propagated unchanged.
     */
//     @Test
//     void putPropagatesNullPointerExceptionFromStrategy() throws Exception {
//         // Create a real cache instance (capacity 2, any strategy)
//         cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
//         // Mock the internal strategy map
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> mockStrategy = mock(Map.class);
//         when(mockStrategy.put(null, "value")).thenThrow(new NullPointerException("null key not allowed"));
//         // Inject the mock via reflection
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, mockStrategy);
//         // The put call should propagate the NPE
//         assertThrows(NullPointerException.class, () -> cache.put(null, "value"));
//     }

    /**
     * Verify that an IllegalStateException thrown by the strategy (e.g., cache shutdown)
     * is propagated by LRUCache.put().
     */
//     @Test
//     void putPropagatesIllegalStateExceptionFromStrategy() throws Exception {
//         cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> mockStrategy = mock(Map.class);
//         when(mockStrategy.put(eq("errorKey"), anyString())).thenThrow(new IllegalStateException("cache is shut down"));
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, mockStrategy);
//         assertThrows(IllegalStateException.class, () -> cache.put("errorKey", "errorValue"));
//     }

    /**
     * Verify that a RuntimeException from the strategy is not swallowed.
     */
//     @Test
//     void putPropagatesRuntimeExceptionFromStrategy() throws Exception {
//         cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> mockStrategy = mock(Map.class);
//         when(mockStrategy.put(eq("runtimeKey"), anyInt())).thenThrow(new RuntimeException("simulated internal error"));
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, mockStrategy);
//         assertThrows(RuntimeException.class, () -> cache.put("runtimeKey", 42));
//     }

    /**
     * Verify that a ClassCastException caused by a wrong key type is propagated.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void putPropagatesClassCastExceptionForWrongKeyType() {
        // Use raw types to bypass compile‑time generic checks
        LRUCache rawCache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        assertThrows(ClassCastException.class, () -> rawCache.put(123, 10));
    }

    /**
     * Verify that a ClassCastException caused by a wrong value type is propagated.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void putPropagatesClassCastExceptionForWrongValueType() {
        LRUCache rawCache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        // key type is String, value type is Integer – we pass a String as value
        assertThrows(ClassCastException.class, () -> rawCache.put("someKey", "notAnInteger"));
    }

    /**
     * Verify that an UnsupportedOperationException from an unmodifiable underlying map
     * is propagated.
     */
//     @Test
//     void putPropagatesUnsupportedOperationExceptionFromUnmodifiableStrategy() throws Exception {
//         cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
//         Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         // Inject the unmodifiable map via reflection
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> cache.put("immutableKey", 1));
//     }

    /**
     * Capacity eviction behavior when the cache size is 2.
     * After inserting three entries, the first one should be evicted.
     */
//     @Test
//     void capacityEvictionBehavior() {
//         // Use the LOCKING strategy for deterministic eviction
//         cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
//         // Insert first two entries (cache is full)
//         assertNull(cache.put("k1", "1"));
//         assertNull(cache.put("k2", "2"));
//         assertEquals(2, cache.size());
//         // Insert third entry – should evict "k1"
//         assertNull(cache.put("k3", "3"));
//         assertEquals(2, cache.size());
//         assertNull(cache.get("k1"), "k1 should have been evicted");
//         assertEquals("2", cache.get("k2"));
//         assertEquals("3", cache.get("k3"));
//         // Update existing key after eviction
//         assertEquals("2", cache.put("k2", "22"));
//         assertEquals("22", cache.get("k2"));
//     }

    /**
     * Verify that a put performed by one thread using the Threaded strategy
     * becomes visible to another thread.
     */
//     @Test
//     void putVisibilityAcrossThreads() throws Exception {
//         cache = new LRUCache<>(5, LRUCache.StrategyType.THREADED);
//         Thread writer = new Thread(() -> cache.put("concurrentKey", "999"));
//         writer.start();
//         // ensure the write completes
//         writer.join();
//         // The value should now be visible to the main test thread
//         assertEquals("999", cache.get("concurrentKey"));
//     }
}