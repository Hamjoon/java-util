package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_values_Test {

    private TestConcurrentNullSafeMap<String, String> map;

    private TestConcurrentNullSafeMap<String, String> stringMap;

    private TestConcurrentNullSafeMap<String, Integer> intMap;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain ConcurrentHashMap as the backing store.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        stringMap = new TestConcurrentNullSafeMap<>(backing);
        intMap = new TestConcurrentNullSafeMap<>(new ConcurrentHashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map.
        stringMap.clear();
        intMap.clear();
    }

    private static Stream<Arguments> provideContainsScenarios() {
        return Stream.of(// present integer
        Arguments.of(42, true), // absent integer
        Arguments.of(99, false), // present null
        Arguments.of(null, true), // type mismatch (Double vs Integer)
        Arguments.of(42.0, false));
    }

    @Test
    void valuesCollectionIsEmptyWhenMapIsEmpty() {
        Collection<String> values = stringMap.values();
        assertTrue(values.isEmpty(), "Values collection should be empty for an empty map");
        assertEquals(0, values.size(), "Size should be 0 for an empty map");
    }

    @Test
    void valuesCollectionReflectsPutEntriesIncludingNulls() {
        stringMap.put("a", "alpha");
        // null value is allowed
        stringMap.put("b", null);
        // null key is allowed
        stringMap.put(null, "nullKey");
        Collection<String> values = stringMap.values();
        // Size must match the number of entries
        assertEquals(3, values.size(), "Values size should match map size");
        // contains must work for regular and null values
        assertTrue(values.contains("alpha"));
        assertTrue(values.contains(null));
        assertTrue(values.contains("nullKey"));
        // The collection should not contain a value that was never added
        assertFalse(values.contains("beta"));
    }

    @Test
    void iteratorReturnsAllValuesAndSupportsRemove() {
        stringMap.put("k1", "v1");
        stringMap.put("k2", "v2");
        stringMap.put("k3", null);
        Collection<String> values = stringMap.values();
        Iterator<String> it = values.iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            String v = it.next();
            // capture the values we see
            seen.add(v);
            // remove the first element we encounter
            if ("v1".equals(v) || "v2".equals(v) || v == null) {
                it.remove();
                break;
            }
        }
        // After removal, the underlying map must have one fewer entry
        assertEquals(2, stringMap.size(), "Map size should be reduced after iterator.remove()");
        // The remaining values collection must reflect the removal
        Collection<String> remainingValues = stringMap.values();
        assertEquals(2, remainingValues.size());
        // Ensure the removed value is no longer present
        for (String removed : seen) {
            if (removed != null && (removed.equals("v1") || removed.equals("v2"))) {
                assertFalse(remainingValues.contains(removed));
            }
        }
    }

    @Test
    void clearViaValuesCollectionClearsUnderlyingMap() {
        stringMap.put("x", "X");
        stringMap.put("y", "Y");
        stringMap.put(null, null);
        assertFalse(stringMap.isEmpty(), "Map should not be empty before clear");
        // Clear using the collection view
        stringMap.values().clear();
        assertTrue(stringMap.isEmpty(), "Map should be empty after values().clear()");
        assertEquals(0, stringMap.size(), "Size should be 0 after clear");
    }

    @Test
    void containsUsesMaskingLogicCorrectly() {
        // Put a null value – internally it will be masked
        stringMap.put("nullValKey", null);
        // The values collection should report that it contains null
        assertTrue(stringMap.values().contains(null), "Values collection must report containing null");
        // It must not report a non‑null value that is not present
        assertFalse(stringMap.values().contains("something"));
    }

    /**
     * Iterator behavior – non‑empty map
     */
    @Test
    void iteratorYieldsAllValuesInNonEmptyMap() {
        // Populate map with {"a"→1, "b"→2}
        intMap.put("a", 1);
        intMap.put("b", 2);
        Collection<Integer> values = intMap.values();
        Iterator<Integer> it = values.iterator();
        // before first element
        assertTrue(it.hasNext(), "hasNext() should be true before first element");
        Integer first = it.next();
        assertNotNull(first);
        // after first element
        assertTrue(it.hasNext(), "hasNext() should be true after first element");
        Integer second = it.next();
        assertNotNull(second);
        // after last element
        assertFalse(it.hasNext(), "hasNext() should be false after last element");
        // order is not guaranteed – just verify the set of values
        Set<Integer> seen = new HashSet<>(Arrays.asList(first, second));
        assertEquals(Set.of(1, 2), seen, "Iterator should have yielded 1 and 2 (any order)");
    }

    /**
     * Iterator behavior – null value handling
     */
    @Test
    void iteratorReturnsNullForStoredNullValue() {
        stringMap.put("c", null);
        Iterator<String> it = stringMap.values().iterator();
        assertTrue(it.hasNext(), "Iterator should have a next element");
        assertNull(it.next(), "Iterator.next() must return null for a stored null value");
    }

    /**
     * Iterator behavior – empty map
     */
    @Test
    void iteratorHasNextIsFalseWhenMapIsEmpty() {
        Iterator<String> it = stringMap.values().iterator();
        assertFalse(it.hasNext(), "hasNext() must be false for an empty map");
    }

    /**
     * Iterator behavior – remove operation
     */
    @Test
    void iteratorRemoveDecreasesUnderlyingMapSize() {
        intMap.put("x", 10);
        intMap.put("y", 20);
        Iterator<Integer> it = intMap.values().iterator();
        assertTrue(it.hasNext());
        // should be 10 or 20
        Integer val = it.next();
        // remove the entry that produced this value
        it.remove();
        assertEquals(1, intMap.size(), "Map size should be 1 after iterator.remove()");
        // the removed key must no longer be present
        assertFalse(intMap.containsValue(val), "Removed value must no longer be present");
    }

    /**
     * size() method of the values collection
     */
    @Test
    void valuesCollectionSizeReflectsNumberOfEntries() {
        stringMap.put("k1", "v1");
        stringMap.put("k2", "v2");
        stringMap.put("k3", "v3");
        assertEquals(3, stringMap.values().size(), "size() should return 3 after three puts");
    }

    /**
     * contains() method – various scenarios
     */
    @ParameterizedTest
    @MethodSource("provideContainsScenarios")
    void containsMethodBehavesAsSpecified(Object query, boolean expected) {
        // Prepare map: one entry with value 42 (Integer) and a null value
        intMap.put("k", 42);
        intMap.put("nullKey", null);
        Collection<Integer> values = intMap.values();
        assertEquals(expected, values.contains(query), "values().contains(" + query + ") should be " + expected);
    }

    /**
     * clear() method of the values collection
     */
    @Test
    void clearViaValuesCollectionEmptiesMap() {
        stringMap.put("a", "A");
        stringMap.put("b", "B");
        stringMap.put("c", "C");
        stringMap.values().clear();
        assertTrue(stringMap.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, stringMap.values().size(), "values().size() must be 0 after clear()");
    }

    /**
     * Iterator behavior – NoSuchElementException on next past end
     */
    @Test
    void iteratorThrowsNoSuchElementExceptionWhenExhausted() {
        intMap.put("only", 1);
        Iterator<Integer> it = intMap.values().iterator();
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
    }

    /**
     * Iterator behavior – IllegalStateException on remove before next
     */
    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        stringMap.put("x", "X");
        Iterator<String> it = stringMap.values().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    /**
     * Live view – modifications after obtaining collection are reflected
     */
    @Test
    void valuesCollectionIsLiveViewOfMap() {
        stringMap.put("first", "one");
        stringMap.put("second", "two");
        // capture view
        Collection<String> values = stringMap.values();
        // add a third entry after view creation
        stringMap.put("third", "three");
        assertEquals(3, values.size(), "Live view must reflect new entry, size should be 3");
        assertTrue(values.contains("three"), "Live view must contain newly added value");
    }

    /**
     * values() returns distinct collection instances
     */
    @Test
    void valuesMethodReturnsDifferentInstances() {
        stringMap.put("a", "A");
        Collection<String> first = stringMap.values();
        Collection<String> second = stringMap.values();
        assertNotSame(first, second, "Two calls to values() must return distinct collection objects");
        // but they must expose the same data
        assertEquals(first.size(), second.size(), "Both collections must have same size");
        assertTrue(first.containsAll(second) && second.containsAll(first), "Both collections must contain the same elements");
    }

    /**
     * clear() on already empty map (idempotent)
     */
    @Test
    void clearOnEmptyMapIsIdempotent() {
        assertTrue(stringMap.isEmpty(), "Precondition: map is empty");
        // should not throw
        stringMap.values().clear();
        assertTrue(stringMap.isEmpty(), "Map should remain empty after clear()");
        assertEquals(0, stringMap.values().size(), "Size must stay 0");
    }

    /**
     * size() after iterator remove
     */
    @Test
    void sizeReflectsRemovalViaIterator() {
        stringMap.put("a", "A");
        stringMap.put("b", "B");
        Iterator<String> it = stringMap.values().iterator();
        assertTrue(it.hasNext());
        // consume first value
        it.next();
        // remove its entry
        it.remove();
        assertEquals(1, stringMap.values().size(), "Collection size must be 1 after iterator.remove()");
        assertEquals(1, stringMap.size(), "Underlying map size must also be 1");
    }
}