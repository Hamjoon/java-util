package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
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
        // Reset any static configuration that could be altered by tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @Test
    void entrySetSizeMatchesMapSize() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals(map.size(), entrySet.size(), "entrySet size should be identical to map size");
    }

    @Test
    void entrySetContainsEntryCaseInsensitive() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Entry with a different case for the key – should still be found
        Map.Entry<String, String> mixedCaseEntry = new AbstractMap.SimpleEntry<>("oNe", "Two");
        assertTrue(entrySet.contains(mixedCaseEntry), "entrySet should contain an entry with key differing only by case");
        // Entry with wrong value – should not be found
        Map.Entry<String, String> wrongValue = new AbstractMap.SimpleEntry<>("One", "Wrong");
        assertFalse(entrySet.contains(wrongValue), "entrySet should not contain an entry with mismatching value");
    }

    @Test
    void entrySetToArrayReturnsCaseInsensitiveEntries() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Object[] array = entrySet.toArray();
        assertEquals(map.size(), array.length, "Array length must match map size");
        for (Object o : array) {
            assertTrue(o instanceof CaseInsensitiveMap.CaseInsensitiveEntry, "Each element must be a CaseInsensitiveEntry");
        }
    }

    @Test
    void entrySetToArrayTypedReturnsCaseInsensitiveEntries() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String>[] typedArray = entrySet.toArray(new Map.Entry[0]);
        assertEquals(map.size(), typedArray.length, "Typed array length must match map size");
        for (Map.Entry<String, String> e : typedArray) {
            assertTrue(e instanceof CaseInsensitiveMap.CaseInsensitiveEntry, "Each element must be a CaseInsensitiveEntry");
        }
    }

    @Test
    void iteratorProvidesOriginalKeyCase() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        Set<String> observedKeys = new HashSet<>();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            // should be the original case
            observedKeys.add(e.getKey());
        }
        assertTrue(observedKeys.containsAll(Arrays.asList("One", "Three", "Five")), "Iterator must return keys in their original case");
    }

    @Test
    void iteratorRemoveUpdatesUnderlyingMap() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        // Remove the first entry via iterator
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        Map.Entry<String, String> first = it.next();
        it.remove();
        // The map must no longer contain the removed key (case‑insensitively)
        assertFalse(map.containsKey(first.getKey()), "Map should not contain the key after iterator.remove()");
        assertEquals(2, map.size(), "Map size must be reduced by one after removal");
    }

    @Test
    void entrySetRemoveDeletesEntryFromMap() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> entryToRemove = new AbstractMap.SimpleEntry<>("tHrEe", "Four");
        boolean removed = entrySet.remove(entryToRemove);
        assertTrue(removed, "remove should return true for an existing entry (case‑insensitive key)");
        assertFalse(map.containsKey("Three"), "Map must no longer contain the removed key");
        assertEquals(2, map.size(), "Map size must be decremented");
    }

    @Test
    void entrySetRemoveAllDeletesMultipleEntries() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        List<Map.Entry<String, String>> toRemove = List.of(new AbstractMap.SimpleEntry<>("ONE", "Two"), new AbstractMap.SimpleEntry<>("FIVE", "Six"));
        boolean changed = entrySet.removeAll(toRemove);
        assertTrue(changed, "removeAll should report a change when entries are removed");
        assertFalse(map.containsKey("One"));
        assertFalse(map.containsKey("Five"));
        assertEquals(1, map.size(), "Only one entry should remain after removeAll");
    }

    @Test
    void entrySetRetainAllKeepsOnlySpecifiedEntries() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Keep only the entry for "Three"
        List<Map.Entry<String, String>> toRetain = List.of(new AbstractMap.SimpleEntry<>("three", "Four"));
        boolean changed = entrySet.retainAll(toRetain);
        assertTrue(changed, "retainAll should report a change when entries are removed");
        assertEquals(1, map.size(), "Map should contain exactly one entry after retainAll");
        assertTrue(map.containsKey("Three"));
        assertFalse(map.containsKey("One"));
        assertFalse(map.containsKey("Five"));
    }

    @Test
    void entrySetRetainAllWithEmptyCollectionClearsMap() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        boolean changed = entrySet.retainAll(Collections.emptyList());
        assertTrue(changed, "retainAll with empty collection should clear the map");
        assertTrue(map.isEmpty(), "Map must be empty after retainAll with empty collection");
    }

    @Test
    void entrySetContainsNonMapEntryArgument() {
        // The set should reject objects that are not Map.Entry
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.contains("someString"), "contains should return false for a non‑Map.Entry argument");
    }

    @Test
    void entrySetContainsMissingKey() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> missing = new AbstractMap.SimpleEntry<>("MissingKey", "anyValue");
        assertFalse(entrySet.contains(missing), "contains should return false when the key is not present in the map");
    }

    @Test
    void entrySetContainsNullKeyEntry() {
        // Add a null key entry first
        map.put(null, "nullVal");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> nullKeyEntry = new AbstractMap.SimpleEntry<>(null, "nullVal");
        assertTrue(entrySet.contains(nullKeyEntry), "contains should return true for an entry with a null key that exists in the map");
    }

    @Test
    void entrySetToArrayTypedExactSizeArray() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Create an array whose length equals the set size
        CaseInsensitiveMap.CaseInsensitiveEntry[] exactArray = new CaseInsensitiveMap.CaseInsensitiveEntry[3];
        Map.Entry<String, String>[] result = entrySet.toArray(exactArray);
        // The same array instance must be returned
        assertSame(exactArray, result, "toArray(T[]) must return the supplied array when its length matches the set size");
        // Verify that each slot now holds a CaseInsensitiveEntry (order is unspecified)
        for (Map.Entry<String, String> e : result) {
            assertTrue(e instanceof CaseInsensitiveMap.CaseInsensitiveEntry, "Each element of the returned array must be a CaseInsensitiveEntry");
        }
    }

    @Test
    void entrySetToArrayTypedLargerArrayWithNullTermination() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Larger array: indices 0‑2 will be filled, index 3 must become null, index 4 should stay unchanged
        CaseInsensitiveMap.CaseInsensitiveEntry[] largerArray = new CaseInsensitiveMap.CaseInsensitiveEntry[5];
        // Fill index 4 with a sentinel value to verify it is untouched
        // sentinel (null is fine – we just check it stays null)
        largerArray[4] = null;
        Map.Entry<String, String>[] result = entrySet.toArray(largerArray);
        // The same array instance must be returned
        assertSame(largerArray, result, "toArray(T[]) must return the supplied larger array");
        // Verify first three entries are non‑null and of the correct type
        for (int i = 0; i < 3; i++) {
            assertNotNull(result[i], "Entry at index " + i + " should be populated");
            assertTrue(result[i] instanceof CaseInsensitiveMap.CaseInsensitiveEntry, "Entry at index " + i + " must be a CaseInsensitiveEntry");
        }
        // Index 3 must be null as per the contract
        assertNull(result[3], "Element at size index must be set to null");
        // Index 4 must remain unchanged (still null)
        assertNull(result[4], "Elements beyond size+1 must remain unchanged");
    }

    @Test
    void entrySetRemoveNonExistingEntry() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Map.Entry<String, String> nonExisting = new AbstractMap.SimpleEntry<>("Missing", "value");
        boolean removed = entrySet.remove(nonExisting);
        assertFalse(removed, "remove should return false when the entry does not exist");
        assertEquals(3, map.size(), "Map size must stay unchanged after attempting to remove a non‑existing entry");
    }

    @Test
    void entrySetRemoveAllMixedCollection() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // One entry exists, the other does not
        Collection<Map.Entry<String, String>> mixed = List.of(// exists
        new AbstractMap.SimpleEntry<>("One", "Two"), // does not exist
        new AbstractMap.SimpleEntry<>("NotThere", "X"));
        boolean changed = entrySet.removeAll(mixed);
        assertTrue(changed, "removeAll should report true when at least one entry is removed");
        assertFalse(map.containsKey("One"), "Existing entry should have been removed");
        assertEquals(2, map.size(), "Map size should be reduced by one");
    }

    @Test
    void entrySetRemoveAllWithNonEntryObjects() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Collection contains a string, an integer, and a valid entry
        Collection<Object> mixed = List.of("just a string", 42, // valid entry
        new AbstractMap.SimpleEntry<>("Three", "Four"));
        boolean changed = entrySet.removeAll(mixed);
        assertTrue(changed, "removeAll should ignore non‑Entry objects and remove the valid one");
        assertFalse(map.containsKey("Three"));
        assertEquals(2, map.size(), "Only the matching entry should be removed");
    }

    @Test
    void entrySetToArrayNullArgumentThrowsNPE() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Cast null to the array overload to avoid ambiguity
        assertThrows(NullPointerException.class, () -> entrySet.toArray((Object[]) null), "toArray(null) must throw NullPointerException");
    }

    @Test
    void entrySetToArrayIncompatibleArrayThrowsArrayStoreException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        // Attempt to store CaseInsensitiveEntry objects into a String[] – should fail
        assertThrows(ArrayStoreException.class, () -> entrySet.toArray(new String[3]), "toArray with an incompatible array type must throw ArrayStoreException");
    }

    @Test
    void entrySetIteratorNextBeyondEndThrowsNoSuchElementException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        // Exhaust the iterator
        while (it.hasNext()) {
            it.next();
        }
        // Now next() should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when hasNext() is false must throw NoSuchElementException");
    }

    @Test
    void entrySetIteratorRemoveWithoutPriorNextThrowsIllegalStateException() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        // Calling remove() before any next() should violate the Iterator contract
        assertThrows(IllegalStateException.class, it::remove, "Calling iterator.remove() before next() must throw IllegalStateException");
        // Also verify that a second remove after a successful remove throws IllegalStateException
        it.next();
        // first valid remove
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Calling iterator.remove() twice in a row must throw IllegalStateException");
    }

    @Test
    void entrySetRetainAllNullCollectionThrowsNPE() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertThrows(NullPointerException.class, () -> entrySet.retainAll(null), "retainAll(null) must throw NullPointerException");
    }

    @Test
    void entrySetRemoveAllNullCollectionThrowsNPE() {
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertThrows(NullPointerException.class, () -> entrySet.removeAll(null), "removeAll(null) must throw NullPointerException");
    }
}
