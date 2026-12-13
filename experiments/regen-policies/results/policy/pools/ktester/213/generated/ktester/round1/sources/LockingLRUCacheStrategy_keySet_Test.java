package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// Allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LockingLRUCacheStrategy_keySet_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Capacity used for the cache in all tests.
     */
    private static final int CAPACITY = 5;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new cache before each test to guarantee isolation.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to help the GC and to make sure no state leaks between tests.
        cache.clear();
    }

    /**
     * Provides simple test data for empty, single, and duplicate‑key scenarios.
     */
    Stream<Arguments> simpleKeySetScenarios() {
        return Stream.of(// Empty cache
        Arguments.of((Runnable) () -> {
            /* no setup */
        }, Collections.emptyList(), "Empty cache should return an empty Set"), // Single entry
        Arguments.of((Runnable) () -> cache.put("A", 1), List.of("A"), "Single entry should result in a Set containing that key"), // Duplicate key – value replacement (should not create a second entry)
        Arguments.of((Runnable) () -> {
            cache.put("dup", 1);
            cache.put("dup", 2);
        }, List.of("dup"), "Duplicate key should not create a second entry"));
    }

    @Test
    void keySetReturnsAllInsertedKeysInInsertionOrder() {
        // given
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        cache.put("four", 4);
        // when
        Set<String> keys = cache.keySet();
        // then
        // The set should contain exactly the inserted keys.
        assertEquals(4, keys.size(), "Key set size should match number of inserted entries");
        assertTrue(keys.containsAll(Set.of("one", "two", "three", "four")));
        // The iteration order of the set should reflect insertion order (least‑recent first).
        Iterator<String> it = keys.iterator();
        assertEquals("one", it.next());
        assertEquals("two", it.next());
        assertEquals("three", it.next());
        assertEquals("four", it.next());
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    void keySetIsIndependentFromCacheModifications() {
        // given
        cache.put("alpha", 10);
        cache.put("beta", 20);
        Set<String> originalKeySet = cache.keySet();
        // when
        // Remove an entry from the cache after the key set has been obtained.
        cache.remove("alpha");
        // Add a new entry.
        cache.put("gamma", 30);
        // then
        // The previously obtained set must remain unchanged because the implementation
        // creates a new LinkedHashMap snapshot while holding the lock.
        assertEquals(Set.of("alpha", "beta"), originalKeySet, "Snapshot key set should not reflect later modifications");
        // A fresh call to keySet should reflect the current state.
        Set<String> refreshedKeySet = cache.keySet();
        assertEquals(Set.of("beta", "gamma"), refreshedKeySet, "New key set should reflect current cache contents");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("simpleKeySetScenarios")
    void keySetSimpleScenarios(Runnable setup, List<String> expectedOrder, String description) {
        // given
        setup.run();
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(expectedOrder.size(), keys.size(), "Unexpected set size");
        assertEquals(expectedOrder, new ArrayList<>(keys), "Key order does not match expectation");
    }

    @Test
    void keySetMultipleEntriesPreservesInsertionOrder() {
        // given
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3);
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(List.of("first", "second", "third"), new ArrayList<>(keys));
    }

    @Test
    void keySetHandlesNullKey() {
        // given
        cache.put(null, 42);
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(1, keys.size());
        assertTrue(keys.contains(null), "Key set should contain the null key");
    }

    @Test
    void keySetHandlesNullValue() {
        // given
        cache.put("nullVal", null);
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(List.of("nullVal"), new ArrayList<>(keys));
    }

    @Test
    void keySetReflectsEvictionWhenCapacityExceeded() {
        // given a cache with capacity 3
        LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(3);
        smallCache.put("A", 1);
        smallCache.put("B", 2);
        smallCache.put("C", 3);
        // should evict "A"
        smallCache.put("D", 4);
        // when
        Set<String> keys = smallCache.keySet();
        // then
        assertEquals(List.of("B", "C", "D"), new ArrayList<>(keys));
    }

    @Test
    void keySetUpdatesOrderAfterAccess() {
        // given a cache with capacity 3
        LockingLRUCacheStrategy<String, Integer> lruCache = new LockingLRUCacheStrategy<>(3);
        lruCache.put("X", 1);
        lruCache.put("Y", 2);
        lruCache.put("Z", 3);
        // Access "X" – it becomes most‑recently used
        lruCache.get("X");
        // when
        Set<String> keys = lruCache.keySet();
        // then
        // Expected LRU order: Y (least recent), Z, X (most recent)
        assertEquals(List.of("Y", "Z", "X"), new ArrayList<>(keys));
    }

    @Test
    void keySetReflectsRemovalOfEntry() {
        // given
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.remove("k1");
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(List.of("k2"), new ArrayList<>(keys));
    }

    @Test
    void keySetAfterClearIsEmpty() {
        // given
        cache.put("a", 1);
        cache.put("b", 2);
        cache.clear();
        // when
        Set<String> keys = cache.keySet();
        // then
        assertTrue(keys.isEmpty(), "keySet should be empty after clear()");
    }

    @Test
    void keySetAfterPutAllWithOverlappingKeys() {
        // given
        cache.put("a", 1);
        cache.put("b", 2);
        Map<String, Integer> other = new HashMap<>();
        // overlap
        other.put("b", 3);
        other.put("c", 4);
        cache.putAll(other);
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(List.of("a", "b", "c"), new ArrayList<>(keys));
    }

    @Test
    void keySetHandlesLargeNumberOfEntries() {
        // given 100 distinct entries
        for (int i = 0; i < 100; i++) {
            cache.put("k" + i, i);
        }
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(100, keys.size());
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            expected.add("k" + i);
        }
        assertEquals(expected, new ArrayList<>(keys));
    }

    @Test
    void keySetReturnsSnapshotThatIsIndependentFromModifications() {
        // given
        cache.put("x", 1);
        Set<String> snapshot = cache.keySet();
        // when
        // Attempt to modify the snapshot (should not affect the cache)
        snapshot.remove("x");
        // then
        // The cache still contains "x"
        Set<String> refreshed = cache.keySet();
        assertEquals(Set.of("x"), refreshed, "Cache should still contain 'x' after snapshot mutation");
    }
}
