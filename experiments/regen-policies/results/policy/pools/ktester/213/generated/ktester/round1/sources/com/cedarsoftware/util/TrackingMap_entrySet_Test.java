package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_entrySet_Test {

    // ----------------------------------------------------------------------
    @Mock
    Map<String, String> // mocked Map passed to TrackingMap
    mockBackingMap;

    @Mock
    Set<Map.Entry<String, String>> // mocked Set returned by entrySet()
    mockEntrySet;

    // instance under test
    TrackingMap<String, String> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock to return the mocked entry set
        when(mockBackingMap.entrySet()).thenReturn(mockEntrySet);
        // Create the TrackingMap that wraps the mocked backing map
        trackingMap = new TrackingMap<>(mockBackingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so each test starts clean
        reset(mockBackingMap, mockEntrySet);
    }

    // ----------------------------------------------------------------------
    @Test
    void entrySet_delegatesToBackingMap() {
        // When
        Set<Map.Entry<String, String>> result = trackingMap.entrySet();
        // Then
        assertSame(mockEntrySet, result, "TrackingMap.entrySet() should return the exact Set provided by the backing map");
        // Verify that the backing map's entrySet() method was invoked exactly once
        verify(mockBackingMap, times(1)).entrySet();
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockBackingMap);
    }

    @Test
    void entrySet_reflectsRealBackingMapChanges() {
        // Use a real map to verify functional behaviour (no mocks)
        Map<String, String> realMap = new LinkedHashMap<>();
        realMap.put("a", "alpha");
        realMap.put("b", "bravo");
        realMap.put("c", "charlie");
        TrackingMap<String, String> realTrackingMap = new TrackingMap<>(realMap);
        // The entry set should contain exactly the entries we put in
        Set<Map.Entry<String, String>> entrySet = realTrackingMap.entrySet();
        assertEquals(3, entrySet.size(), "Entry set size should match the backing map size");
        // Verify that the entry set iterator yields the expected key/value pairs
        Map<String, String> collected = new HashMap<>();
        for (Map.Entry<String, String> e : entrySet) {
            collected.put(e.getKey(), e.getValue());
        }
        assertEquals(realMap, collected, "Iterating over entrySet should expose all map entries");
        // Removing an entry via the iterator should affect the underlying map
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("b".equals(e.getKey())) {
                // remove "b" entry
                it.remove();
                break;
            }
        }
        assertFalse(realMap.containsKey("b"), "Removal via entrySet iterator must remove entry from backing map");
        assertEquals(2, realTrackingMap.size(), "TrackingMap size must reflect removal");
    }

    @Test
    void entrySet_isLiveViewAfterPutAndRemove() {
        Map<String, String> backing = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(backing);
        // Initially empty
        assertTrue(tm.entrySet().isEmpty());
        // Add entries via put()
        tm.put("x", "ex");
        tm.put("y", "why");
        Set<Map.Entry<String, String>> es = tm.entrySet();
        assertEquals(2, es.size());
        // Remove via TrackingMap.remove()
        tm.remove("x");
        assertEquals(1, es.size(), "Entry set view must shrink after a remove operation on the map");
        assertFalse(es.stream().anyMatch(e -> "x".equals(e.getKey())));
        // Add another entry directly to the backing map (simulating external mutation)
        backing.put("z", "zee");
        assertEquals(2, es.size(), "Entry set view must grow when the underlying map is mutated directly");
    }

    // ----- Empty map behavior ------------------------------------------------
    @Test
    void entrySet_onNewEmptyMap_returnsEmptySet() {
        TrackingMap<String, String> emptyMap = new TrackingMap<>(new HashMap<>());
        Set<Map.Entry<String, String>> set = emptyMap.entrySet();
        assertTrue(set.isEmpty(), "Entry set of a newly created empty TrackingMap should be empty");
        assertEquals(0, set.size(), "Size must be 0");
        assertFalse(set.iterator().hasNext(), "Iterator should have no next element");
    }

    @Test
    void entrySet_afterClear_returnsEmptySet() {
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        map.put("k", "v");
        // clear the map
        map.clear();
        Set<Map.Entry<String, String>> set = map.entrySet();
        assertTrue(set.isEmpty(), "Entry set after clear() should be empty");
        assertEquals(0, set.size());
    }

    // ----- Non‑empty map behavior --------------------------------------------
    @Test
    void entrySet_afterTwoPuts_containsExactlyThoseEntries() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        assertEquals(2, set.size(), "Entry set size must be 2 after two puts");
        // Verify exact contents
        Map<String, Integer> expected = new HashMap<>();
        expected.put("one", 1);
        expected.put("two", 2);
        for (Map.Entry<String, Integer> e : set) {
            assertEquals(expected.get(e.getKey()), e.getValue(), "Entry set must contain the correct key/value pair");
        }
    }

    // ----- EntrySet reflects map modifications -------------------------------
    @Test
    void entrySet_liveView_additionsAreVisible() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        // obtain view
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        // Add a third entry *after* obtaining the view
        map.put("three", 3);
        assertEquals(3, set.size(), "Live entry set must reflect newly added entry");
        assertTrue(set.stream().anyMatch(e -> "three".equals(e.getKey()) && e.getValue() == 3));
    }

    @Test
    void entrySet_liveView_removalsAreVisible() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        // obtain view
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        // Remove an entry via the map API
        map.remove("one");
        assertEquals(1, set.size(), "Live entry set must shrink after removal");
        assertFalse(set.stream().anyMatch(e -> "one".equals(e.getKey())));
    }

    // ----- EntrySet modification affects map ---------------------------------
    @Test
    void iteratorRemove_affectsUnderlyingMap() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        Iterator<Map.Entry<String, Integer>> it = set.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("one".equals(e.getKey())) {
                // remove via iterator
                it.remove();
                break;
            }
        }
        assertEquals(1, map.size(), "Map size must be 1 after iterator removal");
        assertFalse(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
    }

    @Test
    void entrySetClear_clearsUnderlyingMap() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        // clear via the view
        set.clear();
        assertTrue(map.isEmpty(), "Clearing the entry set must clear the underlying map");
        assertEquals(0, set.size());
    }

    // ----- Unsupported operations on entrySet --------------------------------
    @Test
    void entrySet_add_throwsUnsupportedOperationException() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        Map.Entry<String, Integer> dummy = Map.entry("dummy", 0);
        assertThrows(UnsupportedOperationException.class, () -> set.add(dummy), "Adding directly to entrySet must throw UnsupportedOperationException");
    }

    @Test
    void entrySet_addAll_throwsUnsupportedOperationException() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        List<Map.Entry<String, Integer>> entries = List.of(Map.entry("a", 1));
        assertThrows(UnsupportedOperationException.class, () -> set.addAll(entries), "addAll on entrySet must throw UnsupportedOperationException");
    }

    // ----- Null handling in entrySet -----------------------------------------
    @Test
    void entrySet_includesNullKeyAndNullValue() {
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        map.put(null, "nullKey");
        map.put("nullValue", null);
        Set<Map.Entry<String, String>> set = map.entrySet();
        assertEquals(2, set.size(), "Entry set should contain two entries (null key, null value)");
        // Verify presence of both special entries
        assertTrue(set.stream().anyMatch(e -> e.getKey() == null && "nullKey".equals(e.getValue())), "Entry with null key must be present");
        assertTrue(set.stream().anyMatch(e -> "nullValue".equals(e.getKey()) && e.getValue() == null), "Entry with null value must be present");
    }

    // ----- Internal map null handling ----------------------------------------
    @Test
    void entrySet_whenInternalMapIsNull_throwsNullPointerException() {
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        // Replace the internal map with null via the public setter
        map.setWrappedMap(null);
        assertThrows(NullPointerException.class, map::entrySet, "Calling entrySet when internal map is null must throw NullPointerException");
    }

    // ----- Iterator misuse ----------------------------------------------------
    @Test
    void iteratorRemove_beforeNext_throwsIllegalStateException() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemove_twiceInARow_throwsIllegalStateException() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        // First valid removal
        it.next();
        it.remove();
        // Second removal without an intervening next()
        assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() must throw IllegalStateException");
    }

    // ----- Unsupported operations with null arguments -------------------------
    @Test
    void entrySet_addAll_nullArgument_throwsNullPointerException() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        assertThrows(NullPointerException.class, () -> set.addAll(null), "addAll(null) must throw NullPointerException");
    }

    @Test
    void entrySet_removeAll_nullArgument_throwsNullPointerException() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Set<Map.Entry<String, Integer>> set = map.entrySet();
        assertThrows(NullPointerException.class, () -> set.removeAll(null), "removeAll(null) must throw NullPointerException");
    }
}
