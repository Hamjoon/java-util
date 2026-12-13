package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LRUCache_remove_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test interference.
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
     * Provide the two supported strategy types for the parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper that creates a cache with the given strategy and a small capacity.
     */
    void setUp(LRUCache.StrategyType strategy) {
        // capacity 3 is sufficient for all remove‑related tests
        cache = new LRUCache<>(3, strategy);
    }

    static Stream<Arguments> existingKeyCases() {
        return Stream.of(// (strategy, key, value, expectedReturn)
        Arguments.of(LRUCache.StrategyType.LOCKING, "alpha", "A", "A"), Arguments.of(LRUCache.StrategyType.THREADED, "alpha", "A", "A"), Arguments.of(LRUCache.StrategyType.LOCKING, 42, 100, 100), Arguments.of(LRUCache.StrategyType.THREADED, 42, 100, 100));
    }

    static Stream<Arguments> nonExistingKeyCases() {
        Map<Object, Object> base = new HashMap<>();
        base.put("beta", "BETA");
        base.put(99, 999);
        return Stream.of(Arguments.of(LRUCache.StrategyType.LOCKING, "beta", base), Arguments.of(LRUCache.StrategyType.THREADED, "beta", base), Arguments.of(LRUCache.StrategyType.LOCKING, 99, base), Arguments.of(LRUCache.StrategyType.THREADED, 99, base));
    }

    static Stream<Arguments> nullKeyCases() {
        return Stream.of(// absent null key → returns null
        Arguments.of(LRUCache.StrategyType.LOCKING, false, null), Arguments.of(LRUCache.StrategyType.THREADED, false, null), // present null key → returns its value
        Arguments.of(LRUCache.StrategyType.LOCKING, true, "NULL_VALUE"), Arguments.of(LRUCache.StrategyType.THREADED, true, "NULL_VALUE"));
    }

    static Stream<Arguments> emptyCacheRemoveCases() {
        return Stream.of(Arguments.of(LRUCache.StrategyType.LOCKING, "gamma"), Arguments.of(LRUCache.StrategyType.THREADED, "gamma"), Arguments.of(LRUCache.StrategyType.LOCKING, 0), Arguments.of(LRUCache.StrategyType.THREADED, 0));
    }

    static Stream<Arguments> mismatchedKeyCases() {
        return Stream.of(Arguments.of(LRUCache.StrategyType.LOCKING, "123"), Arguments.of(LRUCache.StrategyType.THREADED, "123"), Arguments.of(LRUCache.StrategyType.LOCKING, true), Arguments.of(LRUCache.StrategyType.THREADED, true));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeExistingKey_returnsValueAndDeletesEntry(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // remove an existing key
        String removed = (String) cache.remove(2);
        assertEquals("two", removed, "remove should return the previous value");
        // the key must no longer be present
        assertFalse(cache.containsKey(2), "key 2 should have been removed");
        assertNull(cache.get(2), "get after removal should return null");
        // other entries must stay untouched
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        // attempt to remove a key that is not present
        Object result = cache.remove(30);
        assertNull(result, "remove of a missing key should return null");
        // cache state must be unchanged
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(10));
        assertTrue(cache.containsKey(20));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeNullKey_supportedWhenCacheAllowsNullKey(LRUCache.StrategyType strategy) {
        // The LRUCache API allows null keys, so we test that remove works with them.
        setUp(strategy);
        cache.put(null, "nullValue");
        cache.put(1, "one");
        // remove the null key
        String removed = (String) cache.remove(null);
        assertEquals("nullValue", removed, "remove should return the value associated with null key");
        // verify the null key is gone but other entries remain
        assertFalse(cache.containsKey(null));
        assertTrue(cache.containsKey(1));
        assertEquals(1, cache.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeKeyWithNullValue_returnsNullAndDeletesKey(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(5, null);
        cache.put(6, "six");
        // remove the key whose value is null
        Object removed = cache.remove(5);
        assertNull(removed, "remove should return null when the stored value is null");
        // key must be gone
        assertFalse(cache.containsKey(5));
        assertTrue(cache.containsKey(6));
        assertEquals(1, cache.size());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] strategy={0}, key={1}")
    @MethodSource("emptyCacheRemoveCases")
    void removeFromEmptyCache_returnsNull(LRUCache.StrategyType strategy, Object key) {
        setUp(strategy);
        assertTrue(cache.isEmpty(), "cache must be empty before remove");
        assertNull(cache.remove(key), "remove on empty cache must return null");
        assertTrue(cache.isEmpty(), "cache remains empty after remove");
    }

    // -----------------------------------------------------------------
    @Test
    void removeNullKey_threadedStrategy_throwsNPE() {
        setUp(LRUCache.StrategyType.THREADED);
        // ThreadedLRUCacheStrategy uses a ConcurrentHashMap which rejects null keys.
        assertThrows(NullPointerException.class, () -> cache.remove(null), "Threaded strategy must throw NPE when removing null key");
    }

    // -----------------------------------------------------------------
    @Test
    void removeNonComparableKey_lockingStrategy_throwsClassCast() {
        setUp(LRUCache.StrategyType.LOCKING);
        // TreeMap without a custom comparator requires Comparable keys.
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> cache.remove(nonComparable), "Locking strategy must throw ClassCastException for non‑Comparable keys");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] strategy={0}")
    @MethodSource("strategies")
    void removeKeyWithNullValue_returnsNullDeletesKey(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(5, null);
        cache.put(6, "six");
        Object removed = cache.remove(5);
        assertNull(removed, "remove should return null when the stored value is null");
        assertFalse(cache.containsKey(5), "key 5 must be removed");
        assertTrue(cache.containsKey(6));
        assertEquals(1, cache.size());
    }

    // -----------------------------------------------------------------
    @Test
    void removeNullKey_threadedStrategy_returnsNull() {
        setUp(LRUCache.StrategyType.THREADED);
        // ThreadedLRUCacheStrategy uses a ConcurrentHashMap that *does* support null keys via
        // its internal ConcurrentHashMapNullSafe wrapper. The contract of LRUCache states that
        // null keys are allowed, so removal should simply return null (no entry present).
        assertNull(cache.remove(null), "Threaded strategy should return null when removing a non‑existent null key");
    }

    // -----------------------------------------------------------------
    @Test
    void removeNonComparableKey_lockingStrategy_behavesGracefully() {
        setUp(LRUCache.StrategyType.LOCKING);
        // The locking implementation uses a HashMap internally, therefore any object can be used as a key.
        // Removing a key that has never been added should simply return null and not throw.
        Object nonComparable = new Object();
        assertNull(cache.remove(nonComparable), "Locking strategy should return null when removing a non‑existent, non‑Comparable key");
        // Ensure the cache is still empty
        assertTrue(cache.isEmpty(), "Cache should remain empty after attempting to remove a non‑existent key");
    }
}
