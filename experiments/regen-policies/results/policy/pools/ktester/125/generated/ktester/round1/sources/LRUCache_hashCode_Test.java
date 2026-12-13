package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_hashCode_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
            // graceful shutdown for threaded strategy
            cache.shutdown();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure any background threads started by the threaded strategy are stopped
        ThreadedLRUCacheStrategy.shutdown();
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void setUp(LRUCache.StrategyType strategy) {
        // capacity of 3 is enough for most scenarios; tests that need a larger capacity
        // will create their own cache instance.
        cache = new LRUCache<>(3, strategy);
    }

    static Stream<LRUCache.StrategyType> strategyStream() {
        return strategies().stream();
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_isNonZero_whenCacheHasEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        int hc = cache.hashCode();
        assertNotEquals(0, hc, "hashCode should not be zero for a non‑empty cache");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_isConsistent_acrossMultipleInvocations(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second, "hashCode must be consistent across calls when cache state is unchanged");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_isEqual_forCachesWithIdenticalContent(LRUCache.StrategyType strategy) {
        // First cache
        LRUCache<Integer, String> c1 = new LRUCache<>(3, strategy);
        c1.put(1, "A");
        c1.put(2, "B");
        c1.put(null, "nullKey");
        // Second cache – same entries, same order of insertion (order does not matter for hashCode of the underlying map)
        LRUCache<Integer, String> c2 = new LRUCache<>(3, strategy);
        c2.put(1, "A");
        c2.put(2, "B");
        c2.put(null, "nullKey");
        assertEquals(c1.hashCode(), c2.hashCode(), "Two caches containing identical mappings should produce identical hashCodes");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_differs_forCachesWithDifferentContent(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> c1 = new LRUCache<>(3, strategy);
        c1.put(1, "A");
        c1.put(2, "B");
        LRUCache<Integer, String> c2 = new LRUCache<>(3, strategy);
        c2.put(1, "A");
        // value differs
        c2.put(2, "DIFFERENT");
        // It is *possible* (though extremely unlikely) for two different maps to have the same hashCode.
        // The test asserts inequality to catch the common case while still being safe.
        assertNotEquals(c1.hashCode(), c2.hashCode(), "Caches with different mappings should usually have different hashCodes");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_reflectsUnderlyingStrategyHashCode(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(5, "five");
        cache.put(6, "six");
        // The LRUCache implementation simply delegates to its internal strategy's hashCode.
        // We can verify that by comparing with the strategy's hashCode via reflection on the public API.
        // Since the strategy field is private, we rely on the contract: hashCode of LRUCache == hashCode of its Map view.
        // The Map view is the cache itself, so we compare with a freshly created map containing the same entries.
        Map<Integer, String> expectedMap = new java.util.LinkedHashMap<>();
        expectedMap.put(5, "five");
        expectedMap.put(6, "six");
        assertEquals(expectedMap.hashCode(), cache.hashCode(), "LRUCache.hashCode() should delegate to the underlying strategy's hashCode");
    }

    /**
     * Empty cache should return the hash code of an empty underlying map (0 for HashMap).
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_emptyCache_returnsEmptyMapHashCode(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // No entries added – cache is empty
        assertEquals(0, cache.hashCode(), "Empty cache should have hashCode 0 (same as an empty HashMap)");
    }

    /**
     * Cache populated with a few entries must produce the same hashCode as a plain
     * {@link java.util.HashMap} containing the same mappings.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_populatedCache_delegatesToUnderlyingMap(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Map<Integer, String> reference = new HashMap<>();
        reference.put(1, "one");
        reference.put(2, "two");
        reference.put(3, "three");
        assertEquals(reference.hashCode(), cache.hashCode(), "hashCode should match that of a regular HashMap with identical entries");
    }

    /**
     * Verify that a custom strategy map with a bespoke {@code hashCode()}
     * implementation is correctly delegated to.
     */
    @Test
    void hashCode_customStrategy_returnsCustomHash() throws Exception {
        // Create a mock Map that pretends to be the strategy
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStrategy = mock(Map.class);
        when(mockStrategy.hashCode()).thenReturn(12345);
        // Minimal behaviour for put/get to keep the cache functional
        when(mockStrategy.put(any(), any())).thenAnswer(invocation -> null);
        when(mockStrategy.get(any())).thenReturn(null);
        when(mockStrategy.isEmpty()).thenReturn(true);
        when(mockStrategy.size()).thenReturn(0);
        when(mockStrategy.entrySet()).thenReturn(Collections.emptySet());
        // Construct a cache with the normal constructor, then replace its private 'strategy' field.
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockStrategy);
        // The hashCode should be whatever the mock returns.
        assertEquals(12345, cache.hashCode(), "LRUCache should return the hashCode provided by the custom strategy map");
        verify(mockStrategy, times(1)).hashCode();
    }

    /**
     * When the underlying strategy's {@code hashCode()} throws, the exception must
     * propagate out of {@code LRUCache.hashCode()}.
     */
    @Test
    void hashCode_customStrategy_throwsException_propagates() throws Exception {
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockStrategy = mock(Map.class);
        when(mockStrategy.hashCode()).thenThrow(new RuntimeException("boom"));
        when(mockStrategy.put(any(), any())).thenAnswer(invocation -> null);
        when(mockStrategy.isEmpty()).thenReturn(true);
        when(mockStrategy.entrySet()).thenReturn(Collections.emptySet());
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockStrategy);
        RuntimeException ex = assertThrows(RuntimeException.class, cache::hashCode, "Exception from the strategy's hashCode should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    /**
     * After mutating the cache (put operations), the hashCode must reflect the
     * current state of the underlying map.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_reflectsMutation_afterPuts(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(100, "hundred");
        cache.put(200, "two hundred");
        // Build a reference map with the same entries
        Map<Integer, String> reference = new HashMap<>();
        reference.put(100, "hundred");
        reference.put(200, "two hundred");
        assertEquals(reference.hashCode(), cache.hashCode(), "hashCode after puts should match the underlying map's hashCode");
    }

    /**
     * Removing an entry (including a null key) must update the delegated hashCode.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_reflectsRemoval_ofNullKey(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(null, "nullKey");
        cache.put(1, "one");
        // remove the null key
        cache.remove(null);
        Map<Integer, String> reference = new HashMap<>();
        reference.put(1, "one");
        assertEquals(reference.hashCode(), cache.hashCode(), "hashCode after removal of a null key should equal the hashCode of the remaining entries");
    }

    /**
     * Verify handling of null keys and null values – the underlying {@link HashMap}
     * permits both, and its hashCode incorporates them.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_nullKeyAndValue_handledCorrectly(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(null, "nullKey");
        cache.put(42, null);
        Map<Integer, String> reference = new HashMap<>();
        reference.put(null, "nullKey");
        reference.put(42, null);
        assertEquals(reference.hashCode(), cache.hashCode(), "hashCode must correctly account for null keys and null values");
    }

    /**
     * Stress test with a large number of entries (10,000).  The hashCode should still
     * be the same as that of a regular map with the same content.
     */
    @Test
    void hashCode_largeMap_matchesReferenceHash() {
        // Use a local cache with Integer values to avoid generic mismatch with the
        // class‑level cache field (which is typed to String values).
        LRUCache<Integer, Integer> localCache = new LRUCache<>(20000, LRUCache.StrategyType.LOCKING);
        Map<Integer, Integer> reference = new HashMap<>(10000);
        for (int i = 0; i < 10_000; i++) {
            localCache.put(i, i);
            reference.put(i, i);
        }
        assertEquals(reference.hashCode(), localCache.hashCode(), "hashCode of a large LRUCache should equal the hashCode of a regular map with the same entries");
    }

    /**
     * Verify delegation when the strategy is the threaded implementation.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_threadSafeStrategy_delegatesCorrectly(LRUCache.StrategyType strategy) {
        // Only run the body for the threaded strategy; the locking case is already covered elsewhere
        if (strategy != LRUCache.StrategyType.THREADED) {
            return;
        }
        setUp(strategy);
        cache.put(7, "seven");
        cache.put(8, "eight");
        Map<Integer, String> reference = new LinkedHashMap<>();
        reference.put(7, "seven");
        reference.put(8, "eight");
        assertEquals(reference.hashCode(), cache.hashCode(), "Threaded strategy should delegate hashCode to its internal map");
    }

    /**
     * Verify delegation when the strategy is the locking implementation.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_lockingStrategy_delegatesCorrectly(LRUCache.StrategyType strategy) {
        // Only run the body for the locking strategy
        if (strategy != LRUCache.StrategyType.LOCKING) {
            return;
        }
        setUp(strategy);
        cache.put(9, "nine");
        cache.put(10, "ten");
        Map<Integer, String> reference = new LinkedHashMap<>();
        reference.put(9, "nine");
        reference.put(10, "ten");
        assertEquals(reference.hashCode(), cache.hashCode(), "Locking strategy should delegate hashCode to its internal map");
    }
}
