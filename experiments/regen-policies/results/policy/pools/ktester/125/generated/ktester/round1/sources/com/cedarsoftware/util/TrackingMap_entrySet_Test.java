package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class TrackingMap_entrySet_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and ensure isolation between tests
        trackingMap = null;
        backingMap = null;
    }

    @Test
    void entrySetReflectsUnderlyingMapContents() {
        // given
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // when
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // then
        assertNotNull(entrySet, "entrySet should not be null");
        assertEquals(3, entrySet.size(), "entrySet size should match backing map size");
        // Verify that each expected entry is present
        assertTrue(entrySet.contains(Map.entry("one", 1)));
        assertTrue(entrySet.contains(Map.entry("two", 2)));
        assertTrue(entrySet.contains(Map.entry("three", 3)));
    }

    @Test
    void entrySetIsLiveViewWhenRemovingEntries() {
        // given
        backingMap.put("alpha", 10);
        backingMap.put("beta", 20);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // when
        // Remove the entry for "alpha" via the Set view
        entrySet.removeIf(e -> "alpha".equals(e.getKey()));
        // then
        assertEquals(1, trackingMap.size(), "Map size should decrease after removal via entrySet");
        assertFalse(trackingMap.containsKey("alpha"));
        assertTrue(trackingMap.containsKey("beta"));
        assertNull(trackingMap.get("alpha"));
    }

    @Test
    void entrySetReflectsNewEntriesAddedAfterRetrieval() {
        // given
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // when
        trackingMap.put("newKey", 99);
        // then
        assertEquals(1, entrySet.size(), "Entry set should reflect newly added entry");
        assertTrue(entrySet.stream().anyMatch(e -> "newKey".equals(e.getKey()) && e.getValue() == 99));
    }

    @Test
    void entrySetEqualsBackingMapEntrySet() {
        // given
        backingMap.put("x", 1);
        backingMap.put("y", 2);
        // when
        Set<Entry<String, Integer>> entrySetFromTracking = trackingMap.entrySet();
        Set<Entry<String, Integer>> entrySetFromBacking = backingMap.entrySet();
        // then
        assertEquals(entrySetFromBacking, entrySetFromTracking, "entrySet() should return the same view as the backing map's entrySet()");
    }

    @Test
    void entrySetEmptyMapReturnsEmptySetAndIsBacked() {
        // The map is freshly created and empty.
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        assertNotNull(entrySet, "entrySet should not be null");
        assertTrue(entrySet.isEmpty(), "entrySet should be empty for a new TrackingMap");
        assertEquals(0, entrySet.size(), "size() must be 0");
        // Modifying the set must affect the map (remove on empty set is a no‑op)
        assertFalse(entrySet.remove(Map.entry("any", 0)), "remove on empty set should return false");
        assertTrue(trackingMap.isEmpty(), "TrackingMap should remain empty");
    }

    @Test
    void entrySetNonEmptyMapContainsAllInsertedEntries() {
        // Populate the map
        trackingMap.put("A", 1);
        trackingMap.put("B", 2);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        assertEquals(2, entrySet.size(), "entrySet size must match number of inserted entries");
        assertTrue(entrySet.contains(Map.entry("A", 1)));
        assertTrue(entrySet.contains(Map.entry("B", 2)));
    }

    @Test
    void entrySetModificationViaReturnedSetRemoveEntry() {
        trackingMap.put("key1", 10);
        trackingMap.put("key2", 20);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // Remove a specific entry object
        Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>("key1", 10);
        assertTrue(entrySet.remove(toRemove), "remove should succeed for existing entry");
        assertEquals(1, trackingMap.size(), "Map size should decrease after removal via entrySet");
        assertFalse(trackingMap.containsKey("key1"));
        assertTrue(trackingMap.containsKey("key2"));
    }

    @Test
    void entrySetAddOperationThrowsUnsupportedOperationException() {
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        Entry<String, Integer> newEntry = new AbstractMap.SimpleEntry<>("new", 123);
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(newEntry), "Adding a new entry to entrySet should throw UnsupportedOperationException");
    }

    @Test
    void entrySetReflectsMapChangesAfterRetrieval() {
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // Add via map
        trackingMap.put("addedLater", 42);
        assertEquals(1, entrySet.size(), "entrySet should see newly added entry");
        assertTrue(entrySet.contains(Map.entry("addedLater", 42)));
        // Remove via map
        trackingMap.remove("addedLater");
        assertTrue(entrySet.isEmpty(), "entrySet should reflect removal performed on the map");
    }

    @Test
    void entrySetNullInternalMapThrowsNullPointerException() throws Exception {
        // Use reflection to set the private final field 'internalMap' to null
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        assertThrows(NullPointerException.class, () -> trackingMap.entrySet(), "Calling entrySet() when internalMap is null must throw NullPointerException");
    }

    @Test
    void entrySetRepeatedCallsReturnSameInstance() {
        Set<Entry<String, Integer>> first = trackingMap.entrySet();
        Set<Entry<String, Integer>> second = trackingMap.entrySet();
        assertSame(first, second, "Two consecutive calls to entrySet() must return the identical Set instance");
    }

    @Test
    void entrySetIteratorRemoveReflectsInMap() {
        trackingMap.put("k1", 1);
        trackingMap.put("k2", 2);
        trackingMap.put("k3", 3);
        Iterator<Entry<String, Integer>> it = trackingMap.entrySet().iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        // e.g., "k1"
        Entry<String, Integer> first = it.next();
        // remove via iterator
        it.remove();
        assertEquals(2, trackingMap.size(), "Map size must decrease after iterator.remove()");
        assertFalse(trackingMap.containsKey(first.getKey()), "Removed key must no longer be present");
    }

    @Test
    void entrySetIteratorFailFastBehavior() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        Iterator<Entry<String, Integer>> it = trackingMap.entrySet().iterator();
        assertTrue(it.hasNext());
        // advance once
        it.next();
        // Structural modification after iterator creation
        trackingMap.put("c", 3);
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw ConcurrentModificationException after concurrent modification");
    }

    @Test
    void entrySetClearEmptiesTrackingMap() {
        trackingMap.put("x", 10);
        trackingMap.put("y", 20);
        trackingMap.put("z", 30);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        entrySet.clear();
        assertTrue(entrySet.isEmpty(), "entrySet should be empty after clear()");
        assertTrue(trackingMap.isEmpty(), "TrackingMap should be empty after clear() via entrySet");
        assertEquals(0, trackingMap.size());
    }

    @Test
    void entrySetContainsAndRemoveUsingMapEntryObjects() {
        trackingMap.put("alpha", 100);
        Entry<String, Integer> entry = new AbstractMap.SimpleEntry<>("alpha", 100);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        assertTrue(entrySet.contains(entry), "entrySet.contains(entry) must be true for existing mapping");
        assertTrue(entrySet.remove(entry), "entrySet.remove(entry) must remove the mapping");
        assertFalse(trackingMap.containsKey("alpha"));
        assertEquals(0, trackingMap.size());
    }

    @Test
    void entrySetToArrayReturnsCorrectEntries() {
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // toArray()
        Object[] array = entrySet.toArray();
        assertEquals(3, array.length, "toArray() length must equal map size");
        for (Object obj : array) {
            assertTrue(obj instanceof Entry, "Elements must be Map.Entry instances");
        }
        // toArray(T[] a) with larger array
        Entry<String, Integer>[] larger = new Entry[5];
        Entry<String, Integer>[] result = entrySet.toArray(larger);
        assertSame(larger, result, "When supplied array is large enough, the same array instance is returned");
        assertEquals(3, result.length, "Array length remains the original array length");
        assertNull(result[3], "First extra slot must be set to null");
    }

    @Test
    void entrySetRetainAllKeepsOnlySpecifiedEntries() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.put("c", 3);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // Build collection containing entries for "a" and "c"
        Collection<Entry<String, Integer>> toRetain = List.of(new AbstractMap.SimpleEntry<>("a", 1), new AbstractMap.SimpleEntry<>("c", 3));
        assertTrue(entrySet.retainAll(toRetain), "retainAll should modify the set");
        assertEquals(2, trackingMap.size(), "Map size should be reduced to the intersection");
        assertTrue(trackingMap.containsKey("a"));
        assertTrue(trackingMap.containsKey("c"));
        assertFalse(trackingMap.containsKey("b"));
    }

    @Test
    void entrySetRemoveAllDeletesSpecifiedEntries() {
        trackingMap.put("x", 10);
        trackingMap.put("y", 20);
        trackingMap.put("z", 30);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // Collection with a single entry to remove
        Collection<Entry<String, Integer>> toRemove = List.of(new AbstractMap.SimpleEntry<>("y", 20));
        assertTrue(entrySet.removeAll(toRemove), "removeAll should return true when modifications occur");
        assertEquals(2, trackingMap.size(), "Map size must decrease by number of removed entries");
        assertFalse(trackingMap.containsKey("y"));
        assertTrue(trackingMap.containsKey("x"));
        assertTrue(trackingMap.containsKey("z"));
    }

    @Test
    void entrySetOrderingConsistentWithLinkedHashMap() {
        // Use a LinkedHashMap to guarantee insertion order
        Map<String, Integer> linked = new LinkedHashMap<>();
        trackingMap = new TrackingMap<>(linked);
        trackingMap.put("first", 1);
        trackingMap.put("second", 2);
        trackingMap.put("third", 3);
        List<String> iterationOrder = new ArrayList<>();
        for (Entry<String, Integer> e : trackingMap.entrySet()) {
            iterationOrder.add(e.getKey());
        }
        assertEquals(List.of("first", "second", "third"), iterationOrder, "Iteration order of entrySet() must match insertion order of LinkedHashMap");
    }

    @Test
    void entrySetEqualsAndHashCodeDelegateToBackingMap() {
        trackingMap.put("k1", 100);
        trackingMap.put("k2", 200);
        Set<Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // Build an independent HashSet with identical entries
        Set<Entry<String, Integer>> otherSet = new HashSet<>();
        otherSet.add(new AbstractMap.SimpleEntry<>("k1", 100));
        otherSet.add(new AbstractMap.SimpleEntry<>("k2", 200));
        assertEquals(otherSet, entrySet, "entrySet should be equal to another set with the same entries");
        assertEquals(otherSet.hashCode(), entrySet.hashCode(), "hashCode of entrySet must match that of an equivalent set");
    }
}