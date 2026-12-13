package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito not used but kept to match template
@ExtendWith(MockitoExtension.class)
class TrackingMap_keySet_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary
        trackingMap = null;
        backingMap = null;
    }

    private static Stream<Set<String>> multipleEntriesProvider() {
        return Stream.of(Set.of("a", "b", "c"), Set.of("one", "two", "three", "four"), Set.of("x"));
    }

    @Test
    void keySetReflectsAllInsertedKeys() {
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);
        Set<String> keys = trackingMap.keySet();
        assertEquals(3, keys.size(), "keySet size should match number of entries");
        assertTrue(keys.contains("one"));
        assertTrue(keys.contains("two"));
        assertTrue(keys.contains("three"));
    }

    @Test
    void keySetUpdatesAfterExpungeUnused() {
        trackingMap.put("a", 10);
        trackingMap.put("b", 20);
        trackingMap.put("c", 30);
        // Access only "a" and "c"
        trackingMap.get("a");
        trackingMap.get("c");
        // Remove entries that were not accessed
        trackingMap.expungeUnused();
        Set<String> keys = trackingMap.keySet();
        assertEquals(2, keys.size(), "Only accessed keys should remain after expunge");
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("c"));
        assertFalse(keys.contains("b"));
    }

    @Test
    void keySetIsLiveView_RemovingKeyUpdatesMap() {
        trackingMap.put("alpha", 100);
        trackingMap.put("beta", 200);
        trackingMap.put("gamma", 300);
        Set<String> keys = trackingMap.keySet();
        // Remove "beta" via the set view
        boolean removed = keys.remove("beta");
        assertTrue(removed, "Removing via keySet should succeed");
        // The underlying map must no longer contain the key
        assertFalse(trackingMap.containsKey("beta"));
        assertEquals(2, trackingMap.size());
        assertFalse(keys.contains("beta"));
    }

    @Test
    void keySetReflectsChangesWhenMapIsModifiedDirectly() {
        trackingMap.put("x", 1);
        trackingMap.put("y", 2);
        Set<String> keys = trackingMap.keySet();
        // Directly add a new entry to the map
        trackingMap.put("z", 3);
        // The keySet view should now contain the new key
        assertTrue(keys.contains("z"));
        assertEquals(3, keys.size());
    }

    @Test
    void keySetReturnedIsSameInstanceFromInternalMap() {
        // The contract of Map.keySet is to return the same view each call
        Set<String> firstCall = trackingMap.keySet();
        Set<String> secondCall = trackingMap.keySet();
        assertSame(firstCall, secondCall, "keySet should return the same view instance");
    }

    @Test
    void emptyMapBehavior_returnsEmptySet() {
        // No entries have been added.
        Set<String> keys = trackingMap.keySet();
        assertNotNull(keys, "keySet should never be null");
        assertTrue(keys.isEmpty(), "keySet of an empty map must be empty");
        assertEquals(0, keys.size());
        // Verify that the returned set is the same instance as the backing map's keySet
        assertSame(backingMap.keySet(), keys, "keySet should delegate to the internal map's view");
    }

    @Test
    void singleEntryMap_containsOnlyThatKey() {
        trackingMap.put("alpha", 1);
        Set<String> keys = trackingMap.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.contains("alpha"));
    }

    @ParameterizedTest(name = "multipleEntriesMap_{index}")
    @MethodSource("multipleEntriesProvider")
    void multipleEntriesMap_containsAllInsertedKeys(Set<String> insertedKeys) {
        insertedKeys.forEach(k -> trackingMap.put(k, k.length()));
        Set<String> keys = trackingMap.keySet();
        assertEquals(insertedKeys.size(), keys.size());
        assertTrue(keys.containsAll(insertedKeys));
    }

    @Test
    void unsupportedOperation_unmodifiableMap_removeThrows() {
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        trackingMap = new TrackingMap<>(unmodifiable);
        Set<String> keys = trackingMap.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("any"), "Removing from a keySet of an unmodifiable map must throw");
    }

    @Test
    void nullKeyHandling_keySetContainsNull() {
        trackingMap.put(null, 42);
        Set<String> keys = trackingMap.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.contains(null), "keySet must contain the null key");
    }

    @Test
    void unsupportedOperation_addOnKeySet_throws() {
        trackingMap.put("a", 1);
        Set<String> keys = trackingMap.keySet();
        assertThrows(UnsupportedOperationException.class, () -> keys.add("newKey"), "add() on a Map.keySet view must throw UnsupportedOperationException");
    }

    @Test
    void iteratorRemoveReflectsMap() {
        trackingMap.put("first", 1);
        trackingMap.put("second", 2);
        trackingMap.put("third", 3);
        Iterator<String> it = trackingMap.keySet().iterator();
        assertTrue(it.hasNext());
        // could be any key
        String nextKey = it.next();
        // remove the key just returned
        it.remove();
        assertFalse(trackingMap.containsKey(nextKey), "Key removed via iterator must disappear from map");
        assertEquals(2, trackingMap.size());
        assertFalse(trackingMap.keySet().contains(nextKey));
    }

    @Test
    void bulkOperations_removeAllAndRetainAll() {
        trackingMap.put("k1", 1);
        trackingMap.put("k2", 2);
        trackingMap.put("k3", 3);
        trackingMap.put("k4", 4);
        // removeAll
        boolean changed = trackingMap.keySet().removeAll(Set.of("k1", "k2"));
        assertTrue(changed, "removeAll should report a change when elements are removed");
        assertEquals(2, trackingMap.size());
        assertFalse(trackingMap.containsKey("k1"));
        assertFalse(trackingMap.containsKey("k2"));
        assertTrue(trackingMap.containsKey("k3"));
        assertTrue(trackingMap.containsKey("k4"));
        // retainAll
        changed = trackingMap.keySet().retainAll(Set.of("k3"));
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertEquals(1, trackingMap.size());
        assertTrue(trackingMap.containsKey("k3"));
        assertFalse(trackingMap.containsKey("k4"));
    }

    @Test
    void toArrayContentVerification() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.put("c", 3);
        Object[] array = trackingMap.keySet().toArray();
        // Convert to a Set for order‑independent comparison
        Set<Object> arrayAsSet = new HashSet<>(Arrays.asList(array));
        assertEquals(Set.of("a", "b", "c"), arrayAsSet);
    }

    @Test
    void equalityWithAnotherSet() {
        trackingMap.put("a", 10);
        trackingMap.put("b", 20);
        trackingMap.put("c", 30);
        Set<String> expected = Set.of("a", "b", "c");
        assertEquals(expected, trackingMap.keySet(), "keySet should be equal to a Set with the same elements");
        assertNotEquals(Set.of("a", "b"), trackingMap.keySet(), "keySet should not be equal when elements differ");
    }

    @Test
    void keySetAfterClear_isEmpty() {
        trackingMap.put("x", 1);
        trackingMap.put("y", 2);
        trackingMap.clear();
        Set<String> keys = trackingMap.keySet();
        assertTrue(keys.isEmpty(), "keySet must be empty after map.clear()");
        assertEquals(0, keys.size());
    }

    @Test
    void keySetIdentityAfterSetWrappedMap_changes() {
        trackingMap.put("old", 1);
        Set<String> firstKeySet = trackingMap.keySet();
        Map<String, Integer> newMap = new HashMap<>();
        newMap.put("new1", 100);
        newMap.put("new2", 200);
        trackingMap.setWrappedMap(newMap);
        Set<String> secondKeySet = trackingMap.keySet();
        assertNotSame(firstKeySet, secondKeySet, "keySet view should change after setWrappedMap");
        assertEquals(Set.of("new1", "new2"), secondKeySet);
    }

    @Test
    void nullInternalMap_throwsNullPointerException() throws Exception {
        // Construct a TrackingMap with a non‑null map, then force internalMap to null via reflection
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Field internalField = TrackingMap.class.getDeclaredField("internalMap");
        internalField.setAccessible(true);
        internalField.set(map, null);
        // The call should now throw NPE
        assertThrows(NullPointerException.class, map::keySet, "Calling keySet() when internalMap is null must throw NullPointerException");
    }
}