package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_keySet_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the backing map – it is sufficient for keySet()
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern
        trackingMap = null;
        backingMap = null;
    }

    // Example of a method source – not used currently but kept for extensibility.
    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap()));
    }

    @Test
    void keySetEmptyMap() {
        Set<String> keys = trackingMap.keySet();
        assertNotNull(keys, "keySet() must never return null");
        assertTrue(keys.isEmpty(), "keySet of an empty map should be empty");
    }

    @Test
    void keySetReflectsInsertedEntries() {
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);
        Set<String> keys = trackingMap.keySet();
        // The set should contain exactly the inserted keys
        assertEquals(3, keys.size(), "keySet size should match number of entries");
        assertTrue(keys.containsAll(Arrays.asList("one", "two", "three")), "keySet should contain all inserted keys");
    }

    @Test
    void keySetUpdatesAfterExpungeUnused() {
        // Populate the map
        trackingMap.put("a", 10);
        trackingMap.put("b", 20);
        trackingMap.put("c", 30);
        // Access only "a" and "b"
        trackingMap.get("a");
        trackingMap.containsKey("b");
        // Remove unused entries
        trackingMap.expungeUnused();
        Set<String> keys = trackingMap.keySet();
        assertEquals(2, keys.size(), "After expunge, only accessed keys should remain");
        assertTrue(keys.containsAll(Arrays.asList("a", "b")), "Remaining keys must be a and b");
        assertFalse(keys.contains("c"), "Unused key 'c' must have been removed");
    }

    @Test
    void keySetIsLiveView_RemovingViaKeySetAffectsMap() {
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        trackingMap.put("z", 300);
        Set<String> keys = trackingMap.keySet();
        // Remove an entry through the set view
        assertTrue(keys.remove("y"), "keySet.remove should return true for existing key");
        // Verify the map no longer contains the removed entry
        assertEquals(2, trackingMap.size(), "Map size should decrease after removal via keySet");
        assertNull(trackingMap.get("y"), "Removed key should no longer be present in the map");
        assertFalse(trackingMap.keySet().contains("y"), "keySet view must reflect the removal");
    }

    @Test
    void keySetReflectsCaseInsensitiveBackingMap() {
        // Use the provided CaseInsensitiveMap as backing map
        trackingMap = new TrackingMap<>(new CaseInsensitiveMap<>());
        trackingMap.put("Apple", 1);
        trackingMap.put("Banana", 2);
        Set<String> keys = trackingMap.keySet();
        // The backing map treats keys case‑insensitively, but keySet returns the actual stored keys
        assertEquals(2, keys.size());
        assertTrue(keys.contains("Apple"));
        assertTrue(keys.contains("Banana"));
        // Access via different case and ensure the key set is unchanged
        trackingMap.get("apple");
        assertEquals(2, trackingMap.keySet().size(), "keySet size must stay unchanged after case‑insensitive access");
    }

    @Test
    void keySetSingleEntry() {
        // Single entry map – after putting ("A" -> 1) the keySet must contain only "A"
        trackingMap.put("A", 1);
        Set<String> keys = trackingMap.keySet();
        assertEquals(1, keys.size(), "keySet should contain exactly one element");
        assertTrue(keys.contains("A"), "keySet must contain the key \"A\"");
    }

    @Test
    void keySetMultipleEntries() {
        // Multiple entries map – insert X, Y, Z and verify they are all present
        trackingMap.put("X", 10);
        trackingMap.put("Y", 20);
        trackingMap.put("Z", 30);
        Set<String> keys = trackingMap.keySet();
        assertEquals(3, keys.size(), "keySet should contain three elements");
        assertTrue(keys.containsAll(Arrays.asList("X", "Y", "Z")), "keySet must contain keys X, Y and Z");
    }

    @Test
    void keySetRemovalReflectedInView() {
        // Populate map with A, B, C
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        trackingMap.put("C", 3);
        // Remove key B via map's remove method
        trackingMap.remove("B");
        Set<String> keys = trackingMap.keySet();
        assertEquals(2, keys.size(), "keySet size should decrease after map.remove");
        assertFalse(keys.contains("B"), "Removed key B must no longer be present in keySet");
        assertTrue(keys.containsAll(Arrays.asList("A", "C")), "Remaining keys must be A and C");
    }

    @Test
    void keySetClearOperationEmptiesMap() {
        trackingMap.put("K1", 100);
        trackingMap.put("K2", 200);
        trackingMap.clear();
        Set<String> keys = trackingMap.keySet();
        assertTrue(keys.isEmpty(), "keySet must be empty after clear()");
        assertTrue(trackingMap.isEmpty(), "TrackingMap must report empty after clear()");
    }

    @Test
    void keySetIteratorRemovalAffectsMap() {
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        trackingMap.put("C", 3);
        Iterator<String> it = trackingMap.keySet().iterator();
        while (it.hasNext()) {
            String key = it.next();
            if ("B".equals(key)) {
                // remove via iterator
                it.remove();
                break;
            }
        }
        assertEquals(2, trackingMap.size(), "Map size must decrease after iterator.remove()");
        assertFalse(trackingMap.containsKey("B"), "Key B must have been removed from the map");
        assertFalse(trackingMap.keySet().contains("B"), "keySet view must reflect the removal");
    }

    @Test
    void keySetAddOperationNotSupported() {
        trackingMap.put("X", 1);
        Set<String> keys = trackingMap.keySet();
        // The Set view of a Map must not support add()
        assertThrows(UnsupportedOperationException.class, () -> keys.add("NEW"), "Adding a key via keySet.add() must throw UnsupportedOperationException");
    }

    @Test
    void keySetLiveViewReflectsLaterAdditions() {
        // Obtain the keySet view first
        Set<String> keys = trackingMap.keySet();
        // Add a new entry after obtaining the view
        trackingMap.put("D", 4);
        // The previously obtained Set must now contain the new key
        assertTrue(keys.contains("D"), "Live view must reflect newly added key \"D\"");
        assertEquals(1, keys.size(), "Size must increase to reflect the new entry");
    }

    @Test
    void keySetContainsNullKey() {
        trackingMap.put(null, 5);
        Set<String> keys = trackingMap.keySet();
        assertTrue(keys.contains(null), "keySet must report presence of null key");
        assertEquals(1, keys.size(), "Only the null key should be present");
    }

    @Test
    void keySetRemoveNullKeyViaSet() {
        trackingMap.put(null, 5);
        trackingMap.put("A", 1);
        Set<String> keys = trackingMap.keySet();
        assertTrue(keys.remove(null), "Removing null key via keySet.remove(null) must return true");
        assertEquals(1, trackingMap.size(), "Map size should decrease after null key removal");
        assertFalse(trackingMap.containsKey(null), "Map must no longer contain the null key");
    }

    @Test
    void keySetIteratorRemoveWithoutNextThrows() {
        trackingMap.put("X", 1);
        Iterator<String> it = trackingMap.keySet().iterator();
        // Calling remove before next() should violate Iterator contract
        assertThrows(IllegalStateException.class, it::remove, "Iterator.remove() without preceding next() must throw IllegalStateException");
    }

    @Test
    void keySetClearReflectsMapClear() {
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        Set<String> keys = trackingMap.keySet();
        // clear via the Set view
        keys.clear();
        assertTrue(trackingMap.isEmpty(), "Clearing the keySet must clear the underlying map");
        assertTrue(keys.isEmpty(), "keySet must be empty after clear()");
    }

    @Test
    void keySetRemoveAllMultipleKeys() {
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        trackingMap.put("C", 3);
        Set<String> keys = trackingMap.keySet();
        boolean changed = keys.removeAll(Arrays.asList("A", "C"));
        assertTrue(changed, "removeAll should return true when the set is modified");
        assertEquals(1, trackingMap.size(), "Map size must be 1 after removing A and C");
        assertTrue(trackingMap.containsKey("B"), "Only key B should remain");
        assertFalse(trackingMap.containsKey("A"));
        assertFalse(trackingMap.containsKey("C"));
    }

    @Test
    void keySetRetainAllKeepsSpecifiedKeys() {
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        trackingMap.put("C", 3);
        Set<String> keys = trackingMap.keySet();
        boolean changed = keys.retainAll(Collections.singleton("B"));
        assertTrue(changed, "retainAll should return true when the set is modified");
        assertEquals(1, trackingMap.size(), "Map size must be 1 after retainAll");
        assertTrue(trackingMap.containsKey("B"), "Only key B should remain");
        assertFalse(trackingMap.containsKey("A"));
        assertFalse(trackingMap.containsKey("C"));
    }

    @Test
    void keySetToArrayReturnsCorrectElements() {
        trackingMap.put("X", 10);
        trackingMap.put("Y", 20);
        Object[] array = trackingMap.keySet().toArray();
        assertEquals(2, array.length, "toArray() must return an array of size 2");
        List<Object> list = Arrays.asList(array);
        assertTrue(list.containsAll(Arrays.asList("X", "Y")), "Array must contain exactly the keys X and Y (order not significant)");
    }

    @Test
    void keySetEqualsAnotherSet() {
        trackingMap.put("M", 1);
        trackingMap.put("N", 2);
        Set<String> other = new HashSet<>(Arrays.asList("M", "N"));
        assertTrue(trackingMap.keySet().equals(other), "keySet should be equal to any other Set containing the same elements");
    }

    @Test
    void keySetHashCodeConsistency() {
        trackingMap.put("P", 1);
        trackingMap.put("Q", 2);
        Set<String> reference = new HashSet<>(Arrays.asList("P", "Q"));
        assertEquals(reference.hashCode(), trackingMap.keySet().hashCode(), "hashCode of keySet must match hashCode of another Set with same elements");
    }
}