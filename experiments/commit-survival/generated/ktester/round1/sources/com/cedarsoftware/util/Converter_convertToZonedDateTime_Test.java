package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.Date;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

class Converter_convertToZonedDateTime_Test {

    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(// Valid ISO‑8601 string with explicit zone – should succeed
        Arguments.of("Valid ISO‑8601 string with explicit zone", "2022-12-01T08:30:00+01:00[Europe/Paris]", null, ZonedDateTime.parse("2022-12-01T08:30:00+01:00[Europe/Paris]")), // Missing zone – should throw DateTimeParseException
        Arguments.of("String without zone information", "2022-12-01T08:30:00", DateTimeParseException.class, null), // Empty string – should throw DateTimeParseException
        Arguments.of("Empty string", "", DateTimeParseException.class, null), // Invalid month (13) – DateTimeParseException
        Arguments.of("Invalid month value", "2022-13-01T08:30:00+01:00[Europe/Paris]", DateTimeParseException.class, null), // Invalid offset (+25:00) – DateTimeParseException
        Arguments.of("Offset out of range", "2022-12-01T08:30:00+25:00[Europe/Paris]", DateTimeParseException.class, null), // Non‑existent zone ID – DateTimeException
        Arguments.of("Invalid zone ID", "2022-12-01T08:30:00+01:00[Invalid/Zone]", DateTimeException.class, null), // Completely non‑date string – DateTimeParseException
        Arguments.of("Non‑date text", "not-a-date", DateTimeParseException.class, null), // Date‑only string – DateTimeParseException
        Arguments.of("Date‑only string without time or zone", "2022-12-01", DateTimeParseException.class, null));
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        // LocalDate is intentionally omitted because the current Converter implementation
        // converts a LocalDate to a ZonedDateTime at the start of the day in the system default zone.
        // The test suite therefore only checks for truly unsupported types.
        return Stream.of(Arguments.of("Integer value is not supported", 123), Arguments.of("Generic Object instance is not supported", new Object()));
    }

    @Test
    void convertNullReturnsNull() {
        // given
        Object input = null;
        // when
        ZonedDateTime result = Converter.convertToZonedDateTime(input);
        // then
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertZonedDateTimeReturnsSameInstance() {
        // given
        ZonedDateTime now = ZonedDateTime.now();
        // when
        ZonedDateTime result = Converter.convertToZonedDateTime(now);
        // then
        assertSame(now, result, "When the source is already a ZonedDateTime the same instance should be returned");
    }

    @Test
    void convertLocalDateTimeUsesSystemDefaultZone() {
        // given
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45);
        ZoneId systemZone = ZoneId.systemDefault();
        // when
        ZonedDateTime result = Converter.convertToZonedDateTime(ldt);
        // then
        assertNotNull(result);
        assertEquals(ldt, result.toLocalDateTime(), "LocalDateTime fields should be preserved");
        assertEquals(systemZone, result.getZone(), "Zone should be the system default zone");
    }

    @Test
    void convertDateToZonedDateTime() {
        // given
        // Use a fixed instant for reproducibility: 2022-01-01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Date date = new Date(epochMilli);
        ZoneId systemZone = ZoneId.systemDefault();
        Instant instant = Instant.ofEpochMilli(epochMilli);
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, systemZone);
        // when
        ZonedDateTime result = Converter.convertToZonedDateTime(date);
        // then
        assertNotNull(result);
        assertEquals(expected.toInstant(), result.toInstant(), "Instant should match the original Date");
        assertEquals(systemZone, result.getZone(), "Zone should be the system default zone");
    }

    @Test
    void convertTimestampToZonedDateTime() {
        // given
        // 2022-01-01T00:00:00Z
        long epochMilli = 1_640_995_200_000L;
        Timestamp ts = new Timestamp(epochMilli);
        ZoneId systemZone = ZoneId.systemDefault();
        Instant instant = ts.toInstant();
        ZonedDateTime expected = ZonedDateTime.ofInstant(instant, systemZone);
        // when
        ZonedDateTime result = Converter.convertToZonedDateTime(ts);
        // then
        assertNotNull(result);
        assertEquals(expected.toInstant(), result.toInstant(), "Instant should match the original Timestamp");
        assertEquals(systemZone, result.getZone(), "Zone should be the system default zone");
    }

    @Test
    void convertIsoStringToZonedDateTime() {
        // given
        String isoString = "2023-07-21T14:35:20+02:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);
        // when
        ZonedDateTime result = Converter.convertToZonedDateTime(isoString);
        // then
        assertNotNull(result);
        assertEquals(expected, result, "Parsed ISO‑8601 string should produce the expected ZonedDateTime");
    }

    /**
     * Unsupported source types – should raise IllegalArgumentException **
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypesProvider")
    void convertUnsupportedTypes(String description, Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToZonedDateTime(input), () -> description);
    }
}
