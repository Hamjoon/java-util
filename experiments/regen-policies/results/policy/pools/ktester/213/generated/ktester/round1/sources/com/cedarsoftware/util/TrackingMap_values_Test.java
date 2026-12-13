package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_values_Test {

    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the backing map – we do not need any special behaviour here.
        trackingMap = new TrackingMap<>(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid side‑effects between tests (not strictly necessary because a new instance is created each time)
        trackingMap.clear();
    }

//     @Test
//     void valuesReflectCurrentMapContents() {
//         trackingMap.put("one", "1");
//         trackingMap.put("two", "2");
//         trackingMap.put("three", "3");
//         Collection<String> values = trackingMap.values();
//         assertEquals(3, values.size(), "values() size should match map size");
//         assertTrue(values.containsAll(Arrays.asList("1", "2", "3")), "values() should contain all map values");
//     }

//     @Test
//     void valuesUpdateWhenMapChanges() {
//         trackingMap.put("a", "10");
//         Collection<String> values = trackingMap.values();
//         assertEquals(1, values.size());
//         assertTrue(values.contains("10"));
//         // Add a new entry after obtaining the collection
//         trackingMap.put("b", "20");
//         assertEquals(2, values.size(), "values() collection should reflect newly added entry");
//         assertTrue(values.containsAll(Arrays.asList("10", "20")));
//     }

//     @Test
//     void removingThroughValuesCollectionAffectsMap() {
//         trackingMap.put("x", "100");
//         trackingMap.put("y", "200");
//         Collection<String> values = trackingMap.values();
//         // Remove one value via the collection's iterator
//         Iterator<String> it = values.iterator();
//         while (it.hasNext()) {
//             String v = it.next();
//             if (v.equals("100")) {
//                 it.remove();
//                 break;
//             }
//         }
//         // The underlying map must have lost the corresponding entry
//         assertEquals(1, trackingMap.size());
//         assertNull(trackingMap.get("x"));
//         assertEquals("200", trackingMap.get("y"));
//     }

//     @Test
//     void valuesOnEmptyMapIsEmptyCollection() {
//         Collection<String> values = trackingMap.values();
//         assertNotNull(values, "values() should never return null");
//         assertTrue(values.isEmpty(), "values() of an empty map should be empty");
//     }

    @Test
    void valuesCallDoesNotMarkKeysAsUsed() {
        // No keys have been accessed yet
        assertTrue(trackingMap.keysUsed().isEmpty(), "keysUsed should start empty");
        // Call values() – this should *not* count as a key access
        trackingMap.values();
        // Verify that keysUsed is still empty
        assertTrue(trackingMap.keysUsed().isEmpty(), "Calling values() must not affect the set of keys that have been used");
    }

    @Test
    void valuesReturnsEmptyCollectionWhenMapIsEmpty() {
        // The map is already empty from @BeforeEach
//         Collection<String> values = trackingMap.values();
        assertTrue(values.isEmpty(), "Expected empty collection for empty map");
        assertEquals(0, values.size(), "Size should be 0");
    }

//     @Test
//     void valuesContainsExactEntriesAfterPopulation() {
//         trackingMap.put("a", "apple");
//         trackingMap.put("b", "banana");
//         Collection<String> values = trackingMap.values();
//         assertEquals(2, values.size());
//         assertTrue(values.containsAll(Arrays.asList("apple", "banana")), "Values collection must contain exactly the inserted values");
//     }

//     @Test
//     void valuesReflectsNewEntryAfterObtainingCollection() {
//         trackingMap.put("a", "apple");
//         trackingMap.put("b", "banana");
//         Collection<String> values = trackingMap.values();
//         // Add new entry after collection is obtained
//         trackingMap.put("c", "cherry");
//         assertEquals(3, values.size(), "Values collection should reflect newly added entry");
//         assertTrue(values.containsAll(Arrays.asList("apple", "banana", "cherry")));
//     }

//     @Test
//     void removingElementViaValuesIteratorRemovesCorrespondingKey() {
//         trackingMap.put("a", "apple");
//         trackingMap.put("b", "banana");
//         Collection<String> values = trackingMap.values();
//         // Remove "apple" via iterator
//         Iterator<String> it = values.iterator();
//         while (it.hasNext()) {
//             if ("apple".equals(it.next())) {
//                 it.remove();
//                 break;
//             }
//         }
//         assertEquals(1, trackingMap.size());
//         assertFalse(trackingMap.containsKey("a"));
//         assertTrue(trackingMap.containsKey("b"));
//     }

//     @Test
//     void addingDirectlyToValuesCollectionThrowsUnsupportedOperationException() {
//         trackingMap.put("a", "apple");
//         Collection<String> values = trackingMap.values();
//         assertThrows(UnsupportedOperationException.class, () -> values.add("durian"), "Adding to the values view must throw UnsupportedOperationException");
//     }

//     @Test
//     void valuesContainsAndNotContainsBehaviour() {
//         trackingMap.put("a", "apple");
//         trackingMap.put("b", "banana");
//         Collection<String> values = trackingMap.values();
//         assertTrue(values.contains("banana"));
//         assertFalse(values.contains("durian"));
//     }

//     @Test
//     void clearOnValuesCollectionClearsUnderlyingMap() {
//         trackingMap.put("a", "apple");
//         trackingMap.put("b", "banana");
//         Collection<String> values = trackingMap.values();
//         values.clear();
//         assertTrue(values.isEmpty(), "Values collection should be empty after clear()");
//         assertTrue(trackingMap.isEmpty(), "Underlying map should be empty after clear() on values view");
//     }

//     @Test
//     void duplicateValuesArePreservedInValuesCollection() {
//         trackingMap.put("a", "x");
//         trackingMap.put("b", "x");
//         trackingMap.put("c", "y");
//         Collection<String> values = trackingMap.values();
//         assertEquals(3, values.size(), "Size must reflect all entries, including duplicate values");
//         // Removing a single "x" should reduce size by one but still leave another "x"
//         assertTrue(values.remove("x"));
//         assertEquals(2, values.size());
//         assertTrue(values.contains("x"));
//     }

//     @Test
//     void nullValueIsPresentAndRemovableViaValuesCollection() {
//         trackingMap.put("a", null);
//         trackingMap.put("b", "banana");
//         Collection<String> values = trackingMap.values();
//         assertTrue(values.contains(null), "Values collection should contain null");
//         assertTrue(values.remove(null), "Removing null should succeed");
//         assertFalse(values.contains(null));
//         assertFalse(trackingMap.containsKey("a"));
//     }

//     @Test
//     void valuesMethodReturnsSameObjectOnRepeatedCalls() {
//         Collection<String> first = trackingMap.values();
//         Collection<String> second = trackingMap.values();
//         assertSame(first, second, "Repeated calls to values() must return the same collection instance");
//     }

//     @Test
//     void iteratorRemoveBeforeNextThrowsIllegalStateException() {
//         trackingMap.put("a", "apple");
//         Collection<String> values = trackingMap.values();
//         Iterator<String> it = values.iterator();
//         assertThrows(IllegalStateException.class, it::remove, "Calling iterator.remove() before next() must throw IllegalStateException");
//     }

//     @Test
//     void toArrayContainsAllMapValues() {
//         trackingMap.put("a", "apple");
//         trackingMap.put("b", "banana");
//         Object[] array = trackingMap.values().toArray();
//         assertEquals(2, array.length);
//         List<Object> list = Arrays.asList(array);
//         assertTrue(list.containsAll(Arrays.asList("apple", "banana")), "toArray() must contain exactly the map's values (order not significant)");
//     }

//     @Test
//     void removeValueFromCollectionUpdatesMap() {
//         trackingMap.put("a", "apple");
//         trackingMap.put("b", "banana");
//         Collection<String> values = trackingMap.values();
//         assertTrue(values.remove("banana"));
//         assertEquals(1, trackingMap.size());
//         assertFalse(trackingMap.containsKey("b"));
//         assertTrue(trackingMap.containsKey("a"));
//     }

    @Test
    void valuesThrowsNullPointerExceptionWhenInternalMapIsNull() {
        // Force internalMap to null via public setter
        trackingMap.setWrappedMap(null);
        assertThrows(NullPointerException.class, () -> trackingMap.values(), "Calling values() when internal map is null should throw NPE");
    }

//     @Test
//     void iteratorRemoveOnUnmodifiableValuesThrowsUnsupportedOperationException() {
//         Map<String, String> base = new HashMap<>();
//         base.put("a", "apple");
//         base.put("b", "banana");
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(base);
//         trackingMap.setWrappedMap(unmodifiable);
//         Collection<String> values = trackingMap.values();
//         Iterator<String> it = values.iterator();
//         // Advance to first element
//         assertTrue(it.hasNext());
//         it.next();
//         // remove should fail because underlying collection is unmodifiable
//         assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() on values view of an unmodifiable map must throw UnsupportedOperationException");
//     }

//     @Test
//     void valuesPropagationOfUnsupportedOperationExceptionFromCustomMap() {
//         // Custom map whose values() throws immediately
//         Map<String, String> badMap = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, String>> entrySet() {
//                 return Collections.emptySet();
//             }
// 
//             @Override
//             public Collection<String> values() {
//                 throw new UnsupportedOperationException("values not supported");
//             }
//         };
//         trackingMap.setWrappedMap(badMap);
//         assertThrows(UnsupportedOperationException.class, () -> trackingMap.values(), "values() should propagate UnsupportedOperationException from the wrapped map");
//     }
}