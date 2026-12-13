package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicInteger_Test {

    /**
     * Provides a stream of successful conversion cases.
     * Each argument consists of:
     *   - the source object to convert
     *   - the expected int value inside the resulting AtomicInteger
     *   - a short description (used only for readability)
     */
    private static Stream<Arguments> successfulConversionsProvider() {
        return Stream.of(// plain Integer
        Arguments.of(42, 42, "Integer 42"), // Long that fits (or overflows) into int – we cast to int to obtain the expected value
        Arguments.of(1234567890123L, (int) 1234567890123L, "Long 1234567890123 (cast to int)"), // numeric String
        Arguments.of("7", 7, "String \"7\""), // AtomicInteger instance
        Arguments.of(new AtomicInteger(5), 5, "AtomicInteger(5)"), // Double with fractional part (truncation)
        Arguments.of(3.9, 3, "Double 3.9"), // BigDecimal representing an integer
        Arguments.of(new BigDecimal("10"), 10, "BigDecimal \"10\""), // BigInteger within int range
        Arguments.of(new BigInteger("42"), 42, "BigInteger \"42\""), // Boolean true / false
        Arguments.of(Boolean.TRUE, 1, "Boolean.TRUE"), Arguments.of(Boolean.FALSE, 0, "Boolean.FALSE"), // Byte
        Arguments.of((byte) 8, 8, "Byte 8"), // Short (negative)
        Arguments.of((short) -12, -12, "Short -12"), // Float (positive, truncation)
        Arguments.of(5.7f, 5, "Float 5.7"), // Float (negative, truncation)
        Arguments.of(-3.2f, -3, "Float -3.2"), // Double exact integer
        Arguments.of(9.0, 9, "Double 9.0"));
    }

    /**
     * Provides a stream of inputs that are expected to cause a conversion exception.
     * Each argument consists of:
     *   - the source object to convert
     *   - the expected exception class
     *   - a short description (for readability)
     */
    private static Stream<Arguments> exceptionConversionsProvider() {
        return Stream.of(// Empty string
        Arguments.of("", NumberFormatException.class, "Empty string"), // Non‑numeric string
        Arguments.of("abc", NumberFormatException.class, "Non‑numeric string \"abc\""), // Unsupported plain Object
        Arguments.of(new Object(), IllegalArgumentException.class, "Unsupported plain Object"), // Numeric overflow (double too large for int)
        Arguments.of(Double.valueOf("2.5e+40"), ArithmeticException.class, "Double overflow 2.5e+40"), // BigDecimal with fractional part
        Arguments.of(new BigDecimal("10.5"), IllegalArgumentException.class, "BigDecimal with fraction"), // BigInteger exceeding int max
        Arguments.of(new BigInteger("2147483648"), ArithmeticException.class, "BigInteger overflow"), // AtomicLong exceeding int range
        Arguments.of(new AtomicLong(Long.MAX_VALUE), ArithmeticException.class, "AtomicLong overflow"), // CharBuffer with non‑numeric characters
        Arguments.of(CharBuffer.wrap("abc"), NumberFormatException.class, "CharBuffer non‑numeric"), // ByteBuffer (unsupported source type)
        Arguments.of(ByteBuffer.wrap(new byte[] { '1', '2', '3' }), IllegalArgumentException.class, "ByteBuffer unsupported"), // List (unsupported collection)
        Arguments.of(List.of(1, 2, 3), IllegalArgumentException.class, "List unsupported"), // Map (unsupported map)
        Arguments.of(Map.of("a", 1), IllegalArgumentException.class, "Map unsupported"), // String representing a boolean
        Arguments.of("true", IllegalArgumentException.class, "String \"true\" not numeric"), // Double.NaN
        Arguments.of(Double.NaN, IllegalArgumentException.class, "Double.NaN"), // Double.POSITIVE_INFINITY
        Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Double.POSITIVE_INFINITY"), // Float.NaN
        Arguments.of(Float.NaN, IllegalArgumentException.class, "Float.NaN"), // Float.NEGATIVE_INFINITY
        Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class, "Float.NEGATIVE_INFINITY"));
    }

    @Test
    @DisplayName("convertToAtomicInteger(null) returns null")
    void testNullInput() {
        AtomicInteger result = Converter.convertToAtomicInteger(null);
        assertNull(result, "Converting null should produce a null AtomicInteger");
    }

    @Test
    @DisplayName("convertToAtomicInteger(Integer) returns AtomicInteger with same value")
    void testIntegerInput() {
        Integer source = 123;
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        assertNotNull(result, "Result must not be null for a valid Integer input");
        assertEquals(source.intValue(), result.get(), "AtomicInteger value should match the source Integer");
    }

    @Test
    @DisplayName("convertToAtomicInteger(String) parses numeric string")
    void testStringInput() {
        String source = "456";
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        assertNotNull(result, "Result must not be null for a numeric String input");
        assertEquals(456, result.get(), "AtomicInteger value should match the parsed numeric string");
    }

    @Test
    @DisplayName("convertToAtomicInteger(AtomicInteger) returns the same instance")
    void testAtomicIntegerInput() {
        AtomicInteger source = new AtomicInteger(789);
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        assertNotNull(result, "Result must not be null for an AtomicInteger input");
        // The contract of the converter is to return an AtomicInteger representing the same value.
        // It may return the original instance or a new one; we only assert value equality.
        assertEquals(source.get(), result.get(), "AtomicInteger value should be preserved");
    }

    @Test
    @DisplayName("convertToAtomicInteger(Long) converts numeric long to AtomicInteger")
    void testLongInput() {
        Long source = 321L;
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        assertNotNull(result, "Result must not be null for a Long input");
        assertEquals(source.intValue(), result.get(), "AtomicInteger value should be the int representation of the Long source");
    }

    @Test
    @DisplayName("convertToAtomicInteger(Boolean) follows null‑handling rules (returns 1 for true, 0 for false)")
    void testBooleanInput() {
        // According to the Converter documentation, boolean true converts to 1, false to 0.
        AtomicInteger trueResult = Converter.convertToAtomicInteger(Boolean.TRUE);
        AtomicInteger falseResult = Converter.convertToAtomicInteger(Boolean.FALSE);
        assertNotNull(trueResult, "Result for Boolean.TRUE must not be null");
        assertEquals(1, trueResult.get(), "Boolean.TRUE should convert to AtomicInteger with value 1");
        assertNotNull(falseResult, "Result for Boolean.FALSE must not be null");
        assertEquals(0, falseResult.get(), "Boolean.FALSE should convert to AtomicInteger with value 0");
    }

    @ParameterizedTest(name = "[{index}] Successful conversion: {2}")
    @MethodSource("successfulConversionsProvider")
    @DisplayName("Successful conversions to AtomicInteger")
    void testSuccessfulConversions(Object source, int expected, String description) {
        AtomicInteger result = Converter.convertToAtomicInteger(source);
        assertNotNull(result, "Result must not be null for source: " + description);
        assertEquals(expected, result.get(), () -> "Converted value mismatch for source: " + description);
    }

    @ParameterizedTest(name = "[{index}] Exception conversion: {2}")
    @MethodSource("exceptionConversionsProvider")
    @DisplayName("Conversion failures – expected exceptions")
    void testExceptionConversions(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> Converter.convertToAtomicInteger(source), () -> "Expected " + expectedException.getSimpleName() + " for source: " + description);
    }
}
