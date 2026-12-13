package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Array;

class CaseInsensitiveMap_entrySet_Test {

    private CaseInsensitiveMap<String, String> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
        map.put("One", "Two");
        map.put("Three", "Four");
        map.put("Five", "Six");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared for the next test
        map.clear();
    }

    @Test
    void entrySetSizeMatchesMapSize() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals(3, entrySet.size(), "Entry set size should reflect the number of map entries");
    }

    @Test
    void entrySetIterationPreservesOriginalKeyCase() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, String> e : entrySet) {
            keys.add(e.getKey());
        }
        // The original case of the keys must be present
        assertTrue(keys.containsAll(Arrays.asList("One", "Three", "Five")), "Iterator should return entries with original key case");
    }

    @Test
    void entrySetContainsWorksCaseInsensitively() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Same key/value but different case for the key
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>("ONE", "Two");
        assertTrue(entrySet.contains(entry), "Entry set should contain entry with case‑insensitive key match");
        // Wrong value should result in false
        Map.Entry<String, String> wrongValue = new AbstractMap.SimpleEntry<>("ONE", "Wrong");
        assertFalse(entrySet.contains(wrongValue), "Entry set should not contain entry with mismatching value");
    }

    @Test
    void entrySetToArrayReturnsCorrectElements() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Object[] array = entrySet.toArray();
        assertEquals(3, array.length, "toArray() length must match entry set size");
        for (Object o : array) {
            assertTrue(o instanceof Map.Entry, "Elements returned by toArray() must be Map.Entry");
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            // Verify that the map can retrieve the value using the key (case‑insensitive)
            assertEquals(map.get(e.getKey()), e.getValue(), "Entry value must correspond to the map's stored value");
            // The concrete class should be the internal CaseInsensitiveEntry wrapper
            assertTrue(e.getClass().getSimpleName().contains("CaseInsensitiveEntry"), "Entry should be wrapped by CaseInsensitiveEntry");
        }
    }

    @Test
    void entrySetRemoveDeletesEntryFromMap() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> toRemove = new AbstractMap.SimpleEntry<>("ONE", "Two");
        boolean removed = entrySet.remove(toRemove);
        assertTrue(removed, "remove() should report successful removal");
        assertNull(map.get("One"), "Key should no longer be present in the map after removal");
        assertEquals(2, map.size(), "Map size should decrease after removal");
    }

    @Test
    void entrySetRemoveAllDeletesMultipleEntries() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Collection<Map.Entry<String, String>> toRemove = Arrays.asList(new AbstractMap.SimpleEntry<>("ONE", "Two"), new AbstractMap.SimpleEntry<>("THREE", "Four"), new AbstractMap.SimpleEntry<>("NON_EXISTENT", "Value"));
        boolean changed = entrySet.removeAll(toRemove);
        assertTrue(changed, "removeAll() should return true when the set is modified");
        assertEquals(1, map.size(), "Only one entry should remain after removeAll");
        assertEquals("Six", map.get("Five"), "Remaining entry should be untouched");
    }

    @Test
    void entrySetRetainAllKeepsOnlySpecifiedEntries() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Collection<Map.Entry<String, String>> toRetain = Arrays.asList(new AbstractMap.SimpleEntry<>("ONE", "Two"), new AbstractMap.SimpleEntry<>("FIVE", "Six"));
        boolean changed = entrySet.retainAll(toRetain);
        assertTrue(changed, "retainAll() should return true when the set is modified");
        assertEquals(2, map.size(), "Map should contain only the retained entries");
        assertEquals("Two", map.get("One"));
        assertEquals("Six", map.get("Five"));
        assertNull(map.get("Three"), "Non‑retained entry should be removed");
    }

    @Test
    void entrySetRetainAllWithEmptyCollectionClearsMap() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        boolean changed = entrySet.retainAll(Collections.emptyList());
        assertTrue(changed, "retainAll() with empty collection should clear the map");
        assertTrue(map.isEmpty(), "Map should be empty after retainAll with empty collection");
    }

    @Test
    void entrySetContainsNonEntryObjectReturnsFalse() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.contains("not an entry"), "contains() should return false for non‑Map.Entry objects");
    }

    @Test
    void entrySetContainsNullKeyAndNullValue() {
        map.clear();
        map.put(null, null);
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>(null, null);
        assertTrue(entrySet.contains(entry), "contains() should return true for (null,null) when map stores such entry");
    }

    @Test
    void entrySetContainsNullKeyNonNullValueReturnsFalse() {
        map.clear();
        map.put(null, "value");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>(null, null);
        assertFalse(entrySet.contains(entry), "contains() should return false when stored value differs from null");
    }

    @Test
    void entrySetToArrayObjectReturnsCaseInsensitiveEntryWrappers() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Object[] arr = entrySet.toArray();
        assertEquals(3, arr.length);
        for (Object o : arr) {
            assertTrue(o instanceof Map.Entry, "Array elements must be Map.Entry");
            assertTrue(o.getClass().getSimpleName().contains("CaseInsensitiveEntry"), "Array elements must be CaseInsensitiveEntry wrappers");
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void entrySetToArrayGenericArrayLargeEnough() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String>[] supplied = (Map.Entry<String, String>[]) new Map.Entry[5];
        Map.Entry<String, String>[] result = entrySet.toArray(supplied);
        assertSame(supplied, result, "When supplied array is large enough, the same instance should be returned");
        assertEquals(3, result.length);
        assertNull(result[3], "No trailing null should be added when array length exceeds size");
    }

    @Test
    @SuppressWarnings("unchecked")
    void entrySetToArrayGenericArrayTooSmallCreatesNewArray() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String>[] supplied = (Map.Entry<String, String>[]) new Map.Entry[1];
        Map.Entry<String, String>[] result = entrySet.toArray(supplied);
        assertNotSame(supplied, result, "A new array should be allocated when supplied array is too small");
        assertEquals(3, result.length);
        // verify that original supplied array is unchanged
        assertNull(supplied[0], "Original supplied array should remain unchanged");
    }

    @Test
    @SuppressWarnings("unchecked")
    void entrySetToArrayGenericArrayWithTrailingNull() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String>[] supplied = (Map.Entry<String, String>[]) new Map.Entry[4];
        Map.Entry<String, String>[] result = entrySet.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(4, result.length);
        assertNull(result[3], "Element immediately after the last entry must be null");
    }

    @Test
    @SuppressWarnings("unchecked")
    void entrySetToArrayExactSizeArrayReturned() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String>[] supplied = (Map.Entry<String, String>[]) new Map.Entry[3];
        Map.Entry<String, String>[] result = entrySet.toArray(supplied);
        assertSame(supplied, result, "Exact‑size array should be returned unchanged");
        assertEquals(3, result.length);
        // No trailing null element
        // (the contract says no extra null when length == size)
    }

    @Test
    void entrySetToArrayNullArrayThrowsNPE() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Cast null to the array overload to avoid ambiguity with the IntFunction overload
        assertThrows(NullPointerException.class, () -> entrySet.toArray((Map.Entry<String, String>[]) null), "toArray(null) must throw NullPointerException");
    }

    @Test
    @SuppressWarnings("unchecked")
    void entrySetToArrayIncompatibleArrayThrowsArrayStoreException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        String[] wrongArray = new String[0];
        assertThrows(ArrayStoreException.class, () -> entrySet.toArray((Map.Entry<String, String>[]) (Object) wrongArray), "Providing an incompatible array type must cause ArrayStoreException");
    }

    @Test
    void entrySetRemoveNonEntryReturnsFalse() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.remove("not an entry"), "remove() should return false for non‑Map.Entry");
        assertEquals(3, map.size(), "Map size must stay unchanged");
    }

    @Test
    void entrySetRemoveNonExistingKeyReturnsFalse() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> nonExisting = new AbstractMap.SimpleEntry<>("NON", "Value");
        assertFalse(entrySet.remove(nonExisting), "remove() should return false when key does not exist");
        assertEquals(3, map.size(), "Map size must stay unchanged");
    }

    @Test
    void entrySetRemoveValueMismatchRemovesByKey() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> mismatched = new AbstractMap.SimpleEntry<>("One", "DIFFERENT");
        assertTrue(entrySet.remove(mismatched), "remove() should succeed based on key only");
        assertNull(map.get("One"));
        assertEquals(2, map.size());
    }

    @Test
    void entrySetRemoveAllWithNoEntriesDoesNothing() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Collection<Object> nonEntries = Arrays.asList("a", 1, new Object());
        assertFalse(entrySet.removeAll(nonEntries), "removeAll() should return false when no Map.Entry objects are present");
        assertEquals(3, map.size());
    }

    @Test
    void entrySetRemoveAllIgnoresClassCastException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Create a collection with a proper entry and an object that will cause a ClassCastException
        List<Object> mixed = new ArrayList<>();
        mixed.add(new AbstractMap.SimpleEntry<>("One", "Two"));
        mixed.add(new Object() {

            @Override
            public boolean equals(Object o) {
                return false;
            }
        });
        assertTrue(entrySet.removeAll(mixed), "removeAll() should succeed for the valid entry and ignore the bad one");
        assertNull(map.get("One"));
        assertEquals(2, map.size());
    }

    @Test
    void entrySetRetainAllEmptyOnAlreadyEmptyMapReturnsFalse() {
        map.clear();
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        boolean changed = entrySet.retainAll(Collections.emptyList());
        assertFalse(changed, "retainAll on an already empty map should return false");
    }

    @Test
    void entrySetRetainAllSubsetChangesMap() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Collection<Map.Entry<String, String>> subset = Arrays.asList(// case‑insensitive key
        new AbstractMap.SimpleEntry<>("ONE", "Two"));
        boolean changed = entrySet.retainAll(subset);
        assertTrue(changed, "retainAll with a proper subset should modify the map");
        assertEquals(1, map.size());
        assertEquals("Two", map.get("One"));
    }

    @Test
    void entrySetRetainAllAllEntriesNoChange() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Collection<Map.Entry<String, String>> all = Arrays.asList(new AbstractMap.SimpleEntry<>("ONE", "Two"), new AbstractMap.SimpleEntry<>("THREE", "Four"), new AbstractMap.SimpleEntry<>("FIVE", "Six"));
        boolean changed = entrySet.retainAll(all);
        assertFalse(changed, "retainAll with all current entries should not modify the map");
        assertEquals(3, map.size());
    }

    @Test
    void iteratorHasNextUntilExhausted() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals(3, count, "Iterator should have returned exactly three elements");
        assertFalse(it.hasNext(), "hasNext() must be false after all elements are consumed");
    }

    @Test
    void iteratorNextBeyondEndThrowsNoSuchElementException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            it.next();
        }
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
    }

    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemoveTwiceThrowsIllegalStateException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        // first element
        it.next();
        // first removal should succeed
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() twice without an intervening next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemoveDecreasesMapSize() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        Map.Entry<String, String> first = it.next();
        it.remove();
        assertNull(map.get(first.getKey()), "Removed entry should no longer be present in the map");
        assertEquals(2, map.size(), "Map size should decrease after iterator.remove()");
    }

    @Test
    void entrySetSizeOnEmptyMapIsZero() {
        map.clear();
        assertEquals(0, map.entrySet().size(), "Empty map should report size 0");
    }

    @Test
    void entrySetSizeAfterDirectRemovalReflectsChange() {
        map.remove("Three");
        assertEquals(2, map.entrySet().size(), "Size should reflect direct removal from the map");
    }

    @Test
    void entrySetClearEmptiesUnderlyingMap() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        entrySet.clear();
        assertTrue(map.isEmpty(), "clear() on entrySet must empty the underlying map");
        assertEquals(0, entrySet.size(), "Entry set size must be zero after clear()");
    }

    @Test
    void entrySetAddThrowsUnsupportedOperationException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> newEntry = new AbstractMap.SimpleEntry<>("NewKey", "NewValue");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(newEntry), "add() on entrySet must throw UnsupportedOperationException");
    }

    @Test
    void entrySetIsEmptyOnNewMap() {
        map.clear();
        assertTrue(map.entrySet().isEmpty(), "isEmpty() must be true for a newly created empty map");
    }

    @Test
    void entrySetIsEmptyAfterAddingEntry() {
        map.clear();
        map.put("A", "B");
        assertFalse(map.entrySet().isEmpty(), "isEmpty() must be false after adding an entry");
    }

    @Test
    void entrySetEqualsAnotherSetWithSameEntries() {
        CaseInsensitiveMap<String, String> other = new CaseInsensitiveMap<>();
        // different case for key
        other.put("one", "Two");
        other.put("THREE", "Four");
        other.put("Five", "Six");
        Set<Map.Entry<String, String>> set1 = map.entrySet();
        Set<Map.Entry<String, String>> set2 = other.entrySet();
        assertEquals(set1, set2, "Entry sets with identical key/value pairs (case‑insensitive keys) should be equal");
        assertEquals(set2, set1, "Equality must be symmetric");
    }

    @Test
    void entrySetNotEqualsWhenValuesDiffer() {
        CaseInsensitiveMap<String, String> other = new CaseInsensitiveMap<>();
        other.put("One", "DIFFERENT");
        other.put("Three", "Four");
        other.put("Five", "Six");
        assertNotEquals(map.entrySet(), other.entrySet(), "Entry sets should not be equal when any value differs");
    }

    @Test
    void entrySetNotEqualsWhenSizeDiffers() {
        CaseInsensitiveMap<String, String> other = new CaseInsensitiveMap<>();
        // only one entry
        other.put("One", "Two");
        assertNotEquals(map.entrySet(), other.entrySet(), "Entry sets with different sizes must not be equal");
    }
}
