package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.Instant;
import java.util.stream.Stream;

class UniqueIdGenerator_getDate_Test {

    /* --------------------------------------------------------------------- *
     *  Helper to convert the ISO‑8601 expected string into a java.util.Date *
     * --------------------------------------------------------------------- */
    private static Date isoToDate(String iso) {
        // Instant can handle years far before 1970 (negative epoch).
        return Date.from(Instant.parse(iso));
    }

    private static Stream<Arguments> provideZeroAndPositive() {
        return Stream.of(// 0 → epoch
        Arguments.of(0L, isoToDate("1970-01-01T00:00:00.000Z"), "When uniqueId is 0 the division yields 0, so getDate should return the epoch start date."), // 123456789 → 1234 ms after epoch
        Arguments.of(123_456_789L, isoToDate("1970-01-01T00:00:01.234Z"), "A typical positive value; 123456789 / 100000 = 1234, therefore the returned Date represents 1234 ms after the epoch."), // Long.MAX_VALUE → far‑future date (computed correctly)
        Arguments.of(Long.MAX_VALUE, expectedFromUniqueId(Long.MAX_VALUE), "Maximum long value; division yields 92233720368547 ms which corresponds to a far‑future date."));
    }

    private static Stream<Arguments> provideNegativeValues() {
        return Stream.of(// -500000 → -5 ms (5 ms before epoch)
        Arguments.of(-500_000L, isoToDate("1969-12-31T23:59:59.995Z"), "Negative uniqueId; -500000 / 100000 = -5, so the returned Date is 5 ms before the epoch."), // -1 → division truncates to 0 → epoch
        Arguments.of(-1L, isoToDate("1970-01-01T00:00:00.000Z"), "Edge case with the smallest negative number that still yields a non‑zero division result; -1 / 100000 = 0 (integer division), thus the method returns the epoch."));
    }

    private static Stream<Arguments> provideExactMultiples() {
        return Stream.of(Arguments.of(100_000L, isoToDate("1970-01-01T00:00:00.001Z"), "Exact multiple of the divisor; 100000 / 100000 = 1 → 1 ms after the epoch."), Arguments.of(200_000L, isoToDate("1970-01-01T00:00:00.002Z"), "Second multiple; 200000 / 100000 = 2 → 2 ms after the epoch."), Arguments.of(-100_000L, isoToDate("1969-12-31T23:59:59.999Z"), "Negative exact multiple; -100000 / 100000 = -1 → 1 ms before the epoch."), Arguments.of(-200_000L, isoToDate("1969-12-31T23:59:59.998Z"), "Negative second multiple; -200000 / 100000 = -2 → 2 ms before the epoch."));
    }

    private static Stream<Arguments> provideJustBelowAndAboveMultiples() {
        return Stream.of(// just below 100 000 → 0 ms (epoch)
        Arguments.of(99_999L, isoToDate("1970-01-01T00:00:00.000Z"), "Just below 100 000; integer division truncates to 0 → epoch."), // just above 100 000 → 1 ms
        Arguments.of(100_001L, isoToDate("1970-01-01T00:00:00.001Z"), "Just above 100 000; 100001 / 100000 = 1 → 1 ms after the epoch."), // just above negative multiple → 0 ms (epoch)
        Arguments.of(-99_999L, isoToDate("1970-01-01T00:00:00.000Z"), "Just above negative multiple; -99999 / 100000 = 0 → epoch (division truncates toward zero)."), // just below negative multiple → -1 ms
        Arguments.of(-100_001L, isoToDate("1969-12-31T23:59:59.999Z"), "Just below negative multiple; -100001 / 100000 = -1 → 1 ms before the epoch."));
    }

    private static Stream<Arguments> provideExtremeNegative() {
        return Stream.of(Arguments.of(Long.MIN_VALUE, expectedFromUniqueId(Long.MIN_VALUE), "Minimum long value; division yields a large negative millisecond count, which corresponds to a date far before the epoch."));
    }

    private static Stream<Arguments> provideExtremePositiveJustBelowMax() {
        return Stream.of(Arguments.of(Long.MAX_VALUE - 1, expectedFromUniqueId(Long.MAX_VALUE - 1), "One less than Long.MAX_VALUE; division yields the same millisecond count as Long.MAX_VALUE because the remainder is discarded."));
    }

    /**
     * Helper that reproduces the conversion performed by {@code UniqueIdGenerator.getDate}.
     */
    private static Date expectedFromUniqueId(long uniqueId) {
        // integer division, truncates toward zero
        long millis = uniqueId / 100_000L;
        return new Date(millis);
    }

    @Test
    void getDate_returnsCorrectDate_forTypicalPositiveId() {
        // Given: a typical positive uniqueId (e.g., timestamp 2023‑03‑01 12:00:00.123 UTC)
        long millis = 1_681_444_800_123L;
        // embed some low‑order bits
        long uniqueId = millis * 100_000L + 42L;
        // When
        Date result = UniqueIdGenerator.getDate(uniqueId);
        // Then
        Date expected = new Date(millis);
        assertEquals(expected, result, "Date derived from uniqueId should match the original timestamp");
    }

    @Test
    void getDate_returnsCorrectDate_whenUniqueIdIsExactlyDivisible() {
        // Given: a uniqueId that is an exact multiple of 100 000
        long millis = 1_600_000_000_000L;
        long uniqueId = millis * 100_000L;
        // When
        Date result = UniqueIdGenerator.getDate(uniqueId);
        // Then
        Date expected = new Date(millis);
        assertEquals(expected, result, "Date should be calculated correctly when low‑order bits are zero");
    }

    @Test
    void getDate_handlesZeroUniqueId() {
        long uniqueId = 0L;
        Date result = UniqueIdGenerator.getDate(uniqueId);
        Date expected = new Date(0L);
        assertEquals(expected, result, "Zero uniqueId should map to epoch start (1970‑01‑01T00:00:00Z)");
    }

    @Test
    void getDate_returnsCorrectDate_forNegativeUniqueId() {
        // exactly one day before epoch
        long millis = -86_400_000L;
        long uniqueId = millis * 100_000L - 7L;
        Date result = UniqueIdGenerator.getDate(uniqueId);
        Date expected = new Date(millis);
        assertEquals(expected, result, "Negative uniqueId should produce a Date before the epoch");
    }

    @Test
    void getDate_handlesNearLongMaxValue() {
        // largest multiple of 100_000 that fits in a long
        long maxDivisible = Long.MAX_VALUE / 100_000L * 100_000L;
        long uniqueId = maxDivisible;
        Date result = UniqueIdGenerator.getDate(uniqueId);
        long expectedMillis = maxDivisible / 100_000L;
        Date expected = new Date(expectedMillis);
        assertEquals(expected, result, "Date calculation should work for values near Long.MAX_VALUE");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideZeroAndPositive")
    void getDate_zeroAndPositive(long uniqueId, Date expected, String description) {
        Date actual = UniqueIdGenerator.getDate(uniqueId);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideNegativeValues")
    void getDate_negativeValues(long uniqueId, Date expected, String description) {
        Date actual = UniqueIdGenerator.getDate(uniqueId);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExactMultiples")
    void getDate_exactMultiples(long uniqueId, Date expected, String description) {
        Date actual = UniqueIdGenerator.getDate(uniqueId);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideJustBelowAndAboveMultiples")
    void getDate_justBelowAndAboveMultiples(long uniqueId, Date expected, String description) {
        Date actual = UniqueIdGenerator.getDate(uniqueId);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExtremeNegative")
    void getDate_extremeNegative(long uniqueId, Date expected, String description) {
        Date actual = UniqueIdGenerator.getDate(uniqueId);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExtremePositiveJustBelowMax")
    void getDate_extremePositiveJustBelowMax(long uniqueId, Date expected, String description) {
        Date actual = UniqueIdGenerator.getDate(uniqueId);
        assertEquals(expected, actual, description);
    }
}
