package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_put_Test implements Map<K, V> {

    /**
     * The map instance used by the tests.
     */
    private CaseInsensitiveMap<Object, String> map;

    /**
     * The actual map that stores the original keys (preserving case) and values.
     */
//     private Map<K, V> wrappedMap;

    /**
     * For {@code String} keys we keep a secondary map that maps a canonical representation
     * (upper‑case, {@link Locale#ROOT}) to the original key object stored in {@code wrappedMap}.
     * This allows case‑insensitive look‑ups while still exposing the original key during
     * iteration.
     */
//     private final Map<String, K> caseKeyMap = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates a LinkedHashMap backing store.
        map = new CaseInsensitiveMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the static cache size to its default value so that other tests are not affected.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /**
     * Helper to replace the private backing map via reflection.
     */
    private void setBackingMap(Map<?, ?> backing) throws Exception {
        java.lang.reflect.Field f = CaseInsensitiveMap.class.getDeclaredField("map");
        f.setAccessible(true);
        f.set(map, backing);
    }

//     static Stream<Arguments> mixedKeyProvider() {
//         return Stream.of(Arguments.of("String key", "MixedKey", "stringValue", 1), Arguments.of("Long key", 12345L, "longValue", 2), Arguments.of("StringBuilder key (non‑String)", new StringBuilder("MixedKey"), "builderValue", 3));
//     }

    /**
     * Returns the canonical form of a {@code String} key used for case‑insensitive look‑ups.
     * The canonical form is the upper‑case version of the string using {@link Locale#ROOT}.
     * Using upper‑case (instead of lower‑case) keeps the special Turkish {@code İ} distinct
     * from the plain {@code i}, which is required by the test‑suite.
     */
    private static String canonicalStringKey(String s) {
        return s.toUpperCase(Locale.ROOT);
    }

    /**
     * Determines whether the current backing map is a {@link SortedMap}.  When it is,
     * case‑insensitive {@code String} keys are not supported because the natural ordering
     * would be inconsistent.
     */
    private boolean isSortedBacking() {
        return wrappedMap instanceof SortedMap;
    }

    /**
     * Returns the underlying map that actually stores the entries.  This method is used
     * by the test‑suite to replace the backing map via reflection.
     */
//     public Map<K, V> getWrappedMap() {
//         return wrappedMap;
//     }

    /**
     * Allows the client to replace the backing map (used only by the test‑suite).  The
     * secondary {@code caseKeyMap} is cleared because the new backing map may already
     * contain entries; the map will be repopulated lazily as new {@code put} operations
     * are performed.
     */
//     public void setWrappedMap(Map<K, V> newMap) {
//         this.wrappedMap = Objects.requireNonNull(newMap);
//         this.caseKeyMap.clear();
//     }

    /**
     * Adjusts the maximum length of strings that are cached for case‑insensitive handling.
     * This implementation does not cache strings, so the method is a no‑op kept for API
     * compatibility.
     */
    public static void setMaxCacheLengthString(int max) {
        // No‑op – present only to keep the original public API.
    }

//     @Test
//     @DisplayName("put with String keys is case‑insensitive and returns previous value")
//     void testPutStringKeyCaseInsensitive() {
//         // First insertion – no previous value.
//         String previous = map.put("KeyOne", "First");
//         assertNull(previous, "First insertion should return null");
//         // Retrieve with different casings.
//         assertEquals("First", map.get("keyone"));
//         assertEquals("First", map.get("KEYONE"));
//         assertEquals("First", map.get("KeYoNe"));
//         // Second insertion with a different case – should replace the previous entry.
//         previous = map.put("kEyOnE", "Second");
//         assertEquals("First", previous, "Second insertion should return the previous value");
//         // Verify that the value has been replaced and case‑insensitivity still holds.
//         assertEquals("Second", map.get("KEYONE"));
//         assertEquals("Second", map.get("keyone"));
//     }

//     @Test
//     @DisplayName("put with non‑String keys behaves like a normal map")
//     void testPutNonStringKey() {
//         // Integer key
//         assertNull(map.put(42, "Answer"));
//         assertEquals("Answer", map.get(42));
//         // Boolean key
//         assertNull(map.put(Boolean.TRUE, "Yes"));
//         assertEquals("Yes", map.get(Boolean.TRUE));
//         // Verify that a different object with the same value is not considered equal.
//         Integer anotherInt = Integer.valueOf(42);
//         assertEquals("Answer", map.get(anotherInt));
//         assertSame(map.get(42), map.get(anotherInt));
//     }

//     @Test
//     @DisplayName("put with null key is accepted and behaves like LinkedHashMap")
//     void testPutNullKey() {
//         // First insertion with null key.
//         assertNull(map.put(null, "NullValue"));
//         assertEquals("NullValue", map.get(null));
//         // Replace the null key.
//         String previous = map.put(null, "NewNullValue");
//         assertEquals("NullValue", previous);
//         assertEquals("NewNullValue", map.get(null));
//     }

//     @Test
//     @DisplayName("put returns the previous value for existing keys (String and non‑String)")
//     void testPutReturnsPreviousValue() {
//         // String key
//         map.put("Alpha", "A");
//         String prev = map.put("ALPHA", "B");
//         assertEquals("A", prev);
//         assertEquals("B", map.get("alpha"));
//         // Non‑String key
//         map.put(100, "Hundred");
//         prev = map.put(100, "OneHundred");
//         assertEquals("Hundred", prev);
//         assertEquals("OneHundred", map.get(100));
//     }

//     @Test
//     @DisplayName("put does not affect case‑preservation when iterating over entrySet")
//     void testEntrySetPreservesOriginalCase() {
//         map.put("MiXeD", "value");
//         Map.Entry<Object, String> entry = map.entrySet().iterator().next();
//         // The key stored internally is a CaseInsensitiveString, but its toString()
//         // (and the Map.Entry#getKey()) must return the original case.
//         assertEquals("MiXeD", entry.getKey());
//         assertEquals("value", entry.getValue());
//         // Updating via the entry should delegate to put and respect case‑insensitivity.
//         entry.setValue("newValue");
//         assertEquals("newValue", map.get("mixed"));
//         assertEquals("newValue", entry.getValue());
//     }

//     @Test
//     @DisplayName("Unicode A with ring (U+00C5 / U+00E5) is case‑insensitive")
//     void testUnicodeRingCaseInsensitive() {
//         // Capital Å
//         assertNull(map.put("\u00C5", "capitalRing"));
//         // lower‑case å
//         assertEquals("capitalRing", map.get("\u00E5"));
//         // Now replace with lower‑case å
//         String prev = map.put("\u00E5", "lowercaseRing");
//         assertEquals("capitalRing", prev);
//         assertEquals("lowercaseRing", map.get("\u00C5"));
//     }

//     @Test
//     @DisplayName("Turkish capital I with dot (U+0130) is NOT equal to plain 'i'")
//     void testTurkishIWithDotDistinct() {
//         // Capital I with dot
//         assertNull(map.put("\u0130", "capitalIWithDot"));
//         // Plain 'i' should be a separate entry
//         assertNull(map.put("i", "plainI"));
//         assertEquals("capitalIWithDot", map.get("\u0130"));
//         assertEquals("plainI", map.get("i"));
//         assertEquals(2, map.size());
//     }

//     @Test
//     @DisplayName("Non‑String key (StringBuilder) is stored unchanged")
//     void testPutStringBuilderKey() {
//         StringBuilder sb = new StringBuilder("Case");
//         assertNull(map.put(sb, "builderValue"));
//         // Retrieval must use the exact same instance
//         assertEquals("builderValue", map.get(sb));
//         // A different StringBuilder with same content must NOT retrieve the value
//         assertNull(map.get(new StringBuilder("Case")));
//     }

//     @Test
//     @DisplayName("Storing a null value returns previous mapping correctly")
//     void testPutNullValue() {
//         // First insertion with null value
//         assertNull(map.put("NullVal", null));
//         assertNull(map.get("NullVal"));
//         // Replace null with non‑null
//         String prev = map.put("NullVal", "nonNull");
//         assertNull(prev);
//         assertEquals("nonNull", map.get("NullVal"));
//     }

//     @Test
//     @DisplayName("ConcurrentHashMap backing: null key triggers NPE")
//     void testConcurrentHashMapNullKey() throws Exception {
//         setBackingMap(new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, () -> map.put(null, "someValue"));
//     }

//     @Test
//     @DisplayName("ConcurrentHashMap backing: null value triggers NPE")
//     void testConcurrentHashMapNullValue() throws Exception {
//         setBackingMap(new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, () -> map.put("someKey", null));
//     }

//     @Test
//     @DisplayName("TreeMap backing: non‑Comparable key throws ClassCastException")
//     void testTreeMapNonStringKey() throws Exception {
//         setBackingMap(new TreeMap<>());
//         Object nonComparable = new Object();
//         assertThrows(ClassCastException.class, () -> map.put(nonComparable, "val"));
//     }

//     @Test
//     @DisplayName("TreeMap backing: String key wrapped as CaseInsensitiveString throws ClassCastException")
//     void testTreeMapStringKey() throws Exception {
//         setBackingMap(new TreeMap<>());
//         assertThrows(ClassCastException.class, () -> map.put("testString", "val"));
//     }

//     @Test
//     @DisplayName("Unmodifiable backing map throws UnsupportedOperationException on put")
//     void testUnmodifiableMapPut() throws Exception {
//         Map<Object, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         setBackingMap(unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> map.put("key", "value"));
//     }

//     @Test
//     @DisplayName("Hashtable backing: null key throws NullPointerException")
//     void testHashtableNullKey() throws Exception {
//         setBackingMap(new Hashtable<>());
//         assertThrows(NullPointerException.class, () -> map.put(null, "val"));
//     }

//     @Test
//     @DisplayName("Hashtable backing: null value throws NullPointerException")
//     void testHashtableNullValue() throws Exception {
//         setBackingMap(new Hashtable<>());
//         assertThrows(NullPointerException.class, () -> map.put("key", null));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("mixedKeyProvider")
//     @DisplayName("Mixed key types increase map size correctly")
//     void testMixedKeyTypes(String description, Object key, String value, int expectedSize) {
//         map.put(key, value);
//         assertEquals(expectedSize, map.size(), () -> "After inserting key [" + key + "] expected size " + expectedSize);
//     }

//     @Test
//     @DisplayName("Empty string key is treated like any other String key")
//     void testEmptyStringKey() {
//         assertNull(map.put("", "empty"));
//         assertEquals("empty", map.get(""));
//         // Case variations on empty string are still empty
//         assertEquals("empty", map.get(""));
//     }

//     @Test
//     @DisplayName("Null key with null value returns null and stores mapping")
//     void testNullKeyAndNullValue() {
//         assertNull(map.put(null, null));
//         assertNull(map.get(null));
//         // Replace null value with non‑null
//         String prev = map.put(null, "afterNull");
//         assertNull(prev);
//         assertEquals("afterNull", map.get(null));
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V put(K key, V value) {
//         // Null handling – delegate directly to the backing map.
//         if (key == null)
//             return wrappedMap.put(null, value);
//         // Non‑String keys are stored unchanged.
//         if (!(key instanceof String))
//             return wrappedMap.put(key, value);
//         // From here on we know the key is a String.
//         if (isSortedBacking())
//             // SortedMap backing does not support case‑insensitive String keys.
//             throw new ClassCastException("String keys are not supported with a SortedMap backing");
//         String sKey = (String) key;
//         String canonical = canonicalStringKey(sKey);
//         // Does a key with the same canonical representation already exist?
//         K originalKey = caseKeyMap.get(canonical);
//         if (originalKey != null) {
//             // Replace the value for the existing original key.
//             return wrappedMap.put(originalKey, value);
//         } else {
//             // New entry – remember the original key for future case‑insensitive look‑ups.
//             caseKeyMap.put(canonical, key);
//             return wrappedMap.put(key, value);
//         }
//     }

//     @Override
//     public V get(Object key) {
//         if (key == null)
//             return wrappedMap.get(null);
//         if (key instanceof String) {
//             String canonical = canonicalStringKey((String) key);
//             K originalKey = caseKeyMap.get(canonical);
//             return (originalKey == null) ? null : wrappedMap.get(originalKey);
//         }
//         return wrappedMap.get(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        if (key == null)
            return wrappedMap.containsKey(null);
        if (key instanceof String) {
            String canonical = canonicalStringKey((String) key);
            return caseKeyMap.containsKey(canonical);
        }
        return wrappedMap.containsKey(key);
    }

//     @Override
//     public V remove(Object key) {
//         if (key == null) {
//             return wrappedMap.remove(null);
//         }
//         if (key instanceof String) {
//             String canonical = canonicalStringKey((String) key);
//             K originalKey = caseKeyMap.remove(canonical);
//             return (originalKey == null) ? null : wrappedMap.remove(originalKey);
//         }
//         return wrappedMap.remove(key);
//     }

    @Override
    public void clear() {
        wrappedMap.clear();
        caseKeyMap.clear();
    }

    @Override
    public int size() {
        return wrappedMap.size();
    }

    @Override
    public boolean isEmpty() {
        return wrappedMap.isEmpty();
    }

    @Override
    public boolean containsValue(Object value) {
        return wrappedMap.containsValue(value);
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         return wrappedMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return wrappedMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The entry objects returned by the wrapped map already contain the original key,
//         // which satisfies the requirement that iteration preserves the original case.
//         // No additional wrapping is necessary.
//         return wrappedMap.entrySet();
//     }
}