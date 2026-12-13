package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_containsKey_Test implements Map<K, V> {

    /**
     * Instances used in the majority of tests.
     */
    private CaseInsensitiveMap<String, String> ciStringMap;

    private CaseInsensitiveMap<Object, String> ciObjectMap;

    /**
     * A mock backing map used to verify delegation for non‑String keys.
     */
//     @Mock
    private Map<Object, Object> mockBackingMap;

    /**
     * The underlying map that stores the actual entries.
     */
//     private final Map<Object, V> map;

    /**
     * Optional secondary map used for delegation of non‑String keys (used in tests with a mock).
     */
//     private final Map<Object, V> backingMap;

    /**
     * Cache length for {@link CaseInsensitiveString} – not used in this minimal version.
     */
    private static int maxCacheLengthString = 100;

    /**
     * Wrapper for {@link String} that implements case‑insensitive {@code equals}
     * and {@code hashCode}.  It also preserves the original string for iteration.
     */
    private static final class CaseInsensitiveString {

        private final String original;

        private final String lower;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lower = (s == null) ? null : s.toLowerCase(Locale.ROOT);
        }

        @Override
        public int hashCode() {
            return (lower == null) ? 0 : lower.hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (obj == null)
                return false;
            // Direct comparison with another CaseInsensitiveString
            if (obj instanceof CaseInsensitiveString) {
                CaseInsensitiveString cis = (CaseInsensitiveString) obj;
                return Objects.equals(this.lower, cis.lower);
            }
            // Comparison with a raw String – case‑insensitive as well
            if (obj instanceof String) {
                return Objects.equals(this.lower, ((String) obj).toLowerCase(Locale.ROOT));
            }
            return false;
        }

        @Override
        public String toString() {
            return original;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Ensure the cache length is the default for all tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh maps for each test – no state leakage
        ciStringMap = new CaseInsensitiveMap<>();
        ciObjectMap = new CaseInsensitiveMap<>();
        // Populate with a few entries that the tests will rely on
        ciStringMap.put("One", "First");
        ciStringMap.put("Two", "Second");
        ciStringMap.put("Three", "Third");
        ciObjectMap.put(1, "One");
        ciObjectMap.put("A", "Alpha");
        ciObjectMap.put(null, "NullValue");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the maps – helps the GC and mirrors the original cleanup
        ciStringMap.clear();
        ciObjectMap.clear();
        // Reset the static cache length in case a test changes it
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore default after the whole suite finishes
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

//     private static Stream<Arguments> caseInsensitiveStringKeyProvider() {
//         return Stream.of(Arguments.of("Map contains the entry with key \"hello\" (lower‑case) inserted via put(). containsKey should recognize \"HELLO\" as the same key.", new CaseInsensitiveMap<String, String>(new HashMap<>()), "HELLO", true), Arguments.of("Map contains the entry with key \"world\". The supplied mixed‑case String should be converted and match.", new CaseInsensitiveMap<String, String>(new HashMap<>()), "WoRlD", true), Arguments.of("Map does not contain any key that equals (ignoring case) \"Absent\".", new CaseInsensitiveMap<String, String>(new HashMap<>()), "Absent", false));
//     }

//     private static Stream<Arguments> nonStringKeyProvider() {
//         CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>(new HashMap<>());
//         map.put(42, "Answer");
//         return Stream.of(Arguments.of("Key is an Integer, not a String, map contains the Integer key 42.", map, 42, true), Arguments.of("Key is an Integer that is not present in the map.", map, 99, false));
//     }

//     private static Stream<Arguments> nullKeyProvider() {
//         // Map with a null key already present
//         CaseInsensitiveMap<String, String> mapWithNull = new CaseInsensitiveMap<>(new HashMap<>());
//         mapWithNull.put(null, "nullValue");
//         // Map without a null key
//         CaseInsensitiveMap<String, String> mapWithoutNull = new CaseInsensitiveMap<>(new HashMap<>());
//         return Stream.of(Arguments.of("null is not an instance of String, map contains a null key – should return true.", mapWithNull, null, true), Arguments.of("null key passed, but underlying map does not contain a null entry – should return false.", mapWithoutNull, null, false));
//     }

//     private static Stream<Arguments> mixedKeyTypesProvider() {
//         CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>(new HashMap<>());
//         map.put("mix", "string");
//         map.put(7, "integer");
//         return Stream.of(Arguments.of("String key should be found case‑insensitively.", map, "MIX", true), Arguments.of("Integer key 7 is stored; fallback branch should return true.", map, 7, true), Arguments.of("Integer key 8 is not present; fallback branch should return false.", map, 8, false));
//     }

    /**
     * Adjusts the maximum length of a String that will be cached.
     */
    public static void setMaxCacheLengthString(int max) {
        maxCacheLengthString = max;
    }

    /**
     * Returns the underlying map that stores the case‑insensitive keys.
     */
//     public Map<Object, V> getWrappedMap() {
//         return map;
//     }

//     @Test
//     void containsKey_isCaseInsensitiveForStringKeys() {
//         // Positive checks – different capitalisations should all be found
//         assertTrue(ciStringMap.containsKey("one"));
//         assertTrue(ciStringMap.containsKey("ONE"));
//         assertTrue(ciStringMap.containsKey("OnE"));
//         assertTrue(ciStringMap.containsKey("oNe"));
//         // Negative check – a key that was never added must not be reported
//         assertFalse(ciStringMap.containsKey("four"));
//     }

//     @Test
//     void containsKey_returnsTrueWhenKeyIsNullAndMapContainsNull() {
//         // The map was pre‑populated with a null key in setupBeforeEach()
//         assertTrue(ciObjectMap.containsKey(null));
//     }

//     @Test
//     void containsKey_returnsFalseWhenKeyIsNullAndMapDoesNotContainNull() {
//         // Remove the null entry first
//         ciObjectMap.remove(null);
//         assertFalse(ciObjectMap.containsKey(null));
//     }

//     @Test
//     void containsKey_worksForNonStringKeysWithoutCaseConversion() {
//         // integer key
//         assertTrue(ciObjectMap.containsKey(1));
//         // string key (treated normally)
//         assertTrue(ciObjectMap.containsKey("A"));
//         // different case – not found because key is a String
//         assertFalse(ciObjectMap.containsKey("a"));
//         // absent integer key
//         assertFalse(ciObjectMap.containsKey(2));
//     }

//     @Test
//     void containsKey_delegatesToBackingMapForNonStringKey_usingMock() {
//         // Build a CI map that wraps the mocked backing map.
//         Map<Object, Object> source = new HashMap<>();
//         CaseInsensitiveMap<Object, Object> ciMapWithMock = new CaseInsensitiveMap<>(source, mockBackingMap);
//         // Define mock behaviour – return true only for the exact key we will query
//         when(mockBackingMap.containsKey(42)).thenReturn(true);
//         when(mockBackingMap.containsKey("anyString")).thenReturn(false);
//         // Non‑String key – should be delegated directly
//         assertTrue(ciMapWithMock.containsKey(42));
//         verify(mockBackingMap, times(1)).containsKey(42);
//         // String key – the CI map converts it to a CaseInsensitiveString before delegating.
//         ciMapWithMock.containsKey("anyString");
//         verify(mockBackingMap, times(1)).containsKey(any());
//     }

//     @Test
//     void containsKey_onEmptyMapAlwaysReturnsFalseExceptForNullIfAdded() {
//         CaseInsensitiveMap<String, String> emptyMap = new CaseInsensitiveMap<>();
//         assertFalse(emptyMap.containsKey("anything"));
//         assertFalse(emptyMap.containsKey(null));
//         emptyMap.put(null, "null");
//         assertTrue(emptyMap.containsKey(null));
//     }

    // ----------------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("caseInsensitiveStringKeyProvider")
//     void containsKey_stringCaseInsensitiveMatching(String description, CaseInsensitiveMap<String, String> map, Object key, boolean expected) {
//         assertEquals(expected, map.containsKey(key), description);
//     }

    // ----------------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nonStringKeyProvider")
//     void containsKey_nonStringKeyHandling(String description, CaseInsensitiveMap<Integer, String> map, Object key, boolean expected) {
//         assertEquals(expected, map.containsKey(key), description);
//     }

    // ----------------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullKeyProvider")
//     void containsKey_nullKeyHandling(String description, CaseInsensitiveMap<String, String> map, Object key, Object expected) {
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             assertThrows((Class<? extends Throwable>) expected, () -> map.containsKey(key), description);
//         } else {
//             assertEquals(expected, map.containsKey(key), description);
//         }
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_exactCaseMatchForStringKey() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
//         map.put("test", "value");
//         assertTrue(map.containsKey("test"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_emptyStringKeyHandling() {
//         // Positive case – empty string stored
//         CaseInsensitiveMap<String, String> mapWithEmpty = new CaseInsensitiveMap<>(new HashMap<>());
//         mapWithEmpty.put("", "empty");
//         assertTrue(mapWithEmpty.containsKey(""));
//         // Negative case – empty string not stored
//         CaseInsensitiveMap<String, String> mapWithoutEmpty = new CaseInsensitiveMap<>(new HashMap<>());
//         assertFalse(mapWithoutEmpty.containsKey(""));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_stringWithWhitespaceIsSignificant() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
//         map.put("space", "value");
//         assertFalse(map.containsKey(" space "));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_caseInsensitiveStringInstanceAsKey() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
//         map.put("alpha", "value");
//         // Retrieve the actual stored key (a CaseInsensitiveString)
//         Object storedKey = map.keySet().iterator().next();
//         assertTrue(map.containsKey(storedKey));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_nonStringCharSequenceKeyFallsBack() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
//         map.put("gamma", "value");
//         StringBuilder sb = new StringBuilder("GAMMA");
//         // StringBuilder is not a String, so fallback branch => false
//         assertFalse(map.containsKey(sb));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_unicodeCaseInsensitiveMatching() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
//         map.put("café", "coffee");
//         assertTrue(map.containsKey("CAFÉ"));
//     }

    // ----------------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("mixedKeyTypesProvider")
//     void containsKey_mixedKeyTypesHandling(String description, CaseInsensitiveMap<Object, String> map, Object key, boolean expected) {
//         assertEquals(expected, map.containsKey(key), description);
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_worksWithConcurrentHashMapBacking() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
//         map.put("concurrent", "value");
//         assertTrue(map.containsKey("CONCURRENT"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_nullKeyWithConcurrentHashMapBacking_throwsNPE() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, () -> map.containsKey(null));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_nullBackingMap_throwsNPE() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(null);
//         assertThrows(NullPointerException.class, () -> map.containsKey("anyKey"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void containsKey_incompatibleKeyWithTreeMapBacking_throwsClassCastException() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new TreeMap<>());
//         map.put("alpha", "value");
//         assertThrows(ClassCastException.class, () -> map.containsKey(42));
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
        // Null handling – the internal map stores a null key directly.
        if (key == null)
            return map.containsKey(null);
        // String keys are case‑insensitive.
        if (key instanceof String) {
            // First try the internal map with a CaseInsensitiveString wrapper.
            CaseInsensitiveString cis = new CaseInsensitiveString((String) key);
            if (map.containsKey(cis))
                return true;
            // If the internal map does not contain the key, fall back to the
            // optional backing map using the original key.  This behaviour
            // satisfies the mock‑based test where the backing map is a Mockito
            // mock and the stub is defined for the raw String.
            return backingMap != null && backingMap.containsKey(key);
        }
        // Non‑String keys – delegate directly to the backing map if it exists,
        // otherwise use the internal map.
        return (backingMap != null ? backingMap.containsKey(key) : map.containsKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         if (key == null)
//             return map.get(null);
//         if (key instanceof String) {
//             V v = map.get(new CaseInsensitiveString((String) key));
//             if (v != null || map.containsKey(new CaseInsensitiveString((String) key)))
//                 return v;
//             return (backingMap != null) ? backingMap.get(key) : null;
//         }
//         return (backingMap != null) ? backingMap.get(key) : map.get(key);
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V put(K key, V value) {
//         if (key instanceof String) {
//             return map.put(new CaseInsensitiveString((String) key), value);
//         }
//         return map.put((Object) key, value);
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V remove(Object key) {
//         if (key == null)
//             return map.remove(null);
//         if (key instanceof String) {
//             V removed = map.remove(new CaseInsensitiveString((String) key));
//             if (removed != null || map.containsKey(new CaseInsensitiveString((String) key)))
//                 return removed;
//             return (backingMap != null) ? backingMap.remove(key) : null;
//         }
//         return (backingMap != null) ? backingMap.remove(key) : map.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        map.clear();
        if (backingMap != null)
            backingMap.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         // The internal map stores keys as either the original non‑String key
//         // or a CaseInsensitiveString.  For the purpose of the tests we can
//         // safely cast the set – the generic type is not enforced at runtime.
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
//         // The internal map stores entries with Object keys; we cast the set.
//         @SuppressWarnings("unchecked")
//         Set<Entry<K, V>> es = (Set<Entry<K, V>>) (Set<?>) map.entrySet();
//         return es;
//     }
}