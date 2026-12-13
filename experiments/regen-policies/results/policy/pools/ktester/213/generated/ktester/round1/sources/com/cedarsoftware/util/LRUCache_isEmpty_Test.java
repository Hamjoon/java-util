package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_isEmpty_Test {

    /* --------------------------------------------------------------------- *
     *  Parameter source – provides both supported strategy types.          *
     * --------------------------------------------------------------------- */
    static Stream<LRUCache.StrategyType> strategies() {
        return Stream.of(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /* --------------------------------------------------------------------- *
     *  Helper: inject a mock Map into the private 'strategy' field.          *
     * --------------------------------------------------------------------- */
    private static void injectStrategy(LRUCache<?, ?> cache, Map<?, ?> strategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, strategy);
    }

    /* --------------------------------------------------------------------- *
     *  Test: a newly created cache must report empty.                        *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testIsEmptyOnNewCache(LRUCache.StrategyType strategy) {
        // GIVEN a cache with capacity 3 using the supplied strategy
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        // THEN it should be empty
        assertTrue(cache.isEmpty(), "Cache should be empty immediately after construction");
    }

    /* --------------------------------------------------------------------- *
     *  Test: after inserting an entry the cache must no longer be empty.   *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testIsEmptyAfterPut(LRUCache.StrategyType strategy) {
        // GIVEN a cache with capacity 3 using the supplied strategy
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        assertTrue(cache.isEmpty(), "Pre‑condition: cache starts empty");
        // WHEN an entry is added
        cache.put(1, "value");
        // THEN the cache should report non‑empty
        assertFalse(cache.isEmpty(), "Cache should not be empty after a put operation");
    }

    /* --------------------------------------------------------------------- *
     *  Test: underlying strategy reports empty (mocked).                     *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyWhenUnderlyingStrategyIsEmpty() throws Exception {
        // GIVEN a cache whose internal strategy map is a mock returning true for isEmpty()
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.isEmpty()).thenReturn(true);
        injectStrategy(cache, mockStrategy);
        // THEN isEmpty() should delegate and return true
        assertTrue(cache.isEmpty(), "isEmpty() must return true when the backing strategy reports empty");
    }

    /* --------------------------------------------------------------------- *
     *  Test: underlying strategy reports non‑empty (mocked).                 *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyWhenUnderlyingStrategyHasEntries() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.isEmpty()).thenReturn(false);
        injectStrategy(cache, mockStrategy);
        assertFalse(cache.isEmpty(), "isEmpty() must return false when the backing strategy reports non‑empty");
    }

    /* --------------------------------------------------------------------- *
     *  Test: after removing the sole entry the cache becomes empty.          *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterRemoveAllEntries() {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        cache.put(42, "answer");
        assertFalse(cache.isEmpty(), "Cache should not be empty after insertion");
        cache.remove(42);
        assertTrue(cache.isEmpty(), "Cache should be empty after removing the only entry");
    }

    /* --------------------------------------------------------------------- *
     *  Test: clear() empties the cache.                                      *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterClear() {
        LRUCache<Integer, String> cache = new LRUCache<>(5, LRUCache.StrategyType.THREADED);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c");
        assertFalse(cache.isEmpty(), "Cache should not be empty before clear()");
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
    }

    /* --------------------------------------------------------------------- *
     *  Test: ThreadedLRUCacheStrategy backing – empty vs non‑empty.         *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testIsEmptyWithThreadedStrategy(LRUCache.StrategyType strategy) {
        // Only run the body for the THREADed strategy; the other branch is exercised elsewhere.
        if (strategy != LRUCache.StrategyType.THREADED)
            return;
        LRUCache<Integer, String> cache = new LRUCache<>(2, strategy);
        // empty case
        assertTrue(cache.isEmpty(), "Threaded strategy cache should be empty initially");
        // non‑empty case
        cache.put(10, "ten");
        assertFalse(cache.isEmpty(), "Threaded strategy cache should report non‑empty after a put");
    }

    /* --------------------------------------------------------------------- *
     *  Test: LockingLRUCacheStrategy backing – empty vs non‑empty.           *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("strategies")
    void testIsEmptyWithLockingStrategy(LRUCache.StrategyType strategy) {
        if (strategy != LRUCache.StrategyType.LOCKING)
            return;
        LRUCache<Integer, String> cache = new LRUCache<>(2, strategy);
        assertTrue(cache.isEmpty(), "Locking strategy cache should be empty initially");
        cache.put(5, "five");
        assertFalse(cache.isEmpty(), "Locking strategy cache should report non‑empty after a put");
    }

    /* --------------------------------------------------------------------- *
     *  Test: sequential put and remove results in empty cache.             *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterSequentialPutAndRemove() {
        LRUCache<Integer, String> cache = new LRUCache<>(4, LRUCache.StrategyType.LOCKING);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.remove(1);
        cache.remove(2);
        assertTrue(cache.isEmpty(), "Cache should be empty after removing all inserted entries");
    }

    /* --------------------------------------------------------------------- *
     *  Test: putting a null value still makes the cache non‑empty.          *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterPutNullValue() {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        // null values are allowed
        cache.put(99, null);
        assertFalse(cache.isEmpty(), "Cache must be non‑empty when a key with a null value is present");
    }

    /* --------------------------------------------------------------------- *
     *  Test: internal strategy field set to null should throw NPE.         *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyWhenStrategyIsNull() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        // Force the private 'strategy' field to null via reflection
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, null);
        assertThrows(NullPointerException.class, cache::isEmpty, "Calling isEmpty() with a null internal strategy must throw NPE");
    }

    /* --------------------------------------------------------------------- *
     *  Test: underlying strategy throws UnsupportedOperationException.      *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyWhenStrategyThrowsUnsupportedOperationException() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.isEmpty()).thenThrow(new UnsupportedOperationException("not supported"));
        injectStrategy(cache, mockStrategy);
        assertThrows(UnsupportedOperationException.class, cache::isEmpty, "Exception from underlying strategy should propagate unchanged");
    }

    /* --------------------------------------------------------------------- *
     *  Test: underlying strategy throws IllegalStateException.              *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyWhenStrategyThrowsIllegalStateException() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.isEmpty()).thenThrow(new IllegalStateException("corrupted state"));
        injectStrategy(cache, mockStrategy);
        assertThrows(IllegalStateException.class, cache::isEmpty, "IllegalStateException from strategy must be propagated");
    }

    /* --------------------------------------------------------------------- *
     *  Test: underlying strategy throws a generic RuntimeException.         *
     * --------------------------------------------------------------------- */
    @Test
    void testIsEmptyWhenStrategyThrowsRuntimeException() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.isEmpty()).thenThrow(new RuntimeException("generic failure"));
        injectStrategy(cache, mockStrategy);
        assertThrows(RuntimeException.class, cache::isEmpty, "RuntimeException from strategy must be forwarded");
    }
}
