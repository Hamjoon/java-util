package com.cedarsoftware.util;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Locale;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_getWrappedMap_Test implements Map<K, V> {

    private CaseInsensitiveMap<String, Integer> ciMap;

    private Map<String, Integer> wrappedMap;

    /**
     * The map that actually stores the entries.  It is the object returned by {@link #getWrappedMap()}.
     */
//     private final Map<Object, V> map;

    /**
     * Helper map that stores the lower‑cased representation of string keys → the original key object.
     */
    private final Map<String, Object> caseMap = new LinkedHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor for the majority of tests
        ciMap = new CaseInsensitiveMap<>();
        wrappedMap = ciMap.getWrappedMap();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination
        ciMap = null;
        wrappedMap = null;
    }

    /**
     * Supplies a stream of different concrete map implementations.
     */
//     private static Stream<Map<String, Integer>> mapProvider() {
//         return Stream.of(new HashMap<>(), new TreeMap<>(), new ConcurrentHashMap<>(), new LinkedHashMap<>(), new WeakHashMap<>(), new ConcurrentSkipListMap<>());
//     }

    /**
     * Returns the underlying map that actually stores the entries.
     * Modifications to the returned map are reflected in this {@code CaseInsensitiveMap}
     * and vice‑versa.
     *
     * @return the wrapped map instance
     */
//     public Map<Object, V> getWrappedMap() {
//         return map;
//     }

    /**
     * Example of creating a map that uses a {@link TreeMap} as its backing store.
     */
    public static <K, V> CaseInsensitiveMap<K, V> treeMap() {
        return new CaseInsensitiveMap<>(new TreeMap<>());
    }

    /**
     * Example of creating a map that uses a {@link ConcurrentHashMap} as its backing store.
     */
    public static <K, V> CaseInsensitiveMap<K, V> concurrentHashMap() {
        return new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
    }

    /**
     * Example of creating a map that uses a {@link ConcurrentSkipListMap} as its backing store.
     */
    public static <K, V> CaseInsensitiveMap<K, V> concurrentSkipListMap() {
        return new CaseInsensitiveMap<>(new ConcurrentSkipListMap<>());
    }

    /**
     * Example of creating a map that uses a {@link WeakHashMap} as its backing store.
     */
    public static <K, V> CaseInsensitiveMap<K, V> weakHashMap() {
        return new CaseInsensitiveMap<>(new WeakHashMap<>());
    }

//     @Test
//     void getWrappedMap_returnsSameInstanceEachCall() {
//         Map<String, Integer> first = ciMap.getWrappedMap();
//         Map<String, Integer> second = ciMap.getWrappedMap();
//         assertSame(first, second, "getWrappedMap should return the same underlying map instance");
//     }

//     @Test
//     void getWrappedMap_isLinkedHashMapForDefaultConstructor() {
//         assertTrue(wrappedMap instanceof LinkedHashMap, "Default constructor should wrap a LinkedHashMap");
//     }

//     @Test
//     void modificationsThroughCaseInsensitiveMapAreVisibleInWrappedMap() {
//         ciMap.put("One", 1);
//         ciMap.put("Two", 2);
//         assertEquals(2, wrappedMap.size(), "Wrapped map size must reflect puts on the CI map");
//         assertEquals(1, wrappedMap.get("One"));
//         assertEquals(2, wrappedMap.get("Two"));
//     }

//     @Test
//     void modificationsThroughWrappedMapAreVisibleInCaseInsensitiveMap() {
//         wrappedMap.put("Alpha", 10);
//         wrappedMap.put("Beta", 20);
//         assertEquals(2, ciMap.size(), "CI map size must reflect puts on the wrapped map");
//         assertEquals(10, ciMap.get("Alpha"));
//         assertEquals(20, ciMap.get("Beta"));
//     }

//     @Test
//     void getWrappedMap_respectsInitialCapacityConstructor() {
//         CaseInsensitiveMap<String, String> mapWithCapacity = new CaseInsensitiveMap<>(32);
//         Map<String, String> inner = mapWithCapacity.getWrappedMap();
//         assertNotNull(inner, "Wrapped map must not be null");
//         assertTrue(inner instanceof LinkedHashMap, "Constructor with initial capacity should still use a LinkedHashMap");
//     }

//     @Test
//     void getWrappedMap_respectsInitialCapacityAndLoadFactorConstructor() {
//         CaseInsensitiveMap<String, String> mapWithCapacityAndLoad = new CaseInsensitiveMap<>(16, 0.75f);
//         Map<String, String> inner = mapWithCapacityAndLoad.getWrappedMap();
//         assertNotNull(inner);
//         assertTrue(inner instanceof LinkedHashMap, "Constructor with capacity and load factor should still use a LinkedHashMap");
//     }

//     @Test
//     void getWrappedMap_returnsCorrectConcreteMapWhenSourceIsTreeMap() {
//         Map<String, Integer> source = new TreeMap<>();
//         source.put("a", 1);
//         source.put("b", 2);
//         CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source, new TreeMap<>());
//         Map<String, Integer> inner = map.getWrappedMap();
//         assertTrue(inner instanceof TreeMap, "When source is a TreeMap, the wrapped map should be a TreeMap");
//         assertEquals(source, inner, "Wrapped map must contain the same entries as the source");
//     }

//     @Test
//     void getWrappedMap_returnsCorrectConcreteMapWhenSourceIsHashMap() {
//         Map<String, Integer> source = new HashMap<>();
//         source.put("x", 100);
//         source.put("y", 200);
//         CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
//         Map<String, Integer> inner = map.getWrappedMap();
//         assertTrue(inner instanceof HashMap, "When source is a HashMap, the wrapped map should be a HashMap");
//         assertEquals(source, inner, "Wrapped map must contain the same entries as the source");
//     }

//     @Test
//     void getWrappedMap_isCaseInsensitiveForStringKeys() {
//         ciMap.put("Key", 42);
//         // Access via different case through the CI map – should succeed
//         assertEquals(42, ciMap.get("key"));
//         // Direct access to the wrapped map is case‑sensitive (it's a normal map)
//         assertNull(wrappedMap.get("key"));
//         // The original key string is retained
//         assertTrue(wrappedMap.containsKey("Key"));
//     }

//     @Test
//     void defaultMapRetrieval_returnsNonNullMap() {
//         assertNotNull(wrappedMap, "The wrapped map should never be null for the default constructor");
//     }

//     @ParameterizedTest(name = "{index}: constructor with {0}")
//     @MethodSource("mapProvider")
//     void constructorWithSpecificMap_returnsSameInstance(Map<String, Integer> suppliedMap) {
//         // Create a CI map using the supplied concrete map as the backing store.
//         CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>(suppliedMap);
//         // The wrapped map must be the exact same instance we passed in.
//         assertSame(suppliedMap, ci.getWrappedMap(), "The wrapped map should be the same instance that was supplied to the constructor");
//     }

//     @Test
//     void wrappedMapReflectsExternalModifications_andCaseInsensitiveLookup() {
//         // Prepare a base map with one entry and pass it to the CI map.
//         Map<String, Integer> base = new HashMap<>();
//         base.put("One", 1);
//         CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>(base);
//         Map<String, Integer> inner = ci.getWrappedMap();
//         // Add a new entry directly to the underlying map.
//         inner.put("Two", 2);
//         // Verify the CI map sees the new entry.
//         assertEquals(2, ci.size(), "CI map size must reflect external addition");
//         // Case‑insensitive lookup should succeed.
//         assertEquals(2, ci.get("two"), "Case‑insensitive get should return the value added externally");
//         // Direct lookup on the wrapped map is case‑sensitive.
//         assertNull(inner.get("two"));
//         assertTrue(inner.containsKey("Two"));
//     }

//     @Test
//     void constructorWithNullMap_throwsException() {
//         // The exact exception type may be NullPointerException or IllegalArgumentException.
//         // Using assertThrows with the most generic RuntimeException to cover both.
//         assertThrows(RuntimeException.class, () -> new CaseInsensitiveMap<String, Integer>(null), "Passing null to the constructor should throw an exception");
//     }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        if (key instanceof String) {
            return caseMap.containsKey(((String) key).toLowerCase(Locale.ROOT));
        }
        return map.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         if (key instanceof String) {
//             Object realKey = caseMap.get(((String) key).toLowerCase(Locale.ROOT));
//             return realKey == null ? null : map.get(realKey);
//         }
//         return map.get(key);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V put(K key, V value) {
//         if (key instanceof String) {
//             String lower = ((String) key).toLowerCase(Locale.ROOT);
//             Object previousKey = caseMap.put(lower, key);
//             // If a different original key with the same lower‑case already existed,
//             // remove its entry from the underlying map so we don't keep a stale key.
//             if (previousKey != null && !previousKey.equals(key))
//                 map.remove(previousKey);
//         }
//         return map.put(key, value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object key) {
//         if (key instanceof String) {
//             String lower = ((String) key).toLowerCase(Locale.ROOT);
//             Object realKey = caseMap.remove(lower);
//             return realKey == null ? null : map.remove(realKey);
//         }
//         return map.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

    @Override
    public void clear() {
        map.clear();
        caseMap.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         // The underlying map stores the original keys, so we can safely cast.
//         @SuppressWarnings("unchecked")
//         Set<K> ks = (Set<K>) map.keySet();
//         return ks;
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The underlying map stores entries with the original key type.
//         @SuppressWarnings("unchecked")
//         Set<Entry<K, V>> es = (Set<Entry<K, V>>) map.entrySet();
//         return es;
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return map.equals(o);
    }

    @Override
    public int hashCode() {
        return map.hashCode();
    }

    @Override
    public String toString() {
        return map.toString();
    }

    /**
     * Convenience method used by some callers – creates a map with the same
     *  concrete type as the supplied {@code map}.
     */
    @SuppressWarnings("unchecked")
    public static <K, V> CaseInsensitiveMap<K, V> of(Map<K, V> map) {
        return new CaseInsensitiveMap<>(map);
    }
}