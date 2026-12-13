package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactMap_values_Test {

    private CompactMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a CompactMap that uses a LinkedHashMap as its backing store.
        map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                // Force the map to switch to a backing map after 2 entries.
                return 2;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                // Preserve insertion order for deterministic iterator order.
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                // Arbitrary key – not used in these tests.
                return "single";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    @Test
    void valuesCollectionIsEmptyWhenMapIsEmpty() {
        Collection<Integer> values = map.values();
        assertTrue(values.isEmpty(), "Values collection should be empty");
        assertEquals(0, values.size(), "Values collection size should be 0");
        assertFalse(values.iterator().hasNext(), "Iterator should have no elements");
    }

    @Test
    void valuesReflectMapContents() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        Collection<Integer> values = map.values();
        // Size must match map size
        assertEquals(3, values.size(), "Values collection size should match map size");
        assertFalse(values.isEmpty(), "Values collection should not be empty");
        // The collection should contain all values, order defined by insertion order of LinkedHashMap
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertTrue(it.hasNext());
        assertEquals(2, it.next());
        assertTrue(it.hasNext());
        assertEquals(3, it.next());
        assertFalse(it.hasNext());
        // Modifying the map after obtaining the collection should be reflected
        map.put("four", 4);
        assertEquals(4, values.size(), "Values collection size should update after map mutation");
        assertTrue(values.contains(4));
    }

    @Test
    void clearViaValuesCollectionEmptiesMap() {
        map.put("a", 10);
        map.put("b", 20);
        Collection<Integer> values = map.values();
        assertEquals(2, values.size());
        // Clear through the collection view
        values.clear();
        assertTrue(values.isEmpty(), "Values collection should be empty after clear");
        assertTrue(map.isEmpty(), "Underlying map should be empty after clear");
        assertEquals(0, map.size());
    }

    @Test
    void iteratorRemoveDeletesEntriesFromMap() {
        map.put("x", 100);
        map.put("y", 200);
        map.put("z", 300);
        Collection<Integer> values = map.values();
        Iterator<Integer> it = values.iterator();
        // Remove the first element via iterator
        assertTrue(it.hasNext());
        assertEquals(100, it.next());
        it.remove();
        // The map should now have two entries, and the removed value should be gone
        assertEquals(2, map.size());
        assertFalse(map.containsValue(100));
        assertEquals(2, values.size());
        // Continue iteration to ensure iterator remains functional
        assertTrue(it.hasNext());
        assertEquals(200, it.next());
        it.remove();
        assertEquals(1, map.size());
        assertFalse(map.containsValue(200));
        assertEquals(1, values.size());
        // Final element
        assertTrue(it.hasNext());
        assertEquals(300, it.next());
        it.remove();
        assertTrue(map.isEmpty());
        assertTrue(values.isEmpty());
    }

    @Test
    void iteratorThrowsNoSuchElementExceptionWhenExhausted() {
        map.put("only", 42);
        Collection<Integer> values = map.values();
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext());
        assertEquals(42, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator should throw NoSuchElementException");
    }

    /**
     * When the map is empty, invoking {@code clear()} on the values view
     * must leave the map empty (no side‑effects, no exceptions).
     */
    @Test
    void valuesClearOnEmptyMapLeavesMapEmpty() {
        Collection<Integer> values = map.values();
        // The map is already empty; clear should be a no‑op.
        values.clear();
        assertTrue(map.isEmpty(), "Map should remain empty after clearing values view on an empty map");
        assertEquals(0, map.size());
    }

    /**
     * Verify that the iterator respects the configured ordering.
     * The anonymous subclass forces insertion order, so the first value
     * returned must be the one associated with the first inserted key.
     */
    @Test
    void iteratorRespectsInsertionOrdering() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Iterator<Integer> it = map.values().iterator();
        // First element should correspond to key "a"
        assertTrue(it.hasNext());
        assertEquals(1, it.next(), "First iterator element should be the value of the first inserted entry");
    }

    /**
     * Calling {@code remove()} on the iterator before any {@code next()}
     * invocation must throw {@link IllegalStateException} as per the
     * {@link Iterator} contract.
     */
    @Test
    void iteratorRemoveWithoutNextThrowsIllegalStateException() {
        map.put("k1", 10);
        Iterator<Integer> it = map.values().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() should throw IllegalStateException");
    }

    /**
     * After a successful {@code next()}, a second consecutive {@code remove()}
     * without an intervening {@code next()} must also throw {@link IllegalStateException}.
     */
    @Test
    void iteratorDoubleRemoveThrowsIllegalStateException() {
        map.put("k1", 10);
        map.put("k2", 20);
        Iterator<Integer> it = map.values().iterator();
        // First element
        assertTrue(it.hasNext());
        assertEquals(10, it.next());
        // first remove – allowed
        it.remove();
        // Second remove without next – should fail
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() twice consecutively should throw IllegalStateException");
    }

    /**
     * The iterator must detect concurrent modifications to the underlying map.
     * After creating the iterator, a direct {@code put} on the map should cause
     * subsequent {@code next()} (or {@code remove()}) to throw {@link ConcurrentModificationException}.
     */
    @Test
    void iteratorDetectsConcurrentModification() {
        map.put("k1", 100);
        map.put("k2", 200);
        Iterator<Integer> it = map.values().iterator();
        // Modify the map after iterator creation
        map.put("k3", 300);
        // The next call on the iterator should notice the structural change
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw ConcurrentModificationException after map modification");
    }
}
