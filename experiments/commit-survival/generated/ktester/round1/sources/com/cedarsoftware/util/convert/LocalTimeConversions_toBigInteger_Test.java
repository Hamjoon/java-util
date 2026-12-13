package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.LocalDate;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toBigInteger_Test {

    @Mock
    private Converter // Converter is not used by the method but required for signature
    mockConverter;

    /**
     * Provides valid {@code LocalTime} instances together with their expected nanosecond counts.
     */
    static Stream<Arguments> validLocalTimeProvider() {
        return Stream.of(// MIDNIGHT → 0 nanoseconds
        Arguments.of(BigInteger.ZERO, LocalTime.MIDNIGHT), // 12:34:56.789123456 → 45_296_789_123_456 nanoseconds
        Arguments.of(new BigInteger("45296789123456"), LocalTime.of(12, 34, 56, 789_123_456)), // MAX (23:59:59.999999999) → 86_399_999_999_999 nanoseconds
        Arguments.of(new BigInteger("86399999999999"), LocalTime.MAX));
    }

    /**
     * Provides inputs that should cause exceptions.
     */
    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Passing a LocalDate instead of a LocalTime
        Arguments.of(ClassCastException.class, LocalDate.now()), // Null input
        Arguments.of(NullPointerException.class, null));
    }

    @Test
    void toBigInteger_WithValidLocalTime_ReturnsCorrectBigInteger() {
        // GIVEN
        // 13:45:30.123456789
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        long expectedNanos = time.toNanoOfDay();
        BigInteger expected = BigInteger.valueOf(expectedNanos);
        // WHEN
        BigInteger result = LocalTimeConversions.toBigInteger(time, mockConverter);
        // THEN
        assertEquals(expected, result, "BigInteger conversion should match nanoseconds of the day");
    }

    @Test
    void toBigInteger_WithNullInput_ThrowsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toBigInteger(nullObj, mockConverter), "Calling toBigInteger with null should throw NullPointerException");
    }

    @Test
    void toBigInteger_WithInvalidType_ThrowsClassCastException() {
        // GIVEN
        Object notATime = "12:34:56";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toBigInteger(notATime, mockConverter), "Calling toBigInteger with a non‑LocalTime object should throw ClassCastException");
    }

    /**
     * Valid {@code LocalTime} conversions.
     *
     * @param expected the expected {@code BigInteger} result (nanoseconds of the day)
     * @param input    the {@code LocalTime} to be converted
     */
    @ParameterizedTest(name = "[{index}] {1} → {0}")
    @MethodSource("validLocalTimeProvider")
    void toBigInteger_WithValidLocalTime_ReturnsExpected(BigInteger expected, LocalTime input) {
        // WHEN
        BigInteger result = LocalTimeConversions.toBigInteger(input, mockConverter);
        // THEN
        assertEquals(expected, result, () -> "Conversion of " + input + " should yield " + expected);
    }

    /**
     * Invalid inputs – ensure the correct exception is thrown.
     *
     * @param expectedException the exception class we expect
     * @param input             the object passed to the method
     */
    @ParameterizedTest(name = "[{index}] {1} throws {0}")
    @MethodSource("invalidInputProvider")
    void toBigInteger_WithInvalidInput_ThrowsException(Class<? extends Throwable> expectedException, Object input) {
        // WHEN / THEN
        assertThrows(expectedException, () -> LocalTimeConversions.toBigInteger(input, mockConverter), () -> "Calling toBigInteger with " + input + " should throw " + expectedException.getSimpleName());
    }
}
