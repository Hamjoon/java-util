package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_values_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Small capacity and a short cleanup delay – the delay is irrelevant for the values() tests.
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that each test starts with a fresh state.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    private static Stream<Arguments> basicScenarioProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), Collections.emptyList()), Arguments.of(Collections.singletonMap("k1", 11), Collections.singletonList(11)), Arguments.of(Map.of("a", 1, "b", 2, "c", 3), Arrays.asList(1, 2, 3)));
    }

    @Test
    void valuesReturnsAllCurrentValues() {
        // given
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // when
        Collection<Integer> values = cache.values();
        // then
        assertEquals(3, values.size(), "The collection should contain exactly three values.");
        assertTrue(values.containsAll(Arrays.asList(1, 2, 3)), "The collection should contain the values that were put into the cache.");
    }

    @Test
    void valuesIsUnmodifiable() {
        // given
        cache.put("alpha", 10);
        Collection<Integer> values = cache.values();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> values.add(99), "The collection returned by values() must be unmodifiable.");
    }

    @Test
    void valuesIsSnapshotOfCurrentState() {
        // given
        cache.put("first", 100);
        Collection<Integer> snapshot = cache.values();
        // when: mutate the underlying cache after taking the snapshot
        cache.put("second", 200);
        // then: the snapshot must not reflect the later addition
        assertEquals(1, snapshot.size(), "The snapshot should retain the size at the time of retrieval.");
        assertTrue(snapshot.contains(100));
        assertFalse(snapshot.contains(200), "The snapshot should not contain values added after the snapshot was taken.");
    }

    @Test
    void valuesEmptyCacheReturnsEmptyUnmodifiableCollection() {
        // When the cache is newly created it should contain no entries.
        Collection<Integer> values = cache.values();
        assertTrue(values.isEmpty(), "Expected an empty collection for a fresh cache.");
        assertThrows(UnsupportedOperationException.class, () -> values.add(1), "The collection must be unmodifiable.");
    }

    @Test
    void valuesSingleEntryReturnsCollectionWithThatValue() {
        cache.put("k1", 42);
        Collection<Integer> values = cache.values();
        assertEquals(1, values.size(), "Collection size should be 1 after a single put.");
        assertTrue(values.contains(42), "Collection must contain the inserted value.");
    }

    @Test
    void valuesMultipleEntriesReturnAllValuesRegardlessOfOrder() {
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        Collection<Integer> values = cache.values();
        assertEquals(3, values.size(), "Collection size should match number of entries.");
        assertTrue(values.containsAll(Arrays.asList(1, 2, 3)), "Collection must contain all inserted values (order not significant).");
    }

    @Test
    void valuesContainsNullValue() {
        cache.put("k", null);
        Collection<Integer> values = cache.values();
        assertEquals(1, values.size(), "Collection should contain a single null value.");
        assertTrue(values.contains(null), "Collection must contain the null element.");
    }

    @Test
    void valuesContainsNullAndNonNullValues() {
        cache.put("nullKey", null);
        cache.put("intKey", 7);
        Collection<Integer> values = cache.values();
        assertEquals(2, values.size(), "Collection should contain both null and non‑null values.");
        assertTrue(values.containsAll(Arrays.asList(null, 7)));
    }

    @Test
    void valuesReflectsUpdatedValueAfterKeyOverwrite() {
        cache.put("dup", 1);
        // overwrite
        cache.put("dup", 99);
        Collection<Integer> values = cache.values();
        assertEquals(1, values.size(), "Only the latest value should be present after overwrite.");
        assertTrue(values.contains(99));
        assertFalse(values.contains(1));
    }

    @Test
    void valuesAfterOverwritingOneOfMultipleKeys() {
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        // Overwrite key "b"
        cache.put("b", 200);
        Collection<Integer> values = cache.values();
        assertEquals(3, values.size(), "Size should remain unchanged after overwriting an existing key.");
        assertTrue(values.containsAll(Arrays.asList(10, 200, 30)));
        assertFalse(values.contains(20));
    }

    @Test
    void valuesMultipleCallsReturnDistinctInstances() {
        cache.put("x", 1);
        Collection<Integer> first = cache.values();
        Collection<Integer> second = cache.values();
        assertNotSame(first, second, "Each call to values() should return a new collection instance.");
        assertTrue(first.contains(1));
        assertTrue(second.contains(1));
        // Both must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> first.add(2));
        assertThrows(UnsupportedOperationException.class, () -> second.add(2));
    }

    @Test
    void valuesFirstSnapshotUnaffectedByLaterPuts() {
        cache.put("first", 100);
        Collection<Integer> snapshot1 = cache.values();
        cache.put("second", 200);
        Collection<Integer> snapshot2 = cache.values();
        // snapshot1 should still contain only the first value
        assertEquals(1, snapshot1.size());
        assertTrue(snapshot1.contains(100));
        assertFalse(snapshot1.contains(200));
        // snapshot2 should contain both
        assertEquals(2, snapshot2.size());
        assertTrue(snapshot2.containsAll(Arrays.asList(100, 200)));
    }

    @Test
    void iteratorRemoveThrowsUnsupportedOperationException() {
        cache.put("a", 1);
        cache.put("b", 2);
        Collection<Integer> values = cache.values();
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext());
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException for an unmodifiable collection.");
    }

    @Test
    void collectionClearThrowsUnsupportedOperationException() {
        cache.put("x", 5);
        Collection<Integer> values = cache.values();
        assertThrows(UnsupportedOperationException.class, values::clear, "clear() must be unsupported.");
    }

    @Test
    void collectionAddAllThrowsUnsupportedOperationException() {
        cache.put("x", 5);
        Collection<Integer> values = cache.values();
        assertThrows(UnsupportedOperationException.class, () -> values.addAll(Arrays.asList(1, 2, 3)), "addAll() must be unsupported.");
    }

    @Test
    void collectionRemoveAllThrowsUnsupportedOperationException() {
        cache.put("x", 5);
        cache.put("y", 6);
        Collection<Integer> values = cache.values();
        assertThrows(UnsupportedOperationException.class, () -> values.removeAll(Collections.singleton(5)), "removeAll() must be unsupported.");
    }

    @Test
    void collectionRetainAllThrowsUnsupportedOperationException() {
        cache.put("x", 5);
        cache.put("y", 6);
        Collection<Integer> values = cache.values();
        assertThrows(UnsupportedOperationException.class, () -> values.retainAll(Collections.singleton(5)), "retainAll() must be unsupported.");
    }

    @Test
    void valuesReflectsStateAfterRemovalBeforeCall() {
        cache.put("first", 1);
        cache.put("second", 2);
        // remove one entry
        cache.remove("first");
        Collection<Integer> values = cache.values();
        assertEquals(1, values.size(), "Only the remaining entry should be present.");
        assertTrue(values.contains(2));
        assertFalse(values.contains(1));
    }

    @ParameterizedTest(name = "values() with map size {0}")
    @MethodSource("basicScenarioProvider")
    void valuesParameterizedBasicScenarios(Map<String, Integer> initialData, List<Integer> expectedValues) {
        // Populate cache with the provided map
        initialData.forEach(cache::put);
        Collection<Integer> values = cache.values();
        assertEquals(expectedValues.size(), values.size(), "Collection size must match the number of inserted entries.");
        assertTrue(values.containsAll(expectedValues), "Collection must contain exactly the expected values.");
        // Ensure unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> values.add(999));
    }
}