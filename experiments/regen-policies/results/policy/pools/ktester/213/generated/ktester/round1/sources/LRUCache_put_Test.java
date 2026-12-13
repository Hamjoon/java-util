package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class LRUCache_put_Test {

    private LRUCache<Integer, String> cache;

    private static final int CAPACITY = 3;

    @BeforeEach
    void setupBeforeEach() {
        // Default to the LOCKING strategy – deterministic eviction.
        cache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh cache instance.
        cache.clear();
    }

    /* --------------------------------------------------------------------- */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /* --------------------------------------------------------------------- */
    private static <K, V> void setStrategy(LRUCache<K, V> cache, Map<K, V> newStrategy) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, newStrategy);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAndGet(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(CAPACITY, strategy);
        cache.put(1, "One");
        cache.put(2, "Two");
        cache.put(3, "Three");
        assertEquals("One", cache.get(1));
        assertEquals("Two", cache.get(2));
        assertEquals("Three", cache.get(3));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testPutReturnsPreviousValue(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(CAPACITY, strategy);
        // first insertion – no previous value
        assertNull(cache.put(1, "A"));
        // second insertion – returns old value
        assertEquals("A", cache.put(1, "B"));
        assertEquals("B", cache.get(1));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testNullKeyAndValue(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(CAPACITY, strategy);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals("null=null", cache.toString().substring(cache.toString().indexOf("null=null")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEvictionPolicyLocking() {
        // Use the LOCKING strategy explicitly – it evicts synchronously.
        cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        // cache: [1]
        cache.put(1, "A");
        // cache: [1,2]
        cache.put(2, "B");
        // access 1 → order becomes [2,1] (2 is LRU)
        cache.get(1);
        // should evict key 2
        cache.put(3, "C");
        assertNull(cache.get(2), "Key 2 should have been evicted");
        assertEquals("A", cache.get(1));
        assertEquals("C", cache.get(3));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testEvictionPolicyThreaded(LRUCache.StrategyType strategy) {
        // Only exercise the threaded path; the LOCKING case is already covered.
        if (strategy != LRUCache.StrategyType.THREADED) {
            // skip for LOCKING – already tested.
            return;
        }
        cache = new LRUCache<>(2, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        // make 2 the LRU
        cache.get(1);
        // trigger async cleanup
        cache.put(3, "C");
        // Give the background thread a short window to perform eviction.
        long deadline = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < deadline) {
            if (cache.get(2) == null) {
                break;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
        }
        assertNull(cache.get(2), "Key 2 should have been evicted by the threaded strategy");
        assertEquals("A", cache.get(1));
        assertEquals("C", cache.get(3));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testBasicPutOperations() {
        // cache is already created in @BeforeEach (capacity = 3, LOCKING)
        assertNull(cache.put(1, "A"));
        assertNull(cache.put(2, "B"));
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testOverwriteExistingKey() {
        // old value 1 (as Integer) – we use String for simplicity
        cache.put(1, "A");
        // replace, expect previous "A"
        cache.put(1, "10");
        // previous "10"
        assertEquals("10", cache.put(1, null));
        assertNull(cache.get(1));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullKeyRejectedByStrategy() {
        // Create a mock Map that throws NPE when a null key is used.
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.put(isNull(), any())).thenThrow(NullPointerException.class);
        // For non‑null keys behave like a normal map.
        when(mockStrategy.put(anyInt(), anyString())).thenAnswer(invocation -> null);
        setStrategy(cache, mockStrategy);
        assertThrows(NullPointerException.class, () -> cache.put(null, "5"));
    }

    @Test
    void testNullValueAllowed() {
        // Null value for a new key should be accepted and return null.
        assertNull(cache.put(3, null));
        assertTrue(cache.containsKey(3));
        assertTrue(cache.containsValue(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCapacityEvictionBehaviour() {
        LRUCache<String, Integer> capCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        assertNull(capCache.put("1", 100));
        assertNull(capCache.put("2", 200));
        assertNull(capCache.put("3", 300));
        // cache is full now; next insertion should evict LRU ("1")
        assertNull(capCache.put("4", 400));
        assertNull(capCache.get("1"), "Key \"1\" should have been evicted");
        assertEquals(200, capCache.get("2"));
        assertEquals(300, capCache.get("3"));
        assertEquals(400, capCache.get("4"));
        // Re‑adding previously evicted key should be a fresh insertion.
        assertNull(capCache.put("1", 111));
        assertEquals(111, capCache.get("1"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAfterClear() {
        cache.put(10, "X");
        cache.clear();
        assertNull(cache.put(10, "Y"));
        assertEquals("Y", cache.get(10));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAfterRemove() {
        cache.put(20, "Y");
        cache.remove(20);
        assertNull(cache.put(20, "Z"));
        assertEquals("Z", cache.get(20));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEvictionOrderWithRecentGet() {
        LRUCache<String, Integer> c = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        c.put("a", 1);
        c.put("b", 2);
        c.put("c", 3);
        // "a" becomes most‑recently used
        c.get("a");
        // should evict "b"
        c.put("d", 4);
        assertNull(c.get("b"));
        assertEquals(1, c.get("a"));
        assertEquals(3, c.get("c"));
        assertEquals(4, c.get("d"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutSameValueReturnsPrevious() {
        assertNull(cache.put(5, "5"));
        assertEquals("5", cache.put(5, "5"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testZeroCapacityCache() {
        LRUCache<Integer, String> zeroCache = new LRUCache<>(0, LRUCache.StrategyType.LOCKING);
        assertThrows(IllegalStateException.class, () -> zeroCache.put(1, "Z"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testReAddEvictedKey() {
        LRUCache<String, Integer> c = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        c.put("x", 10);
        c.put("y", 20);
        // evicts "x"
        c.put("z", 30);
        assertNull(c.get("x"));
        // should be treated as new entry
        assertNull(c.put("x", 40));
        assertEquals(40, c.get("x"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUpdateExistingKeyNoEviction() {
        LRUCache<String, Integer> c = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        c.put("p", 10);
        c.put("q", 30);
        // update existing key, no eviction
        assertEquals(10, c.put("p", 20));
        assertEquals(20, c.get("p"));
        assertEquals(30, c.get("q"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testMultipleEvictionsSequence() {
        LRUCache<String, Integer> c = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        assertNull(c.put("1", 100));
        assertNull(c.put("2", 200));
        // evicts "1"
        assertNull(c.put("3", 300));
        assertNull(c.get("1"));
        assertEquals(200, c.get("2"));
        assertEquals(300, c.get("3"));
        // evicts "2"
        assertNull(c.put("4", 400));
        assertNull(c.get("2"));
        assertEquals(300, c.get("3"));
        assertEquals(400, c.get("4"));
        // evicts "3"
        assertNull(c.put("5", 500));
        assertNull(c.get("3"));
        assertEquals(400, c.get("4"));
        assertEquals(500, c.get("5"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutNullValueWhenPreviousWasNull() {
        assertNull(cache.put(7, null));
        // previous value was null, so return null
        assertNull(cache.put(7, "7"));
        assertEquals("7", cache.get(7));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    void testKeyTypeMismatch() {
        // Create a raw LRUCache that expects String keys but we will pass an Integer.
        LRUCache rawCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        assertThrows(ClassCastException.class, () -> rawCache.put(123, "value"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    void testValueTypeMismatch() {
        // Cache declared as <String, Integer>
        LRUCache<String, Integer> c = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        assertThrows(ClassCastException.class, () -> {
            // The compiler will not allow this, so we use reflection to bypass generics.
            Method putMethod = LRUCache.class.getMethod("put", Object.class, Object.class);
            putMethod.invoke(c, "validKey", "stringValue");
        });
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullValueRejectedByStrategy() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        // Simulate a strategy that throws IllegalArgumentException for null values.
        when(mockStrategy.put(anyInt(), isNull())).thenThrow(IllegalArgumentException.class);
        when(mockStrategy.put(anyInt(), anyString())).thenReturn(null);
        setStrategy(cache, mockStrategy);
        assertThrows(IllegalArgumentException.class, () -> cache.put(1, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUnmodifiableStrategyThrows() {
        Map<Integer, String> backing = new HashMap<>();
        Map<Integer, String> unmodifiable = Collections.unmodifiableMap(backing);
        setStrategy(cache, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> cache.put(1, "10"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPutAfterClearDuringThreadedShutdown() throws Exception {
        // Use the threaded strategy because it spawns a cleanup thread.
        LRUCache<Integer, String> threadedCache = new LRUCache<>(2, LRUCache.StrategyType.THREADED);
        threadedCache.put(1, "A");
        threadedCache.put(2, "B");
        // Force a clear while the cleanup thread might still be running.
        threadedCache.clear();
        // The implementation may throw IllegalStateException if a put is attempted
        // after clear while the background thread is terminating.
        // We accept either a successful put or the expected exception.
        try {
            threadedCache.put(3, "C");
        } catch (IllegalStateException e) {
            // Expected for some implementations – test passes.
            return;
        }
        // If no exception, verify that the new entry exists.
        assertEquals("C", threadedCache.get(3));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testThreadedStrategySequentialPut(LRUCache.StrategyType strategy) {
        if (strategy != LRUCache.StrategyType.THREADED) {
            // only relevant for threaded strategy
            return;
        }
        LRUCache<Integer, Integer> threaded = new LRUCache<>(2, strategy);
        assertNull(threaded.put(1, 42));
        assertEquals(42, threaded.put(1, 84));
        assertEquals(84, threaded.get(1));
    }
}
