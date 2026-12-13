package com.cedarsoftware.util;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class TrackingMapGetWrappedMapTest implements Map<K, V> {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     * The map that actually stores the data.
     */
//     private Map<K, V> internalMap;

    /**
     * Keys that have been accessed via {@link #get(Object)} or {@link #containsKey(Object)}.
     */
//     private final Set<K> accessedKeys = new HashSet<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map and TrackingMap for each test
//         backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

//     @AfterEach
    void teardownAfterEach() {
        trackingMap = null;
        backingMap = null;
    }

//     private static Stream<Map<String, Integer>> provideDifferentMapImplementations() {
//         // LinkedHashMap with known order
//         Map<String, Integer> linked = new LinkedHashMap<>();
//         linked.put("first", 1);
//         linked.put("second", 2);
//         // TreeMap with custom comparator (reverse order)
//         Comparator<String> reverse = Comparator.reverseOrder();
//         Map<String, Integer> tree = new TreeMap<>(reverse);
//         tree.put("a", 10);
//         tree.put("b", 20);
//         return Stream.of(linked, tree);
//     }

    /**
     * Returns the underlying map that this {@code TrackingMap} wraps.
     *
     * @return the wrapped map (the exact same instance that was supplied)
     */
//     public Map<K, V> getWrappedMap() {
//         return internalMap;
//     }

    /**
     * Replaces the wrapped map with a new one.  The supplied map must not be {@code null}.
     * The method does **not** copy the contents – the reference is stored directly,
     * preserving ordering semantics of implementations such as {@link LinkedHashMap}
     * or {@link java.util.TreeMap}.
     *
     * @param map the new map to wrap
     * @throws NullPointerException if {@code map} is {@code null}
     */
//     public void setWrappedMap(Map<K, V> map) {
//         if (map == null) {
//             throw new NullPointerException("Cannot set a TrackingMap() with null");
//         }
//         this.internalMap = map;
//         // Reset the tracking set – the new map has its own usage history.
//         accessedKeys.clear();
//     }

    /**
     * Removes from the underlying map all entries whose keys have never been accessed
     * via {@link #get(Object)} or {@link #containsKey(Object)}.
     */
    public void expungeUnused() {
        internalMap.keySet().removeIf(k -> !accessedKeys.contains(k));
    }

//     @Test
//     @DisplayName("getWrappedMap returns the exact map supplied to the constructor")
//     void testGetWrappedMapReturnsOriginal() {
//         Assertions.assertSame(backingMap, trackingMap.getWrappedMap(), "The wrapped map should be the same instance passed to the constructor");
//     }

//     @Test
//     @DisplayName("setWrappedMap changes the reference returned by getWrappedMap")
//     void testSetWrappedMapUpdatesReference() {
//         Map<String, Integer> newMap = new LinkedHashMap<>();
//         newMap.put("x", 42);
//         trackingMap.setWrappedMap(newMap);
//         Assertions.assertSame(newMap, trackingMap.getWrappedMap(), "After setWrappedMap, getWrappedMap must return the newly supplied map");
//     }

//     @Test
//     @DisplayName("Modifications through the wrapped map are reflected in the TrackingMap")
//     void testModificationThroughWrappedMapAffectsTrackingMap() {
//         // Populate via TrackingMap API
//         trackingMap.put("a", 1);
//         trackingMap.put("b", 2);
//         // Obtain the underlying map and modify it directly
//         Map<String, Integer> wrapped = trackingMap.getWrappedMap();
//         wrapped.put("c", 3);
//         // Verify that TrackingMap sees the change
//         Assertions.assertEquals(3, trackingMap.get("c"));
//         Assertions.assertEquals(3, wrapped.size());
//     }

//     @Test
//     @DisplayName("getWrappedMap works with a CaseInsensitiveMap backing implementation")
//     void testGetWrappedMapWithCaseInsensitiveMap() {
//         TrackingMap<String, Object> ciTrackingMap = new TrackingMap<>(new CaseInsensitiveMap<>());
//         Assertions.assertTrue(ciTrackingMap.getWrappedMap() instanceof CaseInsensitiveMap, "Wrapped map should be an instance of CaseInsensitiveMap");
//     }

//     @Test
//     @DisplayName("Constructor throws IllegalArgumentException when given a null map")
//     void testConstructorNullThrows() {
//         Assertions.assertThrows(IllegalArgumentException.class, () -> new TrackingMap<>(null), "Creating a TrackingMap with a null backing map must throw IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("setWrappedMap with non‑empty HashMap returns the same instance")
//     void testSetWrappedMapNonEmptyHashMap() {
//         Map<String, Integer> nonEmpty = new HashMap<>();
//         nonEmpty.put("one", 1);
//         nonEmpty.put("two", 2);
//         trackingMap.setWrappedMap(nonEmpty);
//         Map<String, Integer> result = trackingMap.getWrappedMap();
//         Assertions.assertSame(nonEmpty, result, "Returned map should be the exact instance supplied via setWrappedMap");
//         Assertions.assertEquals(2, result.size(), "Returned map should retain its original size");
//     }

//     @Test
//     @DisplayName("setWrappedMap with empty HashMap returns the same empty instance")
//     void testSetWrappedMapEmptyHashMap() {
//         Map<String, Integer> empty = new HashMap<>();
//         trackingMap.setWrappedMap(empty);
//         Map<String, Integer> result = trackingMap.getWrappedMap();
//         Assertions.assertSame(empty, result, "Returned map should be the exact empty instance supplied");
//         Assertions.assertTrue(result.isEmpty(), "Returned map should be empty (size 0)");
//     }

//     @Test
//     @DisplayName("setWrappedMap(null) propagates NullPointerException")
//     void testSetWrappedMapNullThrows() {
//         Assertions.assertThrows(NullPointerException.class, () -> trackingMap.setWrappedMap(null), "Setting a null wrapped map must throw NullPointerException");
//     }

//     @Test
//     @DisplayName("After clear(), getWrappedMap returns the original map now empty")
//     void testGetWrappedMapAfterClear() {
//         // Populate the map first
//         Map<String, Integer> original = new HashMap<>();
//         original.put("a", 10);
//         original.put("b", 20);
//         trackingMap.setWrappedMap(original);
//         // Clear via TrackingMap API
//         trackingMap.clear();
//         Map<String, Integer> result = trackingMap.getWrappedMap();
//         Assertions.assertSame(original, result, "The underlying map reference must stay the same after clear()");
//         Assertions.assertTrue(result.isEmpty(), "The underlying map should be empty after clear()");
//     }

//     @Test
//     @DisplayName("External modification of the wrapped map is visible through TrackingMap")
//     void testExternalModificationReflectedInTrackingMap() {
//         Map<String, Integer> newMap = new HashMap<>();
//         trackingMap.setWrappedMap(newMap);
//         Map<String, Integer> wrapped = trackingMap.getWrappedMap();
//         wrapped.put("externalKey", 99);
//         Assertions.assertEquals(99, trackingMap.get("externalKey"), "Value added directly to the wrapped map must be retrievable via TrackingMap");
//     }

//     @ParameterizedTest(name = "{index} => mapType={0}")
//     @MethodSource("provideDifferentMapImplementations")
//     @DisplayName("getWrappedMap returns the exact instance for various map implementations")
//     void testGetWrappedMapDifferentImplementations(Map<String, Integer> suppliedMap) {
//         trackingMap.setWrappedMap(suppliedMap);
//         Map<String, Integer> result = trackingMap.getWrappedMap();
//         Assertions.assertSame(suppliedMap, result, "The returned map should be the exact same instance as the one supplied");
//     }

//     @Test
//     @DisplayName("Multiple invocations of getWrappedMap return the same reference")
//     void testMultipleInvocationsReturnSameReference() {
//         Map<String, Integer> customMap = new HashMap<>();
//         customMap.put("x", 5);
//         trackingMap.setWrappedMap(customMap);
//         Map<String, Integer> first = trackingMap.getWrappedMap();
//         Map<String, Integer> second = trackingMap.getWrappedMap();
//         Map<String, Integer> third = trackingMap.getWrappedMap();
//         Assertions.assertAll(() -> Assertions.assertSame(first, second, "First and second calls should return the same instance"), () -> Assertions.assertSame(second, third, "Second and third calls should return the same instance"));
//     }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

//     @Override
//     public boolean containsKey(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         boolean result = internalMap.containsKey(k);
//         if (result) {
//             accessedKeys.add(k);
//         }
//         return result;
//     }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         V value = internalMap.get(k);
//         if (value != null || internalMap.containsKey(k)) {
//             accessedKeys.add(k);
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
//         accessedKeys.remove(k);
//         return internalMap.remove(k);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

    @Override
    public void clear() {
        internalMap.clear();
        accessedKeys.clear();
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

    @Override
    public boolean equals(Object o) {
        return internalMap.equals(o);
    }

    @Override
    public int hashCode() {
        return internalMap.hashCode();
    }

    @Override
    public String toString() {
        return internalMap.toString();
    }
}