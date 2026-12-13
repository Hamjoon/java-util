package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_Test {

    static Stream<Arguments> emptyOrNullInputProvider() {
        return Stream.of(// null argument
        Arguments.of(null, 0), // empty array
        Arguments.of(new Object[0], 0));
    }

    static Stream<Arguments> unmodifiableModificationProvider() {
        return Stream.of(Arguments.of(new Object[] { "alpha", "beta" }, "put"), Arguments.of(new Object[] { "alpha", "beta" }, "remove"), Arguments.of(new Object[] { "x", 1, "y", 2 }, "clear"));
    }

    @Test
    void testMapOfWithNullOrEmptyArgumentsReturnsEmptyUnmodifiableMap() {
        // null argument
        Map resultNull = MapUtilities.mapOf((Object[]) null);
        assertNotNull(resultNull);
        assertTrue(resultNull.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> resultNull.put("x", "y"));
        // empty argument array
        Map resultEmpty = MapUtilities.mapOf();
        assertNotNull(resultEmpty);
        assertTrue(resultEmpty.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> resultEmpty.put("x", "y"));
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

    @Test
    void testMapOfCreatesCorrectUnmodifiableLinkedHashMap() {
        Map<String, Integer> map = MapUtilities.mapOf("first", 1, "second", 2, "third", 3);
        // Verify contents
        assertEquals(3, map.size());
        assertEquals(1, map.get("first"));
        assertEquals(2, map.get("second"));
        assertEquals(3, map.get("third"));
        // Verify insertion order is preserved
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertEquals("first", it.next().getKey());
        assertEquals("second", it.next().getKey());
        assertEquals("third", it.next().getKey());
        // Verify map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> map.put("fourth", 4));
    }

    @Test
    void testMapOfAllowsNullKeysAndValues() {
        Map<String, String> map = MapUtilities.mapOf(null, "nullKey", "nullValue", null, "bothNull", null);
        assertEquals(3, map.size());
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertNull(map.get("bothNull"));
    }

    // ---------- Empty or Null Input ----------
    @ParameterizedTest(name = "{index}: keyValues={0}")
    @MethodSource("emptyOrNullInputProvider")
    void testEmptyOrNullInput(Object[] keyValues, int expectedSize) {
        Map result = MapUtilities.mapOf(keyValues);
        assertNotNull(result);
        assertEquals(expectedSize, result.size());
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.put("x", "y"));
    }

    // ---------- Valid Single Pair ----------
    @Test
    void testValidSinglePair() {
        Map<String, String> map = MapUtilities.mapOf("key1", "value1");
        assertEquals(1, map.size());
        assertEquals("value1", map.get("key1"));
        // order check – only one entry, iterator should return that key first
        Iterator<String> it = map.keySet().iterator();
        assertEquals("key1", it.next());
        assertThrows(UnsupportedOperationException.class, () -> map.put("new", "val"));
    }

    // ---------- Valid Multiple Pairs Within Limit ----------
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

    // ---------- Duplicate Keys Override ----------
    @Test
    void testDuplicateKeysOverride() {
        Map<String, Integer> map = MapUtilities.mapOf("x", 1, "y", 2, // duplicate key – should overwrite previous value
        "x", 3);
        assertEquals(2, map.size());
        // Order must be the first occurrence of each distinct key
        List<String> expectedOrder = List.of("x", "y");
        List<String> actualOrder = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualOrder);
        // Values after overriding
        assertEquals(3, map.get("x"));
        assertEquals(2, map.get("y"));
        assertThrows(UnsupportedOperationException.class, () -> map.clear());
    }

    // ---------- Null Keys and Values ----------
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

    // ---------- Exact Maximum Entries ----------
    @Test
    void testExactMaximumEntries() {
        // 10 pairs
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

    // ---------- Unmodifiable Map Modification Attempts ----------
    @ParameterizedTest(name = "{index}: operation={1}")
    @MethodSource("unmodifiableModificationProvider")
    void testUnmodifiableMapModificationAttempts(Object[] keyValues, String operation) {
        Map map = MapUtilities.mapOf(keyValues);
        assertThrows(UnsupportedOperationException.class, () -> {
            switch(operation) {
                case "put" ->
                    map.put("newKey", "newVal");
                // remove first key
                case "remove" ->
                    map.remove(keyValues[0]);
                case "clear" ->
                    map.clear();
                default ->
                    throw new IllegalArgumentException("Unknown operation");
            }
        });
    }

    // ---------- ClassCastException on Incompatible Types ----------
    @Test
    void testClassCastExceptionOnValue() {
        // Expect a ClassCastException because the value "value" cannot be cast to Integer
        assertThrows(ClassCastException.class, () -> {
            // Explicit generic types force the unchecked cast inside mapOf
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
