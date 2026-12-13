package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.ConcurrentModificationException;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
class CompactMap_values_Test {

    private CompactMap<String, Integer> map;

    /**
     * Forces the copy‑iterator path (useCopyIterator() → true).
     */
    private static class CopyIteratorMap extends CompactMap<String, Integer> {

        @Override
        protected boolean useCopyIterator() {
            return true;
        }
    }

    /**
     * Forces the compact‑iterator path (useCopyIterator() → false).
     */
    private static class CompactIteratorMap extends CompactMap<String, Integer> {

        @Override
        protected boolean useCopyIterator() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh map
        map = null;
    }

    @Test
    void valuesCollectionReflectsMapSizeAndContents() {
        Collection<Integer> values = map.values();
        // size must match map size
        assertEquals(map.size(), values.size(), "values().size() should equal map.size()");
        // collection must contain all inserted values
        List<Integer> expected = Arrays.asList(1, 2, 3);
        assertTrue(values.containsAll(expected), "values() should contain all map values");
        // iterator should return each value exactly once
        Set<Integer> iterated = new HashSet<>();
        for (Integer v : values) {
            iterated.add(v);
        }
        assertEquals(new HashSet<>(expected), iterated, "Iterator should traverse all values");
    }

    @Test
    void valuesClearEmptiesTheMap() {
        Collection<Integer> values = map.values();
        // clear via the collection view
        values.clear();
        // map must now be empty
        assertTrue(map.isEmpty(), "Clearing values() collection should empty the map");
        assertEquals(0, values.size(), "Values collection size should be 0 after clear");
    }

    @Test
    void valuesOnEmptyMapBehavesCorrectly() {
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        Collection<Integer> values = emptyMap.values();
        assertTrue(values.isEmpty(), "Values collection of an empty map should be empty");
        assertEquals(0, values.size(), "Size of values collection for empty map should be 0");
        // clearing an already empty collection should remain empty and not throw
        assertDoesNotThrow(values::clear);
        assertTrue(emptyMap.isEmpty(), "Map should remain empty after clearing its values collection");
    }

    @Test
    void iteratorSelection_copyIteratorPath() throws Exception {
        CompactMap<String, Integer> copyMap = new CopyIteratorMap();
        copyMap.put("a", 10);
        copyMap.put("b", 20);
        Iterator<Integer> it = copyMap.values().iterator();
        // Find the inner class named CopyValueIterator via reflection
        Class<?> copyIterClass = null;
        for (Class<?> c : CompactMap.class.getDeclaredClasses()) {
            if (c.getSimpleName().equals("CopyValueIterator")) {
                copyIterClass = c;
                break;
            }
        }
        assertNotNull(copyIterClass, "CopyValueIterator class should exist");
        assertTrue(copyIterClass.isInstance(it), "When useCopyIterator() returns true, iterator must be a CopyValueIterator");
    }

    @Test
    void iteratorSelection_compactIteratorPath() throws Exception {
        CompactMap<String, Integer> compactMap = new CompactIteratorMap();
        compactMap.put("x", 1);
        compactMap.put("y", 2);
        Iterator<Integer> it = compactMap.values().iterator();
        // Find the inner class named CompactValueIterator via reflection
        Class<?> compactIterClass = null;
        for (Class<?> c : CompactMap.class.getDeclaredClasses()) {
            if (c.getSimpleName().equals("CompactValueIterator")) {
                compactIterClass = c;
                break;
            }
        }
        assertNotNull(compactIterClass, "CompactValueIterator class should exist");
        assertTrue(compactIterClass.isInstance(it), "When useCopyIterator() returns false, iterator must be a CompactValueIterator");
    }

    @Test
    void iteratorOnEmptyCollection_behavesCorrectly() {
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        Iterator<Integer> it = emptyMap.values().iterator();
        assertFalse(it.hasNext(), "Iterator of empty collection must report hasNext() == false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on empty iterator must throw NoSuchElementException");
    }

//     @ParameterizedTest
//     @EnumSource(value = IteratorPath.class)
//     void iteratorTraversesAllValues(IteratorPath path) {
//         CompactMap<String, Integer> testMap = path.createMap();
//         testMap.put("one", 1);
//         testMap.put("two", 2);
//         testMap.put("three", 3);
//         testMap.put("four", 4);
//         Iterator<Integer> it = testMap.values().iterator();
//         Set<Integer> seen = new HashSet<>();
//         while (it.hasNext()) {
//             seen.add(it.next());
//         }
//         assertEquals(Set.of(1, 2, 3, 4), seen, "Iterator must return each inserted value exactly once (order not required)");
//     }

    @Test
    void iteratorRemove_updatesMap() {
        Iterator<Integer> it = map.values().iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // e.g., 1
        Integer first = it.next();
        // remove the entry that produced this value
        it.remove();
        // The map must no longer contain the corresponding key/value
        assertFalse(map.containsValue(first), "Map must not contain the removed value");
        assertEquals(2, map.size(), "Map size must decrease by one after iterator.remove()");
        // The values collection must also reflect the removal
        assertFalse(map.values().contains(first), "Values collection must not contain the removed value");
    }

    @Test
    void iteratorRemove_beforeNext_throwsIllegalStateException() {
        Iterator<Integer> it = map.values().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemove_doubleRemove_throwsIllegalStateException() {
        Iterator<Integer> it = map.values().iterator();
        assertTrue(it.hasNext());
        it.next();
        // first removal – ok
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without an intervening next() must throw IllegalStateException");
    }

    @Test
    void concurrentModification_copyIteratorPath() {
        CompactMap<String, Integer> copyMap = new CopyIteratorMap();
        copyMap.put("a", 1);
        copyMap.put("b", 2);
        Iterator<Integer> it = copyMap.values().iterator();
        // Modify the map after iterator creation
        copyMap.put("c", 3);
        // The next call must detect the structural change
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw CME when map is modified after iterator creation (copy path)");
    }

    @Test
    void concurrentModification_compactIteratorPath() {
        CompactMap<String, Integer> compactMap = new CompactIteratorMap();
        compactMap.put("x", 10);
        compactMap.put("y", 20);
        Iterator<Integer> it = compactMap.values().iterator();
        // Direct removal from the map
        compactMap.remove("x");
        // The iterator must now fail on next()
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw CME when underlying entry is removed (compact path)");
    }

    @Test
    void iteratorNextAfterDirectRemoval_throwsCME() {
        // Use default map (iterator path depends on internal state)
        Iterator<Integer> it = map.values().iterator();
        // Remove an entry directly from the map before calling next()
        map.remove("two");
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw CME if the underlying entry is removed directly from the map");
    }
}