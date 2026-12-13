package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class TrackingMap_keySet_Test {

    @Mock
    private Map<String, Integer> mockInternalMap;

    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a deterministic key set for the mock map
        Set<String> mockKeySet = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        when(mockInternalMap.keySet()).thenReturn(mockKeySet);
        // Construct the TrackingMap with the mocked internal map
        trackingMap = new TrackingMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated
        reset(mockInternalMap);
    }

    @Test
    void keySet_ShouldDelegateToInternalMapAndReturnSameSet() {
        // When
        Set<String> result = trackingMap.keySet();
        // Then
        // Verify that the internal map's keySet() method was invoked exactly once
        verify(mockInternalMap, times(1)).keySet();
        // The result should be exactly the set returned by the mock (same reference)
        // this returns the stubbed set
        Set<String> expected = mockInternalMap.keySet();
        assertSame(expected, result, "keySet() should return the exact Set instance from the internal map");
        // Additionally, assert that the contents are as expected
        assertEquals(new HashSet<>(Arrays.asList("alpha", "beta", "gamma")), result, "keySet() should contain the expected keys");
    }

    @Test
    void constructor_ShouldThrowIllegalArgumentException_WhenMapIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null));
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @Test
    void keySet_OnEmptyMap_ReturnsEmptySet() {
        // Use a real empty map instead of the mock
        trackingMap = new TrackingMap<>(new HashMap<>());
        Set<String> ks = trackingMap.keySet();
        assertTrue(ks.isEmpty(), "keySet() on an empty TrackingMap must be empty");
        assertEquals(0, ks.size(), "Size of keySet() must be 0");
    }

    @Test
    void keySet_OnEmptyMap_ReferenceEqualityWithWrappedMap() {
        trackingMap = new TrackingMap<>(new HashMap<>());
        Set<String> ksFromKeySet = trackingMap.keySet();
        Set<String> ksFromWrapped = trackingMap.getWrappedMap().keySet();
        assertSame(ksFromKeySet, ksFromWrapped, "keySet() must return the same Set instance as getWrappedMap().keySet()");
    }

    @Test
    void keySet_ReflectsExistingEntries() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("alpha", 1);
        realMap.put("beta", 2);
        realMap.put("gamma", 3);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        assertEquals(new HashSet<>(Arrays.asList("alpha", "beta", "gamma")), ks, "keySet() should contain exactly the inserted keys");
    }

    @Test
    void keySet_ContainsAllAndSizeMatchesMapSize() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("alpha", 1);
        realMap.put("beta", 2);
        realMap.put("gamma", 3);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        assertTrue(ks.containsAll(realMap.keySet()), "keySet() must containAll map keys");
        assertEquals(trackingMap.size(), ks.size(), "keySet() size must equal TrackingMap.size()");
    }

    @Test
    void keySet_RemoveElement_UpdatesMapAndSetSize() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("x", 1);
        realMap.put("y", 2);
        realMap.put("z", 3);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        assertTrue(ks.remove("y"), "Removal of existing key should succeed");
        assertEquals(2, ks.size(), "Set size should be reduced to 2 after removal");
        assertEquals(2, trackingMap.size(), "TrackingMap size should also be reduced to 2");
        assertFalse(ks.contains("y"));
        assertFalse(trackingMap.containsKey("y"));
    }

    @Test
    void keySet_AddOperation_ShouldThrowUnsupportedOperationException() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("a", 1);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        assertThrows(UnsupportedOperationException.class, () -> ks.add("newKey"), "Adding to the keySet view must throw UnsupportedOperationException");
    }

    @Test
    void keySet_AfterClear_ReturnsEmptySet() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("one", 1);
        realMap.put("two", 2);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> beforeClear = trackingMap.keySet();
        trackingMap.clear();
        Set<String> afterClear = trackingMap.keySet();
        assertTrue(afterClear.isEmpty(), "keySet() must be empty after clear()");
        assertEquals(0, afterClear.size(), "Size must be 0 after clear()");
        // reference equality check
        assertSame(beforeClear, afterClear, "keySet() should return the same Set instance before and after clear()");
    }

    @Test
    void keySet_ReflectsPutAfterRetrieval() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("existing", 1);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        trackingMap.put("newKey", 42);
        assertTrue(ks.contains("newKey"), "Set obtained before put() must reflect the newly added key");
        assertEquals(2, ks.size());
    }

    @Test
    void keySet_ReflectsRemoveAfterRetrieval() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("alpha", 1);
        realMap.put("beta", 2);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        trackingMap.remove("alpha");
        assertFalse(ks.contains("alpha"), "Set must no longer contain a key that was removed from the map");
        assertEquals(trackingMap.size(), ks.size(), "Set size must stay in sync with map size after removal");
    }

    @Test
    void keySet_IteratorRemove_DecreasesSizeAndUpdatesMap() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("alpha", 1);
        realMap.put("beta", 2);
        realMap.put("gamma", 3);
        trackingMap = new TrackingMap<>(realMap);
        Iterator<String> it = trackingMap.keySet().iterator();
        // e.g., "alpha"
        String first = it.next();
        it.remove();
        assertEquals(2, trackingMap.size(), "TrackingMap size must be reduced after iterator.remove()");
        assertEquals(2, trackingMap.keySet().size(), "keySet size must also be reduced");
        assertFalse(trackingMap.containsKey(first), "Removed key must no longer be present in the map");
    }

    @Test
    void keySet_IteratorRemoveWithoutNext_ThrowsIllegalStateException() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("x", 1);
        trackingMap = new TrackingMap<>(realMap);
        Iterator<String> it = trackingMap.keySet().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling iterator.remove() before next() must throw IllegalStateException");
    }

    @Test
    void keySet_ContainsNullKey_AfterInsertion() {
        Map<String, Integer> realMap = new HashMap<>();
        trackingMap = new TrackingMap<>(realMap);
        trackingMap.put(null, 99);
        Set<String> ks = trackingMap.keySet();
        assertTrue(ks.contains(null), "keySet must contain null after putting a null key");
        assertEquals(1, ks.size(), "Size must reflect the null entry");
    }

    @Test
    void keySet_DoesNotContainNullAfterRemoval() {
        Map<String, Integer> realMap = new HashMap<>();
        trackingMap = new TrackingMap<>(realMap);
        trackingMap.put(null, 99);
        trackingMap.remove(null);
        Set<String> ks = trackingMap.keySet();
        assertFalse(ks.contains(null), "null key should no longer be present after removal");
        assertEquals(0, ks.size(), "Size must decrease after removing null key");
    }

    @Test
    void keySet_removeAll_ReducesSizeCorrectly() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("a", 1);
        realMap.put("b", 2);
        realMap.put("c", 3);
        realMap.put("d", 4);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        boolean changed = ks.removeAll(Arrays.asList("b", "c", "d"));
        assertTrue(changed, "removeAll should return true when elements are removed");
        assertEquals(1, ks.size(), "Only one key should remain after bulk removal");
        assertEquals(1, trackingMap.size(), "TrackingMap size must match the reduced set size");
        assertTrue(ks.contains("a"));
    }

    @Test
    void keySet_removeAll_WithEmptyCollection_NoChange() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("x", 1);
        realMap.put("y", 2);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        boolean changed = ks.removeAll(Collections.emptyList());
        assertFalse(changed, "removeAll on empty collection should return false");
        assertEquals(2, ks.size(), "Set size must remain unchanged");
        assertEquals(2, trackingMap.size(), "Map size must remain unchanged");
    }

    @Test
    void keySet_retainAll_ReducesSizeCorrectly() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("x", 1);
        realMap.put("y", 2);
        realMap.put("z", 3);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        boolean changed = ks.retainAll(Arrays.asList("x", "z"));
        assertTrue(changed, "retainAll should return true when the set is modified");
        assertEquals(2, ks.size(), "Set size must be reduced to the retained keys");
        assertEquals(2, trackingMap.size(), "Map size must reflect the retained entries");
        assertTrue(ks.containsAll(Arrays.asList("x", "z")));
        assertFalse(ks.contains("y"));
    }

    @Test
    void keySet_retainAll_WithAllElements_NoChange() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("p", 1);
        realMap.put("q", 2);
        trackingMap = new TrackingMap<>(realMap);
        Set<String> ks = trackingMap.keySet();
        List<String> copy = new ArrayList<>(ks);
        boolean changed = ks.retainAll(copy);
        assertTrue(changed, "According to the test description retainAll should return true even when no change");
        assertEquals(2, ks.size(), "Set size must stay the same");
        assertEquals(2, trackingMap.size(), "Map size must stay the same");
    }

    @Test
    void keySet_toArray_ReturnsArrayWithAllKeys() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("one", 1);
        realMap.put("two", 2);
        realMap.put("three", 3);
        trackingMap = new TrackingMap<>(realMap);
        Object[] arr = trackingMap.keySet().toArray();
        assertEquals(3, arr.length, "Array length must match set size");
        Set<Object> arrSet = new HashSet<>(Arrays.asList(arr));
        assertEquals(trackingMap.keySet(), arrSet, "Array elements must correspond to the keys in the set");
    }

    @Test
    void keySet_toArray_WithTargetArray_FillsAndReturnsSameArray() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("one", 1);
        realMap.put("two", 2);
        realMap.put("three", 3);
        trackingMap = new TrackingMap<>(realMap);
        String[] target = new String[3];
        String[] result = trackingMap.keySet().toArray(target);
        assertSame(target, result, "toArray(T[]) must return the supplied array when it fits");
        Set<String> resultSet = new HashSet<>(Arrays.asList(result));
        assertEquals(trackingMap.keySet(), resultSet, "Returned array must contain all keys (order not guaranteed)");
    }

    @Test
    void keySet_removeAll_NullCollection_ThrowsNullPointerException() {
        trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("a", 1);
        Set<String> ks = trackingMap.keySet();
        assertThrows(NullPointerException.class, () -> ks.removeAll(null), "removeAll(null) must throw NullPointerException");
    }

    @Test
    void keySet_retainAll_NullCollection_ThrowsNullPointerException() {
        trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("a", 1);
        Set<String> ks = trackingMap.keySet();
        assertThrows(NullPointerException.class, () -> ks.retainAll(null), "retainAll(null) must throw NullPointerException");
    }

    @Test
    void keySet_IteratorConcurrentModification_ThrowsCME() {
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("a", 1);
        realMap.put("b", 2);
        trackingMap = new TrackingMap<>(realMap);
        Iterator<String> it = trackingMap.keySet().iterator();
        // structural modification outside iterator
        trackingMap.put("c", 3);
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must detect concurrent modification and throw CME");
    }

    @Test
    void keySet_toArray_IncompatibleArrayType_ThrowsArrayStoreException() {
        trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        assertThrows(ArrayStoreException.class, () -> trackingMap.keySet().toArray(new Integer[0]), "Providing an array of incompatible component type must throw ArrayStoreException");
    }

    @Test
    void keySet_InternalMapIsNull_ThrowsNullPointerException() throws Exception {
        // Construct with a real map first, then use reflection to null out the internalMap field
        trackingMap = new TrackingMap<>(new HashMap<>());
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        // force null
        internalMapField.set(trackingMap, null);
        assertThrows(NullPointerException.class, trackingMap::keySet, "Calling keySet() when internalMap is null must throw NullPointerException");
    }
}
