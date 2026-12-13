package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mockito;
import java.util.function.BiFunction;
import java.util.function.Function;

class AbstractConcurrentNullSafeMap_values_Test {

    private TestMap map;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Subclass that deliberately receives a null backing map – used for NPE test.
     */
    private static class NullBackingMap extends AbstractConcurrentNullSafeMap<String, String> {

        NullBackingMap() {
            super(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing store
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        map = new TestMap(backing);
        // Populate with a mixture of null and non‑null keys/values
        // null key, non‑null value
        map.put(null, "nullKey");
        // non‑null key, null value
        map.put("key", null);
        // regular entry
        map.put("a", "b");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure map is cleared after each test to avoid cross‑test contamination
        map.clear();
    }

    @Test
    void valuesCollectionReflectsUnderlyingMap() {
        Collection<String> values = map.values();
        // Size must match the number of entries in the map
        assertEquals(3, values.size(), "values() size should equal map size");
        // The collection must contain the expected values, including null
        assertTrue(values.contains("nullKey"));
        assertTrue(values.contains(null));
        assertTrue(values.contains("b"));
    }

    @Test
    void iteratorReturnsUnmaskedValuesAndSupportsRemove() {
        Collection<String> values = map.values();
        Iterator<String> it = values.iterator();
        // Collect values while removing the first encountered entry
        List<String> iterated = new ArrayList<>();
        if (it.hasNext()) {
            iterated.add(it.next());
            // remove the entry that was just returned
            it.remove();
        }
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // After one removal, map size should be reduced by one
        assertEquals(2, map.size(), "Map size should be reduced after iterator.remove()");
        // The removed value must no longer be present in the map
        for (String removedCandidate : Arrays.asList("nullKey", null, "b")) {
            if (!iterated.contains(removedCandidate)) {
                assertFalse(map.containsValue(removedCandidate), "Removed value should not be present in the map");
                break;
            }
        }
        // Remaining values collection must still contain the other two values
        Collection<String> remaining = map.values();
        assertEquals(2, remaining.size());
        for (String v : iterated) {
            assertTrue(remaining.contains(v));
        }
    }

    @Test
    void clearOnValuesCollectionClearsMap() {
        Collection<String> values = map.values();
        assertFalse(map.isEmpty(), "Map should not be empty before clear");
        values.clear();
        assertTrue(map.isEmpty(), "Map should be empty after values().clear()");
        assertTrue(values.isEmpty(), "Values collection should be empty after clear");
    }

    @Test
    void containsWorksForNullAndNonNullValues() {
        Collection<String> values = map.values();
        // Direct containment checks
        assertTrue(values.contains(null), "Values collection must report containment of null");
        assertTrue(values.contains("nullKey"), "Values collection must report containment of 'nullKey'");
        assertTrue(values.contains("b"), "Values collection must report containment of 'b'");
        // Negative case
        assertFalse(values.contains("missing"));
    }

//     @Test
//     void iteratorTraversalPreservesOrderAndUnmasksNull() {
//         // Mock a backing map that returns a deterministic values collection
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockedBacking = mock(ConcurrentMap.class);
//         Collection<Object> mockedValues = Arrays.asList(1, null, 3);
//         when(mockedBacking.values()).thenReturn(mockedValues);
//         // maskNullValue is protected – we rely on the real implementation in AbstractConcurrentNullSafeMap
//         TestMap testMap = new TestMap(mockedBacking);
//         // The map is declared as <String,String> but we are only interested in the raw values here.
//         @SuppressWarnings("unchecked")
//         Collection<Integer> values = (Collection<Integer>) (Collection<?>) testMap.values();
//         List<Integer> iterated = new ArrayList<>();
//         for (Integer v : values) {
//             iterated.add(v);
//         }
//         // Expected order must match the mocked collection order, and null must be unmasked to null
//         assertEquals(Arrays.asList(1, null, 3), iterated);
//     }

//     @Test
//     void iteratorTerminationBehavior() {
//         // Same mocked backing map as previous test
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockedBacking = mock(ConcurrentMap.class);
//         Collection<Object> mockedValues = Arrays.asList("x", "y");
//         when(mockedBacking.values()).thenReturn(mockedValues);
//         TestMap testMap = new TestMap(mockedBacking);
//         Iterator<String> it = (Iterator<String>) (Iterator<?>) testMap.values().iterator();
//         // Consume both elements
//         assertTrue(it.hasNext());
//         assertEquals("x", it.next());
//         assertTrue(it.hasNext());
//         assertEquals("y", it.next());
//         // After last element: hasNext() false, next() throws NoSuchElementException
//         assertFalse(it.hasNext());
//         assertThrows(NoSuchElementException.class, it::next);
//     }

    @Test
    void iteratorRemoveDeletesEntryFromMap() {
        // Real map with two entries
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        backing.put("x", 10);
        backing.put("y", 20);
        TestMap testMap = new TestMap(backing);
        @SuppressWarnings("unchecked")
        Iterator<Integer> it = (Iterator<Integer>) (Iterator<?>) testMap.values().iterator();
        assertTrue(it.hasNext());
        assertEquals(10, it.next());
        // should delete entry "x"
        it.remove();
        assertEquals(1, backing.size(), "Backing map size should be 1 after remove");
        assertEquals(1, testMap.values().size(), "Values collection size should reflect removal");
        assertFalse(testMap.values().contains(10), "Removed value must not be present");
    }

    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        Iterator<String> it = map.values().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw");
    }

    @ParameterizedTest
    @ValueSource(strings = { "nullPresent", "nullAbsent" })
    void containsNullValueScenarios(String scenario) {
        // Build a fresh map for each scenario
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        TestMap testMap = new TestMap(backing);
        if ("nullPresent".equals(scenario)) {
            testMap.put("k1", null);
            testMap.put("k2", "val");
            assertTrue(testMap.values().contains(null), "Should contain null when a null value is stored");
        } else {
            testMap.put("k1", "a");
            testMap.put("k2", "b");
            assertFalse(testMap.values().contains(null), "Should not contain null when no null value is stored");
        }
    }

    @Test
    void containsNonExistentValueReturnsFalse() {
        map.put("k", "v");
        assertFalse(map.values().contains("missing"));
    }

    @Test
    void clearEmptiesMapAndSubsequentIteratorIsEmpty() {
        Collection<String> values = map.values();
        values.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear()");
        Iterator<String> it = values.iterator();
        assertFalse(it.hasNext(), "Iterator must have no elements after clear()");
    }

    @Test
    void sizeReflectsRemovalsPerformedViaIterator() {
        // Map with three entries
        map.put("x", "1");
        map.put("y", "2");
        map.put("z", "3");
        Iterator<String> it = map.values().iterator();
        // Advance twice
        assertTrue(it.hasNext());
        // first value
        it.next();
        assertTrue(it.hasNext());
        // second value
        it.next();
        // Remove the second value
        it.remove();
        // Size should now be 2
        assertEquals(2, map.values().size(), "Size must reflect removal via iterator");
        assertEquals(2, map.size(), "Underlying map size must also reflect removal");
    }

    @Test
    void valuesThrowsNullPointerExceptionWhenInternalMapIsNull() {
        NullBackingMap nullMap = new NullBackingMap();
        assertThrows(NullPointerException.class, nullMap::values, "Calling values() with a null internalMap should throw NPE");
    }

    @Test
    void containsThrowsClassCastExceptionWhenArgumentIsWrongType() {
        // Map with a String value
        map.put("k", "stringValue");
        // The contains implementation casts the argument to V (String) before masking
        assertThrows(ClassCastException.class, () -> map.values().contains(123), "Calling contains() with an incompatible type should throw ClassCastException");
    }

//     @Test
//     void clearPropagatesUnsupportedOperationExceptionFromBackingMap() {
//         // Mock a backing map whose clear() throws UOE
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockedBacking = mock(ConcurrentMap.class);
//         doThrow(new UnsupportedOperationException("clear not supported")).when(mockedBacking).clear();
//         TestMap testMap = new TestMap(mockedBacking);
//         Collection<String> values = testMap.values();
//         assertThrows(UnsupportedOperationException.class, values::clear, "clear() on values() should propagate UnsupportedOperationException from internal map");
//     }

//     @Test
//     void iteratorRemovePropagatesUnsupportedOperationExceptionFromBackingIterator() {
//         // Mock iterator that throws UOE on remove()
//         Iterator<Object> mockedIter = mock(Iterator.class);
//         when(mockedIter.hasNext()).thenReturn(true, false);
//         when(mockedIter.next()).thenReturn("value");
//         doThrow(new UnsupportedOperationException("remove not supported")).when(mockedIter).remove();
//         // Mock values collection to return the mocked iterator
//         Collection<Object> mockedValues = mock(Collection.class);
//         when(mockedValues.iterator()).thenReturn(mockedIter);
//         // Mock backing map to return mocked values collection
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockedBacking = mock(ConcurrentMap.class);
//         when(mockedBacking.values()).thenReturn(mockedValues);
//         TestMap testMap = new TestMap(mockedBacking);
//         Iterator<String> it = (Iterator<String>) (Iterator<?>) testMap.values().iterator();
//         // First call to next() succeeds
//         assertTrue(it.hasNext());
//         assertEquals("value", it.next());
//         // remove() should propagate the exception from the underlying iterator
//         assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must propagate UnsupportedOperationException from backing iterator");
//     }
}