package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Method;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateUtilities_parseDate_Test {

    /* -------------------------------------------------------------
     *  Lifecycle methods – currently no shared state is required.
     *  They are kept for future extensions and to satisfy the
     *  requested template.
     * ------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // Populate the abbreviation map for the EST test case.
        // The map is a mutable HashMap, so we can safely add entries.
        DateUtilities.ABBREVIATION_TO_TIMEZONE.put("EST", "-05:00");
    }

    /**
     * Successful parsing cases – expected value is an ISO‑8601 instant string.
     */
    private static Stream<Arguments> successfulParseProvider() {
        return Stream.of(// ISO8601 UTC (Zulu) format
        Arguments.of("2023-03-15T12:30:45Z", "2023-03-15T12:30:45Z"), // ISO8601 with positive offset
        Arguments.of("2023-03-15T12:30:45+02:00", "2023-03-15T10:30:45Z"), // Date only (system default zone is UTC in CI)
        Arguments.of("2023-03-15", "2023-03-15T00:00:00Z"), // Timezone abbreviation handling (EST -> -05:00)
        Arguments.of("2023-03-15T12:30:45 EST", "2023-03-15T17:30:45Z"), // Leap year date
        Arguments.of("2020-02-29T23:59:59Z", "2020-02-29T23:59:59Z"), // Epoch start
        Arguments.of("1970-01-01T00:00:00Z", "1970-01-01T00:00:00Z"), // Millisecond precision
        Arguments.of("2023-03-15T12:30:45.123Z", "2023-03-15T12:30:45.123Z"));
    }

    /**
     * Cases that must throw a specific exception.
     */
    private static Stream<Arguments> exceptionParseProvider() {
        return Stream.of(// Invalid format
        Arguments.of("2023/03/15", DateTimeParseException.class), // Unsupported timezone abbreviation
        Arguments.of("2023-03-15T12:30:45 XYZ", IllegalArgumentException.class), // Offset hour out of range
        Arguments.of("2023-03-15T12:30:45+25:00", DateTimeException.class), // Offset minute out of range
        Arguments.of("2023-03-15T12:30:45+02:61", DateTimeException.class), // Time‑only string
        Arguments.of("12:30:45", DateTimeParseException.class), // Extra characters after valid ISO‑8601 (ensureDateTimeAlone = true)
        Arguments.of("2023-03-15T12:30:45Z extra", IllegalArgumentException.class), // Negative year value
        Arguments.of("-0005-01-01T00:00:00Z", DateTimeException.class));
    }

    @Test
    void parseDate_nullOrEmpty_returnsNull() {
        assertNull(DateUtilities.parseDate(null), "null input should return null");
        assertNull(DateUtilities.parseDate(""), "empty string should return null");
        assertNull(DateUtilities.parseDate("   "), "blank string should return null");
    }

    @Test
    void parseDate_isoDateOnly_returnsMidnightInSystemDefaultZone() {
        // Input without time – the method should treat it as midnight
        // in the system default zone.
        String isoDate = "2024-03-15";
        Date result = DateUtilities.parseDate(isoDate);
        assertNotNull(result, "Resulting date must not be null");
        // Convert back to a ZonedDateTime using the same default zone
        ZoneId defaultZone = ZoneId.systemDefault();
        ZonedDateTime zdt = result.toInstant().atZone(defaultZone);
        assertEquals(2024, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
    }

    @Test
    void parseDate_isoDateTimeWithZSuffix_returnsCorrectInstant() {
        // ISO‑8601 with explicit UTC (“Z”) – the instant must match exactly.
        String isoDateTime = "2024-03-15T12:34:56Z";
        Date date = DateUtilities.parseDate(isoDateTime);
        assertNotNull(date);
        Instant expected = Instant.parse("2024-03-15T12:34:56Z");
        assertEquals(expected, date.toInstant());
    }

    @Test
    void parseDate_isoDateTimeWithOffset_returnsAdjustedInstant() {
        // Same moment expressed with a +02:00 offset.
        String withOffset = "2024-03-15T14:34:56+02:00";
        Date date = DateUtilities.parseDate(withOffset);
        assertNotNull(date);
        // The underlying instant should be identical to the UTC version.
        Instant expected = Instant.parse("2024-03-15T12:34:56Z");
        assertEquals(expected, date.toInstant());
    }

    @Test
    void parseDate_unixEpochMillisString_returnsCorrectDate() {
        // Unix epoch milliseconds string – should be interpreted as an instant.
        // 2022-01-01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        String millisString = Long.toString(epochMillis);
        Date date = DateUtilities.parseDate(millisString);
        assertNotNull(date);
        assertEquals(Instant.ofEpochMilli(epochMillis), date.toInstant());
    }

    @Test
    void parseDate_explicitZoneId_keepsProvidedZoneWhenUsingOverload() {
        // The overload that returns ZonedDateTime must preserve an explicit zone.
        String input = "2024-02-05T22:31:17.409[Asia/Tokyo]";
        ZonedDateTime zdt = DateUtilities.parseDate(input, ZoneId.of("UTC"), true);
        assertNotNull(zdt);
        assertEquals(ZoneId.of("Asia/Tokyo"), zdt.getZone());
        assertEquals(22, zdt.getHour());
        assertEquals(31, zdt.getMinute());
        assertEquals(17, zdt.getSecond());
        assertEquals(ZoneOffset.ofHours(9), zdt.getOffset());
        // Verify the instant corresponds to UTC 13:31:17.409 on the same day.
        Instant expectedInstant = Instant.parse("2024-02-05T13:31:17.409Z");
        assertEquals(expectedInstant, zdt.toInstant());
    }

    @ParameterizedTest(name = "[{index}] parseDate(\"{0}\") → {1}")
    @MethodSource("successfulParseProvider")
    void parseDate_successfulCases(String input, String expectedInstantIso) {
        Date result = DateUtilities.parseDate(input);
        assertNotNull(result, "Result should not be null for input: " + input);
        Instant expected = Instant.parse(expectedInstantIso);
        assertEquals(expected, result.toInstant(), () -> "Parsed instant does not match expected for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] parseDate(\"{0}\") throws {1}")
    @MethodSource("exceptionParseProvider")
    void parseDate_exceptionCases(String input, Class<? extends Throwable> expectedException) {
        // The public parseDate(String) method forwards to the overload with
        // ensureDateTimeAlone = true, therefore any excess content results in
        // IllegalArgumentException as documented.
        assertThrows(expectedException, () -> DateUtilities.parseDate(input), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
    }

    /* -------------------------------------------------------------
     *  Additional sanity check – ensure the abbreviation map is used.
     * ------------------------------------------------------------- */
    @Test
    void parseDate_abbreviationMap_isConsulted() {
        // The map already contains EST -> -05:00 (added in @BeforeAll).
        String input = "2023-03-15T12:30:45 EST";
        Date date = DateUtilities.parseDate(input);
        assertNotNull(date);
        Instant expected = Instant.parse("2023-03-15T17:30:45Z");
        assertEquals(expected, date.toInstant(), "Abbreviation EST should be resolved to -05:00 offset");
    }
}
