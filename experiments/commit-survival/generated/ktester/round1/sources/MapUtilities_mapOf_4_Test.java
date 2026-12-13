package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_4_Test {

    /**
     * A key whose {@code hashCode()} throws a {@link RuntimeException}.
     */
    private static final class BadKeyHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad hashCode");
        }

        @Override
        public boolean equals(Object obj) {
            return false;
        }
    }

    /**
     * A key whose {@code equals(Object)} throws a {@link RuntimeException}.
     * The {@code hashCode()} is constant so that the map attempts to compare keys.
     */
    private static final class BadKeyEquals {

        @Override
        public int hashCode() {
            // arbitrary constant
            return 42;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("bad equals");
        }
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("All distinct non‑null keys/values", "a", 1, "b", 2, "c", 3, List.of(new AbstractMap.SimpleEntry<>("a", 1), new AbstractMap.SimpleEntry<>("b", 2), new AbstractMap.SimpleEntry<>("c", 3))), Arguments.of("First entry uses null key and null value", null, null, "x", 10, "y", 20, List.of(new AbstractMap.SimpleEntry<>(null, null), new AbstractMap.SimpleEntry<>("x", 10), new AbstractMap.SimpleEntry<>("y", 20))));
    }

    private static Stream<Arguments> duplicateKeyHandlingProvider() {
        return Stream.of(// consecutive duplicate (already covered in the original test but kept for completeness)
        Arguments.of("Consecutive duplicate key – later value wins", "dup", 1, "dup", 2, "z", 3, List.of(new AbstractMap.SimpleEntry<>("dup", 2), new AbstractMap.SimpleEntry<>("z", 3)), 2), // non‑consecutive duplicate
        Arguments.of("Non‑consecutive duplicate key – later value overwrites earlier", "a", 1, "b", 2, "a", 3, List.of(new AbstractMap.SimpleEntry<>("a", 3), new AbstractMap.SimpleEntry<>("b", 2)), 2), // duplicate null key
        Arguments.of("Duplicate null key – later value wins, order stays at first null", null, 1, "x", 2, null, 3, List.of(new AbstractMap.SimpleEntry<>(null, 3), new AbstractMap.SimpleEntry<>("x", 2)), 2), // distinct String objects that are equal
        Arguments.of("Two distinct String objects with equal content – second overwrites first", new String("key"), 1, new String("key"), 2, "z", 3, List.of(new AbstractMap.SimpleEntry<>("key", 2), new AbstractMap.SimpleEntry<>("z", 3)), 2));
    }

    private static Stream<Arguments> nullValueHandlingProvider() {
        return Stream.of(Arguments.of("All values are null, keys non‑null", "a", null, "b", null, "c", null, List.of(new AbstractMap.SimpleEntry<>("a", null), new AbstractMap.SimpleEntry<>("b", null), new AbstractMap.SimpleEntry<>("c", null))));
    }

    private static Stream<Arguments> unmodifiableBehaviorProvider() {
        return Stream.of(Arguments.of("Verify unmodifiable wrapper and order", "first", "value1", "second", "value2", "third", "value3", List.of("first", "second", "third")));
    }

    @Test
    void mapOf_threeEntries_containsAllPairsInInsertionOrder_andIsUnmodifiable() {
        // given
        String k1 = "first";
        Integer v1 = 1;
        String k2 = "second";
        Integer v2 = 2;
        String k3 = "third";
        Integer v3 = 3;
        // when
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3);
        // then
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        // verify insertion order (LinkedHashMap preserves order)
        Iterator<Map.Entry<String, Integer>> it = result.entrySet().iterator();
        Map.Entry<String, Integer> e1 = it.next();
        assertEquals(k1, e1.getKey());
        assertEquals(v1, e1.getValue());
        Map.Entry<String, Integer> e2 = it.next();
        assertEquals(k2, e2.getKey());
        assertEquals(v2, e2.getValue());
        Map.Entry<String, Integer> e3 = it.next();
        assertEquals(k3, e3.getKey());
        assertEquals(v3, e3.getValue());
        // verify map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> result.put("newKey", 99));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(k1));
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
    }

    @Test
    void mapOf_allowsNullKeyAndNullValue_butRemainsUnmodifiable() {
        // given
        String key1 = null;
        String value1 = null;
        String key2 = "key";
        String value2 = "value";
        String key3 = "another";
        String value3 = null;
        // when
        Map<String, String> result = MapUtilities.mapOf(key1, value1, key2, value2, key3, value3);
        // then
        assertEquals(3, result.size());
        assertTrue(result.containsKey(null));
        assertNull(result.get(null));
        assertEquals(value2, result.get("key"));
        assertNull(result.get("another"));
        // still unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> result.put("x", "y"));
    }

    @Test
    void mapOf_duplicateKeys_lastValueWins() {
        // given
        String dupKey = "dup";
        Integer first = 1;
        Integer second = 2;
        String k2 = "second";
        Integer v2 = 20;
        String k3 = "third";
        Integer v3 = 30;
        // when
        Map<String, Integer> result = MapUtilities.mapOf(dupKey, first, dupKey, second, k2, v2);
        // then
        // The map should contain only two distinct keys because the duplicate key overwrites the first value
        assertEquals(2, result.size());
        assertEquals(second, result.get(dupKey), "The second value should replace the first for the duplicate key");
        assertEquals(v2, result.get(k2));
    }

    /* -------------------------------------------------------------
     *  BASIC FUNCTIONALITY
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void mapOf_basicFunctionality(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, List<Map.Entry<?, ?>> expectedEntries) {
        // when
        Map<Object, Object> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3);
        // then – size and unmodifiable
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        assertThrows(UnsupportedOperationException.class, () -> result.put("newKey", 99));
        // then – insertion order
        Iterator<Map.Entry<Object, Object>> it = result.entrySet().iterator();
        for (Map.Entry<?, ?> expected : expectedEntries) {
            assertTrue(it.hasNext(), "Expected more entries");
            Map.Entry<Object, Object> actual = it.next();
            assertEquals(expected.getKey(), actual.getKey(), "Key order mismatch");
            assertEquals(expected.getValue(), actual.getValue(), "Value mismatch for key " + expected.getKey());
        }
        assertFalse(it.hasNext(), "No extra entries expected");
    }

    /* -------------------------------------------------------------
     *  DUPLICATE KEY HANDLING
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("duplicateKeyHandlingProvider")
    void mapOf_duplicateKeyHandling(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, List<Map.Entry<?, ?>> expectedEntries, int expectedSize) {
        // when
        Map<Object, Object> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3);
        // then – size
        assertEquals(expectedSize, result.size(), "Map size after duplicate handling");
        // then – order (first occurrence of a duplicate key determines its position)
        Iterator<Map.Entry<Object, Object>> it = result.entrySet().iterator();
        for (Map.Entry<?, ?> expected : expectedEntries) {
            assertTrue(it.hasNext(), "Expected more entries");
            Map.Entry<Object, Object> actual = it.next();
            assertEquals(expected.getKey(), actual.getKey(), "Key order mismatch");
            assertEquals(expected.getValue(), actual.getValue(), "Value mismatch for key " + expected.getKey());
        }
        assertFalse(it.hasNext(), "No extra entries expected");
    }

    /* -------------------------------------------------------------
     *  NULL VALUE HANDLING
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullValueHandlingProvider")
    void mapOf_nullValueHandling(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, List<Map.Entry<?, ?>> expectedEntries) {
        // when
        Map<Object, Object> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3);
        // then – size and order
        assertEquals(3, result.size());
        Iterator<Map.Entry<Object, Object>> it = result.entrySet().iterator();
        for (Map.Entry<?, ?> expected : expectedEntries) {
            assertTrue(it.hasNext());
            Map.Entry<Object, Object> actual = it.next();
            assertEquals(expected.getKey(), actual.getKey());
            assertEquals(expected.getValue(), actual.getValue());
        }
        assertFalse(it.hasNext());
    }

    /* -------------------------------------------------------------
     *  MIXED TYPE KEYS AND VALUES
     * ------------------------------------------------------------- */
    @Test
    void mapOf_mixedTypeKeysAndValues() {
        // given – mixed primitive wrapper types
        Integer k1 = 1;
        String v1 = "one";
        String k2 = "2";
        Integer v2 = 2;
        Long k3 = 3L;
        Double v3 = 3.0;
        // when
        Map<Object, Object> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3);
        // then – verify each entry and order
        List<Map.Entry<Object, Object>> expected = List.of(new AbstractMap.SimpleEntry<>(1, "one"), new AbstractMap.SimpleEntry<>("2", 2), new AbstractMap.SimpleEntry<>(3L, 3.0));
        assertEquals(3, result.size());
        Iterator<Map.Entry<Object, Object>> it = result.entrySet().iterator();
        for (Map.Entry<Object, Object> exp : expected) {
            assertTrue(it.hasNext());
            Map.Entry<Object, Object> act = it.next();
            assertEquals(exp.getKey(), act.getKey());
            assertEquals(exp.getValue(), act.getValue());
        }
        assertFalse(it.hasNext());
    }

    /* -------------------------------------------------------------
     *  UNMODIFIABLE MAP BEHAVIOR
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unmodifiableBehaviorProvider")
    void mapOf_unmodifiableBehavior(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, List<Object> expectedIterationOrder) {
        // when
        Map<Object, Object> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3);
        // then – mutating operations must throw
        assertThrows(UnsupportedOperationException.class, () -> result.put("d", 4));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(k1));
        assertThrows(UnsupportedOperationException.class, result::clear);
        // then – iteration order must follow insertion order
        List<Object> actualOrder = new ArrayList<>();
        for (Object key : result.keySet()) {
            actualOrder.add(key);
        }
        assertEquals(expectedIterationOrder, actualOrder, "Iteration order should respect the insertion order defined by LinkedHashMap");
    }

    /* -------------------------------------------------------------
     *  EXCEPTION DURING KEY HANDLING
     * ------------------------------------------------------------- */
    @Test
    void mapOf_keyHashCodeThrowsRuntimeException_propagates() {
        BadKeyHash badKey = new BadKeyHash();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapUtilities.mapOf(badKey, 1, "b", 2, "c", 3));
        assertEquals("bad hashCode", ex.getMessage());
    }

    @Test
    void mapOf_keyEqualsThrowsRuntimeException_propagatesDuringDuplicateDetection() {
        // First key is a normal string, second key has same hash but throws in equals()
        BadKeyEquals badKey = new BadKeyEquals();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapUtilities.mapOf("a", 1, badKey, 2, "c", 3));
        assertEquals("bad equals", ex.getMessage());
    }
}