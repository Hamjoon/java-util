package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_entrySet_Test {

    private CompactMap<String, Integer> map;

    /**
     * Create a fresh map before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<String, Integer>() {

            // use a small compact size so we can exercise the array‑based state
            @Override
            protected int compactSize() {
                return 4;
            }

            // when the map grows beyond the compact size we fall back to a LinkedHashMap
            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            // not needed for these tests but required for the generated subclass
            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
    }

    /**
     * Clear the reference after each test – not strictly required but keeps the pattern.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    @Test
    void entrySetContainsWhenKeyPresentAndValueMatches() {
        map.put("a", 1);
        map.put("b", 2);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        // entry that really exists
        Map.Entry<String, Integer> present = new AbstractMap.SimpleEntry<>("a", 1);
        assertTrue(entrySet.contains(present), "entrySet should contain the exact entry");
        // entry with same key but different value – must be false
        Map.Entry<String, Integer> mismatched = new AbstractMap.SimpleEntry<>("a", 99);
        assertFalse(entrySet.contains(mismatched), "entrySet must not contain entry with mismatched value");
    }

    @Test
    void entrySetContainsWhenKeyPresentAndValueIsNull() {
        map.put("nullKey", null);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Map.Entry<String, Integer> entry = new AbstractMap.SimpleEntry<>("nullKey", null);
        assertTrue(entrySet.contains(entry), "entrySet should handle null values correctly");
    }

    @Test
    void entrySetContainsWhenKeyAbsent() {
        map.put("x", 10);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Map.Entry<String, Integer> absent = new AbstractMap.SimpleEntry<>("y", 10);
        assertFalse(entrySet.contains(absent), "entrySet must return false for a key that is not present");
    }

    @Test
    void entrySetRemoveExistingEntryReducesSize() {
        map.put("k1", 100);
        map.put("k2", 200);
        int originalSize = map.size();
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Map.Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>("k1", 100);
        assertTrue(entrySet.remove(toRemove), "remove should succeed for an existing entry");
        assertEquals(originalSize - 1, map.size(), "Map size must decrease after removal");
        assertFalse(map.containsKey("k1"), "Key must be removed from the map");
    }

    @Test
    void entrySetRemoveNonExistingEntryLeavesMapUnchanged() {
        map.put("only", 1);
        int originalSize = map.size();
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Map.Entry<String, Integer> notThere = new AbstractMap.SimpleEntry<>("missing", 999);
        assertFalse(entrySet.remove(notThere), "remove should return false for a non‑existing entry");
        assertEquals(originalSize, map.size(), "Map size must stay the same");
    }

    @Test
    void entrySetRemoveAllRemovesAllMatchingEntries() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        int originalSize = map.size();
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Collection<Map.Entry<String, Integer>> toRemove = List.of(new AbstractMap.SimpleEntry<>("a", 1), new AbstractMap.SimpleEntry<>("c", 3), // this entry does not exist – should be ignored
        new AbstractMap.SimpleEntry<>("z", 0));
        assertTrue(entrySet.removeAll(toRemove), "removeAll must report that something was removed");
        assertEquals(originalSize - 2, map.size(), "Exactly two entries must have been removed");
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("c"));
        assertTrue(map.containsKey("b"));
    }

    @Test
    void entrySetRemoveAllWithNoMatchingEntriesDoesNothing() {
        map.put("x", 5);
        map.put("y", 6);
        int originalSize = map.size();
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Collection<Map.Entry<String, Integer>> noneMatch = List.of(new AbstractMap.SimpleEntry<>("z", 0), new AbstractMap.SimpleEntry<>("q", 9));
        assertFalse(entrySet.removeAll(noneMatch), "removeAll should return false when nothing is removed");
        assertEquals(originalSize, map.size(), "Map size must stay unchanged");
    }

    @Test
    void entrySetRetainAllKeepsOnlySpecifiedEntries() {
        map.put("keep1", 10);
        map.put("keep2", 20);
        map.put("drop", 30);
        map.put("alsoDrop", 40);
        int originalSize = map.size();
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Collection<Map.Entry<String, Integer>> toRetain = List.of(new AbstractMap.SimpleEntry<>("keep1", 10), new AbstractMap.SimpleEntry<>("keep2", 20));
        assertTrue(entrySet.retainAll(toRetain), "retainAll must report that the map changed");
        assertEquals(2, map.size(), "Only the retained entries should remain");
        assertTrue(map.containsKey("keep1"));
        assertTrue(map.containsKey("keep2"));
        assertFalse(map.containsKey("drop"));
        assertFalse(map.containsKey("alsoDrop"));
    }

    @Test
    void entrySetRetainAllWithAllElementsPresentLeavesMapUnchanged() {
        map.put("a", 1);
        map.put("b", 2);
        int originalSize = map.size();
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Collection<Map.Entry<String, Integer>> all = List.of(new AbstractMap.SimpleEntry<>("a", 1), new AbstractMap.SimpleEntry<>("b", 2));
        assertFalse(entrySet.retainAll(all), "retainAll should return false when nothing is removed");
        assertEquals(originalSize, map.size(), "Map size must stay the same");
    }

    @Test
    void entrySetRemoveAll_nullCollection_throwsNPE() {
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertThrows(NullPointerException.class, () -> entrySet.removeAll(null), "Calling removeAll(null) should throw NullPointerException");
    }

    @Test
    void entrySetRetainAll_nullCollection_throwsNPE() {
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertThrows(NullPointerException.class, () -> entrySet.retainAll(null), "Calling retainAll(null) should throw NullPointerException");
    }

    @Test
    void iteratorRemoveWithoutNext_throwsIllegalStateException() {
        map.put("one", 1);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        // According to the Iterator contract, remove() before next() must fail
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() should throw IllegalStateException");
    }

    @Test
    void iteratorNextOnEmptyMap_throwsNoSuchElementException() {
        // Ensure map is empty
        assertTrue(map.isEmpty(), "Map should be empty before this test");
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty map's iterator should throw NoSuchElementException");
    }
}
