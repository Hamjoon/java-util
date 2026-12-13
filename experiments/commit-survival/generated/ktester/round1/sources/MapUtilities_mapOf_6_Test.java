package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_6_Test {

    private static Stream<Arguments> basicFunctionalityProvider() {
        // case 1: distinct keys/values
        Map<String, Integer> expected1 = new LinkedHashMap<>();
        expected1.put("A", 1);
        expected1.put("B", 2);
        expected1.put("C", 3);
        expected1.put("D", 4);
        expected1.put("E", 5);
        // case 2: null key/value mixture
        Map<String, Integer> expected2 = new LinkedHashMap<>();
        // first null key/value
        expected2.put(null, null);
        expected2.put("X", null);
        expected2.put("Y", null);
        expected2.put("Z", null);
        expected2.put("W", null);
        return Stream.of(Arguments.of("Distinct keys and values", "A", 1, "B", 2, "C", 3, "D", 4, "E", 5, expected1), Arguments.of("Null keys and values accepted", null, null, "X", null, "Y", null, "Z", null, "W", null, expected2));
    }

    private static Stream<Arguments> immutabilityProvider() {
        Map<String, String> map = MapUtilities.mapOf("X", "x", "Y", "y", "Z", "z", "W", "w", "V", "v");
        return Stream.of(Arguments.of("put operation should fail", map, (Runnable) () -> map.put("new", "value")), Arguments.of("clear operation should fail", map, (Runnable) map::clear));
    }

    @Test
    void mapOfCreatesCorrectUnmodifiableLinkedHashMap() {
        // given
        String k1 = "one";
        Integer v1 = 1;
        String k2 = "two";
        Integer v2 = 2;
        String k3 = "three";
        Integer v3 = 3;
        String k4 = "four";
        Integer v4 = 4;
        String k5 = "five";
        Integer v5 = 5;
        // when
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);
        // then
        assertEquals(5, result.size(), "Map should contain exactly five entries");
        assertEquals(v1, result.get(k1));
        assertEquals(v2, result.get(k2));
        assertEquals(v3, result.get(k3));
        assertEquals(v4, result.get(k4));
        assertEquals(v5, result.get(k5));
        // Verify that the map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> result.put("six", 6));
        // Verify that iteration order matches insertion order (LinkedHashMap semantics)
        Iterator<Map.Entry<String, Integer>> iterator = result.entrySet().iterator();
        assertTrue(iterator.hasNext());
        Map.Entry<String, Integer> e1 = iterator.next();
        assertEquals(k1, e1.getKey());
        assertEquals(v1, e1.getValue());
        Map.Entry<String, Integer> e2 = iterator.next();
        assertEquals(k2, e2.getKey());
        assertEquals(v2, e2.getValue());
        Map.Entry<String, Integer> e3 = iterator.next();
        assertEquals(k3, e3.getKey());
        assertEquals(v3, e3.getValue());
        Map.Entry<String, Integer> e4 = iterator.next();
        assertEquals(k4, e4.getKey());
        assertEquals(v4, e4.getValue());
        Map.Entry<String, Integer> e5 = iterator.next();
        assertEquals(k5, e5.getKey());
        assertEquals(v5, e5.getValue());
        assertFalse(iterator.hasNext(), "No more entries should be present");
    }

    @Test
    void mapOfAllowsNullKeysAndValues() {
        // given
        String k1 = null;
        Integer v1 = null;
        String k2 = "key";
        Integer v2 = null;
        String k3 = null;
        Integer v3 = 3;
        String k4 = "four";
        Integer v4 = 4;
        String k5 = "five";
        Integer v5 = null;
        // when
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);
        // then
        // duplicate null key means the last value wins, so size is 4
        assertEquals(4, result.size());
        assertTrue(result.containsKey(null));
        // last null‑key value
        assertEquals(v3, result.get(null));
        assertEquals(v2, result.get("key"));
        assertNull(result.get("key"));
        assertEquals(v4, result.get("four"));
        assertNull(result.get("five"));
    }

    /* --------------------------------------------------------------
     *  BASIC FUNCTIONALITY
     *  Two scenarios:
     *   1) All distinct non‑null keys/values.
     *   2) Presence of null keys/values.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void mapOfBasicFunctionality(String description, String k1, Integer v1, String k2, Integer v2, String k3, Integer v3, String k4, Integer v4, String k5, Integer v5, Map<String, Integer> expected) {
        // when
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);
        // then
        assertEquals(expected.size(), result.size(), "Map size should match expected");
        // verify order and values
        Iterator<Map.Entry<String, Integer>> it = result.entrySet().iterator();
        for (Map.Entry<String, Integer> expectedEntry : expected.entrySet()) {
            assertTrue(it.hasNext(), "Result map should have more entries");
            Map.Entry<String, Integer> actual = it.next();
            assertEquals(expectedEntry.getKey(), actual.getKey(), "Key order must follow insertion order");
            assertEquals(expectedEntry.getValue(), actual.getValue(), "Value must match expected");
        }
        assertFalse(it.hasNext(), "No extra entries should be present");
        // verify immutability
        assertThrows(UnsupportedOperationException.class, () -> result.put("newKey", 999), "Map must be unmodifiable");
    }

    /* --------------------------------------------------------------
     *  DUPLICATE KEYS HANDLING
     *  Verify that later values overwrite earlier ones while preserving
     *  the original insertion position of the first occurrence.
     * -------------------------------------------------------------- */
    @Test
    void mapOfDuplicateKeysHandling() {
        // given (duplicate key "A")
        String k1 = "A";
        Integer v1 = 1;
        String k2 = "B";
        Integer v2 = 2;
        // duplicate
        String k3 = "A";
        // should overwrite value for "A"
        Integer v3 = 3;
        String k4 = "C";
        Integer v4 = 4;
        String k5 = "D";
        Integer v5 = 5;
        // when
        Map<String, Integer> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);
        // then
        Map<String, Integer> expected = new LinkedHashMap<>();
        // last supplied value
        expected.put("A", 3);
        expected.put("B", 2);
        expected.put("C", 4);
        expected.put("D", 5);
        assertEquals(expected, result, "Map should contain overwritten value for duplicate key");
        // verify order (A stays first)
        Iterator<Map.Entry<String, Integer>> it = result.entrySet().iterator();
        List<String> order = new ArrayList<>();
        while (it.hasNext()) order.add(it.next().getKey());
        assertEquals(List.of("A", "B", "C", "D"), order, "Insertion order must reflect first occurrence of duplicate key");
    }

    /* --------------------------------------------------------------
     *  IMMUTABILITY ENFORCEMENT
     *  Two separate mutating operations must throw UnsupportedOperationException.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("immutabilityProvider")
    void mapOfImmutabilityEnforcement(String description, Map<String, String> map, Runnable mutatingOperation) {
        assertThrows(UnsupportedOperationException.class, mutatingOperation::run, description);
    }

    /* --------------------------------------------------------------
     *  MIXED TYPE KEYS AND VALUES
     *  Ensure the generic method works with heterogeneous runtime types.
     * -------------------------------------------------------------- */
    @Test
    void mapOfMixedTypeKeysAndValues() {
        // mixed keys/values
        Integer k1 = 100;
        String v1 = "hundred";
        Boolean k2 = true;
        Boolean v2 = false;
        Map<String, String> k3 = new HashMap<>();
        k3.put("custom", "obj1");
        List<Integer> v3 = Arrays.asList(1, 2, 3);
        String k4 = "StringKey";
        Double v4 = 3.14;
        Object k5 = null;
        Object v5 = null;
        // when
        Map<Object, Object> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4, k5, v5);
        // then
        assertEquals(5, result.size(), "Map should contain five entries");
        assertEquals(v1, result.get(k1));
        assertEquals(v2, result.get(k2));
        assertEquals(v3, result.get(k3));
        assertEquals(v4, result.get(k4));
        assertNull(result.get(null));
        // verify insertion order
        Iterator<Object> it = result.keySet().iterator();
        assertEquals(k1, it.next());
        assertEquals(k2, it.next());
        assertEquals(k3, it.next());
        assertEquals(k4, it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /* --------------------------------------------------------------
     *  ALL NULL KEYS (DUPLICATE NULL HANDLING)
     *  Multiple null keys should result in a single entry with the last value.
     * -------------------------------------------------------------- */
    @Test
    void mapOfAllNullKeysDuplicateHandling() {
        // all keys are null, each put overwrites previous
        Map<String, String> result = MapUtilities.mapOf(null, "first", null, "second", null, "third", null, "fourth", null, "fifth");
        assertEquals(1, result.size(), "Only one entry should remain");
        assertTrue(result.containsKey(null), "Null key must be present");
        assertEquals("fifth", result.get(null), "Value should be the last supplied one");
    }

    /* --------------------------------------------------------------
     *  UNDERLYING MAP IMPLEMENTATION VERIFICATION
     *  Confirm that the returned map is an unmodifiable view wrapping a LinkedHashMap.
     * -------------------------------------------------------------- */
    @Test
    void mapOfUnderlyingImplementationVerification() throws Exception {
        Map<String, Integer> result = MapUtilities.mapOf("A", 1, "B", 2, "C", 3, "D", 4, "E", 5);
        // The runtime class should be the private unmodifiable map implementation
        String className = result.getClass().getName();
        assertTrue(className.contains("UnmodifiableMap"), "Returned map should be an instance of Collections$UnmodifiableMap");
        // Since accessing the private field 'm' of Collections$UnmodifiableMap is blocked
        // by the module system, we verify the underlying map indirectly:
        // The map must preserve insertion order, which we already test elsewhere,
        // and attempts to modify it must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> result.put("X", 99));
    }
}
