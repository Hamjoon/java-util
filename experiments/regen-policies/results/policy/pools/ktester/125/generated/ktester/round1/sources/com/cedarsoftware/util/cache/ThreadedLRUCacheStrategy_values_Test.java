package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_values_Test {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Creates a fresh cache instance before each test and populates it with a known set
     * of entries. The constructor parameters are deliberately small to keep the test fast.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (arbitrary but valid)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
        // Populate with a deterministic baseline – individual tests can add/remove as needed.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Shuts down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    @Test
    void testValuesReturnsAllValuesAndIsUnmodifiable() {
        // GIVEN – the cache has been populated in @BeforeEach
        // WHEN
        Collection<String> values = cache.values();
        // THEN – the collection contains exactly the inserted values
        List<String> expected = new ArrayList<>();
        expected.add("one");
        expected.add("two");
        expected.add("three");
        assertEquals(expected.size(), values.size(), "The size of the values collection should match the number of entries.");
        // The order is not guaranteed because the underlying map is concurrent;
        // therefore we verify containment rather than sequence.
        for (String v : expected) {
            assertTrue(values.contains(v), "Values collection should contain: " + v);
        }
        // AND – the returned collection is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> values.add("four"), "Attempting to modify the values collection must throw UnsupportedOperationException.");
    }

    @Test
    void testValuesEmptyCache() {
        // GIVEN – clear the cache to make it empty
        cache.clear();
        // WHEN
        Collection<String> values = cache.values();
        // THEN
        assertNotNull(values, "Values collection should never be null.");
        assertTrue(values.isEmpty(), "Values collection must be empty when the cache is empty.");
        assertEquals(Collections.emptyList(), new ArrayList<>(values), "The collection should be equivalent to an empty list.");
        // Verify unmodifiable nature even when empty
        assertThrows(UnsupportedOperationException.class, () -> values.remove("anything"), "Removing from an empty unmodifiable collection must throw UnsupportedOperationException.");
    }

    /* -------------------------------------------------------------
     * Basic functionality – single entry
     * ------------------------------------------------------------- */
    @Test
    void testValuesSingleEntry() {
        cache.clear();
        cache.put(1, "one");
        Collection<String> values = cache.values();
        assertEquals(1, values.size(), "Collection size should be 1.");
        assertTrue(values.contains("one"), "Collection must contain the single inserted value.");
        assertThrows(UnsupportedOperationException.class, () -> values.remove("one"), "Removing from an unmodifiable collection must throw UnsupportedOperationException.");
    }

    /* -------------------------------------------------------------
     * Basic functionality – multiple entries (order not significant)
     * ------------------------------------------------------------- */
    @Test
    void testValuesMultipleEntries() {
        // cache already contains three entries from @BeforeEach
        Collection<String> values = cache.values();
        List<String> expected = Arrays.asList("one", "two", "three");
        assertEquals(expected.size(), values.size(), "The size of the values collection should match the number of entries.");
        for (String v : expected) {
            assertTrue(values.contains(v), "Values collection should contain: " + v);
        }
    }

    /* -------------------------------------------------------------
     * Immutability – add operation not supported
     * ------------------------------------------------------------- */
    @Test
    void testValuesAddUnsupported() {
        Collection<String> values = cache.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add("new"), "Attempting to modify the values collection must throw UnsupportedOperationException.");
    }

    /* -------------------------------------------------------------
     * Snapshot semantics – collection does not reflect later changes
     * ------------------------------------------------------------- */
    @Test
    void testValuesSnapshotAfterModification() {
        // snapshot of current state
        Collection<String> snapshot = cache.values();
        // modify underlying cache
        cache.put(4, "four");
        // snapshot must stay unchanged
        assertEquals(3, snapshot.size(), "Snapshot should retain original size.");
        assertTrue(snapshot.containsAll(Arrays.asList("one", "two", "three")), "Snapshot must still contain original values.");
        // new call reflects the added entry
        Collection<String> later = cache.values();
        assertEquals(4, later.size(), "Later collection should include the newly added value.");
        assertTrue(later.contains("four"));
    }

    /* -------------------------------------------------------------
     * Handling of null values
     * ------------------------------------------------------------- */
    @Test
    void testValuesContainsNullValue() {
        cache.clear();
        // null value allowed
        cache.put(42, null);
        Collection<String> values = cache.values();
        assertEquals(1, values.size(), "Collection size should be 1.");
        assertTrue(values.contains(null), "Collection must contain the null value.");
        assertThrows(UnsupportedOperationException.class, () -> values.add("anything"), "Collection must remain unmodifiable even when it contains null.");
    }

    /* -------------------------------------------------------------
     * Duplicate values – both occurrences should be present
     * ------------------------------------------------------------- */
    @Test
    void testValuesDuplicateValues() {
        cache.clear();
        cache.put(1, "dup");
        cache.put(2, "dup");
        Collection<String> values = cache.values();
        assertEquals(2, values.size(), "Collection size should reflect both entries.");
        // Since both are equal, we verify count by converting to a list
        List<String> list = new ArrayList<>(values);
        assertEquals("dup", list.get(0));
        assertEquals("dup", list.get(1));
    }

    /* -------------------------------------------------------------
     * Removal effect – snapshot remains unchanged
     * ------------------------------------------------------------- */
    @Test
    void testValuesRemovalSnapshot() {
        cache.clear();
        cache.put(1, "a");
        cache.put(2, "b");
        Collection<String> firstSnapshot = cache.values();
        // remove key "a"
        cache.remove(1);
        // first snapshot must still contain "a"
        assertTrue(firstSnapshot.contains("a"), "First snapshot must still contain removed value.");
        assertTrue(firstSnapshot.contains("b"));
        // new collection reflects removal
        Collection<String> afterRemoval = cache.values();
        assertEquals(1, afterRemoval.size());
        assertFalse(afterRemoval.contains("a"));
        assertTrue(afterRemoval.contains("b"));
    }

    /* -------------------------------------------------------------
     * Collection identity – each call returns a new instance
     * ------------------------------------------------------------- */
    @Test
    void testValuesDistinctInstancesPerCall() {
        Collection<String> first = cache.values();
        Collection<String> second = cache.values();
        assertNotSame(first, second, "Two successive calls must return distinct collection instances.");
    }

    /* -------------------------------------------------------------
     * Iterator remove – must be unsupported
     * ------------------------------------------------------------- */
    @Test
    void testIteratorRemoveUnsupported() {
        Collection<String> values = cache.values();
        Iterator<String> it = values.iterator();
        assertTrue(it.hasNext(), "Iterator should have elements.");
        // advance
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException for unmodifiable collections.");
    }

    /* -------------------------------------------------------------
     * Verify that the returned collection is the standard unmodifiable wrapper
     * ------------------------------------------------------------- */
    @Test
    void testUnmodifiableCollectionClass() {
        Collection<String> values = cache.values();
        String className = values.getClass().getName();
        assertTrue(className.contains("Unmodifiable"), "Returned collection class should indicate it is unmodifiable (found: " + className + ").");
    }

    /* -------------------------------------------------------------
     * Clear operation effect – values() reflects cleared state
     * ------------------------------------------------------------- */
    @Test
    void testValuesAfterClear() {
        cache.clear();
        Collection<String> values = cache.values();
        assertTrue(values.isEmpty(), "Values collection must be empty after cache.clear().");
        assertThrows(UnsupportedOperationException.class, () -> values.add("new"), "Collection must remain unmodifiable after clear.");
    }

    /* -------------------------------------------------------------
     * Defensive behaviour – internal cache set to null via reflection
     * ------------------------------------------------------------- */
    @Test
    void testValuesWhenInternalCacheIsNull() throws Exception {
        // Use reflection to set the private 'cache' field to null
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // Expect a NullPointerException when values() attempts to iterate over a null map
        assertThrows(NullPointerException.class, cache::values, "Calling values() with a null internal cache should throw NullPointerException.");
    }
}
