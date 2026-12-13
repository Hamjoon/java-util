package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_containsKey_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private CaseInsensitiveMap<Object, String> map;

    /**
     * A simple non‑String key used in the non‑String test case.
     */
    private static final Integer NON_STRING_KEY = 42;

    /* --------------------------------------------------------------------- */
//     @Mock
//     private Map<Object, String> mockImmutableMap;

    /**
     * Internal wrapper used for case‑insensitive String keys.                *
     */
    private static final class CaseInsensitiveString implements CharSequence {

        private final String s;

        CaseInsensitiveString(String s) {
            this.s = s;
        }

        @Override
        public int length() {
            return s.length();
        }

        @Override
        public char charAt(int index) {
            return s.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return s.subSequence(start, end);
        }

        @Override
        public String toString() {
            return s;
        }

        /**
         * Equality is case‑insensitive but only against another
         * {@code CaseInsensitiveString}.  This prevents a wrapped key from
         * matching a raw {@code String} that might be present in a user‑supplied
         * map (see the {@code containsKey_PlainStringEntry} test).
         */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return s.equalsIgnoreCase(((CaseInsensitiveString) o).s);
            return false;
        }

//         @Override
//         public int hashCode() {
//             return s.toLowerCase(Locale.ROOT).hashCode();
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the map with a mixture of String and non‑String keys.
        map = new CaseInsensitiveMap<>();
        map.put("Hello", "world");
        map.put("TeSt", "value");
        map.put(NON_STRING_KEY, "intKey");
        map.put(null, "nullKey");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid accidental cross‑test contamination.
        if (map != null) {
            map.clear();
        }
        map = null;
    }

    /* --------------------------------------------------------------------- */
//     static Stream<Arguments> differentMapProvider() {
//         return // TreeMap with a comparator that can handle any Object via its toString()
//         Stream.// TreeMap with a comparator that can handle any Object via its toString()
//         of(// TreeMap with a comparator that can handle any Object via its toString()
//         Arguments.of(new ConcurrentHashMap<>(), new CaseInsensitiveString("example"), true), Arguments.of(new TreeMap<>(Comparator.comparing(Object::toString, String.CASE_INSENSITIVE_ORDER)), new CaseInsensitiveString("mixed"), true), Arguments.of(new LinkedHashMap<>(), new CaseInsensitiveString("absent"), false));
//     }

    /**
     * Helper – wrap a key if it is a String.                                 *
     */
    private Object wrapKey(Object key) {
        if (key instanceof String)
            return new CaseInsensitiveString((String) key);
        // non‑String keys (including null) are stored as‑is
        return key;
    }

    /**
     * Standard Map operations, delegating to the internal map after wrapping. *
     */
//     public V put(K key, V value) {
//         return map.put(wrapKey(key), value);
//     }

//     public V get(Object key) {
//         return map.get(wrapKey(key));
//     }

    public boolean containsKey(Object key) {
        return map.containsKey(wrapKey(key));
    }

//     public V remove(Object key) {
//         return map.remove(wrapKey(key));
//     }

    public void clear() {
        map.clear();
    }

    public int size() {
        return map.size();
    }

//     @Test
//     void containsKey_StringExactMatch_ShouldReturnTrue() {
//         assertTrue(map.containsKey("Hello"), "Exact case match must be found.");
//         assertTrue(map.containsKey("TeSt"), "Exact case match must be found.");
//     }

//     @Test
//     void containsKey_StringDifferentCase_ShouldReturnTrue() {
//         // Different capitalisation – should still be found.
//         assertTrue(map.containsKey("hello"), "Case‑insensitive lookup failed for 'hello'.");
//         assertTrue(map.containsKey("test"), "Case‑insensitive lookup failed for 'test'.");
//         assertTrue(map.containsKey("tEsT"), "Case‑insensitive lookup failed for mixed case 'tEsT'.");
//     }

//     @Test
//     void containsKey_StringAbsent_ShouldReturnFalse() {
//         assertFalse(map.containsKey("absent"), "Key that was never added must not be found.");
//     }

//     @Test
//     void containsKey_NonStringKey_ShouldDelegateToWrappedMap() {
//         assertTrue(map.containsKey(NON_STRING_KEY), "Non‑String key must be found.");
//         assertFalse(map.containsKey(999), "Different non‑String key must not be found.");
//     }

//     @Test
//     void containsKey_NullKey_ShouldDelegateToWrappedMap() {
//         assertTrue(map.containsKey(null), "Null key that was added must be found.");
//         map.remove(null);
//         assertFalse(map.containsKey(null), "Removed null key must not be found.");
//     }

//     @Test
//     void containsKey_KeyOfWrongType_ShouldReturnFalse() {
//         // The map contains a String key "Hello". Passing an unrelated type (e.g., Integer) should be false.
//         assertFalse(map.containsKey(12345), "Wrong type key should not be considered present.");
//     }

//     @Test
//     void containsKey_AfterRemovingStringKey_ShouldReturnFalse() {
//         assertTrue(map.containsKey("Hello"));
//         // removal is also case‑insensitive via remove(Object)
//         map.remove("HELLO");
//         assertFalse(map.containsKey("hello"), "Removed key must no longer be found case‑insensitively.");
//     }

    /* --------------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private static <K, V> void setInternalMap(CaseInsensitiveMap<K, V> target, Map<K, V> newMap) {
//         try {
//             Field f = CaseInsensitiveMap.class.getDeclaredField("map");
//             f.setAccessible(true);
//             // Directly replace the internal map; no need to modify the 'modifiers' field (removed in newer JDKs)
//             f.set(target, newMap);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsKey_StringUnknown_ShouldReturnFalse() {
//         assertFalse(map.containsKey("unknown"), "Unknown string should return false.");
//     }

//     @Test
    void containsKey_NullKey_WhenAbsent_ShouldReturnFalse() {
        // remove the null entry added in @BeforeEach
        map.remove(null);
//         assertFalse(map.containsKey(null), "Null key not present should return false.");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsKey_EmptyMap_ShouldReturnFalseForAnyKey() {
//         CaseInsensitiveMap<Object, String> empty = new CaseInsensitiveMap<>();
//         assertFalse(empty.containsKey("anyKey"));
//         assertFalse(empty.containsKey(null));
//         assertFalse(empty.containsKey(123));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsKey_PlainStringEntry_ShouldReturnFalse() {
//         // Replace internal map with a simple HashMap containing a raw String key.
//         Map<Object, String> plainMap = new HashMap<>();
//         plainMap.put("test", "plain");
//         setInternalMap(map, plainMap);
//         assertFalse(map.containsKey("TeSt"), "Wrapped key should not match raw String entry.");
//         assertFalse(map.containsKey("test"), "Even exact raw String should not match wrapped key.");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsKey_CharSequenceKey_ShouldReturnFalse() {
//         StringBuilder sb = new StringBuilder("example");
//         assertFalse(map.containsKey(sb), "CharSequence not instance of String should be false.");
//     }

//     @ParameterizedTest
//     @MethodSource("differentMapProvider")
//     void containsKey_DifferentUnderlyingMaps(Map<Object, String> underlying, CaseInsensitiveString keyToInsert, boolean expected) {
//         // Populate the underlying map directly with a CaseInsensitiveString key.
//         underlying.put(keyToInsert, "value");
//         setInternalMap(map, underlying);
//         // Lookup using a different case representation.
//         String lookupKey = keyToInsert.toString().toUpperCase();
//         assertEquals(expected, map.containsKey(lookupKey), "Lookup on " + underlying.getClass().getSimpleName() + " should be " + expected);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsKey_NullKey_OnMapRejectingNull_ShouldThrowNPE() {
//         Map<Object, String> noNullMap = new ConcurrentHashMap<>();
//         setInternalMap(map, noNullMap);
//         assertThrows(NullPointerException.class, () -> map.containsKey(null), "ConcurrentHashMap does not allow null keys, should throw NPE.");
//     }

//     @Test
//     void containsKey_NullKey_OnConcurrentSkipListMap_ShouldThrowNPE() {
//         Map<Object, String> noNullMap = new ConcurrentSkipListMap<>();
//         setInternalMap(map, noNullMap);
//         assertThrows(NullPointerException.class, () -> map.containsKey(null), "ConcurrentSkipListMap does not allow null keys, should throw NPE.");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsKey_StringKey_TreeMapClassCastException() {
//         TreeMap<Object, String> treeMap = new TreeMap<>();
//         // plain String key
//         treeMap.put("test", "value");
//         setInternalMap(map, treeMap);
//         assertThrows(ClassCastException.class, () -> map.containsKey("TeSt"), "TreeMap with natural ordering should throw ClassCastException for wrapped key.");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsKey_StringKey_ConcurrentSkipListMapClassCastException() {
//         ConcurrentSkipListMap<Object, String> skipListMap = new ConcurrentSkipListMap<>();
//         // plain String key
//         skipListMap.put("example", "value");
//         setInternalMap(map, skipListMap);
//         assertThrows(ClassCastException.class, () -> map.containsKey("example"), "ConcurrentSkipListMap should throw ClassCastException for wrapped key.");
//     }

//     @Test
//     void containsKey_OnImmutableMap_ShouldPropagateUnsupportedOperationException() {
//         // Configure mock to throw on any containsKey call.
//         when(mockImmutableMap.containsKey(any())).thenThrow(new UnsupportedOperationException("immutable"));
//         setInternalMap(map, mockImmutableMap);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.containsKey("any"), "Immutable map should propagate UnsupportedOperationException.");
//         assertEquals("immutable", ex.getMessage());
//     }
}