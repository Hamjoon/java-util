package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ConcurrentModificationException;

// No Mockito usage, but kept to match template
@ExtendWith(MockitoExtension.class)
class CompactMap_values_Test {

    private CompactMap<String, Integer> map;

    /**
     * Initialise a CompactMap with a small {@code compactSize} and a LinkedHashMap backing.
     * This mirrors the style used in other CompactMap tests and guarantees a predictable
     * iteration order (insertion order) for the {@code values()} collection.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                // Use a small compact size so we can exercise the different internal states.
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                // LinkedHashMap preserves insertion order – useful for deterministic assertions.
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                // Use a non‑default key to avoid any special‑case optimisation.
                return "value";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up – simply release the reference.
        map = null;
    }

    @Test
    void testValuesCollectionBasicOperations() {
        // Populate the map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // Obtain the values view
        Collection<Integer> values = map.values();
        // Size and containment
        assertEquals(3, values.size(), "Values collection should report the correct size");
        assertTrue(values.contains(2), "Values collection should contain existing map values");
        // Iterator order – LinkedHashMap preserves insertion order
        List<Integer> iterated = new ArrayList<>();
        for (Integer v : values) {
            iterated.add(v);
        }
        assertEquals(Arrays.asList(1, 2, 3), iterated, "Iterator should return values in insertion order");
        // Remove via iterator and verify map reflects the change
        Iterator<Integer> it = values.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // should be 1
        Integer first = it.next();
        // removes the entry with key "a"
        it.remove();
        assertEquals(2, map.size(), "Map size should decrease after iterator.remove()");
        assertEquals(2, values.size(), "Values collection size should update after removal");
        assertFalse(map.containsKey("a"), "Map should no longer contain the removed key");
        assertFalse(values.contains(first), "Values collection should no longer contain the removed value");
    }

    @Test
    void testValuesClearEmptiesMap() {
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30);
        Collection<Integer> values = map.values();
        assertEquals(3, values.size(), "Pre‑condition: values collection should have three elements");
        // Clear via the collection view
        values.clear();
        assertTrue(map.isEmpty(), "Map should be empty after clearing the values collection");
        assertTrue(values.isEmpty(), "Values collection should be empty after clear()");
        assertEquals(0, map.size(), "Map size should be zero after clear()");
    }

    @Test
    void valuesReflectMapChangesAfterCreation() {
        map.put("k1", 100);
        Collection<Integer> values = map.values();
        assertEquals(1, values.size());
        assertTrue(values.contains(100));
        // Add a new entry directly to the map
        map.put("k2", 200);
        // The previously obtained collection view must reflect the new entry
        assertEquals(2, values.size(), "Values collection should reflect additions to the map");
        assertTrue(values.containsAll(Arrays.asList(100, 200)));
    }

    @Test
    void valuesEmptyMapIteratorHasNoElements() {
        // Empty map – values collection should be empty and iterator.hasNext() false
        Collection<Integer> values = map.values();
        assertEquals(0, values.size(), "Empty map should yield a values collection of size 0");
        Iterator<Integer> it = values.iterator();
        assertFalse(it.hasNext(), "Iterator over empty values collection must report hasNext() == false");
    }

    @Test
    void valuesIteratorYieldsAllValuesRegardlessOfOrder() {
        // Populate three distinct entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        Collection<Integer> values = map.values();
        assertEquals(3, values.size(), "Values collection should report size 3");
        // Collect iterator results
        List<Integer> iterated = new ArrayList<>();
        for (Integer v : values) {
            iterated.add(v);
        }
        // Order is not significant for this test – verify contents as a set
        assertTrue(iterated.containsAll(Arrays.asList(1, 2, 3)), "Iterator must yield exactly the three inserted values");
        assertEquals(3, iterated.size(), "Iterator must yield exactly three elements");
    }

    @Test
    void valuesLiveViewReflectsMapRemoval() {
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        Collection<Integer> values = map.values();
        // Remove an entry directly via the map
        map.remove("b");
        // The collection view must reflect the removal
        assertEquals(2, values.size(), "Values collection should shrink after map.remove()");
        assertFalse(values.contains(20), "Removed value must no longer be present in the collection");
    }

    @Test
    void iteratorRemoveDeletesCurrentEntry() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Iterator<Integer> it = map.values().iterator();
        // Advance to first element (value 1)
        assertTrue(it.hasNext());
        Integer v = it.next();
        assertEquals(1, v);
        // Remove via iterator
        it.remove();
        // Verify map state
        assertEquals(2, map.size(), "Map size should be reduced after iterator.remove()");
        assertFalse(map.containsKey("a"), "Key 'a' must be removed from the map");
        assertFalse(map.values().contains(1), "Removed value must disappear from the values view");
    }

    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        map.put("x", 100);
        Iterator<Integer> it = map.values().iterator();
        // Calling remove before any next() should fail
        assertThrows(IllegalStateException.class, it::remove, "iterator.remove() before next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemoveTwiceWithoutNextThrowsIllegalStateException() {
        map.put("a", 1);
        map.put("b", 2);
        Iterator<Integer> it = map.values().iterator();
        assertTrue(it.hasNext());
        // first element
        it.next();
        // valid removal
        it.remove();
        // Second remove without an intervening next()
        assertThrows(IllegalStateException.class, it::remove, "Consecutive iterator.remove() calls without next() must throw IllegalStateException");
    }

    @Test
    void iteratorNextDetectsConcurrentModification() {
        map.put("x", 10);
        map.put("y", 20);
        Iterator<Integer> it = map.values().iterator();
        // Structural modification before calling next()
        map.put("z", 30);
        assertThrows(ConcurrentModificationException.class, it::next, "Calling next() after concurrent modification must throw CME");
    }

    @Test
    void iteratorHasNextDetectsConcurrentModification() {
        map.put("only", 1);
        Iterator<Integer> it = map.values().iterator();
        // Structural modification before hasNext()
        map.put("new", 2);
        assertThrows(ConcurrentModificationException.class, it::hasNext, "Calling hasNext() after concurrent modification must throw CME");
    }

    @Test
    void iteratorNextAfterCollectionClearThrowsCME() {
        map.put("a", 1);
        map.put("b", 2);
        Iterator<Integer> it = map.values().iterator();
        // Clear via the collection view while iterator is alive
        map.values().clear();
        assertThrows(ConcurrentModificationException.class, it::next, "Calling next() after collection.clear() must throw CME");
    }

    @Test
    void valuesIncludeNullValues() {
        map.put("k1", null);
        map.put("k2", 42);
        Collection<Integer> values = map.values();
        assertEquals(2, values.size(), "Size must count null entries");
        assertTrue(values.contains(null), "Values collection must contain the null value");
        assertTrue(values.contains(42), "Values collection must contain the non‑null value");
    }

    @Test
    void valuesContainDuplicateValues() {
        map.put("a", 7);
        map.put("b", 7);
        map.put("c", 9);
        Collection<Integer> values = map.values();
        assertEquals(3, values.size(), "Size reflects total entries, not distinct values");
        // Count occurrences of the duplicate value
        long dupCount = values.stream().filter(v -> v == 7).count();
        assertEquals(2, dupCount, "Duplicate value should appear twice in the collection");
    }

    @Test
    void iteratorNextOnEmptyMapThrowsNoSuchElementException() {
        Iterator<Integer> it = map.values().iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty values iterator must throw NoSuchElementException");
    }

    @Test
    void iteratorRemoveAfterExternalModificationThrowsCME() {
        map.put("a", 1);
        map.put("b", 2);
        Iterator<Integer> it = map.values().iterator();
        assertTrue(it.hasNext());
        // advance to first element
        it.next();
        // External structural change (remove a different key)
        map.remove("b");
        assertThrows(ConcurrentModificationException.class, it::remove, "iterator.remove() after external modification must throw CME");
    }

    @Test
    void iteratorRemoveAfterCollectionClearThrowsCME() {
        map.put("x", 10);
        map.put("y", 20);
        Iterator<Integer> it = map.values().iterator();
        assertTrue(it.hasNext());
        // advance
        it.next();
        // Clear the map via the collection view
        map.values().clear();
        assertThrows(ConcurrentModificationException.class, it::remove, "iterator.remove() after collection.clear() must throw CME");
    }
}