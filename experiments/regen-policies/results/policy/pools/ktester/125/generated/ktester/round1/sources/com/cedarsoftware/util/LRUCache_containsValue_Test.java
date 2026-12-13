package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_containsValue_Test {

    private static final int CAPACITY = 3;

    private LRUCache<Integer, String> cacheLocking;

    private LRUCache<Integer, String> cacheThreaded;

    /* --------------------------------------------------------------------- *
     *  Per‑test lifecycle                                                     *
     * --------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // Create one cache for each strategy – this keeps the tests independent
        // and makes the intent of each assertion explicit.
        cacheLocking = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        cacheThreaded = new LRUCache<>(CAPACITY, LRUCache.StrategyType.THREADED);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the caches – not strictly required but makes the
        // intent clear and guarantees no cross‑test contamination.
        cacheLocking.clear();
        cacheThreaded.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the background thread(s) used by the Threaded strategy are
        // terminated so the JVM can exit cleanly after the test suite.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Helper that injects a mocked {@code Map} into a newly created LRUCache.
     */
    private static <K, V> LRUCache<K, V> createCacheWithMockStrategy(Map<K, V> mockStrategy) {
        LRUCache<K, V> cache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, mockStrategy);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return cache;
    }

    private static Stream<String> valuePresentProvider() {
        return Stream.of("value1", "value2");
    }

    @Test
    void containsValue_returnsTrueWhenValueExists_LockingStrategy() {
        cacheLocking.put(1, "one");
        cacheLocking.put(2, "two");
        cacheLocking.put(3, "three");
        assertTrue(cacheLocking.containsValue("one"));
        assertTrue(cacheLocking.containsValue("two"));
        assertTrue(cacheLocking.containsValue("three"));
    }

    @Test
    void containsValue_returnsTrueWhenValueExists_ThreadedStrategy() {
        cacheThreaded.put(10, "ten");
        cacheThreaded.put(20, "twenty");
        cacheThreaded.put(30, "thirty");
        assertTrue(cacheThreaded.containsValue("ten"));
        assertTrue(cacheThreaded.containsValue("twenty"));
        assertTrue(cacheThreaded.containsValue("thirty"));
    }

    @Test
    void containsValue_returnsFalseWhenValueMissing() {
        cacheLocking.put(1, "alpha");
        cacheLocking.put(2, "beta");
        assertFalse(cacheLocking.containsValue("gamma"));
        assertFalse(cacheThreaded.containsValue("gamma"));
    }

    @Test
    void containsValue_handlesNullValues() {
        cacheLocking.put(1, null);
        cacheLocking.put(2, "notNull");
        cacheThreaded.put(1, null);
        cacheThreaded.put(2, "notNull");
        assertTrue(cacheLocking.containsValue(null));
        assertTrue(cacheThreaded.containsValue(null));
        // Ensure that a non‑null value is still reported correctly.
        assertTrue(cacheLocking.containsValue("notNull"));
        assertTrue(cacheThreaded.containsValue("notNull"));
    }

    @Test
    void containsValue_reflectsEvictionPolicy_LockingStrategy() {
        // Fill cache to capacity.
        cacheLocking.put(1, "A");
        cacheLocking.put(2, "B");
        cacheLocking.put(3, "C");
        // Access key 1 to make it most‑recently used.
        cacheLocking.get(1);
        // Adding a fourth entry forces eviction of the least‑recently used
        // entry (key 2).
        cacheLocking.put(4, "D");
        // Give the strategy a moment to perform eviction (relevant for the
        // threaded strategy; the locking strategy evicts synchronously).
        // The loop mirrors the pattern used in the original test suite.
        long deadline = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < deadline) {
            if (!cacheLocking.containsKey(2))
                break;
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
        }
        assertFalse(cacheLocking.containsValue("B"), "Evicted value should not be present");
        assertTrue(cacheLocking.containsValue("A"));
        assertTrue(cacheLocking.containsValue("D"));
    }

    @Test
    void containsValue_reflectsEvictionPolicy_ThreadedStrategy() {
        cacheThreaded.put(1, "A");
        cacheThreaded.put(2, "B");
        cacheThreaded.put(3, "C");
        // Access key 1 to mark it as recently used.
        cacheThreaded.get(1);
        // Insert a fourth entry – the threaded strategy evicts asynchronously.
        cacheThreaded.put(4, "D");
        // Wait until the eviction thread has removed the LRU entry (key 2).
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline) {
            if (!cacheThreaded.containsKey(2) && cacheThreaded.containsKey(1) && cacheThreaded.containsKey(4)) {
                break;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
            }
        }
        assertFalse(cacheThreaded.containsValue("B"), "Evicted value should not be present");
        assertTrue(cacheThreaded.containsValue("A"));
        assertTrue(cacheThreaded.containsValue("D"));
    }

    /* ---------- testContainsValue_EmptyCache ---------- */
    @Test
    void testContainsValue_EmptyCache_anyObject_returnsFalse() {
        assertFalse(cacheLocking.containsValue("anyObject"));
        assertFalse(cacheThreaded.containsValue("anyObject"));
    }

    @Test
    void testContainsValue_EmptyCache_null_returnsFalse() {
        assertFalse(cacheLocking.containsValue(null));
        assertFalse(cacheThreaded.containsValue(null));
    }

    /* ---------- testContainsValue_ValuePresent ---------- */
    @ParameterizedTest(name = "{index} => value={0}")
    @MethodSource("valuePresentProvider")
    void testContainsValue_ValuePresent(String value) {
        cacheLocking.put(1, "value1");
        cacheLocking.put(2, "value2");
        cacheThreaded.put(1, "value1");
        cacheThreaded.put(2, "value2");
        assertTrue(cacheLocking.containsValue(value));
        assertTrue(cacheThreaded.containsValue(value));
    }

    /* ---------- testContainsValue_ValueAbsent ---------- */
    @Test
    void testContainsValue_ValueAbsent() {
        cacheLocking.put(1, "value1");
        cacheLocking.put(2, "value2");
        cacheThreaded.put(1, "value1");
        cacheThreaded.put(2, "value2");
        assertFalse(cacheLocking.containsValue("missingValue"));
        assertFalse(cacheThreaded.containsValue("missingValue"));
    }

    /* ---------- testContainsValue_NullValueHandling ---------- */
    @Test
    void testContainsValue_NullValuePresent() {
        cacheLocking.put(0, null);
        cacheThreaded.put(0, null);
        assertTrue(cacheLocking.containsValue(null));
        assertTrue(cacheThreaded.containsValue(null));
    }

    @Test
    void testContainsValue_NullValueAbsent() {
        cacheLocking.put(1, "notNull");
        cacheThreaded.put(1, "notNull");
        assertFalse(cacheLocking.containsValue(null));
        assertFalse(cacheThreaded.containsValue(null));
    }

    /* ---------- testContainsValue_AfterRemoval ---------- */
    @Test
    void testContainsValue_AfterRemoval() {
        cacheLocking.put(99, "toBeRemoved");
        cacheThreaded.put(99, "toBeRemoved");
        cacheLocking.remove(99);
        cacheThreaded.remove(99);
        assertFalse(cacheLocking.containsValue("toBeRemoved"));
        assertFalse(cacheThreaded.containsValue("toBeRemoved"));
    }

    /* ---------- testContainsValue_AfterClear ---------- */
    @Test
    void testContainsValue_AfterClear() {
        cacheLocking.put(1, "a");
        cacheLocking.put(2, "b");
        cacheThreaded.put(1, "a");
        cacheThreaded.put(2, "b");
        cacheLocking.clear();
        cacheThreaded.clear();
        assertFalse(cacheLocking.containsValue("anyValue"));
        assertFalse(cacheThreaded.containsValue("anyValue"));
    }

    /* ---------- testContainsValue_DuplicateValues ---------- */
    @Test
    void testContainsValue_DuplicateValues() {
        cacheLocking.put(1, "dupValue");
        cacheLocking.put(2, "dupValue");
        cacheThreaded.put(1, "dupValue");
        cacheThreaded.put(2, "dupValue");
        assertTrue(cacheLocking.containsValue("dupValue"));
        assertTrue(cacheThreaded.containsValue("dupValue"));
    }

    /* ---------- testContainsValue_AfterShutdown ---------- */
    @Test
    void testContainsValue_AfterShutdown_throwsIllegalStateException() {
        // Use a real cache, shut it down and verify the contract.
        cacheLocking.put(1, "x");
        cacheLocking.shutdown();
        assertThrows(IllegalStateException.class, () -> cacheLocking.containsValue("x"), "After shutdown, containsValue should throw IllegalStateException");
    }

    /* ---------- testContainsValue_NullNotAllowedStrategy ---------- */
    @Test
    void testContainsValue_NullNotAllowedStrategy_propagatesNPE() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.containsValue(null)).thenThrow(new NullPointerException("null values not allowed"));
        LRUCache<Integer, String> cache = createCacheWithMockStrategy(mockMap);
        assertThrows(NullPointerException.class, () -> cache.containsValue(null), "NullPointerException from underlying strategy must be propagated");
    }

    /* ---------- testContainsValue_ClassCastValue ---------- */
    @Test
    void testContainsValue_ClassCastValue_propagatesClassCastException() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.containsValue(any())).thenThrow(new ClassCastException("value type mismatch"));
        LRUCache<Integer, String> cache = createCacheWithMockStrategy(mockMap);
        assertThrows(ClassCastException.class, () -> cache.containsValue(12345), "ClassCastException from underlying strategy must be propagated");
    }
}
