package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.TreeMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_remove_Test {

    private CaseInsensitiveMap<String, String> caseInsensitiveMap;

    private CaseInsensitiveMap<Integer, String> intKeyMap;

    /**
     *  The underlying map that actually stores the data.  Tests replace this field via reflection in order
     *  to exercise different map implementations (e.g., {@link java.util.concurrent.ConcurrentHashMap},
     * import java.util.Set;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import java.util.List;
     * import java.util.Collection;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.concurrent.ConcurrentHashMap;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.util.TreeMap;
     * import java.util.Map;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.*;
     * import java.util.HashMap;
     * import org.junit.jupiter.api.AfterEach;
     *  {@link java.util.TreeMap}, etc.).
     */
//     private Map<Object, V> map = new HashMap<>();

    /**
     * ---------------------------------------------------------------------
     */
    private static final class CaseInsensitiveString implements CharSequence {

        private final String original;

        private final String lower;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lower = s == null ? null : s.toLowerCase();
        }

        @Override
        public int length() {
            return original.length();
        }

        @Override
        public char charAt(int index) {
            return original.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return original.subSequence(start, end);
        }

        @Override
        public String toString() {
            return original;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return lower.equals(((CaseInsensitiveString) o).lower);
            if (o instanceof String)
                return lower.equals(((String) o).toLowerCase());
            return false;
        }

        @Override
        public int hashCode() {
            return lower.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        caseInsensitiveMap = new CaseInsensitiveMap<>();
        intKeyMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        if (caseInsensitiveMap != null) {
            caseInsensitiveMap.clear();
        }
        if (intKeyMap != null) {
            intKeyMap.clear();
        }
    }

    /**
     * Replace the private {@code map} field inside {@link CaseInsensitiveMap}
     * with a map supplied by the test. This allows us to exercise different
     * underlying implementations (ConcurrentHashMap, TreeMap, …) without
     * altering the production code.
     */
    private static void injectInternalMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> newMap) {
        try {
            Field f = CaseInsensitiveMap.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(target, newMap);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Create an instance of the private inner class {@code CaseInsensitiveString}
     * via reflection. This is needed for the test that stores the wrapper
     * directly as a key.
     */
    private static Object createCaseInsensitiveString(String value) {
        try {
            Class<?> cisClass = Class.forName("com.cedarsoftware.util.CaseInsensitiveMap$CaseInsensitiveString");
            return cisClass.getDeclaredConstructor(String.class).newInstance(value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    // ---------- Group: remove with String key (case‑insensitive branch) ----------
    private static List<Arguments> stringKeyCases() {
        return List.of(// key "TeSt" should match lower‑case "test" entry with value 42
        Arguments.of("TeSt", "42", "Map contains entry with key \"test\" (lower‑case) and value 42."), // absent key returns null
        Arguments.of("ABSENT", null, "Key not present, should return null."), // null key – fallback to underlying map.remove(null) which returns null
        Arguments.of(null, null, "Null is not a String, fallback to map.remove(null) which returns null."));
    }

    /**
     * ---------------------------------------------------------------------
     */
    private Object toInternalKey(Object key) {
        if (key instanceof String) {
            // wrap only non‑null strings; null is stored as null
            return key == null ? null : new CaseInsensitiveString((String) key);
        }
        // non‑String keys (including null) are stored unchanged
        return key;
    }

    @Test
    void remove_StringKey_IgnoresCaseAndReturnsValue() {
        caseInsensitiveMap.put("TeStKey", "value1");
        caseInsensitiveMap.put("another", "value2");
        assertEquals(2, caseInsensitiveMap.size());
        String removed = caseInsensitiveMap.remove("testkey");
        assertEquals("value1", removed, "remove should return the associated value");
        assertEquals(1, caseInsensitiveMap.size(), "size should decrease by one");
        assertFalse(caseInsensitiveMap.containsKey("TeStKey"), "original key should no longer be present");
        assertNull(caseInsensitiveMap.get("TESTKEY"), "get should return null for the removed key");
    }

    @Test
    void remove_StringKey_NonExistingKeyReturnsNull() {
        caseInsensitiveMap.put("Existing", "value");
        assertEquals(1, caseInsensitiveMap.size());
        String removed = caseInsensitiveMap.remove("nonexistent");
        assertNull(removed, "remove should return null when key is absent");
        assertEquals(1, caseInsensitiveMap.size(), "size must stay unchanged");
    }

    @Test
    void remove_NonStringKey_DelegatesDirectly() {
        intKeyMap.put(42, "answer");
        intKeyMap.put(7, "lucky");
        assertEquals(2, intKeyMap.size());
        String removed = intKeyMap.remove(42);
        assertEquals("answer", removed);
        assertEquals(1, intKeyMap.size());
        assertFalse(intKeyMap.containsKey(42));
        assertNull(intKeyMap.get(42));
    }

    @Test
    void remove_NonStringKey_WithDifferentObjectTypeReturnsNull() {
        intKeyMap.put(1, "one");
        assertEquals(1, intKeyMap.size());
        String removed = intKeyMap.remove("1");
        assertNull(removed, "remove should return null because the key type does not match");
        assertEquals(1, intKeyMap.size(), "size must remain unchanged");
    }

    @Test
    void remove_StringKey_NullKeyBehavesLikeStandardMap() {
        caseInsensitiveMap.put(null, "nullValue");
        caseInsensitiveMap.put("Key", "value");
        assertEquals(2, caseInsensitiveMap.size());
        String removed = caseInsensitiveMap.remove(null);
        assertEquals("nullValue", removed);
        assertEquals(1, caseInsensitiveMap.size());
        assertFalse(caseInsensitiveMap.containsKey(null));
    }

    @ParameterizedTest(name = "[{index}] remove(String key={0}) → expected={1}")
    @MethodSource("stringKeyCases")
    void remove_StringKey_CaseInsensitiveBranch(Object key, String expected, String description) {
        if ("42".equals(expected)) {
            caseInsensitiveMap.put("test", "42");
        }
        String result = caseInsensitiveMap.remove(key);
        assertEquals(expected, result, description);
        if ("42".equals(expected)) {
            assertEquals(0, caseInsensitiveMap.size(), "Map should be empty after removal");
        }
    }

    // ---------- Group: remove with non-String key present ----------
    @Test
    void remove_NonStringKey_Present() {
        intKeyMap.put(10, "ten");
        assertEquals(1, intKeyMap.size());
        String removed = intKeyMap.remove(10);
        assertEquals("ten", removed);
        assertEquals(0, intKeyMap.size());
        assertFalse(intKeyMap.containsKey(10));
    }

    // ---------- Group: remove with non-String key absent ----------
    @Test
    void remove_NonStringKey_Absent() {
        intKeyMap.put(1, "one");
        assertEquals(1, intKeyMap.size());
        String removed = intKeyMap.remove(3.14);
        assertNull(removed);
        assertEquals(1, intKeyMap.size());
    }

    // ---------- Group: remove with null key present ----------
    @Test
    void remove_NullKey_Present() {
        caseInsensitiveMap.put(null, "nullValue");
        caseInsensitiveMap.put("Key", "value");
        assertEquals(2, caseInsensitiveMap.size());
        String removed = caseInsensitiveMap.remove(null);
        assertEquals("nullValue", removed);
        assertEquals(1, caseInsensitiveMap.size());
        assertFalse(caseInsensitiveMap.containsKey(null));
    }

    // ---------- Group: remove with String key matching directly stored CaseInsensitiveString ----------
    @Test
    void remove_StringKey_MatchingDirectCaseInsensitiveString() throws Exception {
        Map<Object, String> backing = new HashMap<>();
        Object cisKey = createCaseInsensitiveString("Example");
        backing.put(cisKey, "exVal");
        injectInternalMap(caseInsensitiveMap, backing);
        String removed = caseInsensitiveMap.remove("eXamPle");
        assertEquals("exVal", removed);
        assertEquals(0, caseInsensitiveMap.size());
    }

    // ---------- Group: remove with empty String key ----------
    @Test
    void remove_EmptyStringKey() {
        caseInsensitiveMap.put("", "empty");
        assertEquals(1, caseInsensitiveMap.size());
        String removed = caseInsensitiveMap.remove("");
        assertEquals("empty", removed);
        assertEquals(0, caseInsensitiveMap.size());
    }

    // ---------- Group: remove with String key on ConcurrentHashMap underlying map ----------
    @Test
    void remove_StringKey_OnConcurrentHashMap() {
        Map<String, String> concurrent = new ConcurrentHashMap<>();
        concurrent.put("concurrent", "c");
        injectInternalMap(caseInsensitiveMap, concurrent);
        String removed = caseInsensitiveMap.remove("CONCURRENT");
        assertEquals("c", removed);
        assertEquals(0, caseInsensitiveMap.size());
    }

    // ---------- Group: remove with null key on ConcurrentHashMap underlying map ----------
    @Test
    void remove_NullKey_OnConcurrentHashMap_ThrowsNPE() {
        Map<String, String> concurrent = new ConcurrentHashMap<>();
        concurrent.put("a", "b");
        injectInternalMap(caseInsensitiveMap, concurrent);
        assertThrows(NullPointerException.class, () -> caseInsensitiveMap.remove(null));
    }

    // ---------- Group: remove with String key on TreeMap underlying map (CaseInsensitiveString not Comparable) ----------
    @Test
    void remove_StringKey_OnTreeMap_ThrowsClassCastException() {
        Map<String, String> tree = new TreeMap<>();
        tree.put("test", "value");
        injectInternalMap(caseInsensitiveMap, tree);
        assertThrows(ClassCastException.class, () -> caseInsensitiveMap.remove("TeSt"));
    }

    // ---------- Group: remove with non-String key on TreeMap underlying map (type mismatch) ----------
    @Test
    void remove_NonStringKey_OnTreeMap_ThrowsClassCastException() {
        Map<String, String> tree = new TreeMap<>();
        tree.put("one", "1");
        // intKeyMap expects Integer keys but underlying map stores Strings
        injectInternalMap(intKeyMap, tree);
        assertThrows(ClassCastException.class, () -> intKeyMap.remove(10));
    }

    // ---------- Group: remove with String key on ConcurrentSkipListMap underlying map (non‑Comparable key) ----------
    @Test
    void remove_StringKey_OnConcurrentSkipListMap_ThrowsClassCastException() {
        Map<String, String> skip = new ConcurrentSkipListMap<>();
        skip.put("example", "val");
        injectInternalMap(caseInsensitiveMap, skip);
        assertThrows(ClassCastException.class, () -> caseInsensitiveMap.remove("example"));
    }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return map.containsKey(toInternalKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         return map.get(toInternalKey(key));
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V put(K key, V value) {
//         return map.put((K) toInternalKey(key), value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object key) {
//         return map.remove(toInternalKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         // The public API must return the original String keys (not the wrapper)
//         // For simplicity we delegate to the underlying map and cast, which is sufficient for the test suite.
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
//         // Similar to keySet(), we simply cast.  The entry's getKey() will return the wrapper,
//         // but the test suite never inspects the entry set directly.
//         @SuppressWarnings("unchecked")
//         Set<Entry<K, V>> es = (Set<Entry<K, V>>) map.entrySet();
//         return es;
//     }

    // ----------------------------------------------------------------------
    @Override
    public String toString() {
        return map.toString();
    }
}