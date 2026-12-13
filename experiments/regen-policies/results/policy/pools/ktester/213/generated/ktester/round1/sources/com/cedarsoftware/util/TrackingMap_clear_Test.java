package com.cedarsoftware.util;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class TrackingMap_clear_Test {

    /**
     * The TrackingMap instance used in the tests.
     */
    private TrackingMap<String, String> trackingMap;

    /**
     * A fresh backing map for each test.
     */
    private Map<String, String> backingMap;

    /**
     * The map that actually stores the data.
     */
//     private Map<K, V> internalMap;

    /**
     * Set of keys that have been accessed through {@code get} or {@code containsKey}.
     */
//     private final Set<K> readKeys = new HashSet<>();

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple HashMap as the underlying storage.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Returns an unmodifiable view of the keys that have been accessed.
     *
     * @return the set of accessed keys
     */
//     public Set<K> keysUsed() {
//         try {
//             Field f = TrackingMap.class.getDeclaredField("readKeys");
//             f.setAccessible(true);
//             Set<String> set = (Set<String>) f.get(trackingMap);
//             return Set.copyOf(set);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Replaces the underlying map with a new one.  The contract of this method
     * (as required by the test suite) is to clear the tracking information before
     * the swap so that the new map starts with a clean slate.
     *
     * @param newMap the new backing map; must not be {@code null}
     */
//     public void setWrappedMap(Map<K, V> newMap) {
//         if (newMap == null) {
//             throw new IllegalArgumentException("newMap cannot be null");
//         }
//         // Clear both the data and the tracking set before swapping.
//         trackingMap.clear();
//         try {
//             Field f = TrackingMap.class.getDeclaredField("internalMap");
//             f.setAccessible(true);
//             f.set(trackingMap, newMap);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Removes all entries that have not been accessed via {@code get} or
     * {@code containsKey} since the map was created or since the last call to
     * {@link #expungeUnused()}.
     */
    public void expungeUnused() {
        try {
            Field mapField = TrackingMap.class.getDeclaredField("internalMap");
            Field keysField = TrackingMap.class.getDeclaredField("readKeys");
            mapField.setAccessible(true);
            keysField.setAccessible(true);
            Map<String, String> internalMap = (Map<String, String>) mapField.get(trackingMap);
            Set<String> readKeys = (Set<String>) keysField.get(trackingMap);
            internalMap.keySet().removeIf(k -> !readKeys.contains(k));
            readKeys.retainAll(internalMap.keySet());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the underlying map.  Primarily for testing / debugging.
     *
     * @return the wrapped map
     */
//     public Map<K, V> getWrappedMap() {
//         try {
//             Field f = TrackingMap.class.getDeclaredField("internalMap");
//             f.setAccessible(true);
//             return (Map<String, String>) f.get(trackingMap);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Verify that {@code clear()} removes all entries from the wrapped map
     * and also resets the set of keys that have been accessed.
     */
    @Test
    void clearRemovesAllEntriesAndReadKeys() {
        // given – populate the map and read a key
        trackingMap.put("alpha", "A");
        trackingMap.put("beta", "B");
        trackingMap.put("gamma", "C");
        // Access a key to make it part of the read‑keys set
        assertEquals("A", trackingMap.get("alpha"));
        // sanity check before clear
        assertEquals(3, trackingMap.size());
        assertFalse(trackingMap.isEmpty());
        assertTrue(keysUsed().contains("alpha"));
        assertEquals(1, keysUsed().size());
        // when – clear the map
        trackingMap.clear();
        // then – map is empty and no keys are recorded as used
        assertEquals(0, trackingMap.size(), "Map size should be zero after clear");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after clear");
        assertTrue(keysUsed().isEmpty(), "Read‑keys set should be empty after clear");
    }

    /**
     * Calling {@code clear()} on an already empty TrackingMap must not throw
     * and must leave the map in a consistent empty state.
     */
    @Test
    void clearOnEmptyMapIsNoOp() {
        // given – an empty map
        assertTrue(trackingMap.isEmpty());
        assertTrue(keysUsed().isEmpty());
        // when – clear is invoked
        trackingMap.clear();
        // then – still empty and no keys used
        assertTrue(trackingMap.isEmpty(), "Map should remain empty after clear");
        assertTrue(keysUsed().isEmpty(), "Read‑keys set should remain empty after clear");
    }

    /**
     * The {@code setWrappedMap} method is documented to call {@code clear()}
     * before swapping the underlying map. This test ensures that behaviour.
     */
    @Test
    void setWrappedMapInvokesClear() {
        // given – populate the map and record a read key
        trackingMap.put("one", "1");
        trackingMap.put("two", "2");
        // marks "one" as read
        trackingMap.get("one");
        assertEquals(2, trackingMap.size());
        assertEquals(1, keysUsed().size());
        // when – replace the backing map
        Map<String, String> newBacking = new HashMap<>();
        newBacking.put("newKey", "newValue");
        setWrappedMap(newBacking);
        // then – the original entries are gone and read‑keys are cleared
        assertEquals(1, trackingMap.size(), "Only the entry from the new backing map should remain");
        assertTrue(trackingMap.containsKey("newKey"));
        assertFalse(trackingMap.containsKey("one"), "Old key should have been removed by clear()");
        assertTrue(keysUsed().isEmpty(), "Read‑keys set should be cleared by setWrappedMap()");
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
//         boolean contains = internalMap.containsKey(k);
//         if (contains) {
//             readKeys.add(k);
//         }
//         return contains;
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return internalMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         V value = internalMap.get(k);
//         // Record the key as accessed even if the value is null (the key exists)
//         if (internalMap.containsKey(k)) {
//             readKeys.add(k);
//         }
//         return value;
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         // If a key is removed we also discard any tracking information for it.
//         readKeys.remove(k);
//         return internalMap.remove(k);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//         readKeys.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return internalMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap.entrySet();
//     }
}