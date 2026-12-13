package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_entrySet_Test {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // capacity 10, cleanup delay 100 ms (arbitrary valid values)
        cache = new ThreadedLRUCacheStrategy<>(10, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by ThreadedLRUCacheStrategy
        ThreadedLRUCacheStrategy.shutdown();
    }

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), 0, "empty set"), Arguments.of(Map.of("a", 1, "b", 2, "c", 3), 3, "set with three entries"));
    }

    @Test
    void entrySetContainsAllPutEntries() {
        // given
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // when
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // then
        assertEquals(3, entrySet.size(), "Entry set size should match number of inserted entries");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "one")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "two")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "three")));
    }

    @Test
    void entrySetIsUnmodifiable() {
        // given
        cache.put(10, "ten");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>(20, "twenty")));
        assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(new AbstractMap.SimpleEntry<>(10, "ten")));
        assertThrows(UnsupportedOperationException.class, entrySet::clear);
    }

    @Test
    void entrySetReflectsCurrentCacheState() {
        // given
        cache.put(5, "five");
        cache.put(6, "six");
        Set<Map.Entry<Integer, String>> firstSet = cache.entrySet();
        assertEquals(2, firstSet.size());
        // when: remove one entry from the cache
        cache.remove(5);
        // then: a new entrySet should no longer contain the removed entry
        Set<Map.Entry<Integer, String>> secondSet = cache.entrySet();
        assertEquals(1, secondSet.size());
        assertFalse(secondSet.contains(new AbstractMap.SimpleEntry<>(5, "five")));
        assertTrue(secondSet.contains(new AbstractMap.SimpleEntry<>(6, "six")));
    }

    @Test
    void entrySetEmptyCacheReturnsEmptyUnmodifiableSet() {
        // cache is freshly created and therefore empty
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "Entry set should be empty for an empty cache");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>(1, "one")));
        assertThrows(UnsupportedOperationException.class, entrySet::clear);
    }

    @Test
    void entrySetSnapshotAfterAddingNewEntry() {
        // given
        cache.put(100, "hundred");
        cache.put(200, "two hundred");
        Set<Map.Entry<Integer, String>> snapshot = cache.entrySet();
        // when: modify the cache after snapshot creation
        cache.put(300, "three hundred");
        // then: snapshot must stay unchanged
        assertEquals(2, snapshot.size(), "Snapshot size must not change after cache mutation");
        assertTrue(snapshot.contains(new AbstractMap.SimpleEntry<>(100, "hundred")));
        assertTrue(snapshot.contains(new AbstractMap.SimpleEntry<>(200, "two hundred")));
        assertFalse(snapshot.contains(new AbstractMap.SimpleEntry<>(300, "three hundred")));
        // a fresh call reflects the new entry
        Set<Map.Entry<Integer, String>> refreshed = cache.entrySet();
        assertEquals(3, refreshed.size());
        assertTrue(refreshed.contains(new AbstractMap.SimpleEntry<>(300, "three hundred")));
    }

    @Test
    void entrySetSnapshotAfterRemovingEntry() {
        // given
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Map.Entry<Integer, String>> snapshot = cache.entrySet();
        // when: remove an entry from the cache
        cache.remove(2);
        // then: snapshot still contains the removed entry
        assertEquals(2, snapshot.size(), "Snapshot must retain the original size");
        assertTrue(snapshot.contains(new AbstractMap.SimpleEntry<>(2, "two")));
        // a fresh call reflects the removal
        Set<Map.Entry<Integer, String>> refreshed = cache.entrySet();
        assertEquals(1, refreshed.size());
        assertFalse(refreshed.contains(new AbstractMap.SimpleEntry<>(2, "two")));
    }

    @Test
    void entrySetHandlesNullKeyAndNullValue() {
        // Use a cache with String keys and values to test null handling.
        ThreadedLRUCacheStrategy<String, String> localCache = new ThreadedLRUCacheStrategy<>(10, 100);
        localCache.put(null, null);
        localCache.put("nullKey", null);
        localCache.put("nonNull", "value");
        Set<Map.Entry<String, String>> entrySet = localCache.entrySet();
        assertEquals(3, entrySet.size());
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(null, null)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("nullKey", null)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("nonNull", "value")));
        // verify unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>("newKey", "newVal")));
    }

    @Test
    void entrySetReturnsDistinctInstancesPerCall() {
        Set<Map.Entry<Integer, String>> first = cache.entrySet();
        Set<Map.Entry<Integer, String>> second = cache.entrySet();
        assertNotSame(first, second, "Each call to entrySet() should return a new Set instance");
    }

    @Test
    // guard against runaway execution
    @Timeout(10)
    void entrySetLargeNumberOfEntries() {
        // Use a larger capacity to avoid eviction during the test.
        ThreadedLRUCacheStrategy<Integer, Integer> largeCache = new ThreadedLRUCacheStrategy<>(20000, 100);
        int total = 10_000;
        for (int i = 0; i < total; i++) {
            largeCache.put(i, i * 10);
        }
        Set<Map.Entry<Integer, Integer>> entrySet = largeCache.entrySet();
        assertEquals(total, entrySet.size(), "Entry set size must match number of inserted entries");
        // Spot‑check a few entries to ensure they are present.
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(0, 0)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(5_000, 50_000)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(9_999, 99_990)));
        // Verify unmodifiable behaviour on the large set as well.
        assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(new AbstractMap.SimpleEntry<>(0, 0)));
    }

    @Test
    void entrySetEntryMutabilityDoesNotAffectCache() {
        cache.put(42, "original");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Retrieve a SimpleEntry and mutate its value.
        Map.Entry<Integer, String> entry = entrySet.iterator().next();
        assertEquals("original", entry.getValue());
        entry.setValue("modified");
        // The cache must still hold the original value.
        assertEquals("original", cache.get(42));
        // A fresh entrySet call must also contain the original value.
        Set<Map.Entry<Integer, String>> refreshed = cache.entrySet();
        assertTrue(refreshed.contains(new AbstractMap.SimpleEntry<>(42, "original")));
        assertFalse(refreshed.contains(new AbstractMap.SimpleEntry<>(42, "modified")));
    }

    @Test
    void entrySetIteratorRemoveIsUnsupported() {
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        assertTrue(it.hasNext());
        // advance to first element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException for an unmodifiable entry set");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicFunctionalityProvider")
    void entrySetBasicFunctionality(Map<String, Integer> data, int expectedSize, String description) {
        // Populate the cache according to the supplied map.
        ThreadedLRUCacheStrategy<String, Integer> localCache = new ThreadedLRUCacheStrategy<>(10, 100);
        data.forEach(localCache::put);
        Set<Map.Entry<String, Integer>> entrySet = localCache.entrySet();
        assertEquals(expectedSize, entrySet.size(), "Entry set size should match the number of inserted entries");
        // Verify unmodifiable for both cases.
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>("x", 99)));
        assertThrows(UnsupportedOperationException.class, entrySet::clear);
    }
}
