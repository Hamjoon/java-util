package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toDouble_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Instant
        Arguments.of("Instant.ofEpochSecond(1672531200L)", Instant.ofEpochSecond(1672531200L), 1672531200.0), // java.util.Date
        Arguments.of("new Date(1672531200000L)", new Date(1672531200000L), 1672531200.0), // Calendar (UTC)
        Arguments.of("Calendar UTC with epoch millis 1672531200000L", utcCalendar(1672531200000L), 1672531200.0), // Long (epoch seconds)
        Arguments.of("Long.valueOf(1672531200L)", Long.valueOf(1672531200L), 1672531200.0), // String numeric
        Arguments.of("\"1672531200\"", "1672531200", 1672531200.0), // LocalDateTime interpreted as UTC
        Arguments.of("LocalDateTime.of(2023,1,1,0,0)", LocalDateTime.of(2023, 1, 1, 0, 0), 1672531200.0), // LocalDate (midnight UTC)
        Arguments.of("LocalDate.of(2023,1,1)", LocalDate.of(2023, 1, 1), 1672531200.0), // ZonedDateTime UTC
        Arguments.of("ZonedDateTime.of(2023,1,1,0,0,0,0, ZoneOffset.UTC)", ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1672531200.0), // OffsetDateTime UTC
        Arguments.of("OffsetDateTime.of(2023,1,1,0,0,0,0, ZoneOffset.UTC)", OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1672531200.0), // java.sql.Timestamp
        Arguments.of("new Timestamp(1672531200000L)", new Timestamp(1672531200000L), 1672531200.0), // BigDecimal
        Arguments.of("new BigDecimal(\"1672531200\")", new BigDecimal("1672531200"), 1672531200.0), // BigInteger
        Arguments.of("new BigInteger(\"1672531200\")", new BigInteger("1672531200"), 1672531200.0), // AtomicLong
        Arguments.of("new AtomicLong(1672531200L)", new AtomicLong(1672531200L), 1672531200.0));
    }

    static Stream<Arguments> nullAndUnsupportedProvider() {
        return Stream.of(Arguments.of("null source", null, NullPointerException.class), Arguments.of("Boolean.TRUE", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("LocalTime.of(12,34,56)", LocalTime.of(12, 34, 56), IllegalArgumentException.class));
    }

    static Stream<Arguments> nonUtcTimeZonesProvider() {
        return Stream.of(// Calendar in America/Los_Angeles (PST) but with absolute epoch millis
        Arguments.of("Calendar PST with epoch millis 1672531200000L", calendarInZone("America/Los_Angeles", 1672531200000L), 1672531200.0), // ZonedDateTime midnight EST (UTC‑5)
        Arguments.of("ZonedDateTime EST midnight 2023-01-01", ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), 1672549200.0), // OffsetDateTime +02:00
        Arguments.of("OffsetDateTime +02:00 midnight 2023-01-01", OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), 1672524000.0));
    }

    static Stream<Arguments> numericWrappersProvider() {
        return Stream.of(Arguments.of("Integer.valueOf(1672531200)", Integer.valueOf(1672531200), 1672531200.0), Arguments.of("Short.valueOf((short)12345)", Short.valueOf((short) 12345), 12345.0), Arguments.of("Double.valueOf(1672531200.75)", Double.valueOf(1672531200.75), 1672531200.75), Arguments.of("Float.valueOf(1672531200f)", Float.valueOf(1672531200f), 1672531200.0), Arguments.of("AtomicLong(-1000L)", new AtomicLong(-1000L), -1000.0));
    }

    static Stream<Arguments> stringParsingProvider() {
        return Stream.of(Arguments.of("String with whitespace", "  1672531200  ", 1672531200.0), Arguments.of("String with decimal fraction", "1672531200.5", 1672531200.5));
    }

    static Stream<Arguments> stringErrorProvider() {
        return Stream.of(Arguments.of("Empty string", "", NumberFormatException.class), Arguments.of("Non‑numeric \"abc\"", "abc", NumberFormatException.class), Arguments.of("Mixed alphanumeric \"123abc\"", "123abc", NumberFormatException.class), Arguments.of("Malformed decimal \"12.34.56\"", "12.34.56", NumberFormatException.class));
    }

    static Stream<Arguments> edgeValuesProvider() {
        return Stream.of(// Date before epoch
        Arguments.of("Date -1000L (one second before epoch)", new Date(-1000L), -1.0), // java.sql.Date (same as util.Date)
        Arguments.of("java.sql.Date 1672531200000L", java.sql.Date.valueOf("2023-01-01"), 1672531200.0), // LocalDateTime with time component (treated as UTC)
        Arguments.of("LocalDateTime 2023-01-01T12:34:56 (treated as UTC)", LocalDateTime.of(2023, 1, 1, 12, 34, 56), 1672576496.0));
    }

    /* --------------------------------------------------------------------- */
    private static Calendar utcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    private static Calendar calendarInZone(String zoneId, long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toDouble_fromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2021-10-01T12:34:56Z");
        double expected = instant.toEpochMilli() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(instant, converter);
        // THEN
        assertEquals(expected, actual, 1e-12, "Double value from Instant should match epoch seconds");
    }

    @Test
    void toDouble_fromDate() {
        // GIVEN
        // 2021‑10‑01 00:00:00 UTC
        long epochMilli = 1633046400000L;
        Date date = new Date(epochMilli);
        double expected = epochMilli / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(date, converter);
        // THEN
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    void toDouble_fromLocalDateTime() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 10, 1, 12, 0, 30);
        // Assume UTC for conversion (the library uses ZoneOffset.UTC internally)
        Instant instant = ldt.toInstant(ZoneOffset.UTC);
        double expected = instant.toEpochMilli() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(ldt, converter);
        // THEN
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    void toDouble_fromLocalDate() {
        // GIVEN
        LocalDate ld = LocalDate.of(2021, 10, 1);
        // The conversion treats the date as start‑of‑day at UTC
        Instant instant = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
        double expected = instant.toEpochMilli() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(ld, converter);
        // THEN
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    void toDouble_fromCalendar() {
        // GIVEN
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2021‑10‑01 00:00:00.123 UTC
        cal.setTimeInMillis(1633046400123L);
        double expected = cal.getTimeInMillis() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(cal, converter);
        // THEN
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    void toDouble_fromZonedDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2021, 10, 1, 5, 45, 0, 0, ZoneId.of("America/New_York"));
        // converts using the zone offset
        Instant instant = zdt.toInstant();
        double expected = instant.toEpochMilli() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(zdt, converter);
        // THEN
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    void toDouble_fromOffsetDateTime() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2021, 10, 1, 23, 59, 59, 0, ZoneOffset.ofHours(-4));
        Instant instant = odt.toInstant();
        double expected = instant.toEpochMilli() / 1000.0;
        // WHEN
        double actual = LocalDateConversions.toDouble(odt, converter);
        // THEN
        assertEquals(expected, actual, 1e-12);
    }

    // ---------- Group: Valid conversions to double (epoch seconds) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toDouble_validConversions(String description, Object input, double expected) {
        double actual = LocalDateConversions.toDouble(input, converter);
        assertEquals(expected, actual, 1e-12, () -> "Failed conversion for: " + description);
    }

    // ---------- Group: Null and unsupported inputs ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndUnsupportedProvider")
    void toDouble_nullAndUnsupported(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateConversions.toDouble(input, converter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    // ---------- Group: Non‑UTC time zones ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonUtcTimeZonesProvider")
    void toDouble_nonUtcTimeZones(String description, Object input, double expected) {
        double actual = LocalDateConversions.toDouble(input, converter);
        assertEquals(expected, actual, 1e-12, () -> "Failed conversion for non‑UTC case: " + description);
    }

    // ---------- Group: Numeric primitive wrappers and primitives ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericWrappersProvider")
    void toDouble_numericWrappers(String description, Object input, double expected) {
        double actual = LocalDateConversions.toDouble(input, converter);
        assertEquals(expected, actual, 1e-12, () -> "Failed numeric wrapper conversion for: " + description);
    }

    // ---------- Group: String parsing variations ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringParsingProvider")
    void toDouble_stringParsing(String description, String input, double expected) {
        double actual = LocalDateConversions.toDouble(input, converter);
        assertEquals(expected, actual, 1e-12, () -> "Failed string parsing for: " + description);
    }

    // ---------- Group: String parsing errors ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringErrorProvider")
    void toDouble_stringErrors(String description, String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateConversions.toDouble(input, converter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    // ---------- Group: Date/Time edge values ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeValuesProvider")
    void toDouble_edgeValues(String description, Object input, double expected) {
        double actual = LocalDateConversions.toDouble(input, converter);
        assertEquals(expected, actual, 1e-12, () -> "Failed edge‑value conversion for: " + description);
    }
}