package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

class BigDecimalConversions_toLocalDateTime_Test {

    /**
     * Converter used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // Using a default‑constructed options object provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    static Stream<Arguments> validConversionProvider() {
        ZoneId zone = ZoneId.systemDefault();
        return Stream.of(// java.util.Date (epoch millis)
        Arguments.of("Convert a java.util.Date (epoch millis) to LocalDateTime", new Date(1672570496789L), LocalDateTime.ofInstant(Instant.ofEpochMilli(1672570496789L), zone)), // LocalDateTime (no‑op)
        Arguments.of("When the source object is already a LocalDateTime, the conversion should be a no‑op", LocalDateTime.of(2022, 12, 31, 23, 59, 59, 123_000_000), LocalDateTime.of(2022, 12, 31, 23, 59, 59, 123_000_000)), // ZonedDateTime
        Arguments.of("ZonedDateTime is converted by discarding its zone", ZonedDateTime.of(2023, 3, 15, 8, 0, 0, 0, ZoneId.of("America/New_York")), LocalDateTime.of(2023, 3, 15, 8, 0, 0, 0)), // OffsetDateTime
        Arguments.of("OffsetDateTime should be converted to its local date‑time part", OffsetDateTime.of(2021, 5, 10, 14, 30, 15, 0, ZoneOffset.ofHours(-5)), LocalDateTime.of(2021, 5, 10, 14, 30, 15, 0)), // java.sql.Timestamp
        Arguments.of("SQL Timestamp is treated like a java.util.Date; nanosecond fraction is kept", Timestamp.valueOf("2020-06-01 09:15:30.555"), LocalDateTime.of(2020, 6, 1, 9, 15, 30, 555_000_000)), // Long epoch millis
        Arguments.of("Long representing epoch milliseconds should be interpreted as an instant", Long.valueOf(1672570496789L), LocalDateTime.ofInstant(Instant.ofEpochMilli(1672570496789L), zone)), // BigDecimal seconds with nanosecond fraction
        Arguments.of("BigDecimal containing seconds with fractional nanoseconds is converted", new BigDecimal("1625097600.123456789"), LocalDateTime.ofInstant(Instant.ofEpochSecond(1625097600L, 123_456_789L), zone)));
    }

    static Stream<Arguments> calendarInstantProvider() {
        ZoneId zone = ZoneId.systemDefault();
        // Calendar set to UTC with given epoch millis
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(1672570496789L);
        return Stream.of(Arguments.of("Calendar (UTC) should be converted to the same LocalDateTime as the underlying epoch milliseconds", utcCal, LocalDateTime.ofInstant(Instant.ofEpochMilli(1672570496789L), zone)), Arguments.of("Instant representing the Unix epoch should map to 1970‑01‑01T00:00:00", Instant.ofEpochSecond(0L), LocalDateTime.ofInstant(Instant.ofEpochSecond(0L), zone)), Arguments.of("Negative epoch seconds with nanosecond adjustment should be correctly converted", Instant.ofEpochSecond(-1L, 500_000_000L), LocalDateTime.ofInstant(Instant.ofEpochSecond(-1L, 500_000_000L), zone)));
    }

    static Stream<Arguments> sqlDateLocalDateProvider() {
        return Stream.of(Arguments.of("java.sql.Date should produce a LocalDateTime at midnight", java.sql.Date.valueOf("2022-04-01"), LocalDateTime.of(2022, 4, 1, 0, 0, 0, 0)), Arguments.of("LocalDate should be interpreted as start of the day", LocalDate.of(2025, 5, 10), LocalDateTime.of(2025, 5, 10, 0, 0, 0, 0)));
    }

    static Stream<Arguments> numericProvider() {
        ZoneId zone = ZoneId.systemDefault();
        // BigInteger representing whole seconds since epoch
        BigInteger bi = new BigInteger("1672570496");
        Instant biInstant = Instant.ofEpochSecond(bi.longValue());
        // Long.MAX_VALUE interpreted as epoch milliseconds
        long maxMillis = Long.MAX_VALUE;
        Instant maxInstant = Instant.ofEpochMilli(maxMillis);
        LocalDateTime maxLdt = LocalDateTime.ofInstant(maxInstant, zone);
        return Stream.of(Arguments.of("BigInteger representing whole seconds since epoch should be converted", bi, LocalDateTime.ofInstant(biInstant, zone)), Arguments.of("Maximum long value interpreted as epoch milliseconds should produce a far‑future LocalDateTime", Long.valueOf(Long.MAX_VALUE), maxLdt));
    }

    @Test
    void toLocalDateTime_fromLocalDateTime_returnsSameValue() {
        // GIVEN
        LocalDateTime source = LocalDateTime.of(2023, Month.MAY, 10, 12, 34, 56, 123_000_000);
        // WHEN
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(source, converter);
        // THEN
        assertEquals(source, result, "Conversion from LocalDateTime should return the same value");
    }

    @Test
    void toLocalDateTime_fromDate_returnsEquivalentLocalDateTime() {
        // GIVEN
        Instant instant = Instant.parse("2023-05-10T12:34:56Z");
        java.util.Date source = java.util.Date.from(instant);
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        // WHEN
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(source, converter);
        // THEN
        assertEquals(expected, result, "Conversion from Date should produce the correct LocalDateTime");
    }

    @Test
    void toLocalDateTime_fromBigDecimalEpochSeconds_returnsCorrectLocalDateTime() {
        // GIVEN
        // Epoch seconds with fractional nanoseconds: 1683718496.123 (2023‑05‑10T12:34:56.123Z)
        BigDecimal source = new BigDecimal("1683718496.123");
        Instant instant = Instant.ofEpochSecond(1683718496L, 123_000_000L);
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, zone);
        // WHEN
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(source, converter);
        // THEN
        assertEquals(expected, result, "Conversion from BigDecimal epoch seconds should be accurate");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void validConversions(String description, Object from, LocalDateTime expected) {
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("calendarInstantProvider")
    void calendarAndInstantConversions(String description, Object from, LocalDateTime expected) {
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sqlDateLocalDateProvider")
    void sqlDateAndLocalDateConversions(String description, Object from, LocalDateTime expected) {
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericProvider")
    void numericConversions(String description, Object from, LocalDateTime expected) {
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(from, converter);
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void stringConversion_parsesIso8601() {
        // GIVEN
        String source = "2023-08-15T12:34:56";
        LocalDateTime expected = LocalDateTime.parse(source);
        // WHEN
        LocalDateTime result = BigDecimalConversions.toLocalDateTime(source, converter);
        // THEN
        assertEquals(expected, result, "ISO‑8601 string should be parsed correctly");
    }

    @Test
    void uuidConversion_throwsIllegalArgumentException() {
        // GIVEN
        UUID source = UUID.randomUUID();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDateTime(source, converter), "UUID does not have a temporal representation");
    }

    @Test
    void nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toLocalDateTime(null, converter), "Null source should cause NPE");
    }

    // -----------------------------------------------------------------
    @Test
    void nullConverter_throwsNullPointerException() {
        Date source = new Date(0L);
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toLocalDateTime(source, null), "Null converter should cause NPE before any conversion");
    }

    // -----------------------------------------------------------------
    @Test
    void booleanSource_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDateTime(Boolean.TRUE, converter), "Boolean has no temporal meaning");
    }

    // -----------------------------------------------------------------
    @Test
    void malformedString_throwsDateTimeParseException() {
        String source = "2023-13-40T99:99:99";
        assertThrows(DateTimeParseException.class, () -> BigDecimalConversions.toLocalDateTime(source, converter), "Malformed date‑time string should propagate DateTimeParseException");
    }

    // -----------------------------------------------------------------
    @Test
    void localTimeSource_throwsIllegalArgumentException() {
        LocalTime source = LocalTime.of(15, 45, 30, 123_000_000);
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDateTime(source, converter), "LocalTime lacks a date component");
    }

    // -----------------------------------------------------------------
    @Test
    void offsetTimeSource_throwsIllegalArgumentException() {
        OffsetTime source = OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHours(2));
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDateTime(source, converter), "OffsetTime lacks a date component");
    }

    // -----------------------------------------------------------------
    @Test
    void sqlTimeSource_throwsIllegalArgumentException() {
        java.sql.Time source = java.sql.Time.valueOf("13:45:20");
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toLocalDateTime(source, converter), "java.sql.Time represents only a time‑of‑day");
    }
}