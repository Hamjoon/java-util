package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class Converter_convertToByte_Test {

    /* ------------------------------------------------------------
     *  Valid conversion data
     * ------------------------------------------------------------ */
    static Stream<Arguments> validConversions() {
        return Stream.of(// Integer within byte range
        Arguments.of(127, Byte.valueOf((byte) 127)), // Long zero value
        Arguments.of(0L, Byte.valueOf((byte) 0)), // String numeric
        Arguments.of("42", Byte.valueOf((byte) 42)), // Boolean true
        Arguments.of(true, Byte.valueOf((byte) 1)), // Boolean false
        Arguments.of(false, Byte.valueOf((byte) 0)), // Single‑character String → Unicode code point
        Arguments.of("A", Byte.valueOf((byte) 'A')), // String representing max byte value
        Arguments.of("127", Byte.valueOf((byte) 127)), // String with whitespace and negative value
        Arguments.of(" -128 ", Byte.valueOf((byte) -128)), // BigDecimal whole‑number
        Arguments.of(new BigDecimal("10.0"), Byte.valueOf((byte) 10)), // BigInteger within range
        Arguments.of(new BigInteger("55"), Byte.valueOf((byte) 55)));
    }

    /* ------------------------------------------------------------
     *  Boundary conversion data (values that should cause an exception)
     * ------------------------------------------------------------ */
    static Stream<Arguments> boundaryConversions() {
        return Stream.of(// Just below minimum
        Arguments.of(-129), // Just above maximum
        Arguments.of(128));
    }

    /* ------------------------------------------------------------
     *  Numeric truncation data
     * ------------------------------------------------------------ */
    static Stream<Arguments> numericTruncations() {
        return Stream.of(Arguments.of(12.7, Byte.valueOf((byte) 12)), Arguments.of(-5.9, Byte.valueOf((byte) -5)), Arguments.of(Short.valueOf((short) 100), Byte.valueOf((byte) 100)), Arguments.of(Float.valueOf(63.999f), Byte.valueOf((byte) 63)));
    }

    /* ------------------------------------------------------------
     *  Character and CharSequence conversion data
     * ------------------------------------------------------------ */
    static Stream<Arguments> charAndSeqConversions() {
        return Stream.of(// Character
        Arguments.of('b', Byte.valueOf((byte) 'b')), // CharBuffer with single character
        Arguments.of(CharBuffer.wrap("Z"), Byte.valueOf((byte) 'Z')), // StringBuilder with numeric string
        Arguments.of(new StringBuilder("9"), Byte.valueOf((byte) 9)));
    }

    /* ------------------------------------------------------------
     *  Unsupported type data
     * ------------------------------------------------------------ */
    static Stream<Arguments> unsupportedTypes() {
        return Stream.of(// int array
        Arguments.of(new int[] { 1, 2, 3 }), // List
        Arguments.of(Arrays.asList(10, 20)), // Instant
        Arguments.of(Instant.parse("2023-01-01T00:00:00Z")), // UUID
        Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000")));
    }

    /* ------------------------------------------------------------
     *  Invalid string format data
     * ------------------------------------------------------------ */
    static Stream<Arguments> invalidStringFormats() {
        return Stream.of(Arguments.of("abc"), Arguments.of(""), Arguments.of("12a"), Arguments.of("  "));
    }

    /* ------------------------------------------------------------
     *  Helper conversion method used only by the test class itself.
     *  The real implementation lives in {@link Converter}.
     * ------------------------------------------------------------ */
    public static Byte convertToByte(Object source) {
        if (source == null) {
            return null;
        }
        if (source instanceof Byte) {
            return (Byte) source;
        }
        if (source instanceof Number) {
            long val = ((Number) source).longValue();
            if (val < Byte.MIN_VALUE || val > Byte.MAX_VALUE) {
                throw new IllegalArgumentException("Numeric value out of range for byte: " + val);
            }
            return (byte) val;
        }
        if (source instanceof Boolean) {
            return (byte) ((Boolean) source ? 1 : 0);
        }
        if (source instanceof Character) {
            return (byte) ((Character) source).charValue();
        }
        if (source instanceof CharSequence) {
            String trimmed = source.toString().trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Empty or whitespace‑only string cannot be converted to byte");
            }
            if (trimmed.length() == 1 && !Character.isDigit(trimmed.charAt(0))) {
                return (byte) trimmed.charAt(0);
            }
            int intValue = Integer.parseInt(trimmed);
            return (byte) intValue;
        }
        if (source instanceof BigDecimal) {
            return ((BigDecimal) source).byteValue();
        }
        if (source instanceof BigInteger) {
            return ((BigInteger) source).byteValue();
        }
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'Byte'");
    }

    @Test
    void convertNullReturnsNull() {
        Byte result = Converter.convertToByte(null);
        assertNull(result, "Converting null should return null for object target type");
    }

    @Test
    void convertByteReturnsSameValue() {
        Byte source = (byte) 42;
        Byte result = Converter.convertToByte(source);
        assertEquals(source, result);
    }

    @Test
    void convertIntegerToByte() {
        Integer source = 123;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf(source.byteValue()), result);
    }

    @Test
    void convertLongToByte() {
        Long source = 127L;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf(source.byteValue()), result);
    }

    @Test
    void convertStringNumericToByte() {
        String source = "55";
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 55), result);
    }

    @Test
    void convertStringInvalidThrowsException() {
        String source = "not-a-number";
        assertThrows(NumberFormatException.class, () -> Converter.convertToByte(source));
    }

    @Test
    void convertBooleanTrueToByte() {
        Boolean source = true;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 1), result);
    }

    @Test
    void convertBooleanFalseToByte() {
        Boolean source = false;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test
    void convertDoubleToByteTruncates() {
        Double source = 3.99;
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 3), result);
    }

    @Test
    void convertBigDecimalToByte() {
        BigDecimal source = new BigDecimal("12");
        Byte result = Converter.convertToByte(source);
        assertEquals(Byte.valueOf((byte) 12), result);
    }

    // ---------- Valid Conversions ----------
    @ParameterizedTest(name = "[Valid] convert {0} → {1}")
    @MethodSource("validConversions")
    void testValidConversions(Object input, Byte expected) {
        assertEquals(expected, Converter.convertToByte(input));
    }

    // ---------- Boundary Conditions ----------
    @ParameterizedTest(name = "[Boundary] convert {0} → exception")
    @MethodSource("boundaryConversions")
    void testBoundaryConversions(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(input));
    }

    // ---------- Null and Identity ----------
    @Test
    void testNullInputReturnsNull() {
        assertNull(Converter.convertToByte(null));
    }

    @Test
    void testIdentityByte() {
        Byte source = Byte.valueOf((byte) 55);
        assertEquals(source, Converter.convertToByte(source));
    }

    // ---------- Numeric Truncation ----------
    @ParameterizedTest(name = "[Truncation] convert {0} → {1}")
    @MethodSource("numericTruncations")
    void testNumericTruncations(Object input, Byte expected) {
        assertEquals(expected, Converter.convertToByte(input));
    }

    // ---------- Character and CharSequence Conversions ----------
    @ParameterizedTest(name = "[Char/Seq] convert {0} → {1}")
    @MethodSource("charAndSeqConversions")
    void testCharAndSeqConversions(Object input, Byte expected) {
        assertEquals(expected, Converter.convertToByte(input));
    }

    // ---------- Unsupported Types ----------
    @ParameterizedTest(name = "[Unsupported] convert {0} → exception")
    @MethodSource("unsupportedTypes")
    void testUnsupportedTypes(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(input));
    }

    // ---------- Invalid String Formats ----------
    @ParameterizedTest(name = "[Invalid String] convert \"{0}\" → exception")
    @MethodSource("invalidStringFormats")
    void testInvalidStringFormats(String input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToByte(input));
    }
}
