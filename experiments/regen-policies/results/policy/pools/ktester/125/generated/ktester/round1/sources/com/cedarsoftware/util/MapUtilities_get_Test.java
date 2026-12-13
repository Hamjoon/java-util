package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapUtilities_get_Test {

    private Map<Object, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no leftover state interferes with other tests.
        map.clear();
    }

    /**
     * Helper that creates a mutable {@link Map} of the requested concrete type
     * and populates it with the supplied entries.
     */
    private static <K, V> Map<K, V> createMap(Class<? extends Map> mapClass, Map<K, V> entries) {
        Map<K, V> result;
        if (TreeMap.class.equals(mapClass)) {
            result = new TreeMap<>(entries);
        } else if (ConcurrentHashMap.class.equals(mapClass)) {
            result = new ConcurrentHashMap<>(entries);
        } else if (Hashtable.class.equals(mapClass)) {
            result = new Hashtable<>(entries);
        } else if (Collections.unmodifiableMap(Collections.emptyMap()).getClass().equals(mapClass)) {
            // Not a real class we can instantiate directly – use a wrapped map.
            result = Collections.unmodifiableMap(new HashMap<>(entries));
        } else {
            // Default to HashMap for all other cases.
            result = new HashMap<>(entries);
        }
        return result;
    }

    private static Stream<Arguments> provideExistingValueCases() {
        return Stream.of(// Simple HashMap case (already covered by explicit test but kept for completeness)
        Arguments.of("HashMap contains key with non‑null value", Map.of("a", 1, "b", 2), "a", 99, 1), // TreeMap case
        Arguments.of("TreeMap contains key with non‑null value", new TreeMap<>(Map.of("c", 3, "d", 4)), "c", 99, 3), // Unmodifiable map case
        Arguments.of("Unmodifiable map returns existing value", Collections.unmodifiableMap(Map.of("x", 10)), "x", 0, 10));
    }

    private static Stream<Arguments> provideAbsentKeyCases() {
        return Stream.of(Arguments.of("Key absent in HashMap", Map.of("x", 10), "y", -1, -1), Arguments.of("Key absent in TreeMap", new TreeMap<>(Map.of("c", 3)), "z", -5, -5), Arguments.of("Empty map returns default", Collections.emptyMap(), "anyKey", 42, 42));
    }

    private static Stream<Arguments> provideNullStoredValueCases() {
        return Stream.of(Arguments.of("Map contains key with null value, default non‑null", Map.of("k", null), "k", "default", "default"), Arguments.of("Map contains key with null value, default null", Map.of("k", null), "k", null, null));
    }

    @Test
    void getReturnsDefaultWhenKeyAbsent() {
        assertEquals("default", MapUtilities.get(map, "missing", "default"));
        assertEquals(42L, MapUtilities.get(map, "missing", 42L));
        assertNull(MapUtilities.get(map, "missing", null));
    }

    @Test
    void getReturnsExistingValue() {
        map.put("key1", "value1");
        map.put("key2", 123L);
        map.put("key3", Boolean.TRUE);
        assertEquals("value1", MapUtilities.get(map, "key1", "fallback"));
        assertEquals(123L, MapUtilities.get(map, "key2", 0L));
        assertEquals(Boolean.TRUE, MapUtilities.get(map, "key3", Boolean.FALSE));
    }

    @Test
    void getHandlesAutoBoxingCorrectly() {
        // Primitive default, boxed value in map
        map.put("bool", Boolean.TRUE);
        assertTrue((Boolean) MapUtilities.get(map, "bool", false));
        assertTrue((Boolean) MapUtilities.get(map, "bool", Boolean.FALSE));
        // Boxed default, primitive value in map
        map.put("num", 7L);
        assertEquals(7L, (long) MapUtilities.get(map, "num", 0L));
        assertEquals(Long.valueOf(7L), MapUtilities.get(map, "num", 0L));
    }

    @Test
    void getWithWrongTypeThrowsClassCastException() {
        map.put("foo", Boolean.TRUE);
        assertThrows(ClassCastException.class, () -> {
            // Force the generic type to String – the runtime value is Boolean.
            String ignored = MapUtilities.<String>get((Map) map, "foo", null);
        });
    }

    @Test
    void getWorksWithNullMap() {
        // The method dereferences the map, so a NullPointerException is expected.
        Map<Object, Object> nullMap = null;
        assertThrows(NullPointerException.class, () -> MapUtilities.<Object>get(nullMap, "anyKey", "fallback"));
        assertThrows(NullPointerException.class, () -> MapUtilities.<Object>get(nullMap, "anyKey", null));
    }

    /* --------------------------- 1. Return existing non‑null value --------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExistingValueCases")
    void getReturnsExistingNonNullValue(String description, Map<Object, Object> testMap, Object key, Object def, Object expected) {
        assertEquals(expected, MapUtilities.get(testMap, key, def));
    }

    /* --------------------------- 3. Return default when stored value is null --------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNullStoredValueCases")
    void getReturnsDefaultWhenStoredValueIsNull(String description, Map<Object, Object> testMap, Object key, Object def, Object expected) {
        assertEquals(expected, MapUtilities.get(testMap, key, def));
    }

    /* --------------------------- 4. Null map argument throws NullPointerException --------------------------- */
    @Test
    void getThrowsNPEWhenMapIsNull() {
        Map<Object, Object> nullMap = null;
        assertThrows(NullPointerException.class, () -> MapUtilities.<Object>get(nullMap, "any", 0));
    }

    /* --------------------------- 5. Null key handling (HashMap permits null keys) --------------------------- */
    @Test
    void getHandlesNullKeyInHashMap() {
        Map<Object, Object> hashMap = new HashMap<>();
        hashMap.put(null, 456);
        hashMap.put("nullKey", 123);
        assertEquals(456, MapUtilities.get(hashMap, null, 0));
    }

    /* --------------------------- 6. Null key on TreeMap throws NullPointerException --------------------------- */
    @Test
    void getNullKeyOnTreeMapThrowsNPE() {
        Map<Object, Object> treeMap = new TreeMap<>();
        treeMap.put("a", 1);
        assertThrows(NullPointerException.class, () -> MapUtilities.get(treeMap, null, 0));
    }

    /* --------------------------- 7. Null key on ConcurrentHashMap throws NullPointerException --------------------------- */
    @Test
    void getNullKeyOnConcurrentHashMapThrowsNPE() {
        Map<Object, Object> chm = new ConcurrentHashMap<>();
        chm.put("a", 1);
        assertThrows(NullPointerException.class, () -> MapUtilities.get(chm, null, 0));
    }

    /* --------------------------- 8. Hashtable null key throws NullPointerException --------------------------- */
    @Test
    void getNullKeyOnHashtableThrowsNPE() {
        Map<Object, Object> hashtable = new Hashtable<>();
        hashtable.put("x", 10);
        hashtable.put("y", 20);
        assertThrows(NullPointerException.class, () -> MapUtilities.get(hashtable, null, 0));
    }

    /* --------------------------- 9. Key type mismatch returns default --------------------------- */
    @Test
    void getKeyTypeMismatchReturnsDefault() {
        Map<Object, Object> map = Map.of("1", "one");
        assertEquals("default", MapUtilities.get(map, 1, "default"));
    }

    /* --------------------------- 10. TreeMap key type mismatch throws ClassCastException --------------------------- */
    @Test
    void getTreeMapKeyTypeMismatchThrowsClassCastException() {
        Map<Object, Object> treeMap = new TreeMap<>(Map.of("a", 1, "b", 2));
        assertThrows(ClassCastException.class, () -> MapUtilities.get(treeMap, 5, -1));
    }

    /* --------------------------- 11. ClassCastException when generic type does not match --------------------------- */
    @Test
    void getWithWrongGenericTypeThrowsClassCastException() {
        Map<Object, Object> map = new HashMap<>();
        map.put("foo", Boolean.TRUE);
        assertThrows(ClassCastException.class, () -> {
            // Force the generic type to String – the runtime value is Boolean.
            String ignored = MapUtilities.<String>get((Map) map, "foo", null);
        });
    }
}
