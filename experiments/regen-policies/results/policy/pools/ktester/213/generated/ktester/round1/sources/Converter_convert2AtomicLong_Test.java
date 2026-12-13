package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

class Converter_convert2AtomicLong_Test {

    /**
     * Provides successful conversion test data.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the source object to convert</li>
     *   <li>the expected long value inside the resulting {@link AtomicLong}</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Integer (implicitly a Number)
        Arguments.of(42, 42L), // Long
        Arguments.of(12345L, 12345L), // Byte (value 12)
        Arguments.of((byte) 12, 12L), // Short (value -34)
        Arguments.of((short) -34, -34L), // Double (truncates fractional part)
        Arguments.of(3.14159, 3L), // Numeric String
        Arguments.of("9876", 9876L), // String with whitespace
        Arguments.of("   42  ", 42L), // String with explicit plus sign
        Arguments.of("+123", 123L), // String with explicit minus sign
        Arguments.of("-456", -456L), // Empty string is *not* a successful case – handled in exception provider
        // AtomicLong instance (same numeric value)
        Arguments.of(new AtomicLong(555L), 555L), // AtomicInteger instance
        Arguments.of(new AtomicInteger(777), 777L), // BigDecimal (fractional part truncated)
        Arguments.of(new BigDecimal("9876543210.987"), 9876543210L), // Long.MAX_VALUE
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), // Long.MIN_VALUE
        Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE));
    }

    /**
     * Provides inputs that are expected to cause an {@link IllegalArgumentException}
     * when passed to {@link Converter#convert2AtomicLong(Object)}.
     */
    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Non‑numeric String
        Arguments.of("not-a-number"), // Boolean true (according to JSON spec – treated as unsupported)
        Arguments.of(Boolean.TRUE), // Boolean false (treated as unsupported)
        Arguments.of(Boolean.FALSE), // AtomicBoolean (non‑numeric)
        Arguments.of(new AtomicBoolean(true)), // Empty string
        Arguments.of(""), // Hexadecimal notation (unsupported by default)
        Arguments.of("0xFF"), // BigInteger that exceeds Long range
        Arguments.of(new BigInteger("123456789012345678901234567890")));
    }

    @Test
    @DisplayName("convert2AtomicLong returns AtomicLong(0) when input is null")
    void testNullInputReturnsZero() {
        AtomicLong result = Converter.convert2AtomicLong(null);
        assertNotNull(result, "Result should never be null");
        assertEquals(0L, result.get(), "AtomicLong value should be 0 for null input");
    }

    @Test
    @DisplayName("convert2AtomicLong converts a Long instance correctly")
    void testLongInputConversion() {
        Long source = 42L;
        AtomicLong result = Converter.convert2AtomicLong(source);
        assertNotNull(result);
        assertEquals(42L, result.get(), "AtomicLong should contain the same value as the source Long");
    }

    @Test
    @DisplayName("convert2AtomicLong converts a numeric String correctly")
    void testStringInputConversion() {
        String source = "12345";
        AtomicLong result = Converter.convert2AtomicLong(source);
        assertNotNull(result);
        assertEquals(12345L, result.get(), "AtomicLong should contain the numeric value parsed from the String");
    }

    @Test
    @DisplayName("convert2AtomicLong returns a new instance for each call")
    void testNewInstancePerCall() {
        AtomicLong first = Converter.convert2AtomicLong(1L);
        AtomicLong second = Converter.convert2AtomicLong(1L);
        assertNotSame(first, second, "Each invocation should produce a distinct AtomicLong instance");
        // Ensure both hold the correct value independently
        assertEquals(1L, first.get());
        assertEquals(1L, second.get());
    }

    @Test
    @DisplayName("convert2AtomicLong converts a Boolean true to 1")
    void testBooleanTrueConversion() {
        Boolean source = Boolean.TRUE;
        AtomicLong result = Converter.convert2AtomicLong(source);
        assertNotNull(result);
        assertEquals(1L, result.get(), "AtomicLong should be 1 when converting Boolean true");
    }

    @Test
    @DisplayName("convert2AtomicLong converts a Boolean false to 0")
    void testBooleanFalseConversion() {
        Boolean source = Boolean.FALSE;
        AtomicLong result = Converter.convert2AtomicLong(source);
        assertNotNull(result);
        assertEquals(0L, result.get(), "AtomicLong should be 0 when converting Boolean false");
    }

    @ParameterizedTest(name = "convert2AtomicLong successfully converts [{0}] to AtomicLong({1})")
    @MethodSource("successfulConversionProvider")
    void testSuccessfulConversions(Object source, long expectedValue) {
        AtomicLong result = Converter.convert2AtomicLong(source);
        assertNotNull(result, "Result should never be null");
        assertEquals(expectedValue, result.get(), () -> "AtomicLong value mismatch for source: " + source);
    }

    @ParameterizedTest(name = "convert2AtomicLong throws IllegalArgumentException for [{0}]")
    @MethodSource("exceptionConversionProvider")
    void testConversionExceptions(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicLong(source), () -> "Expected IllegalArgumentException for source: " + source);
    }
}
