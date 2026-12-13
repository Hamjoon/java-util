package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.function.BiFunction;
import java.util.function.Function;

class AbstractConcurrentNullSafeMap_values_Test {

    private TestConcurrentNullSafeMap<String, String> map;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap() {
            super(new ConcurrentHashMap<>());
        }

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> map) {
            super(map);
        }
    }

    /**
     * Subclass that deliberately passes {@code null} as the backing map – used for the NPE test.
     */
    private static class NullBackingMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullBackingMap() {
            super(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestConcurrentNullSafeMap<>();
        // Populate with a mixture of null and non‑null keys/values.
        // null key, non‑null value
        map.put(null, "nullKeyValue");
        // non‑null key, null value
        map.put("keyWithNullValue", null);
        // regular entry
        map.put("regularKey", "regularValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh map.
        map.clear();
    }

    @Test
    void valuesCollectionReflectsAllEntriesAndUnmasksNulls() {
        Collection<String> values = map.values();
        // Size must match the number of entries put in setup.
        assertEquals(3, values.size(), "values() size should reflect map size");
        // The collection should contain the three expected values, including a null.
        List<String> valueList = new ArrayList<>(values);
        assertTrue(valueList.contains("nullKeyValue"));
        assertTrue(valueList.contains(null));
        assertTrue(valueList.contains("regularValue"));
    }

    @Test
    void valuesIteratorReturnsUnmaskedValuesAndSupportsRemove() {
        Collection<String> values = map.values();
        Iterator<String> iterator = values.iterator();
        // Collect values while iterating.
        List<String> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            String v = iterator.next();
            iterated.add(v);
            // Remove the entry whose value equals "nullKeyValue"
            if ("nullKeyValue".equals(v)) {
                iterator.remove();
            }
        }
        // Verify iteration produced the same three elements (order is not guaranteed).
        assertEquals(3, iterated.size());
        assertTrue(iterated.contains("nullKeyValue"));
        assertTrue(iterated.contains(null));
        assertTrue(iterated.contains("regularValue"));
        // After removal, the map must no longer contain the removed value.
        assertFalse(map.containsValue("nullKeyValue"));
        assertEquals(2, map.size());
    }

    @Test
    void valuesContainsWorksWithNullAndNonNull() {
        Collection<String> values = map.values();
        assertTrue(values.contains("regularValue"));
        assertTrue(values.contains(null));
        assertFalse(values.contains("nonexistent"));
    }

    @Test
    void valuesClearEmptiesUnderlyingMap() {
        Collection<String> values = map.values();
        // Ensure map is populated before clear.
        assertFalse(values.isEmpty());
        values.clear();
        // The clear operation should affect the underlying map.
        assertTrue(values.isEmpty());
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Iterator returns all values (including null) in some order")
    void iteratorReturnsAllValuesIncludingNull() {
        // Setup a map with known entries.
        TestConcurrentNullSafeMap<String, Integer> intMap = new TestConcurrentNullSafeMap<>();
        intMap.put("a", 1);
        intMap.put("b", null);
        intMap.put("c", 3);
        Collection<Integer> values = intMap.values();
        Iterator<Integer> it = values.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        // Verify we received exactly three elements, containing 1, null and 3.
        assertEquals(3, collected.size(), "Iterator should return three elements");
        assertTrue(collected.contains(1));
        assertTrue(collected.contains(null));
        assertTrue(collected.contains(3));
    }

    @Test
    @DisplayName("Empty map iterator hasNext() false and next() throws")
    void emptyIteratorBehavior() {
        TestConcurrentNullSafeMap<String, String> emptyMap = new TestConcurrentNullSafeMap<>();
        // ensure empty
        emptyMap.clear();
        Iterator<String> it = emptyMap.values().iterator();
        assertFalse(it.hasNext(), "hasNext() must be false for an empty collection");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator should throw");
    }

    @Test
    @DisplayName("Iterator.remove() deletes the corresponding entry")
    void iteratorRemoveDeletesEntry() {
        TestConcurrentNullSafeMap<String, Integer> singleMap = new TestConcurrentNullSafeMap<>();
        singleMap.put("x", 42);
        Iterator<Integer> it = singleMap.values().iterator();
        assertTrue(it.hasNext());
        Integer val = it.next();
        assertEquals(42, val);
        // should delete the entry
        it.remove();
        assertTrue(singleMap.isEmpty(), "Map should be empty after iterator.remove()");
        assertEquals(0, singleMap.values().size(), "values() collection size should be 0");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling remove() before next() throws IllegalStateException")
    void iteratorRemoveBeforeNextThrows() {
        Iterator<String> it = map.values().iterator();
        assertThrows(IllegalStateException.class, it::remove, "remove() without a preceding next() must throw IllegalStateException");
    }

    @Test
    @DisplayName("Consecutive remove() calls without intervening next() throw IllegalStateException")
    void iteratorConsecutiveRemoveThrows() {
        Iterator<String> it = map.values().iterator();
        assertTrue(it.hasNext());
        // first element
        it.next();
        // first remove – ok
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without next() must throw IllegalStateException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "size() returns {0} for a map with {1} entries")
    @CsvSource({ "3, nonEmpty", "0, empty" })
    void sizeBehavior(int expectedSize, String scenario) {
        TestConcurrentNullSafeMap<String, String> sizeMap = new TestConcurrentNullSafeMap<>();
        if ("nonEmpty".equals(scenario)) {
            sizeMap.put("k1", "v1");
            sizeMap.put("k2", "v2");
            sizeMap.put("k3", "v3");
        }
        // else leave empty
        assertEquals(expectedSize, sizeMap.values().size(), "values().size() should reflect the number of entries");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("contains() works for present and absent values, including null")
    void containsVariousValues() {
        TestConcurrentNullSafeMap<String, Integer> intMap = new TestConcurrentNullSafeMap<>();
        intMap.put("k", 123);
        intMap.put("nullVal", null);
        Collection<Integer> values = intMap.values();
        assertTrue(values.contains(123), "Should contain existing value 123");
        assertFalse(values.contains(999), "Should not contain absent value 999");
        assertTrue(values.contains(null), "Should contain null value");
    }

    @Test
    @DisplayName("contains() with incompatible type throws ClassCastException")
    void containsIncompatibleTypeThrows() {
        // Map with Integer values.
        TestConcurrentNullSafeMap<String, Integer> intMap = new TestConcurrentNullSafeMap<>();
        intMap.put("intKey", 1);
        Collection<Integer> values = intMap.values();
        // The cast inside contains() will fail.
        assertThrows(ClassCastException.class, () -> values.contains("incompatible-type"));
    }

    @Test
    @DisplayName("contains() with wrong object type for Double values throws ClassCastException")
    void containsWrongObjectTypeForDoubleThrows() {
        TestConcurrentNullSafeMap<String, Double> doubleMap = new TestConcurrentNullSafeMap<>();
        doubleMap.put("d", 2.5);
        Collection<Double> values = doubleMap.values();
        assertThrows(ClassCastException.class, () -> values.contains(new Object()));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clear() empties the underlying map and iterator reflects emptiness")
    void clearEmptiesMapAndIterator() {
        // ensure more than the default three entries
        map.put("extra", "extraValue");
        Collection<String> values = map.values();
        values.clear();
        assertTrue(values.isEmpty(), "values() collection should be empty after clear()");
        assertTrue(map.isEmpty(), "Underlying map should be empty after clear()");
        assertEquals(0, map.size());
        Iterator<String> it = values.iterator();
        assertFalse(it.hasNext(), "Iterator must report no elements after clear()");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling values() when internalMap is null throws NullPointerException")
    void valuesWithNullInternalMapThrowsNPE() {
        NullBackingMap<String, String> nullMap = new NullBackingMap<>();
        assertThrows(NullPointerException.class, nullMap::values, "values() should throw NPE when internalMap is null");
    }
}
