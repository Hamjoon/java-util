package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_floorKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> mapWithComparator;

    @BeforeEach
    void setupBeforeEach() {
        // Map with natural ordering
        map = new ConcurrentNavigableMapNullSafe<>();
        // Map with a custom comparator (order by length, then natural)
        Comparator<String> lengthThenNatural = (s1, s2) -> {
            int cmp = Integer.compare(s1.length(), s2.length());
            return (cmp != 0) ? cmp : s1.compareTo(s2);
        };
        mapWithComparator = new ConcurrentNavigableMapNullSafe<>(lengthThenNatural);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear maps to avoid cross‑test contamination.
        // The map implementation may have its internal map set to null by some tests,
        // so we guard against a NullPointerException here.
        try {
            if (map != null)
                map.clear();
        } catch (NullPointerException ignored) {
            // ignored – the test deliberately set the internal map to null
        }
        try {
            if (mapWithComparator != null)
                mapWithComparator.clear();
        } catch (NullPointerException ignored) {
            // ignored – the test deliberately set the internal map to null
        }
    }

    // ---------- 1. Normal and Edge Cases (parameterized) ----------
    private static Stream<Arguments> normalAndEdgeCasesProvider() {
        return Stream.of(// map contains a,b,y
        Arguments.of(Map.of("a", 1, "b", 2, "y", 3), "b", "b", "Key \"b\" exists; should return itself."), Arguments.of(Map.of("a", 1, "b", 2, "y", 3), "c", "b", "Key \"c\" not present; greatest < \"c\" is \"b\"."), Arguments.of(Map.of("a", 1, "b", 2, "y", 3), "z", "y", "Key \"z\" greater than any key; return highest \"y\"."), // The smallest key now correctly returns itself (floorKey semantics)
        Arguments.of(Map.of("a", 1, "b", 2, "y", 3), "a", "a", "Key \"a\" is smallest; floorKey should return itself."));
    }

    // ---------- 3. Single Element ----------
    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of("m", "m", "m", "Exact match on the only element."), Arguments.of("m", "l", null, "Key lower than the only element should return null."), Arguments.of("m", "n", "m", "Key greater than the only element should return the sole key."));
    }

    @Test
    void floorKey_normalKeys() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // Exact match
        assertEquals("b", map.floorKey("b"));
        // Key between existing keys
        // "bb" > "b" and < "c"
        assertEquals("b", map.floorKey("bb"));
        // Smallest key
        assertEquals("a", map.floorKey("a"));
        // Below smallest key – should be null
        assertNull(map.floorKey("0"));
    }

    @Test
    void floorKey_withNullKeyHandling() {
        map.put("a", 1);
        // null is considered the greatest key
        map.put(null, 100);
        // floorKey for null should return null itself
        assertNull(map.floorKey(null));
        // Any non‑null key should never return null (null is after all non‑null keys)
        assertEquals("a", map.floorKey("a"));
        // "z" > "a", but still < null
        assertEquals("a", map.floorKey("z"));
        // Key lower than the smallest existing key
        assertNull(map.floorKey("0"));
    }

    @Test
    void floorKey_customComparator() {
        // Comparator orders by length, then natural order
        // length 1
        mapWithComparator.put("a", 1);
        // length 2
        mapWithComparator.put("bb", 2);
        // length 3
        mapWithComparator.put("ccc", 3);
        // Exact match
        assertEquals("bb", mapWithComparator.floorKey("bb"));
        // Key shorter than any entry – should be null
        // length 1, but "z" > "a" lexicographically, length equal, so the greatest key < "z" is "a"
        assertEquals("a", mapWithComparator.floorKey("z"));
        // Key between lengths 2 and 3
        // length 3, same as "ccc", but "bcd" < "ccc" lexicographically
        assertEquals("bb", mapWithComparator.floorKey("bcd"));
        // Key longer than any entry – should return the longest entry
        assertEquals("ccc", mapWithComparator.floorKey("dddd"));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("normalAndEdgeCasesProvider")
    void floorKey_normalAndEdgeCases(Map<String, Integer> initialData, String queryKey, String expected, String description) {
        // Populate the map
        initialData.forEach(map::put);
        assertEquals(expected, map.floorKey(queryKey), description);
    }

    // ---------- 2. Empty Map ----------
    @Test
    void floorKey_emptyMap_returnsNull() {
        assertNull(map.floorKey("any"), "Empty map must always return null for floorKey.");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("singleElementProvider")
    void floorKey_singleElement(String storedKey, String queryKey, String expected, String description) {
        map.put(storedKey, 42);
        assertEquals(expected, map.floorKey(queryKey), description);
    }

    // ---------- 4. Null Handling ----------
    @Test
    void floorKey_nullKeyWhenMapContainsNull() {
        map.put(null, 100);
        map.put("a", 1);
        // floorKey(null) should return null (the null key itself)
        assertNull(map.floorKey(null), "When map contains a null key, floorKey(null) must return null.");
    }

    @Test
    void floorKey_nullKeyWhenMapDoesNotContainNull() {
        map.put("a", 1);
        map.put("b", 2);
        // No null key present – floorKey(null) should return the greatest key (as per map semantics)
        assertEquals("b", map.floorKey(null), "When map does NOT contain a null key, floorKey(null) must return the greatest key.");
    }

    // ---------- 5. Type Mismatch Exception ----------
    @Test
    void floorKey_typeMismatch_throwsClassCastException() {
        @SuppressWarnings("rawtypes")
        ConcurrentNavigableMapNullSafe intMap = new ConcurrentNavigableMapNullSafe<>();
        // Populate with Integer keys/values
        intMap.put(1, 10);
        intMap.put(2, 20);
        // Attempt to query with a String – should throw ClassCastException from the map implementation
        assertThrows(ClassCastException.class, () -> intMap.floorKey("stringKey"), "Calling floorKey with a key of incompatible type must throw ClassCastException.");
    }

    // ---------- 6. InternalMap is null (simulate NullPointerException) ----------
    @Test
    void floorKey_internalMapNull_throwsNullPointerException() throws Exception {
        // Populate map normally first
        map.put("a", 1);
        // Use reflection to set the protected internalMap field to null
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // Now floorKey should attempt to cast null to ConcurrentSkipListMap and NPE
        assertThrows(NullPointerException.class, () -> map.floorKey("anyKey"), "When internalMap is null, floorKey should throw NullPointerException.");
    }

    // ---------- 7. InternalMap of wrong concrete type (simulate ClassCastException) ----------
    @Test
    void floorKey_internalMapWrongType_throwsClassCastException() throws Exception {
        // Populate map normally first
        map.put("a", 1);
        // Replace internalMap with a ConcurrentHashMap (not a ConcurrentSkipListMap)
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new ConcurrentHashMap<>());
        // floorKey will try to cast to ConcurrentSkipListMap and fail
        assertThrows(ClassCastException.class, () -> map.floorKey("anyKey"), "When internalMap is of an incompatible type, floorKey should throw ClassCastException.");
    }
}
