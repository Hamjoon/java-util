package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapUtilities_isEmpty_Test {

//     private static Stream<Arguments> provideMapsForIsEmpty() {
//         // LinkedHashMap with a single entry
//         Map<String, Integer> linkedHashMapWithEntry = new LinkedHashMap<>();
//         linkedHashMapWithEntry.put("a", 1);
//         // Empty and non‑empty TreeMap
//         Map<String, Integer> emptyTreeMap = new TreeMap<>();
//         Map<String, Integer> treeMapWithEntry = new TreeMap<>();
//         treeMapWithEntry.put("a", 1);
//         // Empty and non‑empty EnumMap (uses the enum defined above)
//         Map<Color, Integer> emptyEnumMap = new EnumMap<>(Color.class);
//         Map<Color, Integer> enumMapWithEntry = new EnumMap<>(Color.class);
//         enumMapWithEntry.put(Color.RED, 10);
//         // Empty and non‑empty ConcurrentHashMap
//         Map<String, String> emptyConcurrentMap = new ConcurrentHashMap<>();
//         Map<String, String> concurrentMapWithEntry = new ConcurrentHashMap<>();
//         concurrentMapWithEntry.put("k", "v");
//         // Immutable empty map and unmodifiable empty map
//         Map<String, String> immutableEmptyMap = Collections.emptyMap();
//         Map<String, String> unmodifiableEmptyMap = Collections.unmodifiableMap(new HashMap<>());
//         // Maps containing null keys/values
//         Map<String, String> hashMapNullKey = new HashMap<>();
//         hashMapNullKey.put(null, "value");
//         Map<String, String> hashMapNullValue = new HashMap<>();
//         hashMapNullValue.put("key", null);
//         // Empty LinkedHashMap
//         Map<String, Integer> emptyLinkedHashMap = new LinkedHashMap<>();
//         return Stream.of(Arguments.of(linkedHashMapWithEntry, false, "LinkedHashMap with one entry should be non‑empty"), Arguments.of(emptyTreeMap, true, "Empty TreeMap should be considered empty"), Arguments.of(treeMapWithEntry, false, "TreeMap with one entry should be non‑empty"), Arguments.of(emptyEnumMap, true, "Empty EnumMap should be considered empty"), Arguments.of(enumMapWithEntry, false, "Non‑empty EnumMap (RED→10) should be non‑empty"), Arguments.of(emptyConcurrentMap, true, "Empty ConcurrentHashMap should be considered empty"), Arguments.of(concurrentMapWithEntry, false, "ConcurrentHashMap with one entry should be non‑empty"), Arguments.of(immutableEmptyMap, true, "Collections.emptyMap() should be considered empty"), Arguments.of(unmodifiableEmptyMap, true, "Unmodifiable wrapper around an empty map should be empty"), Arguments.of(hashMapNullKey, false, "Map containing a null key with a non‑null value is non‑empty"), Arguments.of(hashMapNullValue, false, "Map containing a key mapped to null is non‑empty"), Arguments.of(emptyLinkedHashMap, true, "Empty LinkedHashMap should be considered empty"));
//     }

    @Test
    void shouldReturnTrueWhenMapIsNull() {
        // given
        Map<?, ?> nullMap = null;
        // when
        boolean result = MapUtilities.isEmpty(nullMap);
        // then
        assertTrue(result, "isEmpty should return true for a null map");
    }

    @Test
    void shouldReturnTrueWhenMapIsEmpty() {
        // given
        Map<String, Object> emptyMap = new HashMap<>();
        // when
        boolean result = MapUtilities.isEmpty(emptyMap);
        // then
        assertTrue(result, "isEmpty should return true for an empty map");
    }

    @Test
    void shouldReturnFalseWhenMapContainsEntries() {
        // given
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");
        // when
        boolean result = MapUtilities.isEmpty(map);
        // then
        assertFalse(result, "isEmpty should return false for a map that has entries");
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("provideMapsForIsEmpty")
    void shouldReturnExpectedForVariousMapImplementations(Map<?, ?> map, boolean expected, String description) {
        assertEquals(expected, MapUtilities.isEmpty(map), description);
    }
}