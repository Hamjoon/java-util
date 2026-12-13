package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.awt.Point;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOf_5_Test {

    // Sample data used by several test cases
    private static final String K1 = "firstKey";

    private static final String V1 = "firstValue";

    private static final String K2 = "secondKey";

    private static final String V2 = "secondValue";

    private static final String K3 = "thirdKey";

    private static final String V3 = "thirdValue";

    private static final String K4 = "fourthKey";

    private static final String V4 = "fourthValue";

    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of("Standard integer/string mapping", "A", 1, "B", 2, "C", 3, "D", 4, Map.of("A", 1, "B", 2, "C", 3, "D", 4)));
    }

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(// Expected map – note that duplicate null key is overwritten by later entry (null,100)
        Arguments.// Expected map – note that duplicate null key is overwritten by later entry (null,100)
        of(// Expected map – note that duplicate null key is overwritten by later entry (null,100)
        "Null keys and values are accepted", // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        null, // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        null, // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        "key2", // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        null, // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        null, // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        100, // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        "key4", // Expected map – note that duplicate null key is overwritten by later entry (null,100)
        null, new LinkedHashMap<Object, Object>() {

            {
                put(null, 100);
                put("key2", null);
                put("key4", null);
            }
        }));
    }

    private static Stream<Arguments> duplicateKeyProvider() {
        return Stream.of(// Expected map after overwrite
        Arguments.// Expected map after overwrite
        of(// Expected map after overwrite
        "Later value overwrites earlier for duplicate key", // Expected map after overwrite
        "X", // Expected map after overwrite
        10, // Expected map after overwrite
        "Y", // Expected map after overwrite
        20, // Expected map after overwrite
        "X", // Expected map after overwrite
        30, // Expected map after overwrite
        "Z", // Expected map after overwrite
        40, new LinkedHashMap<Object, Object>() {

            {
                put("X", 30);
                put("Y", 20);
                put("Z", 40);
            }
        }, 3));
    }

    private static Stream<Arguments> insertionOrderProvider() {
        return Stream.of(Arguments.of("KeySet reflects insertion order", "first", 1, "second", 2, "third", 3, "fourth", 4, List.of("first", "second", "third", "fourth")));
    }

    private static Stream<Arguments> immutabilityProvider() {
        return Stream.of(Arguments.of("All mutating operations must be prohibited", "one", 1, "two", 2, "three", 3, "four", 4));
    }

    private static Stream<Arguments> mixedTypeProvider() {
        return Stream.of(Arguments.of("Heterogeneous keys and values are stored correctly", 42, "Answer", "pi", 3.1415, new Point(1, 2), new Date(0L), "list", Arrays.asList(1, 2, 3), List.of(42, "pi", new Point(1, 2), "list")));
    }

    private static Stream<Arguments> keyEqualityProvider() {
        return Stream.of(Arguments.of("String objects with equal content are treated as same key", new String("key"), 1, "key", 2, new String("another"), 3, "final", 4, new LinkedHashMap<Object, Object>() {

            {
                put("key", 2);
                put("another", 3);
                put("final", 4);
            }
        }, List.of("key", "another", "final")));
    }

    @Test
    void mapOfCreatesMapWithAllEntries() {
        Map<String, String> result = MapUtilities.mapOf(K1, V1, K2, V2, K3, V3, K4, V4);
        // Verify size
        assertEquals(4, result.size(), "Map should contain exactly four entries");
        // Verify each key maps to the correct value
        assertEquals(V1, result.get(K1));
        assertEquals(V2, result.get(K2));
        assertEquals(V3, result.get(K3));
        assertEquals(V4, result.get(K4));
    }

    @Test
    void mapOfPreservesInsertionOrder() {
        Map<String, String> result = MapUtilities.mapOf(K1, V1, K2, V2, K3, V3, K4, V4);
        // LinkedHashMap preserves insertion order; iterate and compare order
        Iterator<Map.Entry<String, String>> iterator = result.entrySet().iterator();
        assertTrue(iterator.hasNext());
        Map.Entry<String, String> e1 = iterator.next();
        assertEquals(K1, e1.getKey());
        assertEquals(V1, e1.getValue());
        assertTrue(iterator.hasNext());
        Map.Entry<String, String> e2 = iterator.next();
        assertEquals(K2, e2.getKey());
        assertEquals(V2, e2.getValue());
        assertTrue(iterator.hasNext());
        Map.Entry<String, String> e3 = iterator.next();
        assertEquals(K3, e3.getKey());
        assertEquals(V3, e3.getValue());
        assertTrue(iterator.hasNext());
        Map.Entry<String, String> e4 = iterator.next();
        assertEquals(K4, e4.getKey());
        assertEquals(V4, e4.getValue());
        assertFalse(iterator.hasNext(), "No more entries should be present");
    }

    @Test
    void mapOfReturnsUnmodifiableMap() {
        Map<String, String> result = MapUtilities.mapOf(K1, V1, K2, V2, K3, V3, K4, V4);
        // Verify that the returned map is an unmodifiable wrapper (its class name contains "UnmodifiableMap")
        assertTrue(result.getClass().getName().contains("UnmodifiableMap"), "Returned map should be unmodifiable");
        // All mutating operations must throw UnsupportedOperationException
        assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> result.put("newKey", "newValue")), () -> assertThrows(UnsupportedOperationException.class, () -> result.remove(K1)), () -> assertThrows(UnsupportedOperationException.class, result::clear), () -> assertThrows(UnsupportedOperationException.class, () -> result.putAll(Map.of("a", "b"))), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).putIfAbsent("x", "y")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).replace(K1, "new")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).replace(K1, V1, "new")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).compute(K1, (k, v) -> "c")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).computeIfAbsent("z", k -> "z")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).computeIfPresent(K1, (k, v) -> "c")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).merge(K1, "m", (oldV, newV) -> oldV + newV)), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<String, String>) result).replaceAll((k, v) -> v + "_")));
    }

    @Test
    void mapOfHandlesNullKeyAndValue() {
        // Null keys and values are allowed by LinkedHashMap; they should appear in the result
        String nullKey = null;
        String nullValue = null;
        Map<String, String> result = MapUtilities.mapOf(nullKey, V1, K2, nullValue, K3, V3, K4, V4);
        assertEquals(4, result.size());
        assertEquals(V1, result.get(nullKey), "Null key should map to V1");
        assertEquals(nullValue, result.get(K2), "K2 should map to null value");
        assertEquals(V3, result.get(K3));
        assertEquals(V4, result.get(K4));
        // Verify unmodifiable behavior still holds with null entries
        assertThrows(UnsupportedOperationException.class, () -> result.put(nullKey, "another"));
    }

    @Test
    void mapOfDoesNotAllowDuplicateKeys() {
        // When duplicate keys are supplied, later values overwrite earlier ones (LinkedHashMap behavior)
        Map<String, String> result = MapUtilities.mapOf(K1, V1, K2, V2, K1, V3, K4, V4);
        // Size should be 3 because K1 appears twice
        assertEquals(3, result.size());
        // The value for K1 should be the last one supplied (V3)
        assertEquals(V3, result.get(K1));
        // Ensure other entries are intact
        assertEquals(V2, result.get(K2));
        assertEquals(V4, result.get(K4));
    }

    @Test
    void entrySetOrderWithDuplicateKey() {
        // Duplicate key appears twice; its position stays at first insertion,
        // but its value is updated.
        Map<String, Integer> result = MapUtilities.mapOf("first", 1, "second", 2, "first", 3, "third", 4);
        List<String> expectedOrder = List.of("first", "second", "third");
        List<String> actualOrder = new ArrayList<>();
        for (Map.Entry<String, Integer> e : result.entrySet()) {
            actualOrder.add(e.getKey());
        }
        assertEquals(expectedOrder, actualOrder, "Entry order should keep original position of duplicate key");
        assertEquals(3, result.get("first"));
    }

    @Test
    void sizeVerificationWithDuplicateKey() {
        Map<String, Integer> result = MapUtilities.mapOf("dup", 1, "unique1", 2, "dup", 3, "unique2", 4);
        assertEquals(3, result.size(), "Map size should reflect overwritten duplicate key");
    }

    @Test
    void mapOfHandlesHeterogeneousKeyAndValueTypes() {
        Point point = new Point(1, 2);
        Date date = new Date(0L);
        List<Integer> list = Arrays.asList(1, 2, 3);
        Map<Object, Object> result = MapUtilities.mapOf(42, "Answer", "pi", 3.1415, point, date, "list", list);
        // Verify size and content
        assertEquals(4, result.size());
        assertEquals("Answer", result.get(42));
        assertEquals(3.1415, result.get("pi"));
        assertEquals(date, result.get(point));
        assertEquals(list, result.get("list"));
        // Verify insertion order via keySet
        List<Object> expectedOrder = List.of(42, "pi", point, "list");
        assertEquals(expectedOrder, new ArrayList<>(result.keySet()));
    }

    @Test
    void keyEqualitySemanticsWithStringObjects() {
        String keyLiteral = "key";
        // distinct object but equal content
        String keyObject = new String("key");
        String anotherKey = new String("another");
        String finalKey = "final";
        Map<String, Integer> result = MapUtilities.mapOf(keyObject, 1, keyLiteral, 2, anotherKey, 3, finalKey, 4);
        // The second insertion with equal key should overwrite the first.
        assertEquals(3, result.size());
        assertEquals(2, result.get("key"));
        assertEquals(3, result.get("another"));
        assertEquals(4, result.get("final"));
        // Verify order: "key" appears at position of first insertion.
        List<String> expectedOrder = List.of("key", "another", "final");
        assertEquals(expectedOrder, new ArrayList<>(result.keySet()));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalBehaviorProvider")
    void normalBehaviorParameterized(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, Object k4, Object v4, Map<?, ?> expected) {
        Map<?, ?> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullHandlingProvider")
    void nullHandlingParameterized(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, Object k4, Object v4, Map<?, ?> expected) {
        Map<?, ?> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("duplicateKeyProvider")
    void duplicateKeyParameterized(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, Object k4, Object v4, Map<?, ?> expected, int expectedSize) {
        Map<?, ?> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4);
        assertEquals(expectedSize, result.size(), "Size after duplicate key handling");
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("insertionOrderProvider")
    void insertionOrderParameterized(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, Object k4, Object v4, List<?> expectedOrder) {
        Map<?, ?> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4);
        List<?> actualOrder = new ArrayList<>(result.keySet());
        assertEquals(expectedOrder, actualOrder, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("immutabilityProvider")
    void immutabilityParameterized(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, Object k4, Object v4) {
        Map<?, ?> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4);
        // All mutating operations should throw UnsupportedOperationException
        assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).put("new", "val")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).remove(k1)), () -> assertThrows(UnsupportedOperationException.class, result::clear), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).putAll(Map.of("a", "b"))), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).putIfAbsent(k2, "x")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).replace(k3, "y")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).replace(k4, "old", "new")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).compute(k1, (k, v) -> "c")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).computeIfAbsent(k2, kk -> "d")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).computeIfPresent(k3, (kk, vv) -> "e")), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).merge(k4, "f", (oldV, newV) -> oldV)), () -> assertThrows(UnsupportedOperationException.class, () -> ((Map<Object, Object>) result).replaceAll((kk, vv) -> vv)));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mixedTypeProvider")
    void mixedTypeParameterized(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, Object k4, Object v4, List<?> expectedKeyOrder) {
        Map<?, ?> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4);
        assertEquals(4, result.size(), "Map should contain four entries");
        List<?> actualKeyOrder = new ArrayList<>(result.keySet());
        assertEquals(expectedKeyOrder, actualKeyOrder, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("keyEqualityProvider")
    void keyEqualityParameterized(String description, Object k1, Object v1, Object k2, Object v2, Object k3, Object v3, Object k4, Object v4, Map<?, ?> expected, List<?> expectedKeyOrder) {
        Map<?, ?> result = MapUtilities.mapOf(k1, v1, k2, v2, k3, v3, k4, v4);
        assertEquals(expected, result, "Map content should match expected after key equality handling");
        assertEquals(expectedKeyOrder, new ArrayList<>(result.keySet()), "Key order should respect first occurrence");
    }
}
