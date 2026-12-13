package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_isEmpty_Test {

    private LRUCache<Integer, String> lruCache;

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared and eligible for GC after each test.
        if (lruCache != null) {
            lruCache.clear();
            lruCache.shutdown();
            lruCache = null;
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread‑pooled strategy used by the threaded implementation.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide both supported strategy types for the parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper to create a cache with a given strategy.
     */
    private void setUp(LRUCache.StrategyType strategy) {
        // capacity 3 is enough for the simple isEmpty scenarios
        lruCache = new LRUCache<>(3, strategy);
    }

    /**
     * Utility to replace the private {@code strategy} field via reflection.
     */
    private void setStrategyMap(Map<Integer, String> map) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(lruCache, map);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_onNewCache_returnsTrue(LRUCache.StrategyType strategy) {
        setUp(strategy);
        assertTrue(lruCache.isEmpty(), "A newly created cache should be empty");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_afterPut_returnsFalse(LRUCache.StrategyType strategy) {
        setUp(strategy);
        lruCache.put(1, "value");
        assertFalse(lruCache.isEmpty(), "Cache should not be empty after a put operation");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_afterClear_returnsTrue(LRUCache.StrategyType strategy) {
        setUp(strategy);
        lruCache.put(1, "value");
        lruCache.put(2, "another");
        assertFalse(lruCache.isEmpty(), "Cache should not be empty before clear");
        lruCache.clear();
        assertTrue(lruCache.isEmpty(), "Cache should be empty after clear");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_withNullKeyAndValue_returnsFalseWhenEntryExists(LRUCache.StrategyType strategy) {
        setUp(strategy);
        lruCache.put(null, null);
        assertFalse(lruCache.isEmpty(), "Cache containing a null key/value pair should not be empty");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_afterPartialRemove_returnsFalse(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        lruCache.put(1, "one");
        lruCache.put(2, "two");
        assertFalse(lruCache.isEmpty(), "Cache should contain two entries");
        lruCache.remove(1);
        assertFalse(lruCache.isEmpty(), "Cache should still contain one entry after removing one");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_afterRemovingAll_returnsTrue(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        lruCache.put(1, "one");
        lruCache.put(2, "two");
        lruCache.remove(1);
        lruCache.remove(2);
        assertTrue(lruCache.isEmpty(), "Cache should be empty after removing all entries");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_putAllWithEmptyMap_returnsTrue(LRUCache.StrategyType strategy) {
        setUp(strategy);
        Map<Integer, String> empty = Collections.emptyMap();
        lruCache.putAll(empty);
        assertTrue(lruCache.isEmpty(), "putAll(empty) should leave cache empty");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_putAllWithEntries_returnsFalse(LRUCache.StrategyType strategy) {
        setUp(strategy);
        Map<Integer, String> data = new HashMap<>();
        data.put(1, "one");
        data.put(2, "two");
        lruCache.putAll(data);
        assertFalse(lruCache.isEmpty(), "putAll(non‑empty) should make cache non‑empty");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_whenStrategyIsNull_throwsNullPointerException(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        // Force the internal strategy map to null via reflection.
        setStrategyMap(null);
        assertThrows(NullPointerException.class, () -> lruCache.isEmpty(), "Calling isEmpty() with a null internal strategy should throw NPE");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_whenStrategyDoesNotSupportIsEmpty_throwsUnsupportedOperationException(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        // Create a mock map that throws UOE on isEmpty().
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("isEmpty not supported"));
        setStrategyMap(mockMap);
        assertThrows(UnsupportedOperationException.class, () -> lruCache.isEmpty(), "UnsupportedOperationException from strategy should propagate");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_whenStrategyThrowsRuntimeException_propagatesException(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.isEmpty()).thenThrow(new RuntimeException("boom"));
        setStrategyMap(mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> lruCache.isEmpty(), "RuntimeException from strategy should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void isEmpty_afterShutdown_throwsIllegalStateException(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // Invalidate the cache
        lruCache.shutdown();
        assertThrows(IllegalStateException.class, () -> lruCache.isEmpty(), "Calling isEmpty() after shutdown should throw IllegalStateException");
    }
}
