package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapUtilities_dupe_Test {

    /**
     * Helper to build a Map<Class<?>, Set<String>> from a description map.
     */
    private static Map<Class<?>, Set<String>> buildMap(Map<String, List<String>> description) {
        Map<Class<?>, Set<String>> map = new LinkedHashMap<>();
        description.forEach((keyStr, values) -> {
            Class<?> key = "null".equals(keyStr) ? null : resolveClass(keyStr);
            if (values == null) {
                // represent a null value (the Set) – this will trigger NPE in dupe
                map.put(key, null);
            } else {
                Set<String> set = new LinkedHashSet<>();
                for (String v : values) {
                    // v may be null – LinkedHashSet permits it
                    set.add(v);
                }
                map.put(key, set);
            }
        });
        return map;
    }

    /**
     * Resolve a class name like "java.util.ArrayList" to the actual Class object.
     */
    private static Class<?> resolveClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unable to resolve class: " + className, e);
        }
    }

    private static Stream<Arguments> mutableProvider() {
        return Stream.of(// Normal case with multiple class keys and non‑empty sets
        Arguments.of(Map.of("java.util.ArrayList", List.of("a", "b"), "java.lang.String", List.of("c")), false, "Mutable map with same entries, each value is a mutable LinkedHashSet preserving insertion order."), // Empty source map
        Arguments.of(Map.of(), false, "Mutable empty map (size 0)."));
    }

    private static Stream<Arguments> unmodifiableProvider() {
        return Stream.of(// Normal case with unmodifiable flag true
        Arguments.of(Map.of("java.util.ArrayList", List.of("x", "y", "z")), true, "Unmodifiable map; inner sets also unmodifiable."), // Empty source map, unmodifiable
        Arguments.of(Map.of(), true, "Unmodifiable empty map (size 0)."));
    }

    private static Stream<Arguments> nullKeyAndElementsProvider() {
        return Stream.of(// Null key with mixed null and non‑null elements, mutable copy
        Arguments.of(Map.of("null", List.of("alpha", null, "beta")), false, "Mutable map containing a null key mapped to a mutable set with null element."), // Null key with a single null element, unmodifiable copy
        Arguments.of(Map.of("null", List.of((String) null)), true, "Unmodifiable map with a null key; its set is unmodifiable and contains a single null element."));
    }

    @Test
    void testDupeMutableCopiesContentsAndIsModifiable() {
        // GIVEN – a map with two class keys and mutable sets
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> stringSet = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<String> intSet = new LinkedHashSet<>(Collections.singletonList("1"));
        original.put(String.class, stringSet);
        original.put(Integer.class, intSet);
        // WHEN – dupe is called with unmodifiable = false
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        // THEN – a new map is returned
        assertNotSame(original, copy, "Returned map should be a new instance");
        assertEquals(original.size(), copy.size(), "Map size should be preserved");
        // AND – each set is a new instance with equal contents
        original.forEach((key, originalSet) -> {
            Set<String> copiedSet = copy.get(key);
            assertNotSame(originalSet, copiedSet, "Set for key " + key + " should be a new instance");
            assertEquals(originalSet, copiedSet, "Set contents should be equal for key " + key);
        });
        // AND – modifications to the copy do NOT affect the original
        copy.get(String.class).add("c");
        assertFalse(original.get(String.class).contains("c"), "Original set must not be affected by modifications to the copy");
        // AND – modifications to the original do NOT affect the copy
        original.get(Integer.class).add("2");
        assertFalse(copy.get(Integer.class).contains("2"), "Copy set must not be affected by modifications to the original");
    }

    @Test
    void testDupeUnmodifiableMapAndSets() {
        // GIVEN – a map with one entry
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(String.class, new LinkedHashSet<>(Arrays.asList("x", "y")));
        // WHEN – dupe is called with unmodifiable = true
        Map<Class<?>, Set<String>> unmodCopy = MapUtilities.dupe(original, true);
        // THEN – the returned map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> unmodCopy.put(Integer.class, new HashSet<>()), "Map should be unmodifiable");
        // AND – each set inside the map is also unmodifiable
        Set<String> copiedSet = unmodCopy.get(String.class);
        assertThrows(UnsupportedOperationException.class, () -> copiedSet.add("z"), "Set inside the map should be unmodifiable");
        // AND – contents are equal to the original
        assertEquals(original, unmodCopy, "Map contents should be identical to the original");
    }

    @Test
    void testDupeWithEmptyMap() {
        // GIVEN – an empty map
        Map<Class<?>, Set<String>> empty = new LinkedHashMap<>();
        // WHEN – dupe is called with mutable flag
        Map<Class<?>, Set<String>> mutableCopy = MapUtilities.dupe(empty, false);
        // AND – dupe is called with unmodifiable flag
        Map<Class<?>, Set<String>> unmodifiableCopy = MapUtilities.dupe(empty, true);
        // THEN – both results are empty maps
        assertTrue(mutableCopy.isEmpty(), "Mutable copy of empty map should be empty");
        assertTrue(unmodifiableCopy.isEmpty(), "Unmodifiable copy of empty map should be empty");
        // AND – unmodifiable copy is indeed unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableCopy.put(String.class, new HashSet<>()), "Unmodifiable empty map should reject put operations");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mutableProvider")
    void testDupeMutable(Map<String, List<String>> rawMap, boolean unmodifiable, String description) {
        Map<Class<?>, Set<String>> original = buildMap(rawMap);
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, unmodifiable);
        // map instance must be new
        assertNotSame(original, copy, "Returned map should be a new instance");
        // size must match
        assertEquals(original.size(), copy.size(), "Map size should be preserved");
        // each set must be a new mutable LinkedHashSet with equal contents
        original.forEach((k, v) -> {
            Set<String> copiedSet = copy.get(k);
            assertNotSame(v, copiedSet, "Set for key " + k + " should be a new instance");
            assertEquals(v, copiedSet, "Set contents should be equal for key " + k);
            // ensure mutability
            assertDoesNotThrow(() -> copiedSet.add("tmp"), "Set should be mutable");
        });
        // modifications to copy must not affect original
        if (!original.isEmpty()) {
            Class<?> anyKey = original.keySet().iterator().next();
            copy.get(anyKey).add("newElement");
            assertFalse(original.get(anyKey).contains("newElement"), "Original set must stay unchanged after modifying the copy");
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unmodifiableProvider")
    void testDupeUnmodifiable(Map<String, List<String>> rawMap, boolean unmodifiable, String description) {
        Map<Class<?>, Set<String>> original = buildMap(rawMap);
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, unmodifiable);
        // map must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> copy.put(Integer.class, new HashSet<>()), "Map should be unmodifiable");
        // each inner set must be unmodifiable and equal to original
        original.forEach((k, v) -> {
            Set<String> copiedSet = copy.get(k);
            assertEquals(v, copiedSet, "Set contents should be equal for key " + k);
            assertThrows(UnsupportedOperationException.class, () -> copiedSet.add("tmp"), "Inner set should be unmodifiable");
        });
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullKeyAndElementsProvider")
    void testDupeNullKeyAndNullElements(Map<String, List<String>> rawMap, boolean unmodifiable, String description) {
        Map<Class<?>, Set<String>> original = buildMap(rawMap);
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, unmodifiable);
        // Verify the null key is present
        assertTrue(copy.containsKey(null), "Resulting map must contain a null key");
        Set<String> originalSet = original.get(null);
        Set<String> copiedSet = copy.get(null);
        assertEquals(originalSet, copiedSet, "Sets for null key should be equal");
        if (unmodifiable) {
            assertThrows(UnsupportedOperationException.class, () -> copiedSet.add("new"), "Set should be unmodifiable");
        } else {
            assertDoesNotThrow(() -> copiedSet.add("newElement"), "Set should be mutable");
        }
    }

    @Test
    void testDupeOrderingPreserved() {
        // GIVEN – map with entries inserted in a specific order
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(resolveClass("java.util.ArrayList"), new LinkedHashSet<>(List.of("first")));
        original.put(resolveClass("java.util.HashSet"), new LinkedHashSet<>(List.of("second")));
        original.put(resolveClass("java.lang.Integer"), new LinkedHashSet<>(List.of("third")));
        // WHEN – dupe with mutable flag
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        // THEN – iteration order of keys must match the original insertion order
        List<Class<?>> expectedOrder = new ArrayList<>(original.keySet());
        List<Class<?>> actualOrder = new ArrayList<>(copy.keySet());
        assertEquals(expectedOrder, actualOrder, "Key iteration order should be preserved");
    }

    @Test
    void testDupeReferenceIndependence() {
        // GIVEN – a map with a single entry
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(resolveClass("java.util.ArrayList"), new LinkedHashSet<>(List.of("orig")));
        // WHEN – dupe is called
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        // THEN – map and inner set are different objects
        assertNotSame(original, copy, "Returned map should be a new instance");
        Set<String> originalSet = original.get(resolveClass("java.util.ArrayList"));
        Set<String> copiedSet = copy.get(resolveClass("java.util.ArrayList"));
        assertNotSame(originalSet, copiedSet, "Inner set should be a new instance");
    }

    @Test
    void testDupeNullOther() {
        // GIVEN – null source map
        Map<Class<?>, Set<String>> nullMap = null;
        // WHEN/THEN – NullPointerException is thrown regardless of the flag
        assertAll(() -> assertThrows(NullPointerException.class, () -> MapUtilities.dupe(nullMap, false), "dupe(null, false) should throw NPE"), () -> assertThrows(NullPointerException.class, () -> MapUtilities.dupe(nullMap, true), "dupe(null, true) should throw NPE"));
    }

    @Test
    void testDupeNullValue() {
        // GIVEN – map where a value (the Set) is null
        Map<Class<?>, Set<String>> mapWithNullValue = new LinkedHashMap<>();
        // value is null
        mapWithNullValue.put(String.class, null);
        // WHEN/THEN – NullPointerException should be thrown for both flags
        assertAll(() -> assertThrows(NullPointerException.class, () -> MapUtilities.dupe(mapWithNullValue, false), "dupe with null value and flag false should throw NPE"), () -> assertThrows(NullPointerException.class, () -> MapUtilities.dupe(mapWithNullValue, true), "dupe with null value and flag true should throw NPE"));
    }
}