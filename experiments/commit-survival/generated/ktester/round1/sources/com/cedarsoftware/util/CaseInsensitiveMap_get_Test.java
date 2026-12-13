package com.cedarsoftware.util;

import java.util.*;
import java.util.AbstractMap.SimpleEntry;

// class CaseInsensitiveMap_get_Test implements Map<K, V> {

    private CaseInsensitiveMap<Object, Integer> map;

    /**
     * Simple wrapper for case‑insensitive String keys.
     */
    private static final class CaseInsensitiveString {

        private final String original;

        private final String lowered;

        CaseInsensitiveString(String s) {
            this.original = Objects.requireNonNull(s);
            this.lowered = s.toLowerCase(Locale.ROOT);
        }

        String getOriginal() {
            return original;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return lowered.equals(((CaseInsensitiveString) o).lowered);
            if (o instanceof String)
                return lowered.equals(((String) o).toLowerCase(Locale.ROOT));
            return false;
        }

        @Override
        public int hashCode() {
            return lowered.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an internal LinkedHashMap
        map = new CaseInsensitiveMap<>();
        // Populate with a mix of String and non‑String keys
        map.put("Hello", 10);
        map.put(42, 20);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination
        map.clear();
    }

    /**
     * Group: String key handling (case‑insensitive lookup) **
     */
    static List<Object[]> stringKeyProvider() {
        return List.of(new Object[] { "Test", "value1" }, new Object[] { "TeSt", "value1" });
    }

    /**
     * Group: Non‑String key handling (direct lookup) **
     */
    static List<Object[]> nonStringKeyProvider() {
        return List.of(new Object[] { 123, 456 }, new Object[] { null, null });
    }

    /* --------------------------------------------------------------------- */
//     private void setBackingMap(Map<Object, Object> newMap) throws Exception {
//         Field field = CaseInsensitiveMap.class.getDeclaredField("map");
//         field.setAccessible(true);
//         field.set(map, newMap);
//     }

    /**
     * Helper: wrap a key if it is a String.
     */
    private Object wrapKey(Object key) {
        return (key instanceof String) ? new CaseInsensitiveString((String) key) : key;
    }

    /**
     * Helper: unwrap a key for presentation (used by keySet/entrySet).
     */
    private Object unwrapKey(Object key) {
        return (key instanceof CaseInsensitiveString) ? ((CaseInsensitiveString) key).getOriginal() : key;
    }

//     @Test
//     void get_StringKey_IsCaseInsensitive() {
//         // Same key but different capitalisation should retrieve the same value
//         assertEquals(10, map.get("hello"));
//         assertEquals(10, map.get("HELLO"));
//         assertEquals(10, map.get("HeLLo"));
//     }

//     @Test
//     void get_StringKey_ReturnsOriginalKeyCaseInKeySet() {
//         // The original key case must be retained in the keySet
//         assertTrue(map.keySet().contains("Hello"));
//         // The case‑insensitive wrapper should not expose the internal wrapper class
//         for (Object key : map.keySet()) {
//             assertTrue(key instanceof String);
//         }
//     }

//     @Test
//     void get_NonStringKey_IsHandledNormally() {
//         // Non‑String keys are not wrapped – they behave like a normal map
//         assertEquals(20, map.get(42));
//         // A String that looks like the non‑String key must not match
//         assertNull(map.get("42"));
//     }

//     @Test
//     void get_NullKey_ReturnsNullWhenNotPresent() {
//         // By contract, a null key returns null if the map does not contain it
//         assertNull(map.get(null));
//         // Adding a null key should be retrievable (LinkedHashMap supports null keys)
//         map.put(null, 99);
//         assertEquals(99, map.get(null));
//     }

//     @ParameterizedTest(name = "get({0}) should return {1}")
//     @MethodSource("nonStringKeyProvider")
//     void get_NonStringKey_DirectLookup(Object key, Object expected) {
//         // Prepare the map with a non‑String entry.
//         map.put(123, 456);
//         // LinkedHashMap permits null keys – we add it only when expected is non‑null.
//         if (expected != null) {
//             map.put(null, 99);
//         }
//         assertEquals(expected, map.get(key));
//     }

    /**
     * Group: Null key with map that disallows null (ConcurrentHashMap) **
     */
//     @Test
//     void get_NullKey_ConcurrentHashMap_ThrowsNPE() throws Exception {
//         // Replace the backing map with a ConcurrentHashMap (no null keys allowed).
//         setBackingMap(new ConcurrentHashMap<>());
//         // The call should propagate the NPE thrown by ConcurrentHashMap#get(null).
//         assertThrows(NullPointerException.class, () -> map.get(null));
//     }

    /**
     * ---------------------------------------------------------------------
     */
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
        return map.containsKey(wrapKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return map.get(wrapKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         return map.put(wrapKey(key), value);
//     }

//     @Override
//     public V remove(Object key) {
//         return map.remove(wrapKey(key));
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
    }

    /**
     * Returns a Set view of the keys where each element is the original
     *  String (if the key was a String) or the original non‑String key.
     */
//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = map.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return (K) unwrapKey(it.next());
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
// 
//             @Override
//             public boolean contains(Object o) {
//                 return map.containsKey(wrapKey(o));
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 return map.remove(wrapKey(o)) != null;
//             }
// 
//             @Override
//             public void clear() {
//                 map.clear();
//             }
//         };
//     }

    /**
     * Returns a Set view of the entries where each entry's key is the original
     *  String (if applicable).
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<Object, V>> it = map.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         K key = (K) unwrapKey(e.getKey());
//                         V value = e.getValue();
//                         return new SimpleEntry<>(key, value);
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
// 
//             @Override
//             public void clear() {
//                 map.clear();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (!(o instanceof Entry))
//                     return false;
//                 Entry<?, ?> e = (Entry<?, ?>) o;
//                 Object wrappedKey = wrapKey(e.getKey());
//                 V v = map.get(wrappedKey);
//                 return Objects.equals(v, e.getValue());
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 if (!(o instanceof Entry))
//                     return false;
//                 Entry<?, ?> e = (Entry<?, ?>) o;
//                 Object wrappedKey = wrapKey(e.getKey());
//                 if (map.containsKey(wrappedKey) && Objects.equals(map.get(wrappedKey), e.getValue())) {
//                     map.remove(wrappedKey);
//                     return true;
//                 }
//                 return false;
//             }
//         };
//     }

    /**
     * Values collection – delegated directly to the backing map.
     */
//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

    /**
     * ---------------------------------------------------------------------
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return this.entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return this.entrySet().hashCode();
    }

    @Override
    public String toString() {
        return this.entrySet().toString();
    }
}