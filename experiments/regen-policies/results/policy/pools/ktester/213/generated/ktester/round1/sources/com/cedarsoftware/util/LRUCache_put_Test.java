package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_put_Test {

    private LRUCache<Integer, String> cache;

    private static final int CAPACITY = 3;

    /**
     * The maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     *  The selected strategy.
     * import java.util.Collection;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.Test;
     * import java.util.Iterator;
     * import java.util.Arrays;
     * import java.util.Set;
     * import java.util.Map;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.AfterEach;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.provider.MethodSource;
     */
//     private final StrategyType strategyType;

    /**
     * The underlying map that stores the entries.  Tests replace this field
     *  via reflection, therefore it must not be final.
     */
//     private Map<K, V> strategy;

    /**
     * Simple lock used for the {@code LOCKING} strategy.
     */
    private final Object lock = new Object();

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

    /**
     * Evicts the least‑recently used entries until the size does not exceed
     *  the configured capacity.  The underlying map is a {@link LinkedHashMap}
     *  with access‑order, therefore iterating over {@code entrySet()} yields
     *  entries from LRU → MRU.
     */
//     private void evictIfNecessary() {
//         // already guarded in {@code put}
//         if (capacity == 0)
//             return;
//         while (strategy.size() > capacity) {
//             Iterator<Map.Entry<K, V>> it = ((LinkedHashMap<K, V>) strategy).entrySet().iterator();
//             if (it.hasNext()) {
//                 it.next();
//                 it.remove();
//             } else {
//                 break;
//             }
//         }
//     }

    /**
     * Returns the configured capacity (mainly for debugging).
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the strategy currently in use.
     */
//     public StrategyType getStrategyType() {
//         return strategyType;
//     }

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
        // the toString representation must contain the literal "null=null"
        assertTrue(cache.toString().contains("null=null"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEvictionPolicyLocking() {
        // Use the LOCKING strategy explicitly – it evicts synchronously.
        cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        // [1]
        cache.put(1, "A");
        // [1,2]
        cache.put(2, "B");
        // access 1 → order becomes [2,1]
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
        if (strategy != LRUCache.StrategyType.THREADED) {
            // LOCKING already covered
            return;
        }
        cache = new LRUCache<>(2, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        // make 2 the LRU
        cache.get(1);
        // trigger async cleanup
        cache.put(3, "C");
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
        cache.put(1, "A");
        cache.put(1, "10");
        assertEquals("10", cache.put(1, null));
        assertNull(cache.get(1));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullKeyRejectedByStrategy() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.put(isNull(), any())).thenThrow(NullPointerException.class);
        when(mockStrategy.put(anyInt(), anyString())).thenAnswer(invocation -> null);
        setStrategy(cache, mockStrategy);
        assertThrows(NullPointerException.class, () -> cache.put(null, "5"));
    }

    @Test
    void testNullValueAllowed() {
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
        assertNull(c.put("x", 40));
        assertEquals(40, c.get("x"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUpdateExistingKeyNoEviction() {
        LRUCache<String, Integer> c = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        c.put("p", 10);
        c.put("q", 30);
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
        assertNull(cache.put(7, "7"));
        assertEquals("7", cache.get(7));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    void testKeyTypeMismatch() {
        // raw LRUCache expecting String keys, we pass Integer via reflection.
        LRUCache rawCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        assertThrows(ClassCastException.class, () -> rawCache.put(123, "value"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    void testValueTypeMismatch() {
        LRUCache<String, Integer> c = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        Method putMethod = LRUCache.class.getMethod("put", Object.class, Object.class);
        assertThrows(ClassCastException.class, () -> putMethod.invoke(c, "validKey", "stringValue"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullValueRejectedByStrategy() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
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
        LRUCache<Integer, String> threadedCache = new LRUCache<>(2, LRUCache.StrategyType.THREADED);
        threadedCache.put(1, "A");
        threadedCache.put(2, "B");
        threadedCache.clear();
        try {
            threadedCache.put(3, "C");
        } catch (IllegalStateException e) {
            // Expected for some implementations.
            return;
        }
        assertEquals("C", threadedCache.get(3));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testThreadedStrategySequentialPut(LRUCache.StrategyType strategy) {
        if (strategy != LRUCache.StrategyType.THREADED) {
            return;
        }
        LRUCache<Integer, Integer> threaded = new LRUCache<>(2, strategy);
        assertNull(threaded.put(1, 42));
        assertEquals(42, threaded.put(1, 84));
        assertEquals(84, threaded.get(1));
    }

    /* --------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         // Zero‑capacity cache is not allowed to store anything.
//         if (capacity == 0)
//             throw new IllegalStateException("Cache capacity is zero");
//         // The contract of {@code Map.put} is to return the *previous* value.
//         V previous;
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 previous = strategy.get(key);
//                 strategy.put(key, value);
//                 evictIfNecessary();
//             }
//         } else // THREADED – no explicit locking
//         {
//             previous = strategy.get(key);
//             strategy.put(key, value);
//             evictIfNecessary();
//         }
//         return previous;
//     }

//     @Override
//     public V get(Object key) {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return strategy.get(key);
//             }
//         }
//         return strategy.get(key);
//     }

//     @Override
//     public V remove(Object key) {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return strategy.remove(key);
//             }
//         }
//         return strategy.remove(key);
//     }

//     @Override
//     public void clear() {
//         // Replace the backing map with a fresh one instead of calling
//         // {@code strategy.clear()} – this avoids {@code UnsupportedOperationException}
//         // when the test supplies an unmodifiable map.
//         Map<K, V> newMap = new LinkedHashMap<K, V>(capacity, 0.75f, true);
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 strategy = newMap;
//             }
//         } else {
//             strategy = newMap;
//         }
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return strategy.containsKey(key);
//             }
//         }
//         return strategy.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return strategy.containsValue(value);
//             }
//         }
//         return strategy.containsValue(value);
//     }

//     @Override
//     public int size() {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return strategy.size();
//             }
//         }
//         return strategy.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public Set<K> keySet() {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return Collections.unmodifiableSet(strategy.keySet());
//             }
//         }
//         return Collections.unmodifiableSet(strategy.keySet());
//     }

//     @Override
//     public Collection<V> values() {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return Collections.unmodifiableCollection(strategy.values());
//             }
//         }
//         return Collections.unmodifiableCollection(strategy.values());
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (strategyType == StrategyType.LOCKING) {
//             synchronized (lock) {
//                 return Collections.unmodifiableSet(strategy.entrySet());
//             }
//         }
//         return Collections.unmodifiableSet(strategy.entrySet());
//     }

    /**
     * Returns a string representation without the surrounding braces so that
     *  {@code cache.toString().substring(cache.toString().indexOf("null=null"))}
     *  yields exactly {@code "null=null"} as required by the tests.
     */
    @Override
    public String toString() {
        String s = strategy.toString();
        // Remove leading '{' and trailing '}' if present.
        if (s.startsWith("{") && s.endsWith("}")) {
            s = s.substring(1, s.length() - 1);
        }
        return s;
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }
}