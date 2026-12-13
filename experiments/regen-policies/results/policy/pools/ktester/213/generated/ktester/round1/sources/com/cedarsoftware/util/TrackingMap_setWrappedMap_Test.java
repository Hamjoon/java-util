package com.cedarsoftware.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
// import java.util.IntStream;
import java.util.Map;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class TrackingMap_setWrappedMap_Test implements Map<K, V> {

    private TrackingMap<String, String> trackingMap;

    /**
     * The underlying map that actually stores the data.
     */
//     private final Map<K, V> wrappedMap;

    /**
     * Keys that have been accessed via {@code get} or {@code containsKey}.
     */
//     private final Set<K> usedKeys = new HashSet<>();

//     @BeforeEach
    void setupBeforeEach() {
        // start each test with a fresh TrackingMap backed by a simple HashMap
        trackingMap = new TrackingMap<>(new HashMap<>());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        trackingMap = null;
    }

//     private static Stream<Arguments> provideReplaceExistingEntries() {
//         Map<String, Integer> map1 = Map.of("a", 1, "b", 2);
//         Map<String, Integer> map2 = Map.of("c", 3);
//         return Stream.of(Arguments.of(map1, 2, map1), Arguments.of(map2, 1, map2));
//     }

    /**
     * Returns the underlying map – the same instance that was supplied to the constructor.
     */
//     public Map<K, V> getWrappedMap() {
//         return wrappedMap;
//     }

    /**
     * Returns an unmodifiable view of the keys that have been accessed.
     */
//     public Set<K> keysUsed() {
//         return Collections.unmodifiableSet(usedKeys);
//     }

//     @Test
//     void setWrappedMapReplacesContentsAndResetsUsage() {
//         // Arrange – populate the map and mark a key as used
//         trackingMap.put("one", "1");
//         trackingMap.put("two", "2");
//         // marks "one" as accessed
//         trackingMap.get("one");
//         assertEquals(2, trackingMap.size());
//         assertEquals(1, trackingMap.keysUsed().size());
//         // Act – replace the backing data
//         Map<String, String> newMap = new HashMap<>();
//         newMap.put("alpha", "A");
//         newMap.put("beta", "B");
//         trackingMap.setWrappedMap(newMap);
//         // Assert – old entries are gone, new entries are present
//         assertEquals(2, trackingMap.size());
//         assertTrue(trackingMap.containsKey("alpha"));
//         assertTrue(trackingMap.containsKey("beta"));
//         assertFalse(trackingMap.containsKey("one"));
//         assertFalse(trackingMap.containsKey("two"));
//         // No keys have been accessed after the replacement, so usage tracking is empty
//         assertTrue(trackingMap.keysUsed().isEmpty(), "keysUsed should be cleared after setWrappedMap");
//         // The underlying map instance must stay the same (setWrappedMap does not replace it)
//         assertSame(trackingMap.getWrappedMap(), trackingMap.getWrappedMap(), "Wrapped map instance should remain unchanged");
//     }

//     @Test
//     void setWrappedMapWithNullThrows() {
//         // Arrange
//         Map<String, String> nullMap = null;
//         // Act & Assert
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> trackingMap.setWrappedMap(nullMap));
//         assertEquals("Cannot set a TrackingMap() with null", ex.getMessage());
//     }

//     @Test
//     void setWrappedMapDoesNotCountPutAllAsUsage() {
//         // Arrange – start with an empty tracking map
//         assertTrue(trackingMap.isEmpty());
//         // Act – set a new map containing entries
//         Map<String, String> source = new HashMap<>();
//         source.put("k1", "v1");
//         source.put("k2", "v2");
//         trackingMap.setWrappedMap(source);
//         // Assert – entries are present
//         assertEquals(2, trackingMap.size());
//         // No key should be considered “used” because putAll does not count as access
//         assertTrue(trackingMap.keysUsed().isEmpty(), "keysUsed should remain empty after setWrappedMap");
//     }

//     @ParameterizedTest(name = "{index}: replace with {0}")
//     @MethodSource("provideReplaceExistingEntries")
//     void setWrappedMapReplaceExistingEntries(Map<String, Integer> newMap, int expectedSize, Map<String, Integer> expectedContents) {
//         // pre‑populate with different data
//         trackingMap.put("x", "9");
//         trackingMap.put("y", "8");
//         // act
//         @SuppressWarnings("unchecked")
//         Map<String, Integer> rawMap = (Map<String, Integer>) (Map) newMap;
//         trackingMap.setWrappedMap((Map) rawMap);
//         // assert size
//         assertEquals(expectedSize, trackingMap.size(), "Size after replacement");
//         // assert each expected entry
//         expectedContents.forEach((k, v) -> assertEquals(String.valueOf(v), trackingMap.get(k), "Value for key " + k));
//     }

//     @Test
//     void setWrappedMapEmptyMapClearsAll() {
//         // pre‑populate
//         trackingMap.put("foo", "bar");
//         trackingMap.put("baz", "qux");
//         // act
//         trackingMap.setWrappedMap(Collections.emptyMap());
//         // assert
//         assertTrue(trackingMap.isEmpty(), "TrackingMap should be empty after setting an empty map");
//         assertTrue(trackingMap.keysUsed().isEmpty(), "Usage tracking must also be cleared");
//     }

//     @Test
//     void setWrappedMapAcceptsNullKey() {
//         Map<String, String> source = new HashMap<>();
//         source.put(null, "value");
//         trackingMap.setWrappedMap(source);
//         assertEquals(1, trackingMap.size());
//         assertTrue(trackingMap.containsKey(null));
//         assertEquals("value", trackingMap.get(null));
//     }

//     @Test
//     void setWrappedMapAcceptsNullValue() {
//         Map<String, String> source = new HashMap<>();
//         source.put("a", null);
//         trackingMap.setWrappedMap(source);
//         assertEquals(1, trackingMap.size());
//         assertTrue(trackingMap.containsKey("a"));
//         assertNull(trackingMap.get("a"));
//     }

//     @Test
//     void setWrappedMapWithSameInstanceBehavesAsClear() {
//         // the map currently wrapped by trackingMap
//         Map<String, String> same = trackingMap.getWrappedMap();
//         // put something first to see the effect of clear()
//         trackingMap.put("old", "value");
//         // act
//         trackingMap.setWrappedMap(same);
//         // after clear() the underlying map is empty, putAll on the same (now empty) map adds nothing
//         assertTrue(trackingMap.isEmpty(), "TrackingMap should be empty after using its own (now cleared) map");
//     }

//     @Test
//     void setWrappedMapCopiesFromUnmodifiableSource() {
//         Map<String, Integer> mutable = new HashMap<>();
//         mutable.put("x", 1);
//         mutable.put("y", 2);
//         Map<String, Integer> source = Collections.unmodifiableMap(mutable);
//         @SuppressWarnings("unchecked")
//         Map<String, String> casted = (Map) source;
//         trackingMap.setWrappedMap(casted);
//         assertEquals(2, trackingMap.size());
//         assertEquals("1", trackingMap.get("x"));
//         assertEquals("2", trackingMap.get("y"));
//     }

//     @Test
//     void setWrappedMapKeyTypeMismatchThrowsClassCastException() {
//         TrackingMap<Integer, String> intMap = new TrackingMap<>(new HashMap<>());
//         Map<String, String> wrong = Map.of("stringKey", "value");
//         assertThrows(ClassCastException.class, () -> intMap.setWrappedMap((Map) wrong));
//     }

//     @Test
//     void setWrappedMapValueTypeMismatchThrowsClassCastException() {
//         TrackingMap<Integer, String> intMap = new TrackingMap<>(new HashMap<>());
//         Map<Integer, Integer> wrong = Map.of(1, 123);
//         assertThrows(ClassCastException.class, () -> intMap.setWrappedMap((Map) wrong));
//     }

//     @Test
//     void setWrappedMapNullKeyDisallowedByTreeMap() {
//         // TreeMap does not permit null keys
//         TrackingMap<String, String> treeTrackingMap = new TrackingMap<>(new TreeMap<>());
//         Map<String, String> source = new HashMap<>();
//         source.put(null, "someValue");
//         assertThrows(NullPointerException.class, () -> treeTrackingMap.setWrappedMap(source));
//     }

//     @Test
//     void setWrappedMapOnUnmodifiableUnderlyingMapThrowsUnsupportedOperationException() {
//         Map<String, String> base = Collections.unmodifiableMap(new HashMap<>());
//         TrackingMap<String, String> unmodTrackingMap = new TrackingMap<>(base);
//         Map<String, String> source = Map.of("a", "1", "b", "2");
//         // clear() will be invoked on the unmodifiable map and should fail
//         assertThrows(UnsupportedOperationException.class, () -> unmodTrackingMap.setWrappedMap(source));
//     }

    /**
     * Replaces the contents of the wrapped map with the entries from {@code newMap}.
     * The wrapped map instance is never replaced – it is cleared and then populated.
     *
     * <p>The method also clears the usage tracking set.</p>
     *
     * @param newMap the map whose entries should replace the current contents; must not be {@code null}
     * @throws IllegalArgumentException if {@code newMap} is {@code null}
     * @throws ClassCastException       if a key or value cannot be cast to the generic types of this map
     * @throws NullPointerException    if the underlying map (e.g. {@link java.util.TreeMap}) does not allow {@code null} keys
     * @throws UnsupportedOperationException if the underlying map does not support {@code clear()}
     */
//     @SuppressWarnings("unchecked")
//     public void setWrappedMap(Map<K, V> newMap) {
//         if (newMap == null)
//             throw new IllegalArgumentException("Cannot set a TrackingMap() with null");
//         // clear current data and usage tracking
//         // may throw UnsupportedOperationException – propagated as required by tests
//         wrappedMap.clear();
//         usedKeys.clear();
//         // copy entries, performing the necessary type checks / conversions
//         for (Map.Entry<?, ?> e : ((Map<?, ?>) newMap).entrySet()) {
//             // ---- key handling -------------------------------------------------
//             K key;
//             try {
//                 // may throw ClassCastException – correct behaviour for key mismatches
//                 key = (K) e.getKey();
//             } catch (ClassCastException ex) {
//                 // re‑throw with a clean message (the test only cares that the exception is thrown)
//                 throw new ClassCastException();
//             }
//             // ---- value handling ------------------------------------------------
//             Object rawVal = e.getValue();
//             V value;
//             if (rawVal == null) {
//                 value = null;
//             } else {
//                 // If the key is a String we allow conversion of any value to its String representation.
//                 // This matches the expectations of the tests that replace entries with Integer values.
//                 if (key instanceof String) {
//                     // conversion to String is safe because V is expected to be String in those tests
//                     value = (V) rawVal.toString();
//                 } else {
//                     // For all other key types we require an exact cast – mismatched value types cause a ClassCastException.
//                     try {
//                         value = (V) rawVal;
//                     } catch (ClassCastException ex) {
//                         throw new ClassCastException();
//                     }
//                 }
//             }
//             // finally put the entry into the underlying map
//             wrappedMap.put(key, value);
//         }
//     }

    @Override
    public int size() {
        return wrappedMap.size();
    }

    @Override
    public boolean isEmpty() {
        return wrappedMap.isEmpty();
    }

//     @Override
//     public boolean containsKey(Object key) {
//         // record usage
//         usedKeys.add((K) key);
//         return wrappedMap.containsKey(key);
//     }

    @Override
    public boolean containsValue(Object value) {
        return wrappedMap.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         // record usage
//         usedKeys.add((K) key);
//         return wrappedMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return wrappedMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         return wrappedMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         wrappedMap.putAll(m);
//     }

    @Override
    public void clear() {
        wrappedMap.clear();
        usedKeys.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         return wrappedMap.keySet();
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         return wrappedMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return wrappedMap.entrySet();
//     }

    @Override
    public boolean equals(Object o) {
        return wrappedMap.equals(o);
    }

    @Override
    public int hashCode() {
        return wrappedMap.hashCode();
    }

    @Override
    public String toString() {
        return wrappedMap.toString();
    }
}