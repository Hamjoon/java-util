package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

class CaseInsensitiveMap_get_Test {

    private CaseInsensitiveMap<Object, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an internal LinkedHashMap
        map = new CaseInsensitiveMap<>();
        // Populate with a mix of String and non‑String keys
        map.put("Hello", 10);
        map.put(42, 20);
    }

    @AfterEach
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
    private void setBackingMap(Map<Object, Object> newMap) throws Exception {
        Field field = CaseInsensitiveMap.class.getDeclaredField("map");
        field.setAccessible(true);
        field.set(map, newMap);
    }

    @Test
    void get_StringKey_IsCaseInsensitive() {
        // Same key but different capitalisation should retrieve the same value
        assertEquals(10, map.get("hello"));
        assertEquals(10, map.get("HELLO"));
        assertEquals(10, map.get("HeLLo"));
    }

    @Test
    void get_StringKey_ReturnsOriginalKeyCaseInKeySet() {
        // The original key case must be retained in the keySet
        assertTrue(map.keySet().contains("Hello"));
        // The case‑insensitive wrapper should not expose the internal wrapper class
        for (Object key : map.keySet()) {
            assertTrue(key instanceof String);
        }
    }

    @Test
    void get_NonStringKey_IsHandledNormally() {
        // Non‑String keys are not wrapped – they behave like a normal map
        assertEquals(20, map.get(42));
        // A String that looks like the non‑String key must not match
        assertNull(map.get("42"));
    }

    @Test
    void get_NullKey_ReturnsNullWhenNotPresent() {
        // By contract, a null key returns null if the map does not contain it
        assertNull(map.get(null));
        // Adding a null key should be retrievable (LinkedHashMap supports null keys)
        map.put(null, 99);
        assertEquals(99, map.get(null));
    }

//     @ParameterizedTest(name = "get({0}) should return \"value1\"")
//     @MethodSource("stringKeyProvider")
//     void get_StringKey_CaseInsensitive(Object key, String expected) {
//         // Populate the map with a lower‑case key; put() will wrap it internally.
//         map.put("test", expected);
//         // The get() method should treat any capitalisation as equal.
//         assertEquals(expected, map.get(key));
//     }

    @ParameterizedTest(name = "get({0}) should return {1}")
    @MethodSource("nonStringKeyProvider")
    void get_NonStringKey_DirectLookup(Object key, Object expected) {
        // Prepare the map with a non‑String entry.
        map.put(123, 456);
        // LinkedHashMap permits null keys – we add it only when expected is non‑null.
        if (expected != null) {
            map.put(null, 99);
        }
        assertEquals(expected, map.get(key));
    }

    /**
     * Group: String key not present (returns null) **
     */
//     @Test
//     void get_StringKey_NotPresent_ReturnsNull() {
//         map.put("present", "value");
//         assertNull(map.get("MissingKey"));
//     }

    /**
     * Group: Null key with map that disallows null (ConcurrentHashMap) **
     */
    @Test
    void get_NullKey_ConcurrentHashMap_ThrowsNPE() throws Exception {
        // Replace the backing map with a ConcurrentHashMap (no null keys allowed).
        setBackingMap(new ConcurrentHashMap<>());
        // The call should propagate the NPE thrown by ConcurrentHashMap#get(null).
        assertThrows(NullPointerException.class, () -> map.get(null));
    }

    /**
     * Group: String key with TreeMap expecting String keys (ClassCastException) **
     */
//     @Test
//     void get_StringKey_TreeMap_ThrowsClassCastException() throws Exception {
//         // TreeMap with natural ordering of String keys.
//         TreeMap<Object, Object> treeMap = new TreeMap<>();
//         setBackingMap(treeMap);
//         // Insert a regular String key – TreeMap stores it as a String.
//         map.put("test", "value");
//         // The get() method wraps the supplied key in a CaseInsensitiveString,
//         // which TreeMap cannot compare to a String, resulting in ClassCastException.
//         assertThrows(ClassCastException.class, () -> map.get("Test"));
//     }

    /**
     * Group: String key with ConcurrentSkipListMap (ClassCastException) **
     */
//     @Test
//     void get_StringKey_ConcurrentSkipListMap_ThrowsClassCastException() throws Exception {
//         // Skip‑list map with natural ordering (expects comparable keys of the same type).
//         ConcurrentSkipListMap<Object, Object> skipListMap = new ConcurrentSkipListMap<>();
//         setBackingMap(skipListMap);
//         // Insert a regular String key.
//         map.put("example", "value");
//         // Lookup with different case – wrapper causes ClassCastException.
//         assertThrows(ClassCastException.class, () -> map.get("Example"));
//     }
}