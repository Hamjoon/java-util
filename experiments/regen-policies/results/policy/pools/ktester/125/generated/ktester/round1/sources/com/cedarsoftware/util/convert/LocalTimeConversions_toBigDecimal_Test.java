package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

class LocalTimeConversions_toBigDecimal_Test {

    /**
     * Converter instance – not used by the method but required by the signature.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter is not needed for the conversion logic; a mock is sufficient.
        converter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> validLocalTimeConversions() {
        return Stream.of(arguments("Typical time with nanosecond fraction; verifies correct conversion to seconds with 9‑decimal scale.", LocalTime.of(1, 2, 3, 123_456_789), "3723.123456789"), arguments("Midnight (00:00:00.000000000); ensures zero is represented with the required scale.", LocalTime.MIDNIGHT, "0.000000000"), arguments("Maximum LocalTime value; checks handling of the largest possible nanosecond count.", LocalTime.of(23, 59, 59, 999_999_999), "86399.999999999"));
    }

    private static Stream<Arguments> additionalValidLocalTimeConversions() {
        return Stream.of(arguments("Exactly one second, no nanoseconds – verifies that integer seconds are represented with nine‑decimal scale.", LocalTime.of(0, 0, 1, 0), "1.000000000"), arguments("Mid‑day time with zero nanoseconds – checks conversion of a typical hour/minute/second combination.", LocalTime.of(12, 34, 56, 0), "45296.000000000"), arguments("One nanosecond shy of the next day, but with zero nanos – ensures the maximum whole‑second value is handled correctly.", LocalTime.of(23, 59, 59, 0), "86399.000000000"));
    }

    /**
     * Verify that midnight (00:00) is converted to a zero BigDecimal.
     */
    @Test
    void toBigDecimal_midnight_isZero() {
        // given
        // 00:00:00.000000000
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(midnight, converter);
        // then
        assertEquals(BigDecimal.ZERO.setScale(9), result, "Midnight should be converted to 0.000000000");
    }

    /**
     * Verify conversion of a typical time with nanosecond precision.
     */
    @Test
    void toBigDecimal_typicalTime_correctScaleAndRounding() {
        // given
        // 12:34:56.789123456
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        // Expected value: nanoseconds of day divided by 1_000_000_000 with scale 9, HALF_UP.
        long nanos = time.toNanoOfDay();
        BigDecimal expected = new BigDecimal(nanos).divide(LocalTimeConversions.BILLION, 9, RoundingMode.HALF_UP);
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(time, converter);
        // then
        assertEquals(expected, result, "Conversion of 12:34:56.789123456 should match expected BigDecimal");
    }

    /**
     * Verify that passing {@code null} as the source throws a {@link NullPointerException}.
     * The method casts the argument to {@link LocalTime} without a null‑check.
     */
    @Test
    void toBigDecimal_nullSource_throwsNPE() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toBigDecimal(nullSource, converter), "Passing null should result in NullPointerException");
    }

    /**
     * Verify that the {@code converter} argument is ignored – the method works even when it is {@code null}.
     */
    @Test
    void toBigDecimal_nullConverter_works() {
        // given
        // 01:02:03.000000000
        LocalTime time = LocalTime.of(1, 2, 3, 0);
        long nanos = time.toNanoOfDay();
        BigDecimal expected = new BigDecimal(nanos).divide(LocalTimeConversions.BILLION, 9, RoundingMode.HALF_UP);
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(time, null);
        // then
        assertEquals(expected, result, "Converter argument should be ignored; conversion must still succeed");
    }

    /**
     * Valid LocalTime conversions – typical times with nanosecond fractions.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validLocalTimeConversions")
    void toBigDecimal_validLocalTimes(String description, LocalTime from, String expectedDecimal) {
        // given
        BigDecimal expected = new BigDecimal(expectedDecimal).setScale(9, RoundingMode.HALF_UP);
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Additional valid LocalTime conversions – whole‑second values and zero‑nanosecond cases.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalValidLocalTimeConversions")
    void toBigDecimal_additionalValidLocalTimes(String description, LocalTime from, String expectedDecimal) {
        // given
        BigDecimal expected = new BigDecimal(expectedDecimal).setScale(9, RoundingMode.HALF_UP);
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Passing an object of the wrong type (e.g., {@link String}) should trigger a {@link ClassCastException}
     * when the explicit cast to {@link LocalTime} fails.
     */
    @Test
    void toBigDecimal_typeMismatch_throwsClassCastException() {
        // given
        Object notATime = "12:34:56";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toBigDecimal(notATime, converter), "Passing a non‑LocalTime object should result in ClassCastException");
    }

    /**
     * The {@code converter} argument is not used by the implementation.
     * This test supplies a Mockito mock to prove that the method works
     * irrespective of the converter's state.
     */
    @Test
    void toBigDecimal_nonNullConverter_isIgnored() {
        // given
        // exactly one hour -> 3600 seconds
        LocalTime time = LocalTime.of(1, 0, 0, 0);
        // dummy mock, no behaviour needed
        Converter mockConverter = mock(Converter.class);
        BigDecimal expected = new BigDecimal("3600.000000000");
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(time, mockConverter);
        // then
        assertEquals(expected, result, "Converter argument should be ignored; conversion must still succeed");
        // Verify that no interaction with the mock occurred (optional, shows intent)
        verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that midnight (00:00) is converted to a zero BigDecimal.
     * This mirrors the original explicit test for documentation purposes.
     */
    @Test
    void toBigDecimal_midnight_isZero_explicit() {
        // given
        // 00:00:00.000000000
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(midnight, converter);
        // then
        assertEquals(BigDecimal.ZERO.setScale(9), result, "Midnight should be converted to 0.000000000");
    }

    /**
     * Verify conversion of a typical time with nanosecond precision.
     * This mirrors the original explicit test for documentation purposes.
     */
    @Test
    void toBigDecimal_typicalTime_correctScaleAndRounding_explicit() {
        // given
        // 12:34:56.789123456
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        long nanos = time.toNanoOfDay();
        BigDecimal expected = new BigDecimal(nanos).divide(LocalTimeConversions.BILLION, 9, RoundingMode.HALF_UP);
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(time, converter);
        // then
        assertEquals(expected, result, "Conversion of 12:34:56.789123456 should match expected BigDecimal");
    }

    /**
     * Verify that the {@code converter} argument is ignored – the method works even when it is {@code null}.
     * This mirrors the original explicit test for documentation purposes.
     */
    @Test
    void toBigDecimal_nullConverter_works_explicit() {
        // given
        // 01:02:03.000000000
        LocalTime time = LocalTime.of(1, 2, 3, 0);
        long nanos = time.toNanoOfDay();
        BigDecimal expected = new BigDecimal(nanos).divide(LocalTimeConversions.BILLION, 9, RoundingMode.HALF_UP);
        // when
        BigDecimal result = LocalTimeConversions.toBigDecimal(time, null);
        // then
        assertEquals(expected, result, "Converter argument should be ignored; conversion must still succeed");
    }
}
