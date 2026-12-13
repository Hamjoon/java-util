package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.ConcurrentModificationException;

class TrackingMap_entrySet_Test {

    private Map<String, Integer> backingMap;

    private TrackingMap<String, Integer> trackingMap;

    /**
     * A tiny Map implementation whose {@code entrySet()} returns a mutable Set
     * that supports {@code add}. The {@code add} operation delegates to the
     * underlying map, thereby allowing the test to verify that adding through
     * the Set view updates the map.
     */
    private static class MutableEntrySetMap<K, V> extends AbstractMap<K, V> {

        private final Map<K, V> delegate = new HashMap<>();

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<Entry<K, V>>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return delegate.entrySet().iterator();
                }

                @Override
                public int size() {
                    return delegate.size();
                }

                @Override
                public boolean add(Entry<K, V> e) {
                    // Mimic the contract of Map.entrySet().add()
                    return delegate.put(e.getKey(), e.getValue()) == null;
                }

                @Override
                public boolean remove(Object o) {
                    if (!(o instanceof Entry)) {
                        return false;
                    }
                    Entry<?, ?> e = (Entry<?, ?>) o;
                    return delegate.remove(e.getKey()) != null;
                }
            };
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public int size() {
            return delegate.size();
        }
    }

    // -----------------------------------------------------------------
    private static class UnsupportedEntrySetMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException("entrySet not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple backing map with a few entries.
        backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // Construct the TrackingMap using the backing map.
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean state.
        backingMap.clear();
        // The TrackingMap holds a reference to the same map, so clearing the backing map
        // also clears the TrackingMap.
    }

    @Test
    void entrySetReturnsSameSetAsBackingMap() {
        // GIVEN – the TrackingMap has been constructed in @BeforeEach
        // WHEN
        Set<Map.Entry<String, Integer>> trackingEntrySet = trackingMap.entrySet();
        Set<Map.Entry<String, Integer>> backingEntrySet = backingMap.entrySet();
        // THEN
        // The two sets should be the exact same object because TrackingMap delegates directly.
        assertSame(backingEntrySet, trackingEntrySet, "entrySet() should return the backing map's entry set view");
    }

    @Test
    void modificationsThroughEntrySetAffectTrackingMap() {
        // GIVEN – a TrackingMap with three entries (see @BeforeEach)
        // WHEN – remove an entry via the entry set view
        Set<Map.Entry<String, Integer>> entrySet = trackingMap.entrySet();
        // Find an entry to remove (e.g., the one with key "two")
        Map.Entry<String, Integer> toRemove = entrySet.stream().filter(e -> "two".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Expected entry not found"));
        entrySet.remove(toRemove);
        // THEN – the entry should no longer be present in both maps
        assertFalse(trackingMap.containsKey("two"), "TrackingMap should no longer contain the removed key");
        assertFalse(backingMap.containsKey("two"), "Backing map should no longer contain the removed key");
        assertEquals(2, trackingMap.size(), "TrackingMap size should reflect the removal");
    }

    @Test
    void entrySetIsLiveViewReflectingLaterChanges() {
        // GIVEN – a TrackingMap with initial entries
        // WHEN – add a new entry directly to the backing map
        backingMap.put("four", 4);
        // THEN – the entry set obtained from TrackingMap should reflect the new entry
        Set<Map.Entry<String, Integer>> entrySet = trackingMap.entrySet();
        boolean containsNewEntry = entrySet.stream().anyMatch(e -> "four".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue()));
        assertTrue(containsNewEntry, "Entry set should reflect entries added directly to the backing map");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Empty backing map yields an empty entry set")
    void entrySetBasicEmptyMap() {
        TrackingMap<String, Integer> emptyTracking = new TrackingMap<>(new HashMap<>());
        Set<Map.Entry<String, Integer>> set = emptyTracking.entrySet();
        assertTrue(set.isEmpty(), "entrySet() should be empty when the internal map is empty");
    }

    @Test
    @DisplayName("Entry set contains exactly the populated entries")
    void entrySetBasicPopulatedMap() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(map);
        Set<Map.Entry<String, Integer>> set = tm.entrySet();
        assertEquals(2, set.size(), "entrySet() should contain exactly two entries");
        // Verify both expected entries are present (order does not matter)
        assertTrue(set.contains(new SimpleEntry<>("a", 1)));
        assertTrue(set.contains(new SimpleEntry<>("b", 2)));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Entry set size grows after put via TrackingMap")
    void entrySetReflectsPut() {
        // three entries initially
        Set<Map.Entry<String, Integer>> set = trackingMap.entrySet();
        // modify via map API
        trackingMap.put("c", 3);
        assertEquals(4, set.size(), "Entry set should reflect the new entry added via put()");
        assertTrue(set.stream().anyMatch(e -> "c".equals(e.getKey()) && e.getValue().equals(3)));
    }

    @Test
    @DisplayName("Entry set size shrinks after remove via TrackingMap")
    void entrySetReflectsRemove() {
        // start with three entries
        Set<Map.Entry<String, Integer>> set = trackingMap.entrySet();
        // remove one key
        trackingMap.remove("one");
        assertEquals(2, set.size(), "Entry set should reflect removal via remove()");
        assertFalse(set.stream().anyMatch(e -> "one".equals(e.getKey())));
    }

    @Test
    @DisplayName("Adding via entrySet.add() propagates to the underlying map")
    void entrySetAddPropagates() {
        MutableEntrySetMap<String, Integer> mutableMap = new MutableEntrySetMap<>();
        mutableMap.put("x", 10);
        TrackingMap<String, Integer> tm = new TrackingMap<>(mutableMap);
        Set<Map.Entry<String, Integer>> set = tm.entrySet();
        // add a new entry through the Set view
        assertTrue(set.add(new SimpleEntry<>("y", 20)), "Set.add should return true for a new entry");
        // Verify map reflects the addition
        assertEquals(2, tm.size());
        assertEquals(Integer.valueOf(20), tm.get("y"));
    }

    @Test
    @DisplayName("Removing via entrySet.remove() propagates to the underlying map")
    void entrySetRemovePropagates() {
        MutableEntrySetMap<String, Integer> mutableMap = new MutableEntrySetMap<>();
        mutableMap.put("p", 5);
        mutableMap.put("q", 6);
        TrackingMap<String, Integer> tm = new TrackingMap<>(mutableMap);
        Set<Map.Entry<String, Integer>> set = tm.entrySet();
        Map.Entry<String, Integer> entryP = set.stream().filter(e -> "p".equals(e.getKey())).findFirst().orElseThrow(() -> new AssertionError("Entry p not found"));
        assertTrue(set.remove(entryP), "Set.remove should return true for existing entry");
        assertEquals(1, tm.size());
        assertNull(tm.get("p"));
        assertFalse(set.stream().anyMatch(e -> "p".equals(e.getKey())));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Iterator traverses all entries exactly once")
    void iteratorTraversesAllEntries() {
        Set<Map.Entry<String, Integer>> set = trackingMap.entrySet();
        Set<String> collectedKeys = new HashSet<>();
        for (Map.Entry<String, Integer> e : set) {
            assertTrue(collectedKeys.add(e.getKey()), "Duplicate key encountered during iteration");
        }
        assertEquals(trackingMap.keySet(), collectedKeys, "Iterator should have visited each key exactly once");
    }

    @Test
    @DisplayName("ConcurrentModificationException after structural modification")
    void iteratorDetectsConcurrentModification() {
        Set<Map.Entry<String, Integer>> set = trackingMap.entrySet();
        Iterator<Map.Entry<String, Integer>> it = set.iterator();
        // modify the map after iterator creation
        trackingMap.put("newKey", 99);
        // next() should now throw CME
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should detect concurrent modification");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Two successive entrySet() calls return the same instance")
    void entrySetIdentity() {
        Set<Map.Entry<String, Integer>> first = trackingMap.entrySet();
        Set<Map.Entry<String, Integer>> second = trackingMap.entrySet();
        assertSame(first, second, "Subsequent entrySet() calls should return the same Set instance");
    }

    @Test
    @DisplayName("A previously obtained Set reflects later modifications")
    void entrySetReflectsLaterModification() {
        TrackingMap<String, Integer> single = new TrackingMap<>(new HashMap<>());
        single.put("only", 1);
        Set<Map.Entry<String, Integer>> set = single.entrySet();
        // modify via map API
        single.put("second", 2);
        assertEquals(2, set.size(), "Set obtained earlier should reflect the new entry");
        assertTrue(set.stream().anyMatch(e -> "second".equals(e.getKey())));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Set becomes empty after TrackingMap.clear()")
    void entrySetClearedByMapClear() {
        Set<Map.Entry<String, Integer>> set = trackingMap.entrySet();
        trackingMap.clear();
        assertTrue(set.isEmpty(), "Entry set should be empty after the map is cleared");
        assertEquals(0, set.size());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Entry set contains entries with null key and/or null value")
    void entrySetHandlesNulls() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put(null, "val");
        tm.put("key", null);
        Set<Map.Entry<String, String>> set = tm.entrySet();
        assertEquals(2, set.size(), "Set should contain two entries (null key, null value)");
        assertTrue(set.contains(new SimpleEntry<>(null, "val")));
        assertTrue(set.contains(new SimpleEntry<>("key", null)));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Iterator.remove() updates the map")
    void iteratorRemovePropagates() {
        // Populate with three entries
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.put("c", 3);
        Iterator<Map.Entry<String, Integer>> it = trackingMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("b".equals(e.getKey())) {
                // remove via iterator
                it.remove();
                break;
            }
        }
        assertEquals(2, trackingMap.size(), "Map size should decrease after iterator.remove()");
        assertNull(trackingMap.get("b"), "Removed key should no longer be present");
        assertFalse(trackingMap.entrySet().stream().anyMatch(e -> "b".equals(e.getKey())));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling clear() on the entry set empties the map")
    void setClearPropagatesToMap() {
        Set<Map.Entry<String, Integer>> set = trackingMap.entrySet();
        set.clear();
        assertTrue(trackingMap.isEmpty(), "TrackingMap should be empty after entrySet.clear()");
        assertEquals(0, trackingMap.size());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("entrySet size matches number of entries added via putAll")
    void entrySetAfterPutAll() {
        Map<String, Integer> source = new HashMap<>();
        source.put("d", 4);
        source.put("e", 5);
        source.put("f", 6);
        source.put("g", 7);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.putAll(source);
        Set<Map.Entry<String, Integer>> set = tm.entrySet();
        assertEquals(4, set.size(), "entrySet size should equal number of entries supplied via putAll");
        source.forEach((k, v) -> assertTrue(set.contains(new SimpleEntry<>(k, v))));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("ConcurrentModificationException after Set.remove() post iterator creation")
    void iteratorFailsAfterSetRemove() {
        Set<Map.Entry<String, Integer>> set = trackingMap.entrySet();
        Iterator<Map.Entry<String, Integer>> it = set.iterator();
        // remove an entry via the Set view
        Map.Entry<String, Integer> toRemove = set.iterator().next();
        // structural modification
        set.remove(toRemove);
        // the iterator should now throw CME on next()
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should detect modification performed via Set.remove()");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("entrySet() throws NullPointerException when internal map is null")
    void entrySetNullBackingMap() throws Exception {
        // Use reflection to invoke the constructor that accepts a Map (may be public)
        Constructor<TrackingMap> ctor = TrackingMap.class.getDeclaredConstructor(Map.class);
        ctor.setAccessible(true);
        TrackingMap<String, Integer> tm = ctor.newInstance((Map<String, Integer>) null);
        // Access the private field 'internalMap' to ensure it is indeed null (sanity)
        Field f = TrackingMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        assertNull(f.get(tm), "internalMap should be null for this test");
        // Expect NPE when entrySet() dereferences the null map
        assertThrows(NullPointerException.class, tm::entrySet, "Calling entrySet() on a TrackingMap with null internalMap should throw NPE");
    }

    @Test
    @DisplayName("UnsupportedOperationException propagates from underlying map")
    void entrySetUnderlyingMapThrows() {
        Map<String, Integer> badMap = new UnsupportedEntrySetMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(badMap);
        assertThrows(UnsupportedOperationException.class, tm::entrySet, "entrySet() should propagate UnsupportedOperationException from the backing map");
    }
}