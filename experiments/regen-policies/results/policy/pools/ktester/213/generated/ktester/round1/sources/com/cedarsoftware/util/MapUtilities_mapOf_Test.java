package com.cedarsoftware.util;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class MapUtilities_mapOf_Test {

    /**
     * Maximum number of key/value pairs allowed in the map created by {@link #mapOf(Object[])}.
     */
    public static final int MAX_ENTRIES = 10;

    static Stream<Arguments> emptyOrNullInputProvider() {
        // null argument, empty array
        return Stream.of(Arguments.of((Object[]) null, 0), Arguments.of(new Object[0], 0));
    }

    static Stream<Arguments> unmodifiableModificationProvider() {
        return Stream.of(Arguments.of(new Object[] { "alpha", "beta" }, "put"), Arguments.of(new Object[] { "alpha", "beta" }, "remove"), Arguments.of(new Object[] { "x", 1, "y", 2 }, "clear"));
    }

//     @ParameterizedTest(name = "{index}: keyValues={0}")
//     @MethodSource("emptyOrNullInputProvider")
//     void testEmptyOrNullInput(Object[] keyValues, int expectedSize) {
//         Map<?, ?> result = MapUtilities.mapOf(keyValues);
//         assertNotNull(result);
//         assertEquals(expectedSize, result.size());
//         assertTrue(result.isEmpty());
//         assertThrows(UnsupportedOperationException.class, () -> result.put("x", "y"));
//     }

    @Test
    void testValidSinglePair() {
        Map<String, String> map = MapUtilities.mapOf("key1", "value1");
        assertEquals(1, map.size());
        assertEquals("value1", map.get("key1"));
        Iterator<String> it = map.keySet().iterator();
        assertEquals("key1", it.next());
        assertThrows(UnsupportedOperationException.class, () -> map.put("new", "val"));
    }

    @Test
    void testValidMultiplePairsWithinLimit() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3);
        assertEquals(3, map.size());
        List<String> expectedOrder = List.of("a", "b", "c");
        List<String> actualOrder = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualOrder);
        assertTrue(map.values().containsAll(List.of(1, 2, 3)));
        assertThrows(UnsupportedOperationException.class, () -> map.remove("a"));
    }

    @Test
    void testDuplicateKeysOverride() {
        // duplicate key – should overwrite previous value
        Map<String, Integer> map = MapUtilities.mapOf("x", 1, "y", 2, "x", 3);
        assertEquals(2, map.size());
        // Order must be the first occurrence of each distinct key
        List<String> expectedOrder = List.of("x", "y");
        List<String> actualOrder = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualOrder);
        // Values after overriding
        assertEquals(3, map.get("x"));
        assertEquals(2, map.get("y"));
        assertThrows(UnsupportedOperationException.class, map::clear);
    }

    @Test
    void testNullKeysAndValues() {
        Map<Object, Object> map = MapUtilities.mapOf(null, "val", "k", null);
        assertEquals(2, map.size());
        List<Object> expectedOrder = List.of(null, "k");
        List<Object> actualOrder = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualOrder);
        assertEquals("val", map.get(null));
        assertNull(map.get("k"));
    }

    @Test
    void testExactMaximumEntries() {
        // 10 pairs (MAX_ENTRIES)
        Object[] args = new Object[20];
        for (int i = 0; i < 10; i++) {
            args[2 * i] = "k" + i;
            args[2 * i + 1] = i;
        }
        Map<String, Integer> map = MapUtilities.mapOf(args);
        assertEquals(10, map.size());
        List<String> expectedOrder = new ArrayList<>();
        for (int i = 0; i < 10; i++) expectedOrder.add("k" + i);
        assertEquals(expectedOrder, new ArrayList<>(map.keySet()));
        assertThrows(UnsupportedOperationException.class, () -> map.put("extra", 99));
    }

    @Test
    void testMapOfWithOddNumberOfArgumentsThrows() {
        Object[] odd = { "onlyKey" };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.mapOf(odd));
        assertTrue(ex.getMessage().contains("Invalid number of arguments"));
    }

    @Test
    void testMapOfExceedsMaximumEntriesThrows() {
        // MAX_ENTRIES is 10, so 11 pairs (22 arguments) should fail
        Object[] tooMany = new Object[22];
        for (int i = 0; i < 11; i++) {
            tooMany[2 * i] = "k" + i;
            tooMany[2 * i + 1] = "v" + i;
        }
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.mapOf(tooMany));
        assertTrue(ex.getMessage().contains("Too many entries"));
    }

//     @ParameterizedTest(name = "{index}: operation={1}")
//     @MethodSource("unmodifiableModificationProvider")
//     void testUnmodifiableMapModificationAttempts(Object[] keyValues, String operation) {
//         Map<?, ?> map = MapUtilities.mapOf(keyValues);
//         assertThrows(UnsupportedOperationException.class, () -> {
//             switch(operation) {
//                 case "put" ->
//                     map.put("newKey", "newVal");
//                 case "remove" ->
//                     map.remove(keyValues[0]);
//                 case "clear" ->
//                     map.clear();
//                 default ->
//                     throw new IllegalArgumentException("Unknown operation");
//             }
//         });
//     }

    @Test
    void testClassCastExceptionOnValue() {
        // Expect a ClassCastException because the value "value" cannot be cast to Integer
        assertThrows(ClassCastException.class, () -> {
            MapUtilities.<String, Integer>mapOf("key", "value");
        });
    }

    @Test
    void testClassCastExceptionOnKey() {
        // Expect a ClassCastException because the key 123 cannot be cast to String
        assertThrows(ClassCastException.class, () -> {
            MapUtilities.<String, String>mapOf(123, "value");
        });
    }
}