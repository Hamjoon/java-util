package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateUtilities_parseDate_Test {

    /**
     * Keep the original default time‑zone so we can restore it after the suite runs.
     */
    private static TimeZone originalDefaultZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Use a deterministic zone for all tests (UTC) and remember the original one.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the JVM’s original default zone.
        TimeZone.setDefault(originalDefaultZone);
    }

    /**
     * Provides a stream of successful parsing scenarios.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the raw input string</li>
     *   <li>the expected instant expressed in ISO‑8601 (always in UTC)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulParseCases() {
        return Stream.of(// ISO‑8601 with explicit Z (UTC)
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45Z", "2023-03-15T12:30:45Z"), // ISO‑8601 without offset – system default zone is UTC (set in @BeforeAll)
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45", "2023-03-15T12:30:45Z"), // Positive zone offset (+02:00) → subtract 2 h to get UTC
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45+02:00", "2023-03-15T10:30:45Z"), // Negative zone offset (‑05:00) → add 5 h to get UTC
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45-05:00", "2023-03-15T17:30:45Z"), // Leap day (valid)
        org.junit.jupiter.params.provider.Arguments.of("2020-02-29T00:00:00Z", "2020-02-29T00:00:00Z"), // Unix epoch start
        org.junit.jupiter.params.provider.Arguments.of("1970-01-01T00:00:00Z", "1970-01-01T00:00:00Z"), // Maximum supported year
        org.junit.jupiter.params.provider.Arguments.of("9999-12-31T23:59:59Z", "9999-12-31T23:59:59Z"), // Leading / trailing whitespace (should be trimmed)
        org.junit.jupiter.params.provider.Arguments.of(" 2023-03-15T12:30:45Z ", "2023-03-15T12:30:45Z"), // Date only (no time) → midnight UTC
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15", "2023-03-15T00:00:00Z"), // Time without seconds → seconds default to 00
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30Z", "2023-03-15T12:30:00Z"), // Millisecond precision
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45.123Z", "2023-03-15T12:30:45.123Z"), // DST spring‑forward (offset‑aware, still parsable)
        org.junit.jupiter.params.provider.Arguments.of("2023-03-12T02:30:00-05:00", "2023-03-12T07:30:00Z"), // DST fall‑back (offset distinguishes the first occurrence)
        org.junit.jupiter.params.provider.Arguments.of("2023-11-05T01:30:00-04:00", "2023-11-05T05:30:00Z"), // US style date with slashes
        org.junit.jupiter.params.provider.Arguments.of("12/31/2023", "2023-12-31T00:00:00Z"), // Verbose English date
        org.junit.jupiter.params.provider.Arguments.of("January 6th, 2024", "2024-01-06T00:00:00Z"), // Unix‑style date with zone abbreviation
        org.junit.jupiter.params.provider.Arguments.of("Sat Jan 6 11:06:10 EST 2024", "2024-01-06T16:06:10Z"), // Epoch expressed as "0"
        org.junit.jupiter.params.provider.Arguments.of("0", "1970-01-01T00:00:00Z"), // Epoch milliseconds string
        org.junit.jupiter.params.provider.Arguments.of("1625097600000", "2021-07-01T00:00:00Z"));
    }

    /**
     * Provides a stream of inputs that must result in an exception.
     *
     * The second argument is the expected exception class.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> failureParseCases() {
        return Stream.of(// Invalid leap day (non‑leap year)
        org.junit.jupiter.params.provider.Arguments.of("2019-02-29T00:00:00Z", DateTimeParseException.class), // Invalid month (13)
        org.junit.jupiter.params.provider.Arguments.of("2023-13-01T00:00:00Z", DateTimeParseException.class), // Invalid day (April 31)
        org.junit.jupiter.params.provider.Arguments.of("2023-04-31T12:00:00Z", DateTimeParseException.class), // Invalid zone offset hour (+25)
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45+25:00", DateTimeParseException.class), // Invalid zone offset minute (+02:60)
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45+02:60", DateTimeParseException.class), // Year out of supported range (10000)
        org.junit.jupiter.params.provider.Arguments.of("10000-01-01T00:00:00Z", DateTimeParseException.class), // Extra characters after a valid ISO‑8601 date
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45Zextra", IllegalArgumentException.class), // Malformed fractional seconds (more than three digits)
        org.junit.jupiter.params.provider.Arguments.of("2023-03-15T12:30:45.1234Z", DateTimeParseException.class), // Completely non‑ISO format
        org.junit.jupiter.params.provider.Arguments.of("15/03/2023 12:30", DateTimeParseException.class));
    }

    @Test
    void parseDate_nullInput_returnsNull() {
        assertNull(DateUtilities.parseDate(null), "parseDate(null) should return null");
    }

    @Test
    void parseDate_emptyString_returnsNull() {
        assertNull(DateUtilities.parseDate("   "), "parseDate(empty string) should return null");
    }

    @Test
    void parseDate_simpleIsoDate_returnsMidnightUtc() {
        // Given
        String input = "2023-12-31";
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        Instant expectedInstant = Instant.parse("2023-12-31T00:00:00Z");
        assertEquals(Date.from(expectedInstant), result, "Date should represent 2023‑12‑31 00:00:00 UTC when default zone is UTC");
    }

    @Test
    void parseDate_isoDateWithTimeAndOffset_returnsCorrectInstant() {
        // Given
        String input = "2023-12-31T15:30:45+02:00";
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        // offset +02:00 => UTC minus 2h
        Instant expectedInstant = Instant.parse("2023-12-31T13:30:45Z");
        assertEquals(Date.from(expectedInstant), result, "Date should be converted to the correct UTC instant respecting the offset");
    }

    @Test
    void parseDate_epochZeroString_returnsEpochStart() {
        // Given
        String input = "0";
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        Instant expectedInstant = Instant.ofEpochMilli(0L);
        assertEquals(Date.from(expectedInstant), result, "String \"0\" should be interpreted as the Unix epoch start");
    }

    @Test
    void parseDate_epochMillisString_returnsCorrespondingInstant() {
        // Given
        // 1625097600000 ms = 2021-07-01T00:00:00Z
        String input = "1625097600000";
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        Instant expectedInstant = Instant.ofEpochMilli(1625097600000L);
        assertEquals(Date.from(expectedInstant), result, "Numeric millisecond string should be parsed as epoch milliseconds");
    }

    @Test
    void parseDate_usStyleDateWithSlashes_returnsMidnightUtc() {
        // Given
        String input = "12/31/2023";
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        Instant expectedInstant = Instant.parse("2023-12-31T00:00:00Z");
        assertEquals(Date.from(expectedInstant), result, "US style date with slashes should be parsed correctly");
    }

    @Test
    void parseDate_verboseEnglishDate_returnsMidnightUtc() {
        // Given
        String input = "January 6th, 2024";
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        Instant expectedInstant = Instant.parse("2024-01-06T00:00:00Z");
        assertEquals(Date.from(expectedInstant), result, "Verbose English date should be parsed to midnight UTC");
    }

    @Test
    void parseDate_unixStyleWithZone_returnsCorrectInstant() {
        // Given
        // Example: "Sat Jan 6 11:06:10 EST 2024"
        // EST = UTC‑05:00
        String input = "Sat Jan 6 11:06:10 EST 2024";
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        // 11:06:10 EST => 16:06:10 UTC
        Instant expectedInstant = Instant.parse("2024-01-06T16:06:10Z");
        assertEquals(Date.from(expectedInstant), result, "Unix‑style date with timezone abbreviation should be parsed correctly");
    }

    @Test
    void parseDate_whitespaceOnly_returnsNull() {
        assertNull(DateUtilities.parseDate("   "), "parseDate(\"   \") should return null");
    }

    /**
     * Tests that valid date strings are parsed into the expected {@link Instant}.
     *
     * The expected value is expressed as an ISO‑8601 string and converted to
     * an {@link Instant} for comparison.
     */
    @ParameterizedTest(name = "[{index}] parseDate(\"{0}\") → {1}")
    @MethodSource("successfulParseCases")
    void parseDate_successful(String input, String expectedIso) {
        // When
        Date result = DateUtilities.parseDate(input);
        // Then
        Instant expected = Instant.parse(expectedIso);
        assertEquals(Date.from(expected), result, () -> "Parsing \"" + input + "\" should yield " + expectedIso);
    }

    /**
     * Tests that malformed or out‑of‑range inputs cause a {@link DateTimeParseException}
     * (or {@link IllegalArgumentException} for excess characters). The exact exception
     * type is asserted via {@code expectedException}.
     */
    @ParameterizedTest(name = "[{index}] parseDate(\"{0}\") throws {1}")
    @MethodSource("failureParseCases")
    void parseDate_failure(String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateUtilities.parseDate(input), () -> "Parsing \"" + input + "\" should throw " + expectedException.getSimpleName());
    }
}
