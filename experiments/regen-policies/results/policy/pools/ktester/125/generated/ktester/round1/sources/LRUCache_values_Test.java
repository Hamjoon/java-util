package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class LRUCache_values_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread pool used by the threaded strategy.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide both strategy types for parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper to create a cache with the given strategy.
     */
    void setUp(LRUCache.StrategyType strategy) {
        // capacity 3 is enough for the tests below
        cache = new LRUCache<>(3, strategy);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void valuesReflectInsertedEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Collection<String> values = cache.values();
        // The collection must contain exactly the inserted values (order is not guaranteed)
        assertEquals(3, values.size(), "values() should contain three elements");
        assertTrue(values.containsAll(Arrays.asList("A", "B", "C")), "values() should contain all inserted values");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void valuesUpdateAfterEviction(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // Fill cache to capacity
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access 1 to make it recently used, then insert 4 to trigger eviction
        cache.get(1);
        cache.put(4, "D");
        // Wait a little for the threaded strategy to perform cleanup (if needed)
        if (strategy == LRUCache.StrategyType.THREADED) {
            try {
                // generous but short
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
        Collection<String> values = cache.values();
        // Key 2 should have been evicted (LRU)
        assertFalse(cache.containsKey(2), "Key 2 should be evicted");
        assertTrue(cache.containsKey(1), "Key 1 should still be present");
        assertTrue(cache.containsKey(4), "Key 4 should be present");
        // The values collection must reflect the current state
        assertEquals(3, values.size(), "After eviction there should be three entries");
        assertTrue(values.containsAll(Arrays.asList("A", "C", "D")), "Values collection should contain the remaining values");
        assertFalse(values.contains("B"), "Evicted value 'B' must not be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void valuesViewIsLiveAndSupportsRemoval(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Collection<String> values = cache.values();
        // Remove an element via the collection view
        boolean removed = values.remove("B");
        assertTrue(removed, "Removing via values() should succeed");
        // The underlying map must reflect the removal
        assertEquals(2, cache.size(), "Cache size should shrink after removal via values()");
        assertFalse(cache.containsKey(2), "Key 2 should be gone after removal via values()");
        assertFalse(cache.containsValue("B"), "Value 'B' should be gone after removal via values()");
        // The collection view should also be updated
        assertEquals(2, values.size(), "Values collection size should shrink accordingly");
        assertFalse(values.contains("B"), "Values collection must no longer contain 'B'");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void valuesHandlesNullValues(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, null);
        cache.put(2, "X");
        Collection<String> values = cache.values();
        assertEquals(2, values.size(), "Cache should have two entries");
        assertTrue(values.contains(null), "Values collection must contain null");
        assertTrue(values.contains("X"), "Values collection must contain 'X'");
    }

    /**
     * The internal {@code strategy} map is deliberately set to {@code null}
     * (simulating a broken construction via reflection).  The {@code values()}
     * implementation dereferences the field without a null‑check, therefore a
     * {@link NullPointerException} must be thrown.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testValues_NullStrategy_ThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        // Force the private 'strategy' field to null via reflection
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, null);
        // Expect NPE when calling values()
        assertThrows(NullPointerException.class, cache::values, "Calling values() with a null internal strategy should throw NullPointerException");
    }

    /**
     * Verify that an exception thrown by the underlying strategy map's
     * {@code values()} method is propagated unchanged by {@code LRUCache.values()}.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testValues_StrategyValuesThrows_PropagatesException(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        // Create a mock Map that throws UnsupportedOperationException on values()
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.values()).thenThrow(new UnsupportedOperationException("mocked"));
        // Replace the private 'strategy' field with the mock
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockMap);
        // The same exception type should be observed
        assertThrows(UnsupportedOperationException.class, cache::values, "LRUCache.values() must propagate exceptions from the underlying strategy map");
    }
}
