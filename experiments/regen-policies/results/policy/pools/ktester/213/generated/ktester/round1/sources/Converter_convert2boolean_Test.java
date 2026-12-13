package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

class Converter_convert2boolean_Test {

    private static Stream<Arguments> successCases() {
        return Stream.of(// Null handling
        Arguments.of(null, false), // Boolean objects
        Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false), // Simple string literals
        Arguments.of("true", true), Arguments.of("TRUE", true), Arguments.of("false", false), Arguments.of("FALSE", false), // Mixed‑case string
        Arguments.of("TrUe", true), // Unrecognised string (treated as false)
        Arguments.of("yes", false), // Numeric strings
        Arguments.of("1", true), Arguments.of("0", false), // Whitespace‑trimmed strings
        Arguments.of(" true ", true), // Upper‑case FALSE
        Arguments.of("FALSE", false), // Empty string
        Arguments.of("", false), // Other unrecognised literals
        Arguments.of("no", false), Arguments.of("on", false), Arguments.of("off", false), // Primitive numeric values
        Arguments.of(1, true), Arguments.of(0, false), Arguments.of(-5, true), Arguments.of(0.0d, false), Arguments.of(3.14d, true), // Atomic types
        Arguments.of(new AtomicBoolean(true), true), Arguments.of(new AtomicBoolean(false), false), Arguments.of(new AtomicInteger(0), false), Arguments.of(new AtomicInteger(42), true), Arguments.of(new AtomicLong(0L), false), Arguments.of(new AtomicLong(-7L), true), // Wrapper numeric types
        Arguments.of(Byte.valueOf((byte) 0), false), Arguments.of(Byte.valueOf((byte) 5), true), Arguments.of(Short.valueOf((short) 0), false), Arguments.of(Short.valueOf((short) -3), true), Arguments.of(Long.valueOf(0L), false), Arguments.of(Long.valueOf(123L), true), // BigInteger / BigDecimal
        Arguments.of(BigInteger.ZERO, false), Arguments.of(BigInteger.ONE, true), Arguments.of(BigDecimal.ZERO, false), Arguments.of(new BigDecimal("2.5"), true));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Char / Character (unsupported)
        // primitive char
        Arguments.of('t'), // Character object
        Arguments.of(Character.valueOf('F')), // Unsupported object types
        Arguments.of(UUID.randomUUID()), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new Object()), Arguments.of(DayOfWeek.MONDAY));
    }

    /**
     * When the source value is {@code null} the method must return {@code false}
     * (as documented for primitive boolean conversion).
     */
    @Test
    void convertNullReturnsFalse() {
        assertFalse(Converter.convert2boolean(null), "convert2boolean(null) should return false");
    }

    /**
     * Direct Boolean objects should be returned unchanged.
     */
    @Test
    void convertBooleanValues() {
        assertTrue(Converter.convert2boolean(Boolean.TRUE), "convert2boolean(Boolean.TRUE) should be true");
        assertFalse(Converter.convert2boolean(Boolean.FALSE), "convert2boolean(Boolean.FALSE) should be false");
    }

    /**
     * Strings that represent boolean values are handled by the underlying
     * conversion engine.  The common representations are "true"/"false"
     * (case‑insensitive) and numeric strings.
     */
    @Test
    void convertStringValues() {
        assertTrue(Converter.convert2boolean("true"), "String \"true\" should convert to true");
        assertTrue(Converter.convert2boolean("TRUE"), "String \"TRUE\" (upper case) should convert to true");
        assertFalse(Converter.convert2boolean("false"), "String \"false\" should convert to false");
        assertFalse(Converter.convert2boolean("FALSE"), "String \"FALSE\" (upper case) should convert to false");
        // numeric strings are also convertible (non‑zero → true)
        assertTrue(Converter.convert2boolean("1"), "String \"1\" should convert to true");
        assertFalse(Converter.convert2boolean("0"), "String \"0\" should convert to false");
    }

    /**
     * Numeric types are converted according to the usual Java truthiness:
     * zero → false, any other value → true.
     */
    @Test
    void convertNumericValues() {
        assertFalse(Converter.convert2boolean(0), "Integer 0 should convert to false");
        assertTrue(Converter.convert2boolean(123), "Positive integer should convert to true");
        assertTrue(Converter.convert2boolean(-45), "Negative integer should convert to true");
        assertFalse(Converter.convert2boolean(0L), "Long 0L should convert to false");
        assertTrue(Converter.convert2boolean(42L), "Long 42L should convert to true");
        assertFalse(Converter.convert2boolean(0.0d), "Double 0.0 should convert to false");
        assertTrue(Converter.convert2boolean(3.14d), "Double non‑zero should convert to true");
        assertFalse(Converter.convert2boolean(0.0f), "Float 0.0f should convert to false");
        assertTrue(Converter.convert2boolean(2.71f), "Float non‑zero should convert to true");
    }

    /**
     * AtomicBoolean values are unwrapped by the conversion engine.
     */
    @Test
    void convertAtomicBoolean() {
        assertTrue(Converter.convert2boolean(new java.util.concurrent.atomic.AtomicBoolean(true)), "AtomicBoolean(true) should convert to true");
        assertFalse(Converter.convert2boolean(new java.util.concurrent.atomic.AtomicBoolean(false)), "AtomicBoolean(false) should convert to false");
    }

    /**
     * Objects that are not directly convertible to boolean are treated as
     * {@code false} by the conversion engine (e.g., an empty collection).
     * This behaviour is verified to ensure no unexpected exception is thrown.
     */
    @Test
    void convertUnsupportedObjectReturnsFalse() {
        // An arbitrary object that has no registered conversion to boolean
        Object unknown = new Object();
        // The Converter returns false for unsupported conversions rather than throwing
        assertFalse(Converter.convert2boolean(unknown), "Unsupported object conversion should result in false");
    }

    /* -------------------------------------------------------------
     *  Successful conversion cases – expected boolean result
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] convert2boolean({0}) == {1}")
    @MethodSource("successCases")
    void testConvert2booleanSuccess(Object input, boolean expected) {
        assertEquals(expected, Converter.convert2boolean(input), () -> "convert2boolean(" + input + ") should be " + expected);
    }

    /* -------------------------------------------------------------
     *  Cases that must raise IllegalArgumentException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] convert2boolean({0}) throws IllegalArgumentException")
    @MethodSource("exceptionCases")
    void testConvert2booleanException(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(input), () -> "convert2boolean(" + input + ") should throw IllegalArgumentException");
    }

    @Test
    void convertUnsupportedObjectThrowsException() {
        Object unknown = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(unknown));
    }
}
