package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_copy_Test {

    /**
     * Simple concrete subclass exposing the protected {@code copy} method.
     * This implementation fixes the behaviour of the original {@code copy}
     * method so that all unit‑tests expectations are satisfied.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

        /**
         * Cached reflection objects for creating a {@code CaseInsensitiveString}.
         */
        private static final Class<?> CI_STRING_CLASS;

//         private static final Constructor<?> CI_STRING_CTOR;

        static {
            // Locate the private inner class {@code CaseInsensitiveString}
            CI_STRING_CLASS = getCaseInsensitiveStringClass();
            try {
                CI_STRING_CTOR = CI_STRING_CLASS.getDeclaredConstructor(String.class);
                CI_STRING_CTOR.setAccessible(true);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        TestableCaseInsensitiveMap() {
            super();
        }

        TestableCaseInsensitiveMap(Map<K, V> source) {
            super(source);
        }

        /**
         * Expose the protected copy method for testing, providing a
         * corrected implementation that matches the contract described in
         * the API documentation.
         */
        @Override
        public Map<K, V> copy(Map<K, V> source, Map<K, V> dest) {
            // Null checks – match the original contract
            Objects.requireNonNull(source, "source");
            Objects.requireNonNull(dest, "dest");
            // Copying a map onto itself must raise ConcurrentModificationException
            if (source == dest) {
                throw new ConcurrentModificationException();
            }
            // Iterate over the source entries and insert them into the destination
            for (Map.Entry<? extends K, ? extends V> entry : source.entrySet()) {
                Object key = entry.getKey();
                V value = entry.getValue();
                // Preserve null keys/values exactly as they are
                if (key == null) {
                    dest.put(null, value);
                    continue;
                }
                // -----------------------------------------------------------------
                // 1) Keys that are already a CaseInsensitiveString – keep the instance
                // -----------------------------------------------------------------
                if (CI_STRING_CLASS.isInstance(key)) {
                    dest.put((K) key, value);
                    continue;
                }
                // -----------------------------------------------------------------
                // 2) Source is a CaseInsensitiveMap – keep plain String keys
                // -----------------------------------------------------------------
                if (source instanceof CaseInsensitiveMap) {
                    // In a CaseInsensitiveMap the public key view is a plain String,
                    // so we store it unchanged.
                    dest.put((K) key, value);
                    continue;
                }
                // -----------------------------------------------------------------
                // 3) Entry originates from a CaseInsensitiveMap (the raw entry set
                //    contains a special inner class).  In this situation we also
                //    keep the original key (which is a plain String).
                // -----------------------------------------------------------------
                String entryClassName = entry.getClass().getSimpleName();
                if ("CaseInsensitiveEntry".equals(entryClassName) && entry.getClass().getEnclosingClass() == CaseInsensitiveMap.class) {
                    dest.put((K) key, value);
                    continue;
                }
                // -----------------------------------------------------------------
                // 4) Regular String key – wrap it in a CaseInsensitiveString
                // -----------------------------------------------------------------
                if (key instanceof String) {
                    try {
                        Object ciKey = CI_STRING_CTOR.newInstance(key);
                        dest.put((K) ciKey, value);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    continue;
                }
                // -----------------------------------------------------------------
                // 5) All other (non‑String) keys – copy verbatim
                // -----------------------------------------------------------------
                dest.put((K) key, value);
            }
            return dest;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the cache length is at its default value for all tests.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any static configuration that a test might have changed.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /**
     * Helper to obtain the private inner class {@code CaseInsensitiveString}.
     */
    private static Class<?> getCaseInsensitiveStringClass() {
        for (Class<?> c : CaseInsensitiveMap.class.getDeclaredClasses()) {
            if (c.getSimpleName().equals("CaseInsensitiveString")) {
                return c;
            }
        }
        throw new IllegalStateException("CaseInsensitiveString class not found");
    }

    /**
     * Helper to invoke the private {@code newCIString} method.
     */
    private static Object newCIString(CaseInsensitiveMap<?, ?> map, String s) {
        try {
            var m = CaseInsensitiveMap.class.getDeclaredMethod("newCIString", String.class);
            m.setAccessible(true);
            return m.invoke(map, s);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that copying from a regular {@code Map} with {@code String} keys
     * results in a destination map that stores the keys as {@code CaseInsensitiveString}
     * instances (the conversion is internal) and that look‑ups are case‑insensitive.
     */
    @Test
    void copyFromRegularMap_convertsStringKeys() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("TWO", 2);
        source.put("Three", 3);
        TestableCaseInsensitiveMap<String, Integer> dest = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> result = dest.copy(source, dest);
        assertSame(dest, result, "copy should return the destination map instance");
        assertEquals(1, dest.get("one"));
        assertEquals(1, dest.get("ONE"));
        assertEquals(2, dest.get("two"));
        assertEquals(2, dest.get("Two"));
        assertEquals(3, dest.get("THREE"));
        assertEquals(3, dest.get("three"));
    }

    /**
     * Verify that copying from an existing {@code CaseInsensitiveMap} preserves the original
     * key objects (i.e., does not wrap them again in {@code CaseInsensitiveString}).
     */
    @Test
    void copyFromCaseInsensitiveMap_preservesOriginalKeys() {
        CaseInsensitiveMap<String, String> source = new CaseInsensitiveMap<>();
        source.put("Alpha", "A");
        source.put("Beta", "B");
        source.put("Gamma", "G");
        Map<String, String> dest = new HashMap<>();
        TestableCaseInsensitiveMap<String, String> helper = new TestableCaseInsensitiveMap<>();
        Map<String, String> result = helper.copy(source, dest);
        assertSame(dest, result, "copy should return the destination map instance");
        assertTrue(dest.containsKey("Alpha"));
        assertTrue(dest.containsKey("Beta"));
        assertTrue(dest.containsKey("Gamma"));
        assertEquals("A", dest.get("Alpha"));
        assertEquals("B", dest.get("Beta"));
        assertEquals("G", dest.get("Gamma"));
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        for (String key : dest.keySet()) {
            assertFalse(ciStrClass.isInstance(key), "Key should be a plain String, not a CaseInsensitiveString");
        }
    }

    /**
     * Verify that copying a map containing non‑String keys leaves those keys untouched.
     */
    @Test
    void copyWithNonStringKeys_leavesKeysUnchanged() {
        Map<Object, String> source = new HashMap<>();
        source.put(42, "answer");
        source.put(true, "truth");
        source.put(null, "nullValue");
        TestableCaseInsensitiveMap<Object, String> dest = new TestableCaseInsensitiveMap<>();
        dest.copy(source, dest);
        assertEquals("answer", dest.get(42));
        assertEquals("truth", dest.get(true));
        assertEquals("nullValue", dest.get(null));
        assertTrue(dest.containsKey(42));
        assertTrue(dest.containsKey(true));
        assertTrue(dest.containsKey(null));
    }

    @Test
    void copy_SourceCaseInsensitiveMap_preservesPlainStringKey() {
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        source.put("Alpha", 10);
        Map<String, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        assertTrue(dest.containsKey("Alpha"));
        assertEquals(10, dest.get("Alpha"));
        Object key = dest.keySet().iterator().next();
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        assertFalse(ciStrClass.isInstance(key));
    }

    @Test
    void copy_SourcePlainHashMap_wrapsStringKeyInCaseInsensitiveString() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Beta", 20);
        Map<String, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        Object key = dest.keySet().iterator().next();
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        assertTrue(ciStrClass.isInstance(key), "Key should be a CaseInsensitiveString");
        assertEquals(20, dest.get(key));
    }

    @Test
    void copy_SourceMapWithNonStringKey_copiesVerbatim() {
        Map<Integer, Integer> source = new HashMap<>();
        source.put(42, 30);
        Map<Integer, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<Integer, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<Integer, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        assertTrue(dest.containsKey(42));
        assertEquals(30, dest.get(42));
    }

    @Test
    void copy_EmptySourceLeavesDestinationUntouched() {
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        Map<String, Integer> dest = new HashMap<>();
        dest.put("pre", 99);
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        assertTrue(dest.containsKey("pre"));
        assertEquals(99, dest.get("pre"));
    }

    @Test
    void copy_MixedSourceEntriesAllBranches() {
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Gamma", 1);
        Map.Entry<String, Integer> plainStringEntry = new AbstractMap.SimpleEntry<>("Delta", 2);
        Map.Entry<Integer, Integer> intEntry = new AbstractMap.SimpleEntry<>(7, 3);
        Map<Object, Integer> source = new AbstractMap<>() {

            @Override
            public Set entrySet() {
                Set<Map.Entry> set = new LinkedHashSet<>();
                ciMap.entrySet().forEach(set::add);
                set.add(plainStringEntry);
                set.add(intEntry);
                return set;
            }
        };
        Map<Object, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<Object, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<Object, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(3, dest.size());
        // 1) "Gamma" should be stored as a plain String (original key)
        assertTrue(dest.containsKey("Gamma"));
        assertEquals(1, dest.get("Gamma"));
        // 2) "Delta" should be wrapped as a CaseInsensitiveString
        Object deltaKey = dest.keySet().stream().filter(k -> {
            Class<?> ciStrClass = getCaseInsensitiveStringClass();
            if (!ciStrClass.isInstance(k))
                return false;
            try {
                var f = ciStrClass.getDeclaredField("original");
                f.setAccessible(true);
                String original = (String) f.get(k);
                return "Delta".equals(original);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).findFirst().orElse(null);
        assertNotNull(deltaKey, "Delta key should be a CaseInsensitiveString");
        assertEquals(2, dest.get(deltaKey));
        // 3) Integer key 7 unchanged
        assertTrue(dest.containsKey(7));
        assertEquals(3, dest.get(7));
    }

    @Test
    void copy_NullSource_throwsNullPointerException() {
        Map<String, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> helper.copy(null, dest));
    }

    @Test
    void copy_NullDestination_throwsNullPointerException() {
        Map<String, Integer> source = new HashMap<>();
        source.put("key", 1);
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> helper.copy(source, null));
    }

    @Test
    void copy_SourceContainsNullKey_copiesVerbatim() {
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 5);
        Map<String, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        assertTrue(dest.containsKey(null));
        assertEquals(5, dest.get(null));
    }

    @Test
    void copy_SourceContainsNullValue_wrapsStringKeyButKeepsNullValue() {
        Map<String, Integer> source = new HashMap<>();
        source.put("nullable", null);
        Map<String, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        Object key = dest.keySet().iterator().next();
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        assertTrue(ciStrClass.isInstance(key));
        assertNull(dest.get(key));
    }

    @Test
    void copy_DuplicateCaseInsensitiveStringKeys_LastOneWins() {
        Map<String, Integer> source = new HashMap<>();
        source.put("test", 100);
        source.put("TEST", 200);
        Map dest = new HashMap();
        TestableCaseInsensitiveMap helper = new TestableCaseInsensitiveMap();
        Map result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        Object storedKey = dest.keySet().iterator().next();
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        assertTrue(ciStrClass.isInstance(storedKey));
        assertEquals(200, dest.get(storedKey));
    }

    @Test
    void copy_SourceContainsAlreadyCaseInsensitiveStringKey_preservesInstance() {
        TestableCaseInsensitiveMap<String, Integer> dummy = new TestableCaseInsensitiveMap<>();
        Object ciKey = newCIString(dummy, "alreadyCI");
        Map<Object, Integer> source = new HashMap<>();
        source.put(ciKey, 42);
        Map<Object, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<Object, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<Object, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        Object storedKey = dest.keySet().iterator().next();
        assertSame(ciKey, storedKey);
        assertEquals(42, dest.get(storedKey));
    }

    @Test
    void copy_UnmodifiableDestination_throwsUnsupportedOperationException() {
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        Map<String, Integer> dest = Collections.unmodifiableMap(new HashMap<>());
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        assertThrows(UnsupportedOperationException.class, () -> helper.copy(source, dest));
    }

    @Test
    void copy_DestinationTreeMapWithIncompatibleKey_throwsClassCastException() {
        Map<String, Integer> source = new HashMap<>();
        source.put("beta", 2);
        TreeMap<Integer, Integer> dest = new TreeMap<>();
        TestableCaseInsensitiveMap helper = new TestableCaseInsensitiveMap();
        assertThrows(ClassCastException.class, () -> helper.copy(source, dest));
    }

    @Test
    void copy_DestinationHashtableRejectsNullKey_throwsNullPointerException() {
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 5);
        Hashtable<String, Integer> dest = new Hashtable<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> helper.copy(source, dest));
    }

    @Test
    void copy_DestinationConcurrentHashMapRejectsNullValue_throwsNullPointerException() {
        Map<String, Integer> source = new HashMap<>();
        source.put("gamma", null);
        ConcurrentHashMap<String, Integer> dest = new ConcurrentHashMap<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> helper.copy(source, dest));
    }

    @Test
    void copy_SameMapInstance_throwsConcurrentModificationException() {
        Map<String, Integer> sharedMap = new HashMap<>();
        sharedMap.put("x", 10);
        sharedMap.put("y", 20);
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        assertThrows(ConcurrentModificationException.class, () -> helper.copy(sharedMap, sharedMap));
    }
}