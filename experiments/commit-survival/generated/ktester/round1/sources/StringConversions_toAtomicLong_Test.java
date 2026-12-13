package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicLong_Test {

    /**
     * Mocked {@link Converter} that will be supplied to the method under test.
     */
    @Mock
    private Converter mockConverter;

    private static class CustomType {
        // No fields – just a marker class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid cross‑test interference.
        reset(mockConverter);
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(
                Arguments.of(123L, 123L),                         // Direct Long instance
                Arguments.of(456, 456L),                          // Integer instance
                Arguments.of("789", 789L),                        // String with plain integer
                Arguments.of("  1011  ", 1011L),                  // String with surrounding whitespace
                Arguments.of(true, 1L),                           // Boolean true → 1
                Arguments.of(false, 0L),                          // Boolean false → 0
                Arguments.of(new Date(946684800000L), 946684800000L), // java.util.Date → epoch millis
                Arguments.of(Instant.ofEpochMilli(1609459200000L), 1609459200000L), // java.time.Instant → epoch millis
                Arguments.of(new BigDecimal("12345.67"), 12345L), // BigDecimal with fraction (truncated)
                Arguments.of(new BigDecimal("-6789"), -6789L),   // Negative BigDecimal
                Arguments.of(new BigInteger("9876543210"), 9876543210L), // BigInteger within range
                Arguments.of((short) 12, 12L),                    // Short instance
                Arguments.of((byte) -8, -8L),                     // Byte instance (negative)
                Arguments.of(12.99d, 12L),                        // Double (truncated)
                Arguments.of(-3.5f, -3L),                         // Float (truncated toward zero)
                Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE),    // Long.MAX_VALUE
                Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE),    // Long.MIN_VALUE
                Arguments.of(Long.toString(Long.MAX_VALUE), Long.MAX_VALUE), // String representation of Long.MAX_VALUE
                Arguments.of(Long.toString(Long.MIN_VALUE), Long.MIN_VALUE), // String representation of Long.MIN_VALUE
                Arguments.of("-123", -123L),                     // String with leading minus
                Arguments.of("+456", 456L),                      // String with leading plus
                Arguments.of("0", 0L),                           // String zero
                Arguments.of(new Object() {                      // Object with overridden toString returning numeric string
                    @Override
                    public String toString() {
                        return "555";
                    }
                }, 555L)
        );
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(
                Arguments.of("12.34", NumberFormatException.class),          // Fractional string → NumberFormatException
                Arguments.of("", NumberFormatException.class),               // Empty string → NumberFormatException
                Arguments.of("   ", NumberFormatException.class),            // Whitespace only → NumberFormatException
                Arguments.of("123abc", NumberFormatException.class),         // Non‑numeric trailing characters → NumberFormatException
                Arguments.of("0xFF", NumberFormatException.class),           // Hexadecimal notation not supported → NumberFormatException
                Arguments.of(null, NullPointerException.class),              // Null source → NullPointerException
                Arguments.of(Double.NaN, IllegalArgumentException.class),    // Double.NaN → IllegalArgumentException
                Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class), // Double.POSITIVE_INFINITY → IllegalArgumentException
                Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class),   // Float.NEGATIVE_INFINITY → IllegalArgumentException
                Arguments.of(new BigDecimal("9223372036854775808"), NumberFormatException.class), // BigDecimal overflow → NumberFormatException
                Arguments.of(new BigInteger("9223372036854775808"), NumberFormatException.class),   // BigInteger overflow → NumberFormatException
                Arguments.of("9223372036854775808", NumberFormatException.class), // String exceeding Long.MAX_VALUE → NumberFormatException
                Arguments.of(new Object() {                                   // Object whose toString returns null → NullPointerException
                    @Override
                    public String toString() {
                        return null;
                    }
                }, NullPointerException.class),
                Arguments.of(new int[] {1, 2, 3}, IllegalArgumentException.class), // Unsupported array type → IllegalArgumentException
                Arguments.of(LocalDateTime.of(2022, 5, 20, 15, 30), IllegalArgumentException.class), // Unsupported LocalDateTime → IllegalArgumentException
                Arguments.of(UUID.randomUUID(), IllegalArgumentException.class) // Unsupported UUID → IllegalArgumentException
        );
    }

    /**
     * Verifies that a normal numeric conversion is correctly wrapped in an {@link AtomicLong}.
     */
    @Test
    void toAtomicLong_convertsNumber_correctAtomicLongReturned() {
        // GIVEN
        String source = "42";
        // The internal {@code toLong} implementation ultimately calls
        // {@code converter.convert(source, Long.class)} – we stub that call.
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(42L);
        // WHEN
        AtomicLong result = StringConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(42L, result.get(), "AtomicLong should contain the converted long value");
        // Verify that the converter was asked exactly once.
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Verifies that a {@link Number} instance is passed through unchanged.
     */
    @Test
    void toAtomicLong_withLongInstance_returnsSameValue() {
        // GIVEN
        Long source = 123L;
        when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(source);
        // WHEN
        AtomicLong result = StringConversions.toAtomicLong(source, mockConverter);
        // THEN
        assertEquals(123L, result.get());
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    /**
     * Ensures that a {@code null} source value results in an {@link AtomicLong}
     * with a value of {@code 0L}.  The real {@code toLong} implementation returns
     * {@code 0L} for {@code null} inputs, and this test documents that behaviour.
     */
    @Test
    void toAtomicLong_nullSource_returnsZeroAtomicLong() {
        // GIVEN
        when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(0L);
        // WHEN
        AtomicLong result = StringConversions.toAtomicLong(null, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.get());
        verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
    }

    /**
     * Propagates any runtime exception thrown by the {@link Converter}.
     */
    @Test
    void toAtomicLong_converterThrows_exceptionPropagated() {
        // GIVEN
        String source = "bad-number";
        when(mockConverter.convert(eq(source), eq(Long.class))).thenThrow(new IllegalArgumentException("cannot convert"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toAtomicLong(source, mockConverter));
        assertEquals("cannot convert", ex.getMessage());
        verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
    }

    @ParameterizedTest(name = "toAtomicLong_successfulConversions: from={0} → {1}")
    @MethodSource("provideSuccessfulConversions")
    void toAtomicLong_successfulConversions(Object from, Long expected) {
        // WHEN
        AtomicLong result = StringConversions.toAtomicLong(from, null);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expected.longValue(), result.get(),
                () -> "Expected AtomicLong value " + expected + " for input " + from);
    }

    @ParameterizedTest(name = "toAtomicLong_exceptionScenarios: from={0} throws {1}")
    @MethodSource("provideExceptionScenarios")
    void toAtomicLong_expectedExceptions(Object from, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException,
                () -> StringConversions.toAtomicLong(from, null),
                () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    @Test
    void toAtomicLong_customConverterSuppliesValue() {
        // GIVEN
        CustomType custom = new CustomType();
        when(mockConverter.convert(eq(custom), eq(Long.class))).thenReturn(777L);
        // WHEN
        AtomicLong result = StringConversions.toAtomicLong(custom, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(777L, result.get(), "Custom converter should provide the value 777");
        verify(mockConverter, times(1)).convert(eq(custom), eq(Long.class));
    }

    @Test
    void toAtomicLong_converterThrowsRuntimeException_propagates() {
        // GIVEN
        CustomType custom = new CustomType();
        when(mockConverter.convert(eq(custom), eq(Long.class))).thenThrow(new RuntimeException("boom"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> StringConversions.toAtomicLong(custom, mockConverter));
        assertEquals("boom", ex.getMessage());
        verify(mockConverter, times(1)).convert(eq(custom), eq(Long.class));
    }
}