package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_equals_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map and a TrackingMap for each test.
        backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary.
        trackingMap = null;
        backingMap = null;
    }

    static Stream<Arguments> nullAndNonMapProvider() {
        return Stream.of(Arguments.of("Passing null should return false because the instanceof check fails.", null, false), Arguments.of("Passing an object that is not a Map (e.g., a String) must return false.", "I am not a map", false));
    }

    static Stream<Arguments> emptyMapsProvider() {
        TrackingMap<String, Integer> emptyTrackingMap = new TrackingMap<>(new HashMap<>());
        Map<String, Integer> emptyPlainMap = new HashMap<>();
        TrackingMap<String, Integer> otherEmptyTrackingMap = new TrackingMap<>(new HashMap<>());
        return Stream.of(Arguments.of("Both the internal map and the other map are empty; equals should return true.", emptyTrackingMap, emptyPlainMap, true), Arguments.of("An empty TrackingMap compared to another empty TrackingMap should be true.", emptyTrackingMap, otherEmptyTrackingMap, true));
    }

    static Stream<Arguments> equalNonEmptyMapsProvider() {
        // Base TrackingMap with entries a=1, b=2
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        TrackingMap<String, Integer> baseTracking = new TrackingMap<>(base);
        // Another TrackingMap wrapping a separate map with identical content
        Map<String, Integer> otherMap = new HashMap<>();
        otherMap.put("a", 1);
        otherMap.put("b", 2);
        TrackingMap<String, Integer> otherTracking = new TrackingMap<>(otherMap);
        return Stream.of(Arguments.of("Regular Map with the same entries should be considered equal.", baseTracking, Map.of("a", 1, "b", 2), true), Arguments.of("TreeMap with same key/value pairs, order irrelevant, should be equal.", baseTracking, new TreeMap<>(Map.of("b", 2, "a", 1)), true), Arguments.of("Another TrackingMap instance that wraps a map with identical entries should be equal.", baseTracking, otherTracking, true));
    }

    static Stream<Arguments> unequalDifferentValuesProvider() {
        Map<String, Integer> base = Map.of("a", 1, "b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>(base));
        return Stream.of(Arguments.of("Same keys but at least one value differs; equals must return false.", tm, Map.of("a", 99, "b", 2), false));
    }

    static Stream<Arguments> unequalDifferentKeysProvider() {
        Map<String, Integer> base = Map.of("a", 1, "b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>(base));
        return Stream.of(Arguments.of("Key set differs (\"b\" missing, \"c\" extra); equals must return false.", tm, Map.of("a", 1, "c", 3), false));
    }

    static Stream<Arguments> mapsWithNullEntriesProvider() {
        // Internal map with null key and a null value
        Map<String, Integer> internal = new HashMap<>();
        internal.put(null, 1);
        internal.put("b", null);
        TrackingMap<String, Integer> tm = new TrackingMap<>(internal);
        // Same content map
        Map<String, Integer> same = new HashMap<>();
        same.put(null, 1);
        same.put("b", null);
        // Different value for null key
        Map<String, Integer> diff = new HashMap<>();
        diff.put(null, 2);
        diff.put("b", null);
        return Stream.of(Arguments.of("Internal map also contains a null key mapped to 1 and a \"b\" key mapped to null; equality with another map having the same null entries should be true.", tm, same, true), Arguments.of("Null key present but with a different value; equality should be false.", tm, diff, false));
    }

    static Stream<Arguments> mapsWithExtraEntriesProvider() {
        Map<String, Integer> base = Map.of("a", 1, "b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>(base));
        return Stream.of(Arguments.of("Other map contains all entries of the internal map plus an extra entry; equals must be false because maps are not identical.", tm, Map.of("a", 1, "b", 2, "c", 3), false));
    }

    @Test
    void equalsSameInstance() {
        assertTrue(trackingMap.equals(trackingMap), "A TrackingMap must be equal to itself (reflexive).");
    }

    @Test
    void equalsAnotherTrackingMapSameBackingInstance() {
        TrackingMap<String, Integer> other = new TrackingMap<>(backingMap);
        assertEquals(trackingMap, other, "Two TrackingMap instances sharing the same backing map should be equal.");
        assertEquals(trackingMap.hashCode(), other.hashCode(), "Equal objects must have the same hashCode.");
    }

    @Test
    void equalsAnotherTrackingMapDifferentBackingSameContent() {
        Map<String, Integer> otherBacking = new HashMap<>();
        otherBacking.put("one", 1);
        otherBacking.put("two", 2);
        TrackingMap<String, Integer> other = new TrackingMap<>(otherBacking);
        assertEquals(trackingMap, other, "TrackingMaps with different backing maps but identical entries should be equal.");
    }

    @Test
    void equalsPlainMapWithSameContent() {
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        assertEquals(trackingMap, plainMap, "TrackingMap should be equal to any Map that has the same entries.");
        // Symmetry check
        assertEquals(plainMap, trackingMap, "Equality must be symmetric when the other side is a plain Map.");
    }

    @Test
    void notEqualsWhenContentDiffers() {
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1);
        // different value
        differentMap.put("two", 99);
        assertNotEquals(trackingMap, differentMap, "TrackingMap should not be equal to a Map with different content.");
    }

    @Test
    void notEqualsWhenOtherIsNull() {
        assertNotEquals(trackingMap, null, "TrackingMap should not be equal to null.");
    }

    @Test
    void notEqualsWhenOtherIsNotMap() {
        String notAMap = "I am not a map";
        assertFalse(trackingMap.equals(notAMap), "TrackingMap should return false when compared with a non‑Map object.");
    }

    @Test
    void equalsIsConsistentAfterModifications() {
        // Initial equality with a plain map
        Map<String, Integer> plainMap = new HashMap<>(backingMap);
        assertEquals(trackingMap, plainMap);
        // Modify the TrackingMap and verify equality changes accordingly
        trackingMap.put("three", 3);
        plainMap.put("three", 3);
        assertEquals(trackingMap, plainMap, "After identical modifications, both maps should remain equal.");
        // Remove an entry from the plain map only
        plainMap.remove("one");
        assertNotEquals(trackingMap, plainMap, "After divergent modifications, the maps should no longer be equal.");
    }

    /**
     * Group: null and non‑Map arguments.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullAndNonMapProvider")
    void equals_nullAndNonMap(String description, Object other, boolean expected) {
        assertEquals(expected, trackingMap.equals(other), description);
    }

    /**
     * Group: empty maps.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyMapsProvider")
    void equals_emptyMaps(String description, TrackingMap<String, Integer> mapUnderTest, Object other, boolean expected) {
        assertEquals(expected, mapUnderTest.equals(other), description);
    }

    /**
     * Group: equal non‑empty maps.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("equalNonEmptyMapsProvider")
    void equals_equalNonEmptyMaps(String description, TrackingMap<String, Integer> mapUnderTest, Object other, boolean expected) {
        assertEquals(expected, mapUnderTest.equals(other), description);
    }

    /**
     * Group: unequal maps (different values).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unequalDifferentValuesProvider")
    void equals_unequalDifferentValues(String description, TrackingMap<String, Integer> mapUnderTest, Object other, boolean expected) {
        assertEquals(expected, mapUnderTest.equals(other), description);
    }

    /**
     * Group: unequal maps (different keys).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unequalDifferentKeysProvider")
    void equals_unequalDifferentKeys(String description, TrackingMap<String, Integer> mapUnderTest, Object other, boolean expected) {
        assertEquals(expected, mapUnderTest.equals(other), description);
    }

    /**
     * Group: maps containing null keys/values.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mapsWithNullEntriesProvider")
    void equals_mapsWithNullEntries(String description, TrackingMap<String, Integer> mapUnderTest, Object other, boolean expected) {
        assertEquals(expected, mapUnderTest.equals(other), description);
    }

    /**
     * Group: compare to Map with extra entries.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mapsWithExtraEntriesProvider")
    void equals_mapsWithExtraEntries(String description, TrackingMap<String, Integer> mapUnderTest, Object other, boolean expected) {
        assertEquals(expected, mapUnderTest.equals(other), description);
    }

    /**
     * Group: compare to custom Map that forwards entrySet to the same underlying entries.
     * This verifies that {@code internalMap.equals(customMap)} works correctly even if the
     * custom map does not implement all Map methods fully.
     */
    @Test
    void equals_customMapImplementation() {
        // Internal map with two entries
        Map<String, Integer> internal = new HashMap<>();
        internal.put("a", 1);
        internal.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(internal);
        // Anonymous custom map that only implements entrySet (the method used by HashMap.equals)
        Map<String, Integer> customMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                // Return a set that mirrors the internal map's entries
                return Set.of(new SimpleEntry<>("a", 1), new SimpleEntry<>("b", 2));
            }

            // Minimal implementations to satisfy the Map contract for equals()
            @Override
            public int size() {
                return 2;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean containsKey(Object key) {
                return internal.containsKey(key);
            }

            @Override
            public boolean containsValue(Object value) {
                return internal.containsValue(value);
            }

            @Override
            public Integer get(Object key) {
                return internal.get(key);
            }
        };
        assertTrue(tm.equals(customMap), "A custom Map implementation that forwards entrySet to the same underlying entries should be equal.");
    }
}