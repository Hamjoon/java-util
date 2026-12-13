package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.sql.Timestamp;
import java.util.GregorianCalendar;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalDateTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
        // default options
//         ConverterOptions options = new ConverterOptions();
        converter = new Converter(options);
    }

    @Test
    void testFromLocalDateTime() {
        LocalDateTime input = LocalDateTime.of(2023, Month.MAY, 10, 12, 30, 45);
        LocalDateTime result = DoubleConversions.toLocalDateTime(input, converter);
        assertEquals(input, result, "LocalDateTime should be returned unchanged");
    }

    @Test
    void testFromDate() {
        Date date = new Date();
        LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime result = DoubleConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result, "Date should be converted to the correct LocalDateTime");
    }

    @Test
    void testFromTimestamp() {
        Timestamp ts = Timestamp.from(Instant.now());
        LocalDateTime expected = LocalDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault());
        LocalDateTime result = DoubleConversions.toLocalDateTime(ts, converter);
        assertEquals(expected, result, "Timestamp should be converted to the correct LocalDateTime");
    }

    @Test
    void testFromInstant() {
        Instant instant = Instant.now();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime result = DoubleConversions.toLocalDateTime(instant, converter);
        assertEquals(expected, result, "Instant should be converted to the correct LocalDateTime");
    }

    @Test
    void testFromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("America/New_York"));
        LocalDateTime expected = zdt.toLocalDateTime();
        LocalDateTime result = DoubleConversions.toLocalDateTime(zdt, converter);
        assertEquals(expected, result, "ZonedDateTime should be converted to its local date‑time");
    }

    @Test
    void testFromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneOffset.ofHours(-5));
        LocalDateTime expected = odt.toLocalDateTime();
        LocalDateTime result = DoubleConversions.toLocalDateTime(odt, converter);
        assertEquals(expected, result, "OffsetDateTime should be converted to its local date‑time");
    }

    @Test
    void testFromStringRepresentingDateTime() {
        String iso = "2023-05-10T12:30:45";
        LocalDateTime expected = LocalDateTime.parse(iso);
        LocalDateTime result = DoubleConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, result, "ISO‑8601 string should be parsed to the correct LocalDateTime");
    }

    @Test
    void testNullInputReturnsNull() {
        LocalDateTime result = DoubleConversions.toLocalDateTime(null, converter);
        assertNull(result, "Null source should result in null LocalDateTime");
    }

    @Test
    void testLocalDateTimeInputWithNullConverter() {
        LocalDateTime input = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
        LocalDateTime result = DoubleConversions.toLocalDateTime(input, null);
        assertEquals(input, result, "Should return the same LocalDateTime instance when converter is null");
    }

    @Test
    void testZonedDateTimeInputWithNullConverter() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = LocalDateTime.of(2021, 12, 31, 23, 59, 59, 0);
        LocalDateTime result = DoubleConversions.toLocalDateTime(zdt, null);
        assertEquals(expected, result, "ZonedDateTime conversion should discard zone offset");
    }

    @Test
    void testOffsetDateTimeInputWithNullConverter() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 2, 28, 8, 15, 0, 0, ZoneOffset.ofHours(-5));
        LocalDateTime expected = LocalDateTime.of(2022, 2, 28, 8, 15, 0, 0);
        LocalDateTime result = DoubleConversions.toLocalDateTime(odt, null);
        assertEquals(expected, result, "OffsetDateTime conversion should ignore the offset");
    }

    @Test
    void testDateInputWithNullConverter() {
        Date date = Date.from(Instant.parse("2020-01-01T12:00:00Z"));
        LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime result = DoubleConversions.toLocalDateTime(date, null);
        assertEquals(expected, result, "Date conversion should use system default zone");
    }

    @Test
    void testTimestampInputWithNullConverter() {
        Timestamp ts = Timestamp.valueOf("2023-07-04 09:45:30.123");
        LocalDateTime expected = LocalDateTime.of(2023, 7, 4, 9, 45, 30, 123_000_000);
        LocalDateTime result = DoubleConversions.toLocalDateTime(ts, null);
        assertEquals(expected, result, "Timestamp conversion should preserve nanoseconds");
    }

    @Test
    void testCalendarInputWithNullConverter() {
        Calendar cal = GregorianCalendar.from(ZonedDateTime.of(2021, 3, 15, 10, 20, 30, 0, ZoneId.of("America/New_York")));
        LocalDateTime expected = LocalDateTime.of(2021, 3, 15, 10, 20, 30, 0);
        LocalDateTime result = DoubleConversions.toLocalDateTime(cal, null);
        assertEquals(expected, result, "Calendar conversion should reflect the instant in default zone");
    }

    @Test
    void testInstantInputWithNullConverter() {
        Instant instant = Instant.parse("2022-10-05T14:30:00Z");
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime result = DoubleConversions.toLocalDateTime(instant, null);
        assertEquals(expected, result, "Instant conversion should use system default zone");
    }

    @Test
    void testLongEpochMillisInput() {
        // 2021‑01‑01T00:00:00Z
        Long epochMillis = 1609459200000L;
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
        LocalDateTime result = DoubleConversions.toLocalDateTime(epochMillis, null);
        assertEquals(expected, result, "Long epoch‑millis should be interpreted as an instant");
    }

    @Test
    void testIsoStringInput() {
        String iso = "2024-02-29T23:59:59";
        LocalDateTime expected = LocalDateTime.of(2024, 2, 29, 23, 59, 59);
        LocalDateTime result = DoubleConversions.toLocalDateTime(iso, null);
        assertEquals(expected, result, "ISO‑8601 string without offset should be parsed directly");
    }

    @Test
    void testNullFromWithNonNullConverter() {
        LocalDateTime result = DoubleConversions.toLocalDateTime(null, converter);
        assertNull(result, "Null source with a non‑null converter should still return null");
    }

    @Test
    void testUnsupportedIntegerInput() {
        Integer input = Integer.valueOf(42);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalDateTime(input, null), "Unsupported type Integer must cause IllegalArgumentException");
    }

    @Test
    void testUnsupportedLocalDateInput() {
        LocalDate input = LocalDate.of(2022, 12, 31);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalDateTime(input, null), "LocalDate lacks time component and should trigger IllegalArgumentException");
    }

    @Test
    void testUnsupportedLocalTimeInput() {
        LocalTime input = LocalTime.of(13, 45, 30);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalDateTime(input, null), "LocalTime lacks date component and should trigger IllegalArgumentException");
    }

    @Test
    void testUnsupportedBooleanInput() {
        Boolean input = Boolean.TRUE;
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalDateTime(input, null), "Boolean input should trigger IllegalArgumentException");
    }

    @Test
    void testMalformedIsoStringInput() {
        String malformed = "2023-13-40T25:61:61";
        assertThrows(DateTimeParseException.class, () -> DoubleConversions.toLocalDateTime(malformed, null), "Malformed ISO‑8601 string should cause DateTimeParseException");
    }

    @Test
    void testEmptyStringInput() {
        String empty = "";
        assertThrows(DateTimeParseException.class, () -> DoubleConversions.toLocalDateTime(empty, null), "Empty string should cause DateTimeParseException");
    }

    @Test
    void testOutOfRangeEpochMillisInput() {
        Long outOfRange = Long.MAX_VALUE;
        assertThrows(DateTimeException.class, () -> DoubleConversions.toLocalDateTime(outOfRange, null), "Out‑of‑range epoch‑millis should throw DateTimeException");
    }
}