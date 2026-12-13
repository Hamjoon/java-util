package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

class MapConversions_toCharacter_Test {

    /**
     * Shared Converter used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter constructor now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

//     static Stream<Arguments> validDirectTypes() {
//         Character result = MapConversions.toCharacter(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> validMapBasedValues() {
//         Character result = MapConversions.toCharacter(map, converter);
//         assertNotNull(result);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> validNumericTypes() {
//         Character result = MapConversions.toCharacter(number, converter);
//         assertNotNull(result);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> validMapWithCharacter() {
//         Character result = MapConversions.toCharacter(map, converter);
//         assertNotNull(result);
//         assertEquals(expected, result, description);
//     }

//     static Stream<Arguments> invalidUnsupportedFormats() {
//         assertThrows(expectedException, () -> MapConversions.toCharacter(input, converter), description);
//     }

//     static Stream<Arguments> invalidNumericOutOfRange() {
//         assertThrows(expectedException, () -> MapConversions.toCharacter(number, converter), description);
//     }

//     static Stream<Arguments> invalidDirectTypes() {
//         assertThrows(expectedException, () -> MapConversions.toCharacter(input, converter), description);
//     }

//     static Stream<Arguments> invalidMapNonConvertible() {
//         assertThrows(expectedException, () -> MapConversions.toCharacter(map, converter), description);
//     }

    /* --------------------------------------------------------------------- */
    private static Map<String, Object> mapOf(Object key, Object value) {
        Map<String, Object> m = new HashMap<>();
        m.put(String.valueOf(key), value);
        return m;
    }

    @Test
    void toCharacter_fromMapWithValueKey_returnsCharacter() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "A");
        Character result = MapConversions.toCharacter(map, converter);
        assertNotNull(result);
        assertEquals('A', result);
    }

    @Test
    void toCharacter_fromMapWithVKey_returnsCharacter() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, "B");
        Character result = MapConversions.toCharacter(map, converter);
        assertNotNull(result);
        assertEquals('B', result);
    }

    @Test
    void toCharacter_fromString_returnsCharacter() {
        Character result = MapConversions.toCharacter("c", converter);
        assertNotNull(result);
        assertEquals('c', result);
    }

    @Test
    void toCharacter_fromNumber_returnsCharacterUsingNumericValue() {
        Character result = MapConversions.toCharacter(100, converter);
        assertNotNull(result);
        assertEquals((char) 100, result);
    }

    @Test
    void toCharacter_fromCharacter_returnsSameInstance() {
        Character source = 'Z';
        Character result = MapConversions.toCharacter(source, converter);
        assertNotNull(result);
        assertEquals(source, result);
    }

    @Test
    void toCharacter_fromNull_returnsNull() {
        Character result = MapConversions.toCharacter(null, converter);
        assertNull(result);
    }

    @Test
    void toCharacter_fromEmptyMap_returnsNull() {
        Map<String, Object> empty = new HashMap<>();
        Character result = MapConversions.toCharacter(empty, converter);
        assertNull(result);
    }

    // -------------------- Valid conversions – direct types --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDirectTypes")
    void validDirectTypes(String description, Object input, Character expected) {
        Character result = MapConversions.toCharacter(input, converter);
        assertNotNull(result);
        assertEquals(expected, result, description);
    }

    // -------------------- Valid conversions – map based values --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validMapBasedValues")
    void validMapBasedValues(String description, Map<String, Object> map, Character expected) {
        Character result = MapConversions.toCharacter(map, converter);
        assertNotNull(result);
        assertEquals(expected, result, description);
    }

    // -------------------- Valid conversions – numeric types --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validNumericTypes")
    void validNumericTypes(String description, Object number, Character expected) {
        Character result = MapConversions.toCharacter(number, converter);
        assertNotNull(result);
        assertEquals(expected, result, description);
    }

    // -------------------- Valid conversions – map with Character value --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validMapWithCharacter")
    void validMapWithCharacter(String description, Map<String, Object> map, Character expected) {
        Character result = MapConversions.toCharacter(map, converter);
        assertNotNull(result);
        assertEquals(expected, result, description);
    }

    // -------------------- Valid conversions – map key precedence --------------------
    @Test
    void mapKeyPrecedence_valueOverridesV() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "K");
        map.put(MapConversions.V, "L");
        Character result = MapConversions.toCharacter(map, converter);
        assertNotNull(result);
        assertEquals('K', result, "When both keys are present, \"value\" should win");
    }

    @Test
    void toCharacter_mapWithNullValue_returnsNull() {
        Map<String, Object> map = Collections.singletonMap("value", null);
        Character result = MapConversions.toCharacter(map, converter);
        assertNull(result);
    }

    // -------------------- Invalid conversions – unsupported formats --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidUnsupportedFormats")
    void invalidUnsupportedFormats(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharacter(input, converter), description);
    }

    // -------------------- Invalid conversions – numeric out of range --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidNumericOutOfRange")
    void invalidNumericOutOfRange(String description, Number number, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharacter(number, converter), description);
    }

    // -------------------- Invalid conversions – empty or zero‑length string --------------------
    @Test
    void invalidEmptyString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter("", converter), "Empty string cannot be converted to a Character");
    }

    // -------------------- Invalid conversions – empty map --------------------
    @Test
    void invalidEmptyMap_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(Collections.emptyMap(), converter), "Empty map with no recognised keys should cause an exception");
    }

    // -------------------- Invalid conversions – unsupported map value type --------------------
    @Test
    void invalidMapArrayValue_throwsClassCastException() {
        Map<String, Object> map = Collections.singletonMap("value", new int[] { 65 });
        assertThrows(ClassCastException.class, () -> MapConversions.toCharacter(map, converter), "Array value in map should trigger ClassCastException");
    }

    // -------------------- Exception handling – null converter --------------------
    @Test
    void nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toCharacter("M", null), "Passing a null Converter must result in NullPointerException");
    }

    // -------------------- Invalid conversions – map empty string value --------------------
    @Test
    void mapEmptyStringValue_throwsIllegalArgumentException() {
        Map<String, Object> map = Collections.singletonMap("value", "");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(map, converter), "Map entry with empty string should be illegal");
    }

    // -------------------- Invalid conversions – map numeric out of range --------------------
    @Test
    void mapNumericOutOfRange_throwsIllegalArgumentException() {
        Map<String, Object> map = Collections.singletonMap("value", 70000);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(map, converter), "Map value > Character.MAX_VALUE must fail");
    }

    @Test
    void mapNegativeNumeric_throwsIllegalArgumentException() {
        Map<String, Object> map = Collections.singletonMap(MapConversions.V, -5);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(map, converter), "Negative numeric map value must fail");
    }

    // -------------------- Invalid conversions – unsupported direct types --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidDirectTypes")
    void invalidDirectTypes(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharacter(input, converter), description);
    }

    // -------------------- Invalid conversions – unsupported map value types (non‑convertible) --------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidMapNonConvertible")
    void invalidMapNonConvertible(String description, Map<String, Object> map, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toCharacter(map, converter), description);
    }
}