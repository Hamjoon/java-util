package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;

class Converter_convert2int_Test {

    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, 0));
    }

    static Stream<Arguments> integerProvider() {
        return Stream.of(Arguments.of(123, 123));
    }

    static Stream<Arguments> longOverflowProvider() {
        return Stream.of(// Value larger than Integer.MAX_VALUE – expect clamping
        Arguments.of(9876543210L, Integer.MAX_VALUE), // Value smaller than Integer.MIN_VALUE – expect clamping
        Arguments.of(-9876543210L, Integer.MIN_VALUE));
    }

    static Stream<Arguments> shortByteProvider() {
        return Stream.of(Arguments.of((short) 45, 45), Arguments.of((byte) 45, 45));
    }

    static Stream<Arguments> doubleProvider() {
        return Stream.of(Arguments.of(123.987, 123), Arguments.of(-123.987, -123));
    }

    static Stream<Arguments> floatProvider() {
        return Stream.of(Arguments.of(56.78f, 56));
    }

    static Stream<Arguments> numericStringProvider() {
        return Stream.of(Arguments.of("  2048  ", 2048), Arguments.of("-42", -42));
    }

    static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, 1), Arguments.of(Boolean.FALSE, 0));
    }

    static Stream<Arguments> characterProvider() {
        return Stream.of(Arguments.of('A', 65), // Unicode for '5'
        Arguments.of('5', 53));
    }

    static Stream<Arguments> bigIntegerProvider() {
        return Stream.of(// Larger than Integer.MAX_VALUE – clamp to MAX_VALUE
        Arguments.of(new BigInteger("9876543210"), Integer.MAX_VALUE), // Smaller than Integer.MIN_VALUE – clamp to MIN_VALUE
        Arguments.of(new BigInteger("-9876543210"), Integer.MIN_VALUE));
    }

    static Stream<Arguments> stringOverflowProvider() {
        return Stream.of(// Larger than Integer.MAX_VALUE – clamp
        Arguments.of("9999999999", Integer.MAX_VALUE), // Smaller than Integer.MIN_VALUE – clamp
        Arguments.of("-9999999999", Integer.MIN_VALUE));
    }

    /**
     * Null handling – should return 0 **
     */
    @Test
    void convertNullReturnsZero() {
        assertEquals(0, Converter.convert2int(null), "convert2int(null) must return 0");
    }

    /**
     * Direct Integer instance – should be returned unchanged **
     */
    @Test
    void convertInteger() {
        Integer source = 42;
        assertEquals(42, Converter.convert2int(source));
    }

    /**
     * Long instance – should be narrowed to int **
     */
    @Test
    void convertLong() {
        Long source = 123L;
        assertEquals(123, Converter.convert2int(source));
    }

    /**
     * Double instance – fractional part is truncated **
     */
    @Test
    void convertDoubleTruncates() {
        Double source = 7.9;
        assertEquals(7, Converter.convert2int(source));
    }

    /**
     * String containing a numeric value – should be parsed **
     */
    @Test
    void convertNumericString() {
        String source = "256";
        assertEquals(256, Converter.convert2int(source));
    }

    /**
     * Boolean true – should become 1, false – 0 **
     */
    @Test
    void convertBooleanTrue() {
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
    }

    @Test
    void convertBooleanFalse() {
        assertEquals(0, Converter.convert2int(Boolean.FALSE));
    }

    /**
     * BigDecimal – should be converted to its int value **
     */
    @Test
    void convertBigDecimal() {
        java.math.BigDecimal source = new java.math.BigDecimal("99");
        assertEquals(99, Converter.convert2int(source));
    }

    /**
     * Char – numeric value of the character **
     */
    @Test
    void convertCharacter() {
        // Unicode 65
        char source = 'A';
        assertEquals(65, Converter.convert2int(source));
    }

    /**
     * Byte and Short – should be widened correctly **
     */
    @Test
    void convertByteAndShort() {
        byte b = (byte) 12;
        short s = (short) 34;
        assertEquals(12, Converter.convert2int(b));
        assertEquals(34, Converter.convert2int(s));
    }

    /**
     * Null handling – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int(null) → {1}")
    @MethodSource("nullHandlingProvider")
    void convert2int_null_handling(Object input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Integer conversion – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
    @MethodSource("integerProvider")
    void convert2int_fromInteger(Integer input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Long conversion with overflow handling – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int(Long {0}) → {1}")
    @MethodSource("longOverflowProvider")
    void convert2int_fromLong(Long input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Short / Byte conversion – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
    @MethodSource("shortByteProvider")
    void convert2int_fromShortAndByte(Number input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Double conversion – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
    @MethodSource("doubleProvider")
    void convert2int_fromDouble(Double input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Float conversion – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int({0}f) → {1}")
    @MethodSource("floatProvider")
    void convert2int_fromFloat(Float input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Numeric String conversion – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int(\"{0}\") → {1}")
    @MethodSource("numericStringProvider")
    void convert2int_fromStringNumeric(String input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Non‑numeric String – should throw IllegalArgumentException **
     */
    @Test
    void convert2int_fromStringNonNumeric() {
        String input = "abc123";
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2int(input), "Non‑numeric string must cause IllegalArgumentException");
    }

    /**
     * Boolean conversion – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int({0}) → {1}")
    @MethodSource("booleanProvider")
    void convert2int_fromBoolean(Boolean input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Character conversion – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int('{0}') → {1}")
    @MethodSource("characterProvider")
    void convert2int_fromCharacter(Character input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * BigDecimal conversion – JSON group **
     */
    @Test
    void convert2int_fromBigDecimal() {
        BigDecimal bd = new BigDecimal("12345.678");
        assertEquals(12345, Converter.convert2int(bd));
    }

    /**
     * BigInteger conversion with overflow handling – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int(BigInteger {0}) → {1}")
    @MethodSource("bigIntegerProvider")
    void convert2int_fromBigInteger(BigInteger input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }

    /**
     * Unsupported type (List) – should throw IllegalArgumentException **
     */
    @Test
    void convert2int_fromUnsupportedType() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2int(list), "Unsupported source type must cause IllegalArgumentException");
    }

    /**
     * String overflow handling – JSON group **
     */
    @ParameterizedTest(name = "{index}: convert2int(\"{0}\") → {1}")
    @MethodSource("stringOverflowProvider")
    void convert2int_stringOverflow(String input, int expected) {
        assertEquals(expected, Converter.convert2int(input));
    }
}
