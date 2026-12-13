package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toCharacter_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<Arguments> validDirectConversions() {
        return Stream.of(Arguments.of("Direct Character instance should be returned unchanged.", Character.valueOf('a'), 'a'), Arguments.of("Single‑character String should be converted.", "b", 'b'), Arguments.of("Integer code point 65 -> 'A'.", 65, 'A'), Arguments.of("CharBuffer containing 'z' -> 'z'.", CharBuffer.wrap("z"), 'z'));
    }

    private static Stream<Arguments> invalidInputs() {
        return Stream.of(Arguments.of("String longer than one character", "ab"), Arguments.of("Unsupported boolean array", new boolean[] { true }), Arguments.of("Arbitrary Object without conversion path", new Object()), Arguments.of("CharSequence length > 1 (StringBuilder)", new StringBuilder("xy")), Arguments.of("ByteBuffer with more than one byte", ByteBuffer.wrap(new byte[] { 65, 66 })), Arguments.of("Char array with more than one element", new char[] { 'a', 'b' }), Arguments.of("Byte array with more than one element", new byte[] { 65, 66 }), Arguments.of("Double value (non‑integral)", Double.valueOf(65.5)), Arguments.of("Float value (non‑integral)", Float.valueOf(66.7f)), Arguments.of("Map missing supported keys", Map.of("other", "d")), Arguments.of("Map entry with unsupported type (boolean[])", Map.of("value", new boolean[] { true })), Arguments.of("Map entry with unsupported type (Object)", Map.of("_v", new Object())));
    }

    @Test
    void toCharacter_fromMapWithValueKey_returnsCharacter() {
        Map<String, Object> map = new HashMap<>();
        // string that can be converted to a char
        map.put("value", "A");
        Character result = MapConversions.toCharacter(map, converter);
        assertEquals('A', result);
    }

    @Test
    void toCharacter_fromMapWithVKey_returnsCharacter() {
        Map<String, Object> map = new HashMap<>();
        // alternative key supported by VALUE_KEYS
        map.put("_v", "B");
        Character result = MapConversions.toCharacter(map, converter);
        assertEquals('B', result);
    }

    @Test
    void toCharacter_fromString_returnsCharacter() {
        Character result = MapConversions.toCharacter("c", converter);
        assertEquals('c', result);
    }

    @Test
    void toCharacter_fromCharacter_returnsSameCharacter() {
        Character source = Character.valueOf('d');
        Character result = MapConversions.toCharacter(source, converter);
        assertSame(source, result);
    }

    @Test
    void toCharacter_fromNull_returnsNull() {
        Character result = MapConversions.toCharacter(null, converter);
        assertNull(result);
    }

    @Test
    void toCharacter_fromNumber_returnsCorrespondingChar() {
        // The Converter can turn a Number into a Character using the numeric value as a Unicode code point.
        // Unicode code point for 'E'
        Integer source = 69;
        Character result = MapConversions.toCharacter(source, converter);
        assertEquals('E', result);
    }

    /* -------------------------------------------------------------
     *  Direct conversion tests (valid inputs)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validDirectConversions")
    void toCharacter_validDirectConversions(String description, Object from, Character expected) {
        Character result = MapConversions.toCharacter(from, converter);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Null and empty handling
     * ------------------------------------------------------------- */
    @Test
    void toCharacter_nullInput_returnsNull() {
        assertNull(MapConversions.toCharacter(null, converter), "Null source should yield null.");
    }

    @Test
    void toCharacter_emptyString_returnsNull() {
        assertNull(MapConversions.toCharacter("", converter), "Empty String should yield null.");
    }

    /* -------------------------------------------------------------
     *  Invalid input tests (expect IllegalArgumentException)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputs")
    void toCharacter_invalidInputs(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Map based conversion tests
     * ------------------------------------------------------------- */
    @Test
    void toCharacter_mapWithValueKey_string() {
        Map<String, Object> map = Map.of("value", "c");
        assertEquals('c', MapConversions.toCharacter(map, converter));
    }

    @Test
    void toCharacter_mapWithVKey_integer() {
        // 100 -> 'd'
        Map<String, Object> map = Map.of("_v", 100);
        assertEquals('d', MapConversions.toCharacter(map, converter));
    }

    @Test
    void toCharacter_mapWithCharArrayValue() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("value", new char[] { 'k' });
        assertEquals('k', MapConversions.toCharacter(map, converter));
    }

    /* -------------------------------------------------------------
     *  Array and CharSequence conversion tests
     * ------------------------------------------------------------- */
    @Test
    void toCharacter_charArray_singleElement() {
        char[] arr = { 'x' };
        assertEquals('x', MapConversions.toCharacter(arr, converter));
    }

    @Test
    void toCharacter_byteArray_singleElement() {
        // 65 -> 'A'
        byte[] arr = { 65 };
        assertEquals('A', MapConversions.toCharacter(arr, converter));
    }

    @Test
    void toCharacter_stringBuilder_singleChar() {
        StringBuilder sb = new StringBuilder("y");
        assertEquals('y', MapConversions.toCharacter(sb, converter));
    }

    /* -------------------------------------------------------------
     *  Numeric edge case tests
     * ------------------------------------------------------------- */
    @Test
    void toCharacter_longMaxUnicodeCodePoint() {
        // 0x10FFFF truncated to char yields 0xFFFF
        Long maxCodePoint = Long.valueOf(0x10FFFFL);
        assertEquals('\uFFFF', MapConversions.toCharacter(maxCodePoint, converter));
    }

    @Test
    void toCharacter_integerBeyondBMP_throwsException() {
        // 0x10000, not representable as a single char
        Integer beyondBmp = Integer.valueOf(65536);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(beyondBmp, converter));
    }

    @Test
    void toCharacter_shortNegativeValue() {
        // -1 -> 0xFFFF
        Short negative = Short.valueOf((short) -1);
        assertEquals('\uFFFF', MapConversions.toCharacter(negative, converter));
    }

    /* -------------------------------------------------------------
     *  Null Converter handling
     * ------------------------------------------------------------- */
    @Test
    void toCharacter_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toCharacter("c", null));
    }
}