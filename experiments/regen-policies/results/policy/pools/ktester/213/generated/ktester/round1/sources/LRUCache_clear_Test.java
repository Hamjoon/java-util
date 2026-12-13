package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_clear_Test {

    /**
     * -----------------------------------------------------------------
     *  Parameter source – both supported strategies.
     *  ----------------------------------------------------------------- **
     */
    static Stream<LRUCache.StrategyType> strategies() {
        return Stream.of(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * -----------------------------------------------------------------
     *  Test that clear() removes all entries and resets the size.
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_RemovesAllEntries(LRUCache.StrategyType strategy) {
        // given – a cache with a few entries
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three items");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty");
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
        assertEquals("C", cache.get(3));
        // when – clear is invoked
        cache.clear();
        // then – cache is empty and behaves as a fresh instance
        assertEquals(0, cache.size(), "Cache size must be zero after clear()");
        assertTrue(cache.isEmpty(), "Cache must report empty after clear()");
        assertNull(cache.get(1), "Getting any former key must return null after clear()");
        assertNull(cache.get(2));
        assertNull(cache.get(3));
        assertFalse(cache.containsKey(1), "containsKey must be false after clear()");
        assertFalse(cache.containsValue("A"), "containsValue must be false after clear()");
    }

    /**
     * -----------------------------------------------------------------
     *  Test that the cache can be reused after a clear().
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_AllowsSubsequentPutAndGet(LRUCache.StrategyType strategy) {
        // given – an empty cache
        LRUCache<Integer, String> cache = new LRUCache<>(2, strategy);
        assertTrue(cache.isEmpty());
        // when – we put a value, clear, then put another value
        cache.put(10, "first");
        assertEquals("first", cache.get(10));
        cache.clear();
        cache.put(20, "second");
        // then – only the second entry is present
        assertEquals(1, cache.size());
        assertNull(cache.get(10), "Entry added before clear must not be present");
        assertEquals("second", cache.get(20));
    }

    /**
     * -----------------------------------------------------------------
     *  Helper: replace the private {@code strategy} field with a mock.
     *  ----------------------------------------------------------------- **
     */
    @SuppressWarnings("unchecked")
    private <K, V> LRUCache<K, V> createCacheWithMockStrategy(int capacity, LRUCache.StrategyType type, Map<K, V> mockStrategy) {
        LRUCache<K, V> cache = new LRUCache<>(capacity, type);
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, mockStrategy);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return cache;
    }

    /**
     * -----------------------------------------------------------------
     *  1. clear on non‑empty cache – verify state and interaction count.
     *  ----------------------------------------------------------------- **
     */
//     @Test
//     void clear_NonEmptyCache_InvokesStrategyOnce() {
//         // mock strategy
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.size()).thenReturn(3);
//         when(mockStrategy.isEmpty()).thenReturn(false);
//         // after clear, get returns null
//         when(mockStrategy.get(any())).thenReturn(null);
//         LRUCache<Integer, String> cache = createCacheWithMockStrategy(3, LRUCache.StrategyType.LOCKING, mockStrategy);
//         // populate via put (which delegates to the mock)
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         // pre‑conditions
//         assertEquals(3, cache.size());
//         assertFalse(cache.isEmpty());
//         // act
//         cache.clear();
//         // assert state
//         assertEquals(0, cache.size());
//         assertTrue(cache.isEmpty());
//         assertNull(cache.get(1));
//         assertNull(cache.get(2));
//         assertNull(cache.get(3));
//         // verify interaction – clear() called exactly once
//         verify(mockStrategy, times(1)).clear();
//     }

    /**
     * -----------------------------------------------------------------
     *  2. clear on already empty cache – strategy.clear() still called.
     *  ----------------------------------------------------------------- **
     */
//     @Test
//     void clear_EmptyCache_InvokesStrategyOnce() {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         LRUCache<Integer, String> cache = createCacheWithMockStrategy(5, LRUCache.StrategyType.THREADED, mockStrategy);
//         assertTrue(cache.isEmpty());
//         assertEquals(0, cache.size());
//         cache.clear();
//         assertTrue(cache.isEmpty());
//         assertEquals(0, cache.size());
//         verify(mockStrategy, times(1)).clear();
//     }

    /**
     * -----------------------------------------------------------------
     *  3. clear after capacity limit reached – ensure full wipe.
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_AfterCapacityLimitReached(LRUCache.StrategyType type) {
        LRUCache<Integer, String> cache = new LRUCache<>(2, type);
        cache.put(1, "A");
        cache.put(2, "B");
        // exceed capacity to potentially trigger eviction
        cache.put(3, "C");
        // cache may have evicted the least‑recently used entry, but size should be ≤ capacity
        assertTrue(cache.size() <= 2);
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertNull(cache.get(1));
        assertNull(cache.get(2));
        assertNull(cache.get(3));
    }

    /**
     * -----------------------------------------------------------------
     *  4. clear does not affect external map reference used in putAll().
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_DoesNotAffectExternalMapReference(LRUCache.StrategyType type) {
        Map<Integer, String> external = new HashMap<>();
        external.put(10, "X");
        external.put(20, "Y");
        LRUCache<Integer, String> cache = new LRUCache<>(5, type);
        cache.putAll(external);
        // sanity – cache contains the entries
        assertEquals(2, cache.size());
        cache.clear();
        // cache is empty
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        // external map unchanged
        assertEquals(2, external.size());
        assertEquals("X", external.get(10));
        assertEquals("Y", external.get(20));
    }

    /**
     * -----------------------------------------------------------------
     *  5. clear propagates RuntimeException from underlying strategy.
     *  ----------------------------------------------------------------- **
     */
//     @Test
//     void clear_PropagatesRuntimeExceptionFromStrategy() {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         doThrow(new RuntimeException("boom")).when(mockStrategy).clear();
//         LRUCache<Integer, String> cache = createCacheWithMockStrategy(3, LRUCache.StrategyType.LOCKING, mockStrategy);
//         RuntimeException ex = assertThrows(RuntimeException.class, cache::clear);
//         assertEquals("boom", ex.getMessage());
//         verify(mockStrategy, times(1)).clear();
//     }

    /**
     * -----------------------------------------------------------------
     *  6. clear after partial removals.
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_AfterPartialRemovals(LRUCache.StrategyType type) {
        LRUCache<Integer, String> cache = new LRUCache<>(4, type);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        cache.put(4, "D");
        // remove a subset
        cache.remove(2);
        cache.remove(4);
        assertEquals(2, cache.size());
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertNull(cache.get(1));
        assertNull(cache.get(3));
    }

    /**
     * -----------------------------------------------------------------
     *  7. clear after LRU reordering via get().
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_AfterLRUReorderingViaGet(LRUCache.StrategyType type) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, type);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // access to change internal order
        cache.get(2);
        cache.get(1);
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertNull(cache.get(1));
        assertNull(cache.get(2));
        assertNull(cache.get(3));
    }

    /**
     * -----------------------------------------------------------------
     *  8. clear after putAll with empty map.
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_AfterPutAllWithEmptyMap(LRUCache.StrategyType type) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, type);
        cache.putAll(Collections.emptyMap());
        assertTrue(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /**
     * -----------------------------------------------------------------
     *  9. clear does not affect reported capacity.
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_DoesNotAffectCapacity(LRUCache.StrategyType type) {
        int capacity = 7;
        LRUCache<Integer, String> cache = new LRUCache<>(capacity, type);
        cache.put(1, "A");
        cache.put(2, "B");
        assertEquals(capacity, cache.getCapacity());
        cache.clear();
        assertEquals(capacity, cache.getCapacity(), "Capacity must stay the same after clear()");
    }

    /**
     * -----------------------------------------------------------------
     *  10. clear followed by normal operations.
     *  ----------------------------------------------------------------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void clear_FollowedByNormalOperations(LRUCache.StrategyType type) {
        LRUCache<Integer, String> cache = new LRUCache<>(5, type);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.clear();
        // after clear we can put new entries
        cache.put(3, "C");
        cache.put(4, "D");
        assertEquals(2, cache.size());
        assertNull(cache.get(1));
        assertNull(cache.get(2));
        assertEquals("C", cache.get(3));
        assertEquals("D", cache.get(4));
    }

    /**
     * -----------------------------------------------------------------
     *  11. clear when strategy.clear() is a no‑op.
     *  ----------------------------------------------------------------- **
     */
//     @Test
//     void clear_StrategyNoOp() {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         // default mock clear does nothing – no need to stub
//         LRUCache<Integer, String> cache = createCacheWithMockStrategy(3, LRUCache.StrategyType.LOCKING, mockStrategy);
//         cache.put(1, "A");
//         cache.clear();
//         assertTrue(cache.isEmpty());
//         assertEquals(0, cache.size());
//         verify(mockStrategy, times(1)).clear();
//     }

    /**
     * -----------------------------------------------------------------
     *  12. clear with null strategy throws NullPointerException.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void clear_NullStrategy_ThrowsNPE() {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        // force the private field to null via reflection
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, null);
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e);
        }
        assertThrows(NullPointerException.class, cache::clear);
    }

    /**
     * -----------------------------------------------------------------
     *  13. clear when underlying strategy does not support clear
     *      throws UnsupportedOperationException.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void clear_UnmodifiableStrategy_ThrowsUnsupportedOperationException() {
        Map<Integer, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        // inject the unmodifiable map
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, unmodifiable);
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e);
        }
        // clear() should propagate the UnsupportedOperationException from the map
        assertThrows(UnsupportedOperationException.class, cache::clear);
    }

    /**
     * -----------------------------------------------------------------
     *  14. clear when security manager denies operation throws SecurityException.
     *  ----------------------------------------------------------------- **
     */
//     @Test
//     void clear_StrategyThrowsSecurityException() {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         doThrow(new SecurityException("access denied")).when(mockStrategy).clear();
//         LRUCache<Integer, String> cache = createCacheWithMockStrategy(3, LRUCache.StrategyType.THREADED, mockStrategy);
//         SecurityException ex = assertThrows(SecurityException.class, cache::clear);
//         assertEquals("access denied", ex.getMessage());
//         verify(mockStrategy, times(1)).clear();
//     }
}