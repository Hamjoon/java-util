package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

class Converter_convert2byte_Test {

    /* -------------------------------------------------------------------------
     *  The ConversionException class is part of the Cedar library. If it is not
     *  already on the classpath, the following minimal stub can be used to keep
     *  the test suite compiling. In a real project the proper class should be
     *  imported from the library.
     * ------------------------------------------------------------------------- */
    class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }

        public ConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static Stream<Arguments> primitiveNumericProvider() {
        return Stream.of(Arguments.of((byte) 5, (byte) 5), Arguments.of(5, (byte) 5), Arguments.of(127, (byte) 127), Arguments.of(-128, (byte) -128), Arguments.of((short) 42, (byte) 42), Arguments.of(42L, (byte) 42), Arguments.of(new BigDecimal("12"), (byte) 12));
    }

    private static Stream<Arguments> numericOverflowProvider() {
        return Stream.of(// 200 -> -56
        Arguments.of(200, (byte) -56), // 300 -> 44
        Arguments.of(300, (byte) 44), // 65535 -> -1
        Arguments.of(65535, (byte) -1));
    }

    private static Stream<Arguments> floatingPointProvider() {
        return Stream.of(Arguments.of(12.9d, (byte) 12), Arguments.of(-7.3d, (byte) -7), // 130 -> -126 after overflow
        Arguments.of(130.0d, (byte) -126));
    }

    private static Stream<Arguments> validStringProvider() {
        return Stream.of(Arguments.of("42", (byte) 42), Arguments.of("-128", (byte) -128));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("256"), Arguments.of("not-a-number"), Arguments.of(""), Arguments.of("   "), Arguments.of("0xFF"), Arguments.of("123abc"), Arguments.of("NaN"), Arguments.of("Infinity"), Arguments.of("-Infinity"));
    }

    private static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, (byte) 1), Arguments.of(Boolean.FALSE, (byte) 0));
    }

    private static Stream<Arguments> characterProvider() {
        return Stream.of(// 'A' == 65
        Arguments.of('A', (byte) 65), // 255 -> -1 after cast
        Arguments.of('\u00FF', (byte) -1));
    }

//     private static Stream<Arguments> unsupportedTypesProvider() {
//         return Stream.of(Arguments.of(new Object()), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new ArrayList<>()), Arguments.of(new HashMap<>()), Arguments.of(new Date()), Arguments.of(Calendar.getInstance()), Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000")), Arguments.of(SampleEnum.SAMPLE));
//     }

    @Test
    @DisplayName("convert2byte returns 0 for null input")
    void testNullReturnsZero() {
        byte result = Converter.convert2byte(null);
        assertEquals((byte) 0, result, "Null should be converted to 0");
    }

    @Test
    @DisplayName("convert2byte converts Integer to byte")
    void testIntegerToByte() {
        byte result = Converter.convert2byte(Integer.valueOf(42));
        assertEquals((byte) 42, result);
    }

    @Test
    @DisplayName("convert2byte converts String to byte")
    void testStringToByte() {
        byte result = Converter.convert2byte("127");
        assertEquals((byte) 127, result);
    }

    @Test
    @DisplayName("convert2byte converts Boolean true to 1 and false to 0")
    void testBooleanToByte() {
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));
    }

    @Test
    @DisplayName("convert2byte converts Character to its numeric value")
    void testCharToByte() {
        // 'A' == 65
        byte result = Converter.convert2byte('A');
        assertEquals((byte) 65, result);
    }

    @Test
    @DisplayName("convert2byte handles out‑of‑range numbers by truncating to byte")
    void testOutOfRangeNumber() {
        // 200 exceeds byte max (127) → (byte)200 == -56
        byte result = Converter.convert2byte(Integer.valueOf(200));
        assertEquals((byte) -56, result);
    }

    @Test
    @DisplayName("convert2byte converts BigDecimal to byte")
    void testBigDecimalToByte() {
        byte result = Converter.convert2byte(new java.math.BigDecimal("12"));
        assertEquals((byte) 12, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] fromInstance={0} → expected={1}")
    @MethodSource("primitiveNumericProvider")
    void testPrimitiveNumericWithinRange(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] fromInstance={0} → expected={1}")
    @MethodSource("numericOverflowProvider")
    void testNumericOverflow(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] fromInstance={0} → expected={1}")
    @MethodSource("floatingPointProvider")
    void testFloatingPointTruncation(Object input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] \"{0}\" → expected={1}")
    @MethodSource("validStringProvider")
    void testStringParsingValid(String input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] \"{0}\" → NumberFormatException")
    @MethodSource("invalidStringProvider")
    void testStringParsingInvalid(String input) {
        assertThrows(NumberFormatException.class, () -> Converter.convert2byte(input), "Expected NumberFormatException for input: \"" + input + "\"");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Boolean {0} → expected={1}")
    @MethodSource("booleanProvider")
    void testBooleanConversion(Boolean input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Char ''{0}'' → expected={1}")
    @MethodSource("characterProvider")
    void testCharacterConversion(Character input, byte expected) {
        assertEquals(expected, Converter.convert2byte(input));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Unsupported type {0}")
    @MethodSource("unsupportedTypesProvider")
    void testUnsupportedTypes(Object input) {
        assertThrows(ConversionException.class, () -> Converter.convert2byte(input), "Expected ConversionException for input of type " + input.getClass());
    }
}