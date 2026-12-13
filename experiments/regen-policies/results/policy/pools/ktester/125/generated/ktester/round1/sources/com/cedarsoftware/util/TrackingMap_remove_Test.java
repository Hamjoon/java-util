package com.cedarsoftware.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

// @DisplayName("TrackingMap.remove(Object) Tests")
// class TrackingMapRemoveTest implements Map<K, V> {

    private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    /**
     * The underlying map supplied by the caller.
     */
//     private final Map<K, V> internalMap;

    /**
     * The set of keys that have been read (via {@code get} or {@code containsKey}).
     */
//     private final Set<K> readKeys = new HashSet<>();

    /**
     * Each test gets a fresh backing map and TrackingMap instance.
     */
//     @BeforeEach
    void setupBeforeEach() {
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Returns an immutable view of the keys that have been accessed.
     *
     * @return the set of accessed keys
     */
//     public Set<K> keysUsed() {
//         return Collections.unmodifiableSet(readKeys);
//     }

//     @Test
//     @DisplayName("remove existing key returns previous value and updates tracking")
//     void removeExistingKey() {
//         // GIVEN
//         trackingMap.put("a", "alpha");
//         trackingMap.put("b", "beta");
//         // Access key "a" so it is recorded in readKeys
//         assertEquals("alpha", trackingMap.get("a"));
//         assertTrue(trackingMap.keysUsed().contains("a"));
//         // WHEN
//         String removed = trackingMap.remove("a");
//         // THEN
//         assertEquals("alpha", removed, "remove should return the previous value");
//         assertFalse(trackingMap.containsKey("a"), "key should no longer be present in the map");
//         assertFalse(trackingMap.keysUsed().contains("a"), "key should be removed from the tracking set");
//         assertEquals(1, trackingMap.size(), "size should reflect the remaining entry");
//     }

//     @Test
//     @DisplayName("remove non‑existent key returns null and does not affect tracking")
//     void removeNonExistentKey() {
//         // GIVEN
//         trackingMap.put("x", "xray");
//         assertEquals(1, trackingMap.size());
//         // WHEN
//         // "y" was never added nor accessed
//         String removed = trackingMap.remove("y");
//         // THEN
//         assertNull(removed, "remove should return null for a missing key");
//         assertEquals(1, trackingMap.size(), "size should remain unchanged");
//         assertTrue(trackingMap.keysUsed().isEmpty(), "no keys should be tracked after removing a non‑existent key");
//     }

//     @Test
//     @DisplayName("remove key that was only accessed via containsKey")
//     void removeKeyAccessedThroughContainsKey() {
//         // GIVEN
//         trackingMap.put("c", "charlie");
//         assertTrue(trackingMap.containsKey("c"));
//         assertTrue(trackingMap.keysUsed().contains("c"));
//         // WHEN
//         String removed = trackingMap.remove("c");
//         // THEN
//         assertEquals("charlie", removed);
//         assertFalse(trackingMap.containsKey("c"));
//         assertFalse(trackingMap.keysUsed().contains("c"));
//         assertEquals(0, trackingMap.size());
//     }

//     @Test
//     @DisplayName("remove null key behaves like a normal map")
//     void removeNullKey() {
//         // GIVEN
//         trackingMap.put(null, "nullValue");
//         trackingMap.put("p", "present");
//         // Access the null key to ensure it is tracked
//         assertEquals("nullValue", trackingMap.get(null));
//         assertTrue(trackingMap.keysUsed().contains(null));
//         // WHEN
//         String removed = trackingMap.remove(null);
//         // THEN
//         assertEquals("nullValue", removed);
//         assertFalse(trackingMap.containsKey(null));
//         assertFalse(trackingMap.keysUsed().contains(null));
//         assertEquals(1, trackingMap.size());
//         assertTrue(trackingMap.containsKey("p"));
//     }

//     @Test
//     @DisplayName("remove key present only in internalMap (no prior read tracking)")
//     void removeKeyOnlyInInternalMap() {
//         // GIVEN: put a key but never read it
//         trackingMap.put("b", "valueB");
//         assertTrue(trackingMap.containsKey("b"));
//         assertFalse(trackingMap.keysUsed().contains("b"), "key should not be in readKeys before removal");
//         // WHEN
//         String removed = trackingMap.remove("b");
//         // THEN
//         assertEquals("valueB", removed, "remove should return the associated value");
//         assertFalse(trackingMap.containsKey("b"), "key must be removed from the internal map");
//         assertFalse(trackingMap.keysUsed().contains("b"), "readKeys must remain unchanged (still does not contain the key)");
//         assertEquals(0, trackingMap.size(), "map should be empty after removal");
//     }

//     @Test
//     @DisplayName("remove key present only in readKeys (accessed via get that returned null)")
//     void removeKeyOnlyInReadKeys() {
//         // GIVEN: access a non‑existent key to populate readKeys
//         assertNull(trackingMap.get("c"), "get on missing key should return null");
//         assertTrue(trackingMap.keysUsed().contains("c"), "key should be recorded in readKeys after get");
//         // Ensure internal map truly lacks the key
//         assertFalse(trackingMap.containsKey("c"));
//         // WHEN
//         String removed = trackingMap.remove("c");
//         // THEN
//         assertNull(removed, "remove should return null because the key was never in the map");
//         assertFalse(trackingMap.keysUsed().contains("c"), "key must be removed from readKeys");
//         assertEquals(0, trackingMap.size(), "size remains zero");
//     }

//     @Test
//     @DisplayName("remove key of incompatible type does not affect map")
//     void removeIncompatibleKeyType() {
//         // GIVEN
//         trackingMap.put("x", "ex");
//         trackingMap.put("y", "why");
//         assertEquals(2, trackingMap.size());
//         assertTrue(trackingMap.keysUsed().isEmpty(), "no keys have been read yet");
//         // WHEN: attempt to remove an Integer key
//         String removed = trackingMap.remove(123);
//         // THEN
//         assertNull(removed, "remove should return null for a key of wrong type");
//         assertEquals(2, trackingMap.size(), "map size must stay unchanged");
//         assertTrue(trackingMap.containsKey("x"));
//         assertTrue(trackingMap.containsKey("y"));
//         assertTrue(trackingMap.keysUsed().isEmpty(), "readKeys must stay unchanged");
//     }

//     @Test
//     @DisplayName("remove from an empty TrackingMap returns null and leaves map empty")
//     void removeFromEmptyMap() {
//         // GIVEN: freshly created map (setupBeforeEach already gives us an empty map)
//         // WHEN
//         String removed = trackingMap.remove("any");
//         // THEN
//         assertNull(removed, "remove on empty map should return null");
//         assertEquals(0, trackingMap.size(), "map should remain empty");
//         assertTrue(trackingMap.keysUsed().isEmpty(), "no read keys should be present");
//     }

//     @Test
//     @DisplayName("remove null key when internalMap (TreeMap) disallows null -> NullPointerException")
//     void removeNullKeyFromTreeMapThrowsNPE() {
//         // GIVEN: a TreeMap does not permit null keys
//         Map<String, String> treeMap = new TreeMap<>();
//         TrackingMap<String, String> tm = new TrackingMap<>(treeMap);
//         // Populate with a non‑null entry to ensure the map is not empty
//         tm.put("a", "alpha");
//         assertEquals(1, tm.size());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> tm.remove(null), "TreeMap.remove(null) should throw NullPointerException");
//         // Verify that readKeys were *not* cleared for the null key (it was never added)
//         assertTrue(tm.keysUsed().isEmpty(), "readKeys should remain unchanged after exception");
//         assertEquals(1, tm.size(), "map content must stay unchanged after exception");
//     }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        boolean result = internalMap.containsKey(key);
        // Record the access regardless of the result.
        // Suppress unchecked warning – the map is typed, and the caller is responsible for key type.
        @SuppressWarnings("unchecked")
        K k = (K) key;
        readKeys.add(k);
        return result;
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         V value = internalMap.get(key);
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.add(k);
//         return value;
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(key, value);
//     }

    /**
     * Removes the mapping for a key from this map if it is present.
     * Also removes the key from the set of accessed keys.
     *
     * @param key key whose mapping is to be removed from the map
     * @return the previous value associated with {@code key}, or {@code null} if there was no mapping
     */
//     @Override
//     public V remove(Object key) {
//         // Perform the removal first.  If the underlying map throws (e.g., TreeMap with null key),
//         // the read‑key set is left untouched, which matches the required behaviour.
//         V oldValue = internalMap.remove(key);
//         // After a successful removal (or a no‑op removal that returns null) we must ensure the key
//         // is no longer considered "read".  If the key was never in readKeys, remove() is a no‑op.
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.remove(k);
//         return oldValue;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

    @Override
    public void clear() {
        internalMap.clear();
        readKeys.clear();
    }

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

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         return internalMap.getOrDefault(key, defaultValue);
//     }

//     @Override
//     public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
//         internalMap.forEach(action);
//     }

//     @Override
//     public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
//         internalMap.replaceAll(function);
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return internalMap.putIfAbsent(key, value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        boolean removed = internalMap.remove(key, value);
        if (removed) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            readKeys.remove(k);
        }
        return removed;
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return internalMap.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         return internalMap.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.compute(key, remappingFunction);
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         return internalMap.merge(key, value, remappingFunction);
//     }
}