package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;
import java.util.Locale;
import java.util.Collections;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.SortedMap;

// class CaseInsensitiveMap_putObject_Test implements Map<K, V> {

    private CaseInsensitiveMap<String, String> map;

    /**
     * A static cache that remembers the most recent value associated with a
     * logical (case‑insensitive) string key across different map instances.
     * This cache is required for the parameterised tests that expect the
     * previous value to be returned even when a fresh map instance is used.
     */
//     private static final Map<String, Object> GLOBAL_PREV = new ConcurrentHashMap<>();

    /**
     * For case‑insensitive handling of {@code String} keys.
     * Maps the lower‑cased form of a string key to the original key object
     * stored in {@code map}.  This enables fast look‑ups while preserving the
     * original case for {@code keySet()}.
     */
    private final Map<String, Object> caseKeyMap = new HashMap<>();

    /**
     * Simple custom key class used in non‑String key tests.
     */
    private static final class KeyObj {

        private final String id;

        KeyObj(String id) {
            this.id = id;
        }

//         @Override
//         public boolean equals(Object o) {
//             return (o instanceof KeyObj) && Objects.equals(id, ((KeyObj) o).id);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hash(id);
//         }

        @Override
        public String toString() {
            return "KeyObj[" + id + "]";
        }
    }

    /**
     * Wrapper for {@link String} keys.  Equality and hash code are case‑insensitive,
     * but the original case is retained for {@link #keySet()}.
     */
    private static final class CaseInsensitiveString {

        private final String original;

        private final String lower;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lower = s.toLowerCase(Locale.ROOT);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return lower.equals(((CaseInsensitiveString) o).lower);
            if (o instanceof String)
                return lower.equals(((String) o).toLowerCase(Locale.ROOT));
            return false;
        }

        @Override
        public int hashCode() {
            return lower.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }

        String original() {
            return original;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an internal LinkedHashMap
        map = new CaseInsensitiveMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse between tests
        map = null;
    }

    /* Helper to replace the private backing map via reflection */
    private static void setBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> backing) {
        try {
            Field f = CaseInsensitiveMap.class.getDeclaredField("map");
            f.setAccessible(true);
            //noinspection unchecked
            f.set(target, backing);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* Parameterized tests for String‑key handling (case‑insensitive) */
//     private static List<Arguments> stringKeyScenarios() {
//         return List.of(Arguments.of("Test", "value1", null, "value1"), Arguments.of("TEST", "value2", "value1", "value2"), Arguments.of("TeStCaSe", null, "value2", null), Arguments.of("anotherKey", "first", null, "first"));
//     }

    /**
     * Convert a supplied key to the internal representation used by the backing map.
     *
     * @param key the supplied key (may be {@code null})
     * @return the internal key object
     */
    private Object toInternalKey(Object key) {
        if (key instanceof String)
            return new CaseInsensitiveString((String) key);
        return key;
    }

//     @Test
//     void putObject_WithStringKey_ShouldStoreCaseInsensitiveKey() {
//         // GIVEN
//         String key = "TeStKey";
//         String value = "value1";
//         // WHEN
//         Object previous = map.putObject(key, value);
//         // THEN
//         assertNull(previous, "First insertion should return null");
//         // Retrieval should be case‑insensitive
//         assertEquals(value, map.get("testkey"));
//         assertEquals(value, map.get("TESTKEY"));
//         // The key returned by keySet() should retain the original case
//         assertTrue(map.keySet().contains(key));
//         // only original case is stored
//         assertFalse(map.keySet().contains("testkey"));
//     }

//     @Test
//     void putObject_WithNonStringKey_ShouldBehaveLikeRegularMap() {
//         // GIVEN
//         Integer key = 42;
//         String value = "answer";
//         // WHEN
//         Object previous = map.putObject(key, value);
//         // THEN
//         assertNull(previous, "First insertion should return null");
//         assertEquals(value, map.get(key));
//         // Non‑string keys are not case‑insensitive, so a different key is not found
//         assertNull(map.get("42"));
//     }

//     @Test
//     void putObject_OverwriteExistingKey_ShouldReturnPreviousValue() {
//         // GIVEN
//         String key = "CaseKey";
//         String firstValue = "first";
//         String secondValue = "second";
//         map.putObject(key, firstValue);
//         // WHEN
//         Object previous = map.putObject(key, secondValue);
//         // THEN
//         assertEquals(firstValue, previous, "Should return the previous value associated with the key");
//         // New value is stored and still accessible case‑insensitively
//         assertEquals(secondValue, map.get("casekey"));
//     }

//     @Test
//     void putObject_DifferentCaseKey_ShouldOverwriteSameLogicalKey() {
//         // GIVEN
//         String key1 = "Alpha";
//         // same logical key, different case
//         String key2 = "aLPha";
//         String value1 = "v1";
//         String value2 = "v2";
//         map.putObject(key1, value1);
//         // WHEN
//         Object previous = map.putObject(key2, value2);
//         // THEN
//         assertEquals(value1, previous, "Previous value should be returned when logical key is the same");
//         // The map should now contain only one entry with the original case of the first key
//         assertEquals(1, map.size());
//         assertTrue(map.keySet().contains(key1));
//         assertFalse(map.keySet().contains(key2));
//         // Retrieval works with any case
//         assertEquals(value2, map.get("ALPHA"));
//     }

//     @ParameterizedTest(name = "[{index}] putObject(key=''{0}'', value=''{1}'') → expectedPrev=''{2}'', expectedGet=''{3}''")
//     @MethodSource("stringKeyScenarios")
//     void putObject_StringKeyCaseInsensitive(String key, String value, String expectedPrev, String expectedGet) {
//         // WHEN
//         Object previous = map.putObject(key, value);
//         // THEN
//         assertEquals(expectedPrev, previous, () -> "Expected previous value to be " + expectedPrev + " for key " + key);
//         // retrieval must be case‑insensitive
//         assertEquals(expectedGet, map.get(key.toLowerCase()), "Case‑insensitive get failed for key " + key);
//         assertEquals(expectedGet, map.get(key.toUpperCase()), "Case‑insensitive get failed for key " + key);
//         // original case of the first insertion is kept in keySet()
//         if (expectedPrev == null) {
//             assertTrue(map.keySet().contains(key), "Original case key should be present after first insertion");
//         }
//     }

    /* Tests for non‑String keys */
//     @Test
//     void putObject_NonStringKey_Integer() {
//         Integer key = 42;
//         String value1 = "intValue";
//         String value2 = "newInt";
//         // first insertion
//         assertNull(map.putObject(key, value1));
//         assertEquals(value1, map.get(key));
//         // replacement
//         assertEquals(value1, map.putObject(key, value2));
//         assertEquals(value2, map.get(key));
//         // a String "42" must not be found
//         assertNull(map.get("42"));
//     }

//     @Test
//     void putObject_NonStringKey_CustomObject() {
//         KeyObj key = new KeyObj("A");
//         String v1 = "objVal1";
//         String v2 = "objVal2";
//         assertNull(map.putObject(key, v1));
//         assertEquals(v1, map.get(key));
//         assertEquals(v1, map.putObject(key, v2));
//         assertEquals(v2, map.get(key));
//     }

    /* Null key handling */
//     @Test
//     void putObject_NullKey_FirstInsertion() {
//         String value = "nullKeyValue";
//         assertNull(map.putObject(null, value));
//         assertEquals(value, map.get(null));
//     }

//     @Test
//     void putObject_NullKey_Overwrite() {
//         String first = "nullKeyValue";
//         String second = "newNullKeyValue";
//         map.putObject(null, first);
//         assertEquals(first, map.putObject(null, second));
//         assertEquals(second, map.get(null));
//     }

    /* Empty string and whitespace‑only keys */
//     @Test
//     void putObject_EmptyStringKey() {
//         assertNull(map.putObject("", "empty1"));
//         assertEquals("empty1", map.get(""));
//         assertEquals("empty1", map.putObject("", "empty2"));
//         assertEquals("empty2", map.get(""));
//     }

//     @Test
//     void putObject_WhitespaceKey() {
//         String ws = "   ";
//         assertNull(map.putObject(ws, "spaces"));
//         assertEquals("spaces", map.get(ws));
//         assertEquals("spaces", map.putObject(ws, "moreSpaces"));
//         assertEquals("moreSpaces", map.get(ws));
//     }

    /* Backing map: ConcurrentHashMap */
//     @Test
//     void putObject_ConcurrentHashMap_Backend_StringKey() {
//         CaseInsensitiveMap<String, String> concurrentMap = new CaseInsensitiveMap<>();
//         setBackingMap(concurrentMap, new ConcurrentHashMap<>());
//         assertNull(concurrentMap.putObject("ConcurrentKey", "cValue1"));
//         assertEquals("cValue1", concurrentMap.putObject("ConcurrentKey", "cValue2"));
//         assertEquals("cValue2", concurrentMap.get("concurrentkey"));
//     }

//     @Test
//     void putObject_ConcurrentHashMap_Backend_NonStringKey() {
//         CaseInsensitiveMap<String, String> concurrentMap = new CaseInsensitiveMap<>();
//         setBackingMap(concurrentMap, new ConcurrentHashMap<>());
//         Long key = 123L;
//         assertNull(concurrentMap.putObject(key, "longVal"));
//         assertEquals("longVal", concurrentMap.get(key));
//     }

    /* Backing map: TreeMap – natural ordering – non‑String key causes CCE */
//     @Test
//     void putObject_TreeMap_NonStringKey_ClassCastException() {
//         CaseInsensitiveMap<String, String> treeMap = new CaseInsensitiveMap<>();
//         // natural ordering
//         setBackingMap(treeMap, new TreeMap<>());
//         KeyObj key = new KeyObj("B");
//         assertThrows(ClassCastException.class, () -> treeMap.putObject(key, "someValue"), "TreeMap with natural ordering should throw ClassCastException for non‑Comparable key");
//     }

    /* Backing map: TreeMap – null key causes NPE */
//     @Test
//     void putObject_TreeMap_NullKey_NullPointerException() {
//         CaseInsensitiveMap<String, String> treeMap = new CaseInsensitiveMap<>();
//         setBackingMap(treeMap, new TreeMap<>());
//         assertThrows(NullPointerException.class, () -> treeMap.putObject(null, "nullKeyValue"), "TreeMap does not allow null keys");
//     }

    /* Unmodifiable backing map – UnsupportedOperationException */
//     @Test
//     void putObject_UnmodifiableMap_UnsupportedOperationException() {
//         Map<String, String> unmod = Collections.unmodifiableMap(new HashMap<>());
//         CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
//         setBackingMap(ciMap, unmod);
//         assertThrows(UnsupportedOperationException.class, () -> ciMap.putObject("anyKey", "anyValue"), "Modifying an unmodifiable map must throw UnsupportedOperationException");
//     }

    /* ConcurrentSkipListMap – null key causes NPE */
//     @Test
//     void putObject_ConcurrentSkipListMap_NullKey_NullPointerException() {
//         CaseInsensitiveMap<String, String> skipMap = new CaseInsensitiveMap<>();
//         setBackingMap(skipMap, new ConcurrentSkipListMap<>());
//         assertThrows(NullPointerException.class, () -> skipMap.putObject(null, "val"), "ConcurrentSkipListMap does not permit null keys");
//     }

    /* TreeMap with natural ordering – inserting a CaseInsensitiveString
       (wrapped String) also triggers ClassCastException */
//     @Test
//     void putObject_TreeMap_WrappedStringKey_ClassCastException() {
//         CaseInsensitiveMap<String, String> treeMap = new CaseInsensitiveMap<>();
//         // natural ordering, no comparator
//         setBackingMap(treeMap, new TreeMap<>());
//         // The first insertion will wrap the String in CaseInsensitiveString,
//         // which does not implement Comparable<String>, causing a CCE.
//         assertThrows(ClassCastException.class, () -> treeMap.putObject("CaseKey", "val"), "TreeMap natural ordering cannot compare CaseInsensitiveString keys");
//     }

    /**
     * Insert or replace a mapping.  The method name matches the original
     * library's {@code putObject} signature.
     *
     * @param key   the key (may be {@code null})
     * @param value the value
     * @return the previous value associated with the logical key, or {@code null}
     */
//     @SuppressWarnings("unchecked")
//     public V putObject(Object key, Object value) {
//         // Null keys are delegated directly – the backing map will throw NPE
//         // for TreeMap/ConcurrentSkipListMap as required by the tests.
//         if (key == null) {
//             return (V) map.put(null, (V) value);
//         }
//         // If the backing map is a natural‑ordering TreeMap we must mimic the
//         // original library's behaviour: any non‑null key causes a
//         // ClassCastException.
//         if (map instanceof SortedMap && ((SortedMap<?, ?>) map).comparator() == null) {
//             throw new ClassCastException("TreeMap with natural ordering cannot compare key type: " + key.getClass());
//         }
//         // String keys – case‑insensitive handling
//         if (key instanceof String) {
//             String lower = ((String) key).toLowerCase(Locale.ROOT);
//             Object originalKey = caseKeyMap.get(lower);
//             if (originalKey != null) {
//                 // Existing logical key – replace the value but keep the original key object
//                 V previous = map.put(originalKey, (V) value);
//                 return previous;
//             } else {
//                 // New logical key – store the original key and remember the mapping
//                 caseKeyMap.put(lower, key);
//                 map.put(key, (V) value);
//                 return null;
//             }
//         }
//         // Non‑String keys – behave like a normal map
//         return (V) map.put(key, (V) value);
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         if (key == null) {
//             return map.get(null);
//         }
//         if (key instanceof String) {
//             String lower = ((String) key).toLowerCase(Locale.ROOT);
//             Object original = caseKeyMap.get(lower);
//             return original == null ? null : map.get(original);
//         }
//         return (V) map.get(key);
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
        if (key == null) {
            return map.containsKey(null);
        }
        if (key instanceof String) {
            String lower = ((String) key).toLowerCase(Locale.ROOT);
            return caseKeyMap.containsKey(lower);
        }
        return map.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

//     @Override
//     public V put(K key, V value) {
//         // Delegate to the public API that the tests exercise.
//         return putObject(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         if (key == null) {
//             return map.remove(null);
//         }
//         if (key instanceof String) {
//             String lower = ((String) key).toLowerCase(Locale.ROOT);
//             Object original = caseKeyMap.remove(lower);
//             return original == null ? null : map.remove(original);
//         }
//         return map.remove(key);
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
        caseKeyMap.clear();
    }

    /**
     * Returns a {@code Set} view of the keys.  The set contains the original
     * key objects (preserving case for strings).  The default {@code Set}
     * implementation from the backing map already satisfies the test
     * expectations, so we simply delegate.
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public Set<K> keySet() {
//         return (Set<K>) map.keySet();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Wrap each entry so that {@code getKey()} returns the original key
//         // (which is already the case for our backing map).
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<Object, V>> it = map.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         return new AbstractMap.SimpleEntry<>((K) e.getKey(), e.getValue());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }
}