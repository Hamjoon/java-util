package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.Instant;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getDate19_Test {

    /**
     * Parses the expected value from the JSON test data.
     * <p>
     * If the string contains a 'T' it is interpreted as an ISO‑8601 instant
     * (e.g. {@code 1970-01-01T00:00:00.001Z}).  Otherwise it is parsed as a plain
     * signed long representing the expected millisecond value.
     *
     * @param expected the expected value from the test case
     * @return the expected epoch‑millisecond value
     */
    private static long parseExpectedToMillis(String expected) {
        // ISO‑8601 format contains a 'T' separator
        if (expected.contains("T")) {
            Instant instant = Instant.parse(expected);
            return instant.toEpochMilli();
        }
        // Plain numeric string (may be negative)
        return Long.parseLong(expected);
    }

    /**
     * Supplies arguments for the primary "getDate19" group.
     */
    private static Stream<Arguments> primaryGroupProvider() {
        return Stream.of(// Zero input
        Arguments.of(0L, "1970-01-01T00:00:00Z", "Zero input should return the epoch date (1970‑01‑01T00:00:00Z)."), // Exactly one million -> 1 ms
        Arguments.of(1_000_000L, "1970-01-01T00:00:00.001Z", "Exactly one million yields 1 ms after epoch; verifies normal positive division."), // Non‑multiple, truncates toward zero
        Arguments.of(1_500_000L, "1970-01-01T00:00:00.001Z", "Non‑multiple of 1 000 000 is truncated toward zero, still 1 ms after epoch."), // Long.MAX_VALUE divided
        Arguments.of(Long.MAX_VALUE, "9223372036854", "Maximum long value divided by 1 000 000 results in 9 223 372 036 854 ms (~year 2262)."), // Negative one million -> -1 ms
        Arguments.of(-1_000_000L, "1969-12-31T23:59:59.999Z", "Negative one million yields -1 ms, i.e., one millisecond before the epoch."), // Negative non‑multiple, truncates toward zero
        Arguments.of(-1_500_000L, "1969-12-31T23:59:59.999Z", "Negative non‑multiple is truncated toward zero, still -1 ms (one millisecond before epoch)."), // Long.MIN_VALUE divided
        Arguments.of(Long.MIN_VALUE, "-9223372036854", "Minimum long value divided by 1 000 000 yields -9 223 372 036 854 ms, testing extreme negative handling."));
    }

    /**
     * Supplies arguments for the "getDate19_additional" group.
     */
    private static Stream<Arguments> additionalGroupProvider() {
        return Stream.of(// Positive < 1_000_000 -> epoch
        Arguments.of(500_000L, "1970-01-01T00:00:00Z", "Positive value smaller than one million yields zero milliseconds after integer division, resulting in the epoch date."), // Largest positive that still truncates to zero
        Arguments.of(999_999L, "1970-01-01T00:00:00Z", "Largest positive value that still truncates to zero milliseconds (just below one million)."), // Just over one million -> 1 ms
        Arguments.of(1_000_001L, "1970-01-01T00:00:00.001Z", "Just over one million yields exactly one millisecond after epoch, testing the lower bound of the next millisecond."), // Negative magnitude < 1_000_000 -> epoch
        Arguments.of(-500_000L, "1970-01-01T00:00:00Z", "Negative value whose absolute magnitude is less than one million truncates toward zero, producing the epoch date."), // Largest negative that still truncates to zero
        Arguments.of(-999_999L, "1970-01-01T00:00:00Z", "Largest negative value that still truncates to zero milliseconds."), // Just below -1_000_000 -> -1 ms
        Arguments.of(-1_000_001L, "1969-12-31T23:59:59.999Z", "Just below negative one million yields -1 millisecond, i.e., one millisecond before the epoch."), // Known timestamp (2021‑07‑01) expressed in micro‑seconds
        Arguments.of(1_625_097_600_000_000_000L, "2021-07-01T00:00:00Z", "Micro‑second representation of a known timestamp (2021‑07‑01) – after division it maps to the correct Date."), // Negative counterpart of the above
        Arguments.of(-1_625_097_600_000_000_000L, "-1625097600000", "Negative counterpart of the previous case; division yields a large negative millisecond value, expressed as its raw long string."), // Long.MAX_VALUE minus one million
        Arguments.of(9_223_372_036_854_775_807L - 1_000_000L, "9223372036853", "Long.MAX_VALUE minus one million changes the quotient by one, verifying correct handling of values near the upper long bound."), // Long.MIN_VALUE plus one million
        Arguments.of(-9_223_372_036_854_775_808L + 1_000_000L, "-9223372036853", "Long.MIN_VALUE plus one million changes the quotient by one, testing the lower long bound edge case."));
    }

    @Test
    void getDate19_returnsDateCorrespondingToMillisecondsDividedByOneMillion() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        // exact multiple, no remainder
        long uniqueId = epochMillis * 1_000_000L;
        // WHEN
        Date result = UniqueIdGenerator.getDate19(uniqueId);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(), "Date should represent the epoch milliseconds derived from uniqueId");
    }

    @Test
    void getDate19_ignoresRemainderWhenDividingByOneMillion() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        long remainder = 123_456L;
        // add a remainder that should be ignored
        long uniqueId = epochMillis * 1_000_000L + remainder;
        // WHEN
        Date result = UniqueIdGenerator.getDate19(uniqueId);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(), "Remainder part of uniqueId must not affect the calculated Date");
    }

    @Test
    void getDate19_handlesZeroAndNegativeValues() {
        // ZERO case
        assertEquals(0L, UniqueIdGenerator.getDate19(0L).getTime(), "Zero uniqueId should map to epoch start (0 ms)");
        // NEGATIVE case – the method simply divides, so negative milliseconds are allowed
        // -5 seconds in ms after division
        long negativeUniqueId = -5_000_000L;
        Date negativeDate = UniqueIdGenerator.getDate19(negativeUniqueId);
        assertEquals(-5_000L, negativeDate.getTime(), "Negative uniqueId should produce a Date before the epoch");
    }

    /**
     * Parameterised test covering the primary "getDate19" group.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("primaryGroupProvider")
    void getDate19_primaryGroup(long uniqueId, String expected, String description) {
        Date actual = UniqueIdGenerator.getDate19(uniqueId);
        assertNotNull(actual, "Resulting Date must not be null");
        long expectedMillis = parseExpectedToMillis(expected);
        assertEquals(expectedMillis, actual.getTime(), () -> "Failed case: " + description + " (uniqueId=" + uniqueId + ")");
    }

    /**
     * Parameterised test covering the "getDate19_additional" group.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalGroupProvider")
    void getDate19_additionalGroup(long uniqueId, String expected, String description) {
        Date actual = UniqueIdGenerator.getDate19(uniqueId);
        assertNotNull(actual, "Resulting Date must not be null");
        long expectedMillis = parseExpectedToMillis(expected);
        assertEquals(expectedMillis, actual.getTime(), () -> "Failed case: " + description + " (uniqueId=" + uniqueId + ")");
    }
}