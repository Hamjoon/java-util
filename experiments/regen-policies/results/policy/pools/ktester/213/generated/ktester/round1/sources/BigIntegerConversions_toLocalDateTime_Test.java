package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toLocalDateTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class does not have a no‑arg constructor.
        // It requires a ConverterOptions instance; using a default instance gives
        // the standard behaviour expected by the tests.
//         converter = new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------
    private static Stream<Object> unsupportedSources() {
        return Stream.of(// String
        "2023-05-10T15:30:45", // Boolean
        Boolean.TRUE, // Integer
        Integer.valueOf(42), // Double
        Double.valueOf(3.1415), // UUID
        UUID.randomUUID(), // int array
        new int[] { 2023, 5, 10 }, // Enum
        java.time.Month.JANUARY);
    }

    /**
     * Verify that a {@link LocalDateTime} passed directly is returned unchanged
     * (aside from possible zone normalisation performed by {@code toZonedDateTime}).
     */
    @Test
    void toLocalDateTime_fromLocalDateTime() {
        // GIVEN
        // truncate nanos for stable comparison
        LocalDateTime now = LocalDateTime.now().withNano(0);
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(now, converter);
        // THEN
        assertEquals(now, result, "Converting a LocalDateTime should yield an equal LocalDateTime");
    }

    /**
     * Verify conversion from {@link java.util.Date} to {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_fromDate() {
        // GIVEN
        // A fixed instant for reproducibility
        Instant instant = Instant.parse("2023-03-15T10:20:30.123Z");
        Date date = Date.from(instant);
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = instant.atZone(zone).toLocalDateTime();
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(date, converter);
        // THEN
        assertEquals(expected, result, "Date should be converted to the correct LocalDateTime in the system default zone");
    }

    /**
     * Verify conversion from a {@link java.sql.Timestamp} to {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_fromTimestamp() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2022-12-01 08:15:30.456789");
        // Timestamp stores nanoseconds; the conversion should preserve them.
        LocalDateTime expected = ts.toLocalDateTime();
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(ts, converter);
        // THEN
        assertEquals(expected, result, "Timestamp should be converted to an identical LocalDateTime");
    }

    /**
     * Verify conversion from a {@link java.math.BigInteger} representing epoch seconds.
     * The {@code BigIntegerConversions} class treats a BigInteger as a number of
     * seconds since the epoch when converting to a date‑time type.
     */
    @Test
    void toLocalDateTime_fromBigIntegerEpochSeconds() {
        // GIVEN – epoch seconds for 2023‑05‑10T15:33:20Z
        BigInteger bigInt = BigInteger.valueOf(1_684_000_000L);
        // Force UTC to avoid dependence on the host zone
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 33, 20);
            // WHEN
            LocalDateTime result = BigIntegerConversions.toLocalDateTime(bigInt, converter);
            // THEN
            assertEquals(expected, result, "BigInteger interpreted as epoch seconds should be converted correctly");
        } finally {
            TimeZone.setDefault(original);
        }
    }

    /**
     * Verify that passing {@code null} returns {@code null} rather than throwing.
     * The conversion chain should short‑circuit for a null source.
     */
    @Test
    void toLocalDateTime_fromNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(source, converter);
        // THEN
        assertNull(result, "Converting a null source should yield null");
    }

    @Test
    void toLocalDateTime_fromZonedDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(zdt, converter);
        // THEN
        assertEquals(expected, result, "ZonedDateTime should be converted to its LocalDateTime part, discarding the zone");
    }

    @Test
    void toLocalDateTime_fromOffsetDateTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(2));
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(odt, converter);
        // THEN
        assertEquals(expected, result, "OffsetDateTime should be converted to the same local date‑time, ignoring the offset");
    }

    @Test
    void toLocalDateTime_fromDate_UtcZone() {
        // GIVEN – force UTC as the default zone for deterministic behaviour
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            Date date = Date.from(Instant.parse("2023-05-10T15:30:45Z"));
            LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
            // WHEN
            LocalDateTime result = BigIntegerConversions.toLocalDateTime(date, converter);
            // THEN
            assertEquals(expected, result, "Date should be interpreted as an instant in UTC and converted correctly");
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    void toLocalDateTime_fromInstant_UtcZone() {
        // GIVEN – ensure UTC default zone
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            Instant instant = Instant.parse("2023-05-10T15:30:45Z");
            LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
            // WHEN
            LocalDateTime result = BigIntegerConversions.toLocalDateTime(instant, converter);
            // THEN
            assertEquals(expected, result, "Instant should be converted to LocalDateTime using the default UTC zone");
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    void toLocalDateTime_fromLocalDate() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 10);
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 0, 0);
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(date, converter);
        // THEN
        assertEquals(expected, result, "LocalDate should be interpreted as start of day (midnight)");
    }

    @Test
    void toLocalDateTime_fromLocalTime() {
        // GIVEN
        LocalTime time = LocalTime.of(15, 30, 45);
        LocalDateTime expected = LocalDateTime.of(1970, 1, 1, 15, 30, 45);
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(time, converter);
        // THEN
        assertEquals(expected, result, "LocalTime should be combined with the epoch date (1970‑01‑01)");
    }

    @Test
    void toLocalDateTime_fromCalendar_NonUtcZone() {
        // GIVEN – Calendar in America/New_York (UTC‑4 at the given date)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.set(2023, Calendar.MAY, 10, 15, 30, 45);
        cal.set(Calendar.MILLISECOND, 0);
        // Force UTC as the default zone for the conversion result
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 19, 30, 45);
            // WHEN
            LocalDateTime result = BigIntegerConversions.toLocalDateTime(cal, converter);
            // THEN
            assertEquals(expected, result, "Calendar with America/New_York zone should be converted to the equivalent UTC LocalDateTime");
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    void toLocalDateTime_fromSqlDate_UtcZone() {
        // GIVEN – force UTC default zone
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            java.sql.Date sqlDate = java.sql.Date.valueOf("2023-05-10");
            LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 0, 0);
            // WHEN
            LocalDateTime result = BigIntegerConversions.toLocalDateTime(sqlDate, converter);
            // THEN
            assertEquals(expected, result, "java.sql.Date should be interpreted as midnight UTC of that date");
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    void toLocalDateTime_fromOffsetTime() {
        // GIVEN
        OffsetTime ot = OffsetTime.of(15, 30, 45, 0, ZoneOffset.ofHours(2));
        // Offset is removed, resulting in 13:30:45 UTC on the epoch date
        LocalDateTime expected = LocalDateTime.of(1970, 1, 1, 13, 30, 45);
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(ot, converter);
        // THEN
        assertEquals(expected, result, "OffsetTime should be interpreted on the epoch date with offset removed");
    }

    @Test
    void toLocalDateTime_nullSource_throwsNPE() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalDateTime(source, converter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toLocalDateTime_nullConverter_throwsNPE() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toLocalDateTime(ldt, nullConverter), "Passing a null Converter should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index} => source={0}")
    @MethodSource("unsupportedSources")
    void toLocalDateTime_unsupportedSource_throwsIAE(Object source) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toLocalDateTime(source, converter), "Unsupported source type should trigger IllegalArgumentException");
    }
}