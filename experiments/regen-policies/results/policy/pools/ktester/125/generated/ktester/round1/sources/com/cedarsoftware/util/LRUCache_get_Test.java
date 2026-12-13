package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_get_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread‑pool used by the threaded strategy.
        ThreadedLRUCacheStrategy.shutdown();
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void setUp(LRUCache.StrategyType strategy) {
        // Capacity of 3 is enough for the eviction tests while keeping the
        // test fast for both strategies.
        cache = new LRUCache<>(3, strategy);
    }

    /**
     * Helper that creates a cache instance and injects a mocked {@code Map}
     * as its internal strategy via reflection.
     */
    private <K, V> LRUCache<K, V> createCacheWithMockedStrategy(Map<K, V> mockStrategy) throws Exception {
        // Use any valid constructor – the actual strategy will be overwritten.
        LRUCache<K, V> c = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(c, mockStrategy);
        return c;
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_returnsStoredValue(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_returnsNullWhenKeyAbsent(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "ten");
        assertNull(cache.get(99), "Missing key should return null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_handlesNullKey_whenPresent(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(null, "nullValue");
        assertEquals("nullValue", cache.get(null));
        assertTrue(cache.containsKey(null));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_returnsNullWhenNullKeyAbsent(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // No entry for null key
        assertNull(cache.get(null));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_reflectsEvictionPolicy(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // Fill cache to capacity
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 to make it recently used
        assertEquals("A", cache.get(1));
        // Insert a new entry, causing eviction of the least‑recently‑used key (2)
        cache.put(4, "D");
        // Because the threaded strategy evicts asynchronously, we wait a short
        // period for the eviction to complete. The lock‑based strategy evicts
        // synchronously, so the loop exits immediately.
        long start = System.currentTimeMillis();
        // 3 seconds max
        long timeout = 3000;
        while (System.currentTimeMillis() - start < timeout) {
            if (!cache.containsKey(2) && cache.containsKey(1) && cache.containsKey(4)) {
                break;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        assertNull(cache.get(2), "Key 2 should have been evicted");
        assertEquals("A", cache.get(1), "Key 1 should still be present");
        assertEquals("D", cache.get(4), "Key 4 should be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_returnsNullWhenValueIsExplicitlyNull(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // key exists, value is null
        cache.put(42, null);
        assertNull(cache.get(42), "Existing key with null value should return null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_returnsExactMutableInstance(LRUCache.StrategyType strategy) {
        // Use a cache whose value type matches the mutable object we store.
        LRUCache<Integer, List<String>> mutableCache = new LRUCache<>(3, strategy);
        List<String> mutable = new ArrayList<>();
        mutable.add("element");
        mutableCache.put(7, mutable);
        Object returned = mutableCache.get(7);
        assertSame(mutable, returned, "Returned mutable object must be the same instance stored");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_returnsNullAfterRemoval(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(99, "toBeRemoved");
        assertEquals("toBeRemoved", cache.get(99));
        cache.remove(99);
        assertNull(cache.get(99), "Removed key should return null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_returnsNullWhenKeyTypeMismatchesGeneric(LRUCache.StrategyType strategy) {
        // Cache is declared with Integer keys, we query with a String.
        setUp(strategy);
        cache.put(1, "one");
        // The underlying strategy (ConcurrentHashMap) simply returns null for a non‑existent key.
        assertNull(cache.get("someString"), "Mismatched key type should safely return null");
    }

//     @Test
//     void get_propagatesRuntimeExceptionFromStrategy() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.get(any())).thenThrow(new RuntimeException("boom"));
//         LRUCache<Integer, String> c = createCacheWithMockedStrategy(mockMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> c.get(1));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void get_propagatesNullPointerExceptionWhenStrategyDisallowsNullKey() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.get(isNull())).thenThrow(new NullPointerException("null key not allowed"));
//         LRUCache<Integer, String> c = createCacheWithMockedStrategy(mockMap);
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> c.get(null));
//         assertEquals("null key not allowed", ex.getMessage());
//     }

//     @Test
//     void get_propagatesClassCastExceptionWhenStrategyRejectsKeyType() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockMap = mock(Map.class);
//         when(mockMap.get(any())).thenThrow(new ClassCastException("illegal key type"));
//         LRUCache<String, String> c = createCacheWithMockedStrategy(mockMap);
//         ClassCastException ex = assertThrows(ClassCastException.class, () -> c.get(123));
//         assertEquals("illegal key type", ex.getMessage());
//     }

//     @Test
//     void get_propagatesIllegalArgumentExceptionFromStrategy() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.get(any())).thenThrow(new IllegalArgumentException("bad key"));
//         LRUCache<Integer, String> c = createCacheWithMockedStrategy(mockMap);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> c.get(999));
//         assertEquals("bad key", ex.getMessage());
//     }

    @Test
    void get_throwsNullPointerExceptionWhenInternalStrategyIsNull() throws Exception {
        // Build a normal cache then null‑out its strategy field.
        LRUCache<Integer, String> c = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(c, null);
        assertThrows(NullPointerException.class, () -> c.get(1));
    }
}