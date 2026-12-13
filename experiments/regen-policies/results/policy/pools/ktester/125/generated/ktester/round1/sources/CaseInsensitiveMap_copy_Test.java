package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_copy_Test {

    /**
     * Simple concrete subclass exposing the protected {@code copy} method.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

        TestableCaseInsensitiveMap() {
            super();
        }

        TestableCaseInsensitiveMap(Map<K, V> source) {
            super(source);
        }

        /**
         * Expose the protected copy method for testing.
         */
        @Override
        public Map<K, V> copy(Map<K, V> source, Map<K, V> dest) {
            return super.copy(source, dest);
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
                // No need to call setAccessible on Class (it is not an AccessibleObject)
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
            Method m = CaseInsensitiveMap.class.getDeclaredMethod("newCIString", String.class);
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
        // GIVEN – a regular map with mixed‑case string keys
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("TWO", 2);
        source.put("Three", 3);
        // Destination is a fresh CaseInsensitiveMap (the class under test)
        TestableCaseInsensitiveMap<String, Integer> dest = new TestableCaseInsensitiveMap<>();
        // WHEN – copy is invoked
        Map<String, Integer> result = dest.copy(source, dest);
        // THEN – the returned map is the same instance we passed as destination
        assertSame(dest, result, "copy should return the destination map instance");
        // The map should behave case‑insensitively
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
        // GIVEN – a source CaseInsensitiveMap with a few entries
        CaseInsensitiveMap<String, String> source = new CaseInsensitiveMap<>();
        source.put("Alpha", "A");
        source.put("Beta", "B");
        source.put("Gamma", "G");
        // Destination is a plain HashMap to observe the exact key objects stored.
        Map<String, String> dest = new HashMap<>();
        // Use the testable subclass to invoke the protected method.
        TestableCaseInsensitiveMap<String, String> helper = new TestableCaseInsensitiveMap<>();
        // WHEN – copy is performed
        Map<String, String> result = helper.copy(source, dest);
        // THEN – the destination map should contain the original String keys,
        // not the internal CaseInsensitiveString wrapper.
        assertSame(dest, result, "copy should return the destination map instance");
        assertTrue(dest.containsKey("Alpha"));
        assertTrue(dest.containsKey("Beta"));
        assertTrue(dest.containsKey("Gamma"));
        assertEquals("A", dest.get("Alpha"));
        assertEquals("B", dest.get("Beta"));
        assertEquals("G", dest.get("Gamma"));
        // Additionally, ensure that the key objects are exactly the original strings.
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
        // GIVEN – a source map with integer and object keys
        Map<Object, String> source = new HashMap<>();
        source.put(42, "answer");
        source.put(true, "truth");
        source.put(null, "nullValue");
        // Destination is a fresh CaseInsensitiveMap (which will treat non‑String keys normally)
        TestableCaseInsensitiveMap<Object, String> dest = new TestableCaseInsensitiveMap<>();
        // WHEN – copy is invoked
        dest.copy(source, dest);
        // THEN – all keys should be present exactly as they were
        assertEquals("answer", dest.get(42));
        assertEquals("truth", dest.get(true));
        assertEquals("nullValue", dest.get(null));
        assertTrue(dest.containsKey(42));
        assertTrue(dest.containsKey(true));
        assertTrue(dest.containsKey(null));
    }

    @Test
    void copy_SourceCaseInsensitiveMap_preservesPlainStringKey() {
        // Source is a CaseInsensitiveMap containing a single entry added via put()
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        // stored internally as CaseInsensitiveEntry
        source.put("Alpha", 10);
        Map<String, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<String, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        assertTrue(dest.containsKey("Alpha"));
        assertEquals(10, dest.get("Alpha"));
        // Verify that the key object is a plain String, not a CIString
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
        // The key stored in dest must be a CaseInsensitiveString instance
        Object key = dest.keySet().iterator().next();
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        assertTrue(ciStrClass.isInstance(key), "Key should be a CaseInsensitiveString");
        // The value must be preserved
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
        // empty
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
        // Build a custom source map that yields three different entry types:
        // 1) CaseInsensitiveEntry (from a CaseInsensitiveMap)
        // 2) SimpleEntry with a plain String key (from a regular HashMap)
        // 3) SimpleEntry with an Integer key
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        // will be a CaseInsensitiveEntry
        ciMap.put("Gamma", 1);
        // Plain HashMap entry
        Map.Entry<String, Integer> plainStringEntry = new AbstractMap.SimpleEntry<>("Delta", 2);
        // Integer key entry
        Map.Entry<Integer, Integer> intEntry = new AbstractMap.SimpleEntry<>(7, 3);
        // Composite map implementation using raw types to avoid generic casting issues
        Map<Object, Integer> source = new AbstractMap<>() {

            @Override
            public Set entrySet() {
                Set<Map.Entry> set = new LinkedHashSet<>();
                // add the CaseInsensitiveEntry (raw)
                ciMap.entrySet().forEach(set::add);
                // add the plain String entry
                set.add(plainStringEntry);
                // add the integer entry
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
                Field f = ciStrClass.getDeclaredField("original");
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
        // Key must be a CaseInsensitiveString
        Object key = dest.keySet().iterator().next();
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        assertTrue(ciStrClass.isInstance(key));
        // Value is null
        assertNull(dest.get(key));
    }

    @Test
    void copy_DuplicateCaseInsensitiveStringKeys_LastOneWins() {
        Map<String, Integer> source = new HashMap<>();
        source.put("test", 100);
        // same key ignoring case
        source.put("TEST", 200);
        // Use raw types to avoid generic incompatibility
        Map dest = new HashMap();
        TestableCaseInsensitiveMap helper = new TestableCaseInsensitiveMap();
        Map result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        // The stored key should be a CaseInsensitiveString wrapping "TEST"
        Object storedKey = dest.keySet().iterator().next();
        Class<?> ciStrClass = getCaseInsensitiveStringClass();
        assertTrue(ciStrClass.isInstance(storedKey));
        // Verify the value is from the last entry
        assertEquals(200, dest.get(storedKey));
    }

    @Test
    void copy_SourceContainsAlreadyCaseInsensitiveStringKey_preservesInstance() {
        // Create a CaseInsensitiveString instance via reflection
        TestableCaseInsensitiveMap<String, Integer> dummy = new TestableCaseInsensitiveMap<>();
        Object ciKey = newCIString(dummy, "alreadyCI");
        Map<Object, Integer> source = new HashMap<>();
        source.put(ciKey, 42);
        Map<Object, Integer> dest = new HashMap<>();
        TestableCaseInsensitiveMap<Object, Integer> helper = new TestableCaseInsensitiveMap<>();
        Map<Object, Integer> result = helper.copy(source, dest);
        assertSame(dest, result);
        assertEquals(1, dest.size());
        // The key object must be exactly the same instance we put in source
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
        // TreeMap<Integer,Integer> expects Integer keys; inserting a String (wrapped) will fail
        TreeMap<Integer, Integer> dest = new TreeMap<>();
        // Use raw helper to avoid generic mismatch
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
        // Expect ConcurrentModificationException because the copy method modifies the map while iterating it.
        assertThrows(ConcurrentModificationException.class, () -> helper.copy(sharedMap, sharedMap));
    }
}
