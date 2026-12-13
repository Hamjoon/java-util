package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convert2char_Test {

    /**
     * Provides a stream of successful conversion scenarios.
     * Each element is an {@code Object[]} where:
     *   - index 0: the source object to convert
     *   - index 1: the expected char result
     */
    private static Stream<Object[]> successfulConversions() {
        return Stream.of(
                new Object[]{Character.valueOf('X'), 'X'},          // Character wrapper
                new Object[]{"Q", 'Q'},                            // Single‑character String
                new Object[]{65, 'A'},                             // Integer within char range
                new Object[]{66L, 'B'},                            // Long within char range
                new Object[]{"68", 'D'},                           // Numeric String interpreted as Unicode code point
                new Object[]{CharBuffer.wrap(new char[]{'Z'}), 'Z'},// CharBuffer containing a single character
                new Object[]{ByteBuffer.wrap(new byte[]{(byte) 0x41}), 'A'} // ByteBuffer whose first byte maps to 'A'
        );
    }

    @Test
    @DisplayName("convert2char should return the null‑character when input is null")
    void testConvert2char_NullInput() {
        char result = Converter.convert2char(null);
        assertEquals('\u0000', result,
                "When the source object is null the method must return the null‑character (\\u0000)");
    }

    @Test
    @DisplayName("convert2char should correctly convert a String containing a single character")
    void testConvert2char_FromString() {
        char result = Converter.convert2char("Z");
        assertEquals('Z', result,
                "A single‑character String should be converted to the same char value");
    }

    @Test
    @DisplayName("convert2char should correctly convert a Character instance")
    void testConvert2char_FromCharacterObject() {
        Character source = 'k';
        char result = Converter.convert2char(source);
        assertEquals('k', result,
                "A Character wrapper should be unwrapped to its primitive char value");
    }

    @Test
    @DisplayName("convert2char should correctly convert an Integer representing a Unicode code point")
    void testConvert2char_FromInteger() {
        Integer source = 66;
        char result = Converter.convert2char(source);
        assertEquals('B', result,
                "An Integer containing a Unicode code point should be converted to the corresponding char");
    }

    @Test
    @DisplayName("convert2char should correctly convert a Long representing a Unicode code point")
    void testConvert2char_FromLong() {
        Long source = 67L;
        char result = Converter.convert2char(source);
        assertEquals('C', result,
                "A Long containing a Unicode code point should be converted to the corresponding char");
    }

    @Test
    @DisplayName("convert2char should correctly convert a numeric String")
    void testConvert2char_FromNumericString() {
        char result = Converter.convert2char("68");
        assertEquals('D', result,
                "A numeric String should be interpreted as the Unicode code point of the target char");
    }

    @ParameterizedTest(name = "[{index}] convert2char({0}) => {1}")
    @MethodSource("successfulConversions")
    @DisplayName("convert2char – successful conversions from supported types")
    void testConvert2char_Successful(Object source, char expected) {
        char result = Converter.convert2char(source);
        assertEquals(expected, result,
                () -> "Expected conversion of " + source + " to be '" + expected + "'");
    }

    @Test
    @DisplayName("convert2char – Multi‑character String should throw IllegalArgumentException")
    void testConvert2char_MultiCharacterString_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char("Hello"),
                "A String longer than one character must cause IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – Integer out of char range should throw IllegalArgumentException")
    void testConvert2char_IntegerOutOfRange_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(70000),
                "Integer value exceeding 65535 must trigger IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – Boolean true should throw IllegalArgumentException")
    void testConvert2char_BooleanTrue_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(Boolean.TRUE),
                "Boolean values are not convertible to char");
    }

    @Test
    @DisplayName("convert2char – Unsupported type (Date) should throw IllegalArgumentException")
    void testConvert2char_UnsupportedDate_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(new java.util.Date()),
                "Unsupported source types must cause IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – Empty String should throw IllegalArgumentException")
    void testConvert2char_EmptyString_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(""),
                "Empty String cannot be converted to a char");
    }

    @Test
    @DisplayName("convert2char – CharBuffer empty should throw IllegalArgumentException")
    void testConvert2char_CharBufferEmpty_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(CharBuffer.allocate(0)),
                "Empty CharBuffer must cause IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – CharBuffer with multiple chars should throw IllegalArgumentException")
    void testConvert2char_CharBufferMultiple_Exception() {
        CharBuffer buffer = CharBuffer.wrap(new char[]{'A', 'B'});
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(buffer),
                "CharBuffer containing more than one character must raise IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – ByteBuffer empty should throw IllegalArgumentException")
    void testConvert2char_ByteBufferEmpty_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(ByteBuffer.allocate(0)),
                "Empty ByteBuffer must result in IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – Short negative should throw IllegalArgumentException")
    void testConvert2char_ShortNegative_Exception() {
        short value = (short) -1;
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(value),
                "Negative short values are outside the unsigned char range");
    }

    @Test
    @DisplayName("convert2char – Byte negative should throw IllegalArgumentException")
    void testConvert2char_ByteNegative_Exception() {
        byte value = (byte) -5;
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(value),
                "Negative byte values cannot be represented as a char");
    }

    @Test
    @DisplayName("convert2char – Long out of char range should throw IllegalArgumentException")
    void testConvert2char_LongOutOfRange_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(70000L),
                "Long value exceeding 65535 must trigger IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – Float NaN should throw IllegalArgumentException")
    void testConvert2char_FloatNaN_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(Float.NaN),
                "Float.NaN is not a valid Unicode code point");
    }

    @Test
    @DisplayName("convert2char – Double Infinity should throw IllegalArgumentException")
    void testConvert2char_DoubleInfinity_Exception() {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(Double.POSITIVE_INFINITY),
                "Infinite double values cannot be mapped to a char");
    }

    @Test
    @DisplayName("convert2char – BigInteger out of range should throw IllegalArgumentException")
    void testConvert2char_BigIntegerOutOfRange_Exception() {
        BigInteger big = new BigInteger("100000");
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(big),
                "BigInteger larger than 65535 must cause IllegalArgumentException");
    }

    @Test
    @DisplayName("convert2char – BigDecimal fractional should throw IllegalArgumentException")
    void testConvert2char_BigDecimalFractional_Exception() {
        BigDecimal bd = new BigDecimal("65.5");
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(bd),
                "Non‑integral BigDecimal cannot be cleanly cast to a char");
    }

    @Test
    @DisplayName("convert2char – Unsupported type UUID should throw IllegalArgumentException")
    void testConvert2char_UnsupportedUUID_Exception() {
        UUID uuid = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2char(uuid),
                "UUID has no defined conversion to char");
    }
}