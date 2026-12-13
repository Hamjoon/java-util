package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicLong_Test {

    /**
     * Provides a stream of valid conversion inputs together with the expected long value.
     * The {@code sameInstance} flag indicates whether the conversion should return the original
     * {@link AtomicLong} instance (i.e., when the source is already an {@code AtomicLong}).
     */
    private static Stream<Arguments> validConversions() {
        return Stream.of(// null input – expect null result
        Arguments.of(null, null, false), // Already an AtomicLong – expect the same instance back
        Arguments.of(new AtomicLong(5L), 5L, true), // Long primitive (autoboxed)
        Arguments.of(10L, 10L, false), // Integer wrapper
        Arguments.of(Integer.valueOf(7), 7L, false), // Numeric String
        Arguments.of("42", 42L, false), // Negative numeric String
        Arguments.of("-15", -15L, false), // Decimal String – should be parsed as double then truncated
        Arguments.of("123.45", 123L, false), // BigDecimal – truncates fractional part via longValue()
        Arguments.of(new BigDecimal("123.45"), 123L, false), // BigInteger within long range
        Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L, false), // Double – truncates fractional part
        Arguments.of(3.14, 3L, false), // Boolean true – interpreted as 1
        Arguments.of(Boolean.TRUE, 1L, false), // Boolean false – interpreted as 0
        Arguments.of(Boolean.FALSE, 0L, false));
    }

    /**
     * Provides inputs that cannot be converted to {@link AtomicLong} together with the
     * expected exception class.
     */
    private static Stream<Arguments> invalidConversions() {
        return Stream.of(// Non‑numeric String → NumberFormatException
        Arguments.of("not a number", NumberFormatException.class), // BigInteger exceeding Long.MAX_VALUE → ArithmeticException
        Arguments.of(new BigInteger("9223372036854775808"), ArithmeticException.class), // Completely unsupported type → IllegalArgumentException
        Arguments.of(new Object(), IllegalArgumentException.class));
    }

    @Test
    void shouldConvertLongPrimitive() {
        AtomicLong result = Converter.convertToAtomicLong(123L);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void shouldConvertIntegerNumber() {
        AtomicLong result = Converter.convertToAtomicLong(Integer.valueOf(42));
        assertNotNull(result);
        assertEquals(42L, result.get());
    }

    @Test
    void shouldConvertStringRepresentingNumber() {
        AtomicLong result = Converter.convertToAtomicLong("98765");
        assertNotNull(result);
        assertEquals(98765L, result.get());
    }

    @Test
    void shouldConvertBigInteger() {
        AtomicLong result = Converter.convertToAtomicLong(new BigInteger("123456789012345"));
        assertNotNull(result);
        assertEquals(new BigInteger("123456789012345").longValue(), result.get());
    }

    @Test
    void shouldConvertExistingAtomicLong() {
        AtomicLong source = new AtomicLong(555L);
        AtomicLong result = Converter.convertToAtomicLong(source);
        assertSame(source, result, "When the source is already an AtomicLong the same instance should be returned");
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        AtomicLong result = Converter.convertToAtomicLong(null);
        assertNull(result, "Converter should return null for object target types when source is null");
    }

    @Test
    void shouldConvertFloatingPointNumberByTruncating() {
        // The Converter follows standard Java number conversion rules (truncates the fraction)
        AtomicLong result = Converter.convertToAtomicLong(12.9);
        assertNotNull(result);
        assertEquals(12L, result.get());
    }

    @Test
    void shouldThrowExceptionForNonConvertibleValue() {
        // A value that cannot be interpreted as a number should cause a conversion exception.
        // The exact exception type is implementation‑specific; we only assert that an exception is thrown.
        assertThrows(RuntimeException.class, () -> Converter.convertToAtomicLong("not-a-number"));
    }

    @ParameterizedTest(name = "[{index}] convertToAtomicLong({0}) => {1}")
    @MethodSource("validConversions")
    void shouldConvertValidValues(Object input, Long expectedLong, boolean sameInstance) {
        AtomicLong result = Converter.convertToAtomicLong(input);
        if (input == null) {
            // Null source must yield null result
            assertNull(result, "Expected null when source is null");
            return;
        }
        if (sameInstance) {
            // When source is already an AtomicLong the same instance must be returned
            assertSame(input, result, "Expected the same AtomicLong instance to be returned");
            return;
        }
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(expectedLong, result.get(), () -> "AtomicLong value mismatch for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] convertToAtomicLong({0}) throws {1}")
    @MethodSource("invalidConversions")
    void shouldThrowForInvalidValues(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToAtomicLong(input), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
    }
}
