package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DayOfWeek;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapUtilities_isEmpty_Test {

    private static Stream<Arguments> booleanMapProvider() {
        return Stream.of(// ----- Null and Empty Map Checks -----
        Arguments.of("Null reference should be considered empty", null, true), Arguments.of("Empty HashMap", new HashMap<>(), true), Arguments.of("Empty LinkedHashMap", new LinkedHashMap<>(), true), // ----- Non‑Empty Map Checks -----
        Arguments.of("Singleton map via Collections.singletonMap", Collections.singletonMap("key", "value"), false), Arguments.of("TreeMap with one entry", mapWithEntry(new TreeMap<>(), "a", 1), false), Arguments.of("EnumMap with one entry", enumMapWithEntry(DayOfWeek.MONDAY, "Mon"), false), // ----- Empty SortedMap Checks -----
        Arguments.of("Empty TreeMap (SortedMap)", new TreeMap<>(), true), Arguments.of("Empty ConcurrentSkipListMap (concurrent SortedMap)", new ConcurrentSkipListMap<>(), true), // ----- Immutable and Unmodifiable Maps -----
        Arguments.of("Collections.emptyMap() – immutable empty map", Collections.emptyMap(), true), Arguments.of("Unmodifiable empty HashMap", Collections.unmodifiableMap(new HashMap<>()), true), Arguments.of("Unmodifiable singleton map", Collections.unmodifiableMap(Collections.singletonMap("k", "v")), false), // ----- Maps with Null Keys or Values -----
        Arguments.of("HashMap with null key", mapWithEntry(new HashMap<String, String>(), null, "val"), false), Arguments.of("HashMap with null value", mapWithEntry(new HashMap<String, String>(), "key", null), false), // ----- Map Cleared After Population -----
        Arguments.of("HashMap populated then cleared", clearedAfterPopulation(new HashMap<String, Integer>()), true), // ----- Concurrent Maps -----
        Arguments.of("Empty ConcurrentHashMap", new ConcurrentHashMap<>(), true), Arguments.of("Non‑empty ConcurrentHashMap", mapWithEntry(new ConcurrentHashMap<String, Integer>(), "x", 42), false), // ----- Legacy Hashtable Checks -----
        Arguments.of("Empty Hashtable", new Hashtable<>(), true), Arguments.of("Hashtable with one entry", mapWithEntry(new Hashtable<String, String>(), "k", "v"), false), // ----- Synchronized Map Wrapper -----
        Arguments.of("Empty synchronized map wrapper", Collections.synchronizedMap(new HashMap<>()), true), Arguments.of("Synchronized map wrapper with an entry", Collections.synchronizedMap(mapWithEntry(new HashMap<String, Integer>(), "a", 1)), false), // ----- Custom Map Subclass Override (always false) -----
        Arguments.of("Custom map overriding isEmpty() to always return false", new HashMap<String, Integer>() {

            @Override
            public boolean isEmpty() {
                return false;
            }
        }, false));
    }

    private static Stream<Arguments> exceptionMapProvider() {
        return Stream.of(Arguments.of("Custom map throwing UnsupportedOperationException from isEmpty()", new HashMap<String, Integer>() {

            @Override
            public boolean isEmpty() {
                throw new UnsupportedOperationException("isEmpty not supported");
            }
        }, UnsupportedOperationException.class), Arguments.of("Custom map throwing IllegalStateException from isEmpty()", new HashMap<String, Integer>() {

            @Override
            public boolean isEmpty() {
                throw new IllegalStateException("illegal state");
            }
        }, IllegalStateException.class), Arguments.of("Custom map throwing generic RuntimeException from isEmpty()", new HashMap<String, Integer>() {

            @Override
            public boolean isEmpty() {
                throw new RuntimeException("generic runtime");
            }
        }, RuntimeException.class));
    }

    /**
     * Returns the supplied map after inserting a single entry.
     */
    private static <K, V, M extends Map<K, V>> M mapWithEntry(M map, K key, V value) {
        map.put(key, value);
        return map;
    }

    /**
     * Creates an {@link EnumMap} with a single entry.
     */
    private static EnumMap<DayOfWeek, String> enumMapWithEntry(DayOfWeek key, String value) {
        EnumMap<DayOfWeek, String> em = new EnumMap<>(DayOfWeek.class);
        em.put(key, value);
        return em;
    }

    /**
     * Returns a map that has been populated and then cleared.
     */
    private static <K, V, M extends Map<K, V>> M clearedAfterPopulation(M map) {
        map.put((K) "a", (V) Integer.valueOf(1));
        map.clear();
        return map;
    }

    @Test
    void shouldReturnTrueWhenMapIsNull() {
        assertTrue(MapUtilities.isEmpty(null), "isEmpty(null) should be true");
    }

    @Test
    void shouldReturnTrueWhenMapIsEmpty() {
        Map<String, Object> emptyHashMap = new HashMap<>();
        Map<String, Object> emptyTreeMap = new TreeMap<>();
        Map<String, Object> emptyLinkedHashMap = new LinkedHashMap<>();
        assertTrue(MapUtilities.isEmpty(emptyHashMap), "Empty HashMap should be reported as empty");
        assertTrue(MapUtilities.isEmpty(emptyTreeMap), "Empty TreeMap should be reported as empty");
        assertTrue(MapUtilities.isEmpty(emptyLinkedHashMap), "Empty LinkedHashMap should be reported as empty");
    }

    @Test
    void shouldReturnFalseWhenMapContainsEntries() {
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");
        assertFalse(MapUtilities.isEmpty(map), "Map with a single entry should not be empty");
        map.put("another", 42);
        assertFalse(MapUtilities.isEmpty(map), "Map with multiple entries should not be empty");
    }

    @Test
    void shouldHandleDifferentMapImplementationsConsistently() {
        // TreeMap
        Map<Integer, String> treeMap = new TreeMap<>();
        assertTrue(MapUtilities.isEmpty(treeMap));
        treeMap.put(1, "one");
        assertFalse(MapUtilities.isEmpty(treeMap));
        // LinkedHashMap
        Map<Integer, String> linkedMap = new LinkedHashMap<>();
        assertTrue(MapUtilities.isEmpty(linkedMap));
        linkedMap.put(2, "two");
        assertFalse(MapUtilities.isEmpty(linkedMap));
    }

    /**
     * Covers all cases where {@code MapUtilities.isEmpty} should return a boolean.
     * The {@link #booleanMapProvider()} supplies a description, the map instance,
     * and the expected boolean result.
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("booleanMapProvider")
    void shouldReturnExpectedBooleanForVariousMaps(String description, Map<?, ?> map, boolean expected) {
        // Act
        boolean actual = MapUtilities.isEmpty(map);
        // Assert
        assertEquals(expected, actual, description);
    }

    /**
     * Supplies map instances together with the expected exception class.
     * The test verifies that the exception is *not* swallowed by {@code isEmpty}.
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("exceptionMapProvider")
    void shouldPropagateExceptionFromCustomMap(String description, Map<?, ?> map, Class<? extends Throwable> exceptionClass) {
        // Act & Assert
        Throwable thrown = assertThrows(exceptionClass, () -> MapUtilities.isEmpty(map), description);
        // Optional sanity check – the message should contain the custom text we used.
        assertTrue(thrown.getMessage().contains("not supported") || thrown.getMessage().contains("illegal state") || thrown.getMessage().contains("generic runtime"), "Exception message should match the custom implementation");
    }
}