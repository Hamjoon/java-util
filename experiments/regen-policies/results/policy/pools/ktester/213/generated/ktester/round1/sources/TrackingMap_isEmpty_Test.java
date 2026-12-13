package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_isEmpty_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     * import java.util.Collection;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import java.util.TreeMap;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.Test;
     * import java.util.HashSet;
     * import java.util.Set;
     * import java.util.Map;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.*;
     *  The underlying map that actually stores the data.
     */
//     private Map<K, V> internalMap;

    /**
     * Keys that have been accessed (via {@code get} or {@code containsKey}).
     */
//     private final Set<K> accessedKeys = new HashSet<>();

    /* --------------------------------------------------------------------- *
     * Helper map implementations used in a few tests                        *
     * --------------------------------------------------------------------- */
    private static class IllegalStateMap<K, V> implements Map<K, V> {

        @Override
        public boolean isEmpty() {
            throw new IllegalStateException("forced");
        }

        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<K> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }
    }

    private static class UnsupportedOperationMap<K, V> implements Map<K, V> {

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException("unsupported");
        }

        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<K> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }
    }

    private static class ConcurrentModificationMap<K, V> implements Map<K, V> {

        @Override
        public boolean isEmpty() {
            throw new ConcurrentModificationException("concurrent");
        }

        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<K> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }
    }

    private static class CaseInsensitiveMap<V> extends TreeMap<String, V> {

        CaseInsensitiveMap() {
            super(String.CASE_INSENSITIVE_ORDER);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Removes all entries that have never been accessed since the map was created
     * (or since the last call to this method).
     */
//     public void expungeUnused() {
//         // Remove any entry whose key is not present in the accessed set.
//         Iterator<K> it = internalMap.keySet().iterator();
//         while (it.hasNext()) {
//             K key = it.next();
//             if (!accessedKeys.contains(key)) {
//                 it.remove();
//             }
//         }
//         // After expunging, the accessed set should only contain keys that still exist.
//         accessedKeys.retainAll(internalMap.keySet());
//     }

    /**
     * Replaces the underlying map with a new one.  No attempt is made to copy
     * entries – the new map becomes the sole storage.
     *
     * @param newMap the map that will back this {@code TrackingMap}
     */
//     public void setWrappedMap(Map<K, V> newMap) {
//         if (newMap == null)
//             throw new NullPointerException("wrapped map cannot be null");
//         this.internalMap = newMap;
//         // Reset usage tracking because the new map may have a completely different
//         // set of keys.
//         accessedKeys.clear();
//     }

    /**
     * Returns the map that is currently wrapped.
     *
     * @return the underlying map
     */
//     public Map<K, V> getWrappedMap() {
//         return internalMap;
//     }

    /**
     * Marks the supplied keys as having been accessed.  The method does **not**
     * add missing keys to the map – it only influences the behaviour of
     * {@link #expungeUnused()}.
     *
     * @param keys collection of keys to be marked as used
     */
//     public void informAdditionalUsage(Collection<K> keys) {
//         if (keys == null)
//             return;
//         accessedKeys.addAll(keys);
//     }

    /**
     * Marks the keys that have been accessed in another {@code TrackingMap}
     * as accessed in this one.  The method does not modify the underlying data.
     *
     * @param other another {@code TrackingMap}
     */
//     public void informAdditionalUsage(TrackingMap<K, V> other) {
//         if (other == null)
//             return;
//         accessedKeys.addAll(other.accessedKeys);
//     }

    @Test
    void isEmpty_whenNewMap_shouldBeTrue() {
        assertTrue(trackingMap.isEmpty(), "A freshly constructed TrackingMap must be empty");
    }

    @Test
    void isEmpty_afterPutWithoutAccess_shouldBeFalse() {
        trackingMap.put("one", 1);
        assertFalse(trackingMap.isEmpty(), "Map with entries should not be empty");
    }

    @Test
    void isEmpty_afterPutAndExpungeUnusedWithoutAccess_shouldBeTrue() {
        trackingMap.put("alpha", 10);
        trackingMap.put("beta", 20);
        trackingMap.expungeUnused();
        assertTrue(trackingMap.isEmpty(), "All entries should be removed after expungeUnused when none were accessed");
    }

    @Test
    void isEmpty_afterPutAndAccess_thenExpungeUnused_shouldBeFalse() {
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        trackingMap.get("x");
        trackingMap.expungeUnused();
        assertFalse(trackingMap.isEmpty(), "Map should contain the accessed entry after expungeUnused");
        assertEquals(1, trackingMap.size(), "Only the accessed entry should remain");
        assertEquals(100, trackingMap.get("x"));
    }

    @Test
    void isEmpty_afterClear_shouldBeTrue() {
        trackingMap.put("k", 42);
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size());
    }

    @Test
    void isEmpty_withCaseInsensitiveBackingMap_behavesSame() {
        TrackingMap<String, Integer> ciMap = new TrackingMap<>(new CaseInsensitiveMap<>());
        assertTrue(ciMap.isEmpty(), "New TrackingMap with CaseInsensitiveMap should be empty");
        ciMap.put("A", 1);
        assertFalse(ciMap.isEmpty(), "After put, map should not be empty");
        ciMap.expungeUnused();
        assertTrue(ciMap.isEmpty(), "After expungeUnused without access, map should be empty again");
    }

    // -----------------------------------------------------------------
    @Test
    void isEmpty_whenBackingMapPrepopulated_shouldBeFalse() {
        Map<String, Integer> prepopulated = new HashMap<>();
        prepopulated.put("existing", 99);
        TrackingMap<String, Integer> map = new TrackingMap<>(prepopulated);
        assertFalse(map.isEmpty(), "TrackingMap wrapping a non‑empty map must report isEmpty() as false");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_whenInternalMapIsNull_viaReflection_throwsNPE() throws Exception {
        Field internalField = TrackingMap.class.getDeclaredField("internalMap");
        internalField.setAccessible(true);
        internalField.set(trackingMap, null);
        assertThrows(NullPointerException.class, () -> trackingMap.isEmpty(), "Calling isEmpty() when internalMap is null should throw NullPointerException");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterPutAllMultipleEntries_shouldBeFalse() {
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        trackingMap.putAll(source);
        assertFalse(trackingMap.isEmpty(), "After putAll with several entries, isEmpty() must be false");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterPutAllEmptyMap_shouldBeTrue() {
        Map<String, Integer> empty = Collections.emptyMap();
        trackingMap.putAll(empty);
        assertTrue(trackingMap.isEmpty(), "putAll with an empty map must leave TrackingMap empty");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterRemovingOnlyEntry_shouldBeTrue() {
        trackingMap.put("solo", 1);
        assertFalse(trackingMap.isEmpty(), "Pre‑condition: map not empty after put");
        trackingMap.remove("solo");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after removing its sole entry");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterRemovingNonExistentKey_mapUnchanged() {
        trackingMap.put("present", 10);
        trackingMap.remove("absent");
        assertFalse(trackingMap.isEmpty(), "Removing a missing key must not make the map empty");
        assertEquals(1, trackingMap.size(), "Size should stay the same after removing non‑existent key");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterClearOnEmptyMap_staysTrue() {
        assertTrue(trackingMap.isEmpty(), "Pre‑condition: map is empty");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Calling clear() on an empty map must keep it empty");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterSetWrappedMapToEmptyMap_shouldBeTrue() {
        Map<String, Integer> newEmpty = new HashMap<>();
        trackingMap.setWrappedMap(newEmpty);
        assertTrue(trackingMap.isEmpty(), "Replacing internal map with an empty map must report true for isEmpty()");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterSetWrappedMapToNonEmptyMap_shouldBeFalse() {
        Map<String, Integer> newMap = new HashMap<>();
        newMap.put("x", 5);
        trackingMap.setWrappedMap(newMap);
        assertFalse(trackingMap.isEmpty(), "Replacing internal map with a non‑empty map must report false for isEmpty()");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterDirectAddViaGetWrappedMap_shouldBeFalse() {
        Map<String, Integer> raw = trackingMap.getWrappedMap();
        raw.put("direct", 123);
        assertFalse(trackingMap.isEmpty(), "Adding directly to the wrapped map must be reflected in isEmpty()");
    }

    @Test
    void isEmpty_afterDirectRemoveAllViaGetWrappedMap_shouldBeTrue() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        Map<String, Integer> raw = trackingMap.getWrappedMap();
        raw.clear();
        assertTrue(trackingMap.isEmpty(), "Removing all entries directly must make isEmpty() return true");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_afterExpungeUnusedWithUsedEntries_staysFalse() {
        trackingMap.put("used", 1);
        trackingMap.put("unused", 2);
        trackingMap.get("used");
        trackingMap.expungeUnused();
        assertFalse(trackingMap.isEmpty(), "Map should still be non‑empty after expungeUnused when at least one entry was accessed");
        assertEquals(1, trackingMap.size());
    }

    @Test
    void isEmpty_afterExpungeUnusedOnAlreadyEmptyMap_staysTrue() {
        assertTrue(trackingMap.isEmpty(), "Pre‑condition: map is empty");
        trackingMap.expungeUnused();
        assertTrue(trackingMap.isEmpty(), "ExpungeUnused on an empty map must keep isEmpty() true");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_informAdditionalUsageCollection_onEmptyMap_staysTrue() {
        Collection<String> keys = Arrays.asList("a", "b");
        trackingMap.informAdditionalUsage(keys);
        assertTrue(trackingMap.isEmpty(), "informAdditionalUsage on empty map must not add entries");
    }

    @Test
    void isEmpty_informAdditionalUsageCollection_onNonEmptyMap_staysFalse() {
        trackingMap.put("x", 10);
        Collection<String> keys = Arrays.asList("y", "z");
        trackingMap.informAdditionalUsage(keys);
        assertFalse(trackingMap.isEmpty(), "informAdditionalUsage must not change map size when map already has entries");
        assertEquals(1, trackingMap.size());
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_informAdditionalUsageTrackingMap_onEmptyMap_staysTrue() {
        TrackingMap<String, Integer> other = new TrackingMap<>(new HashMap<>());
        trackingMap.informAdditionalUsage(other);
        assertTrue(trackingMap.isEmpty(), "informAdditionalUsage with empty TrackingMap must not add entries");
    }

    @Test
    void isEmpty_informAdditionalUsageTrackingMap_onNonEmptyMap_staysFalse() {
        trackingMap.put("k1", 1);
        TrackingMap<String, Integer> other = new TrackingMap<>(new HashMap<>());
        other.put("k2", 2);
        trackingMap.informAdditionalUsage(other);
        assertFalse(trackingMap.isEmpty(), "informAdditionalUsage must not affect existing non‑empty map");
        assertEquals(1, trackingMap.size(), "Original size must stay unchanged");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_putNullKeyAndValue_shouldBeFalse() {
        trackingMap.put(null, null);
        assertFalse(trackingMap.isEmpty(), "Putting a null key/value pair must make the map non‑empty");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_whenInternalMapThrowsIllegalStateException_propagates() {
        Map<String, Integer> throwingMap = new IllegalStateMap<>();
        trackingMap.setWrappedMap(throwingMap);
        assertThrows(IllegalStateException.class, () -> trackingMap.isEmpty(), "IllegalStateException from internal map must be propagated");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_whenInternalMapThrowsUnsupportedOperationException_propagates() {
        Map<String, Integer> throwingMap = new UnsupportedOperationMap<>();
        trackingMap.setWrappedMap(throwingMap);
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.isEmpty(), "UnsupportedOperationException from internal map must be propagated");
    }

    // --------------------------------------------------------------
    @Test
    void isEmpty_whenInternalMapThrowsConcurrentModificationException_propagates() {
        Map<String, Integer> throwingMap = new ConcurrentModificationMap<>();
        trackingMap.setWrappedMap(throwingMap);
        assertThrows(ConcurrentModificationException.class, () -> trackingMap.isEmpty(), "ConcurrentModificationException from internal map must be propagated");
    }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         accessedKeys.add(k);
//         return internalMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return internalMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         accessedKeys.add(k);
//         return internalMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         accessedKeys.remove(k);
//         return internalMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//         accessedKeys.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return internalMap.keySet();
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap.entrySet();
//     }
}