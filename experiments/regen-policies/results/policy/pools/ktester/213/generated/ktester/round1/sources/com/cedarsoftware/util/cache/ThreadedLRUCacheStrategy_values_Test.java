package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

class ThreadedLRUCacheStrategy_values_Test {

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Creates a fresh cache instance before each test. The capacity is set to a
     * small number (3) and the cleanup delay to the minimum allowed (10 ms) so
     * that the constructor does not throw and the background purge task does not
     * interfere with the deterministic nature of the tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        cache = new ThreadedLRUCacheStrategy<>(3, 10);
    }

    /**
     * Clears the cache after each test. This ensures that any background purge
     * task that might have been scheduled does not hold onto references that
     * could affect subsequent tests.
     */
    @AfterEach
    void teardownAfterEach() {
        // Ensure the background task does not keep references.
        cache.clear();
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
        assertEquals(3, values.size(), "The collection should contain three values.");
        assertTrue(values.containsAll(java.util.List.of(1, 2, 3)), "The collection should contain the values 1, 2 and 3.");
    }

    @Test
    void valuesIsUnmodifiable() {
        // given
        cache.put("a", 10);
        cache.put("b", 20);
        Collection<Integer> values = cache.values();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> values.add(30), "The collection returned by values() must be unmodifiable.");
        assertThrows(UnsupportedOperationException.class, () -> values.remove(10), "The collection returned by values() must be unmodifiable.");
    }

    @Test
    void valuesReflectsChangesAfterRemoval() {
        // given
        cache.put("x", 100);
        cache.put("y", 200);
        cache.put("z", 300);
        // remove one entry
        cache.remove("y");
        // when
        Collection<Integer> values = cache.values();
        // then
        assertEquals(2, values.size(), "After removal, the collection should contain two values.");
        assertTrue(values.containsAll(java.util.List.of(100, 300)), "The collection should contain the remaining values 100 and 300.");
        assertFalse(values.contains(200), "The removed value should not be present.");
    }

    @Test
    void valuesIteratesInNoSpecificOrderButContainsAll() {
        // given
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.put("k3", 3);
        // when
        Collection<Integer> values = cache.values();
        // then
        // The order is not guaranteed; we only verify that iteration yields all entries.
        int sum = 0;
        for (Iterator<Integer> it = values.iterator(); it.hasNext(); ) {
            sum += it.next();
        }
        assertEquals(6, sum, "Sum of values should be 1+2+3 = 6, confirming all values are present.");
    }

    @Test
    void emptyCacheReturnsEmptyUnmodifiableCollection() {
        // Cache is freshly created and therefore empty.
        Collection<Integer> values = cache.values();
        assertTrue(values.isEmpty(), "Empty cache should yield an empty collection.");
        assertThrows(UnsupportedOperationException.class, () -> values.add(1), "Returned collection must be unmodifiable even when empty.");
    }

    @Test
    void multipleEntriesReturnedUnmodifiableAndComplete() {
        cache.put("A", 10);
        cache.put("B", 20);
        cache.put("C", 30);
        Collection<Integer> values = cache.values();
        assertEquals(3, values.size(), "Should contain exactly three values.");
        assertTrue(values.containsAll(List.of(10, 20, 30)), "All inserted values must be present.");
        assertThrows(UnsupportedOperationException.class, () -> values.clear(), "Returned collection must be unmodifiable.");
    }

    @Test
    void snapshotDoesNotChangeAfterSubsequentAdditions() {
        cache.put("first", 1);
        Collection<Integer> snapshot = cache.values();
        // Add a new entry after snapshot was taken.
        cache.put("second", 2);
        assertEquals(1, snapshot.size(), "Snapshot size must stay the same after later modifications.");
        assertTrue(snapshot.contains(1));
        assertFalse(snapshot.contains(2), "Snapshot must not contain values added later.");
    }

    @Test
    void snapshotRetainsRemovedValuesAfterRemoval() {
        cache.put("keep", 100);
        cache.put("removeMe", 200);
        Collection<Integer> snapshot = cache.values();
        // Remove an entry after snapshot was taken.
        cache.remove("removeMe");
        assertEquals(2, snapshot.size(), "Snapshot size must stay the same after later removals.");
        assertTrue(snapshot.containsAll(List.of(100, 200)), "Snapshot must still contain the value that was removed from the cache.");
    }

    @Test
    void nullValueIsPresentInReturnedCollection() {
        cache.put("nullKey", null);
        cache.put("normalKey", 42);
        Collection<Integer> values = cache.values();
        assertEquals(2, values.size(), "Collection should contain two entries (including null).");
        assertTrue(values.contains(null), "Collection must contain the null value.");
        assertTrue(values.contains(42), "Collection must contain the non‑null value.");
    }

    @Test
    void successiveCallsReturnIndependentSnapshots() {
        cache.put("a", 1);
        Collection<Integer> first = cache.values();
        cache.put("b", 2);
        Collection<Integer> second = cache.values();
        // first snapshot must not see "b"
        assertTrue(first.contains(1));
        assertFalse(first.contains(2));
        // second snapshot must see both
        assertTrue(second.containsAll(List.of(1, 2)));
    }

    @Test
    void removalAfterSecondSnapshotDoesNotAffectFirstSnapshot() {
        cache.put("x", 10);
        Collection<Integer> first = cache.values();
        cache.put("y", 20);
        Collection<Integer> second = cache.values();
        // Remove entry that appears only in second snapshot
        cache.remove("y");
        assertTrue(second.containsAll(List.of(10, 20)), "Second snapshot should still contain the value that was removed after it was taken.");
        assertTrue(first.contains(10));
        assertFalse(first.contains(20), "First snapshot never contained 'y'.");
    }

    @Test
    void iteratorRemoveIsUnsupported() {
        cache.put("one", 1);
        cache.put("two", 2);
        Collection<Integer> values = cache.values();
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element.");
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException.");
    }

    @Test
    void eachValuesCallReturnsNewCollectionInstance() {
        cache.put("k", 5);
        Collection<Integer> first = cache.values();
        Collection<Integer> second = cache.values();
        assertNotSame(first, second, "Each invocation should return a distinct Collection object.");
    }

    @Test
    void valuesAfterClearReturnsEmptyUnmodifiableCollection() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.clear();
        Collection<Integer> values = cache.values();
        assertTrue(values.isEmpty(), "After clear(), values() must return an empty collection.");
        assertThrows(UnsupportedOperationException.class, () -> values.add(3), "Returned collection must remain unmodifiable after clear().");
    }

    @Test
    void nullNodeInCacheTriggersNullPointerException() throws Exception {
        // Insert a normal entry first so the internal map exists.
        cache.put("good", 1);
        // Obtain the private 'cache' field.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, Object> internalMap = (ConcurrentMap<String, Object>) cacheField.get(cache);
        // Directly put a null Node into the map via reflection.
        internalMap.put("nullNode", null);
        // Now values() should encounter a null Node and throw NPE.
        assertThrows(NullPointerException.class, () -> cache.values(), "Iterating over a null Node should result in NullPointerException.");
    }

    @Test
    void internalCacheReferenceNullTriggersNullPointerException() throws Exception {
        // Set the private 'cache' field to null.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.values(), "Calling values() when internal cache reference is null must throw NullPointerException.");
    }

    @ParameterizedTest
    @ValueSource(strings = { "add", "remove", "clear" })
    void immutabilityOperationsThrow(String operation) {
        cache.put("k", 1);
        Collection<Integer> values = cache.values();
        switch(operation) {
            case "add" ->
                assertThrows(UnsupportedOperationException.class, () -> values.add(99), "add() must be unsupported.");
            case "remove" ->
                assertThrows(UnsupportedOperationException.class, () -> values.remove(1), "remove() must be unsupported.");
            case "clear" ->
                assertThrows(UnsupportedOperationException.class, values::clear, "clear() must be unsupported.");
            default ->
                fail("Unexpected operation: " + operation);
        }
    }
}
