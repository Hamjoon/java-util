package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.Date;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toTimestamp_Test {

    /**
     * Converter used for all tests – created once for the whole test run.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Cleanup static resources if needed (none for now).
        converter = null;
    }

    @Test
    void toTimestamp_ShouldReturnNull_WhenInputIsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        Timestamp result = StringConversions.toTimestamp(input, converter);
        // THEN
        assertNull(result, "Converting a null value should produce a null Timestamp");
    }

    @Test
    void toTimestamp_ShouldConvertDate_ToCorrespondingTimestamp() {
        // GIVEN
        // 2021‑10‑01T00:00:00Z
        long epochMillis = 1_632_072_800_000L;
        Date date = new Date(epochMillis);
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(date, converter);
        // THEN
        assertNotNull(ts, "Timestamp must not be null for a valid Date input");
        assertEquals(epochMillis, ts.getTime(), "Timestamp epoch millis must match the original Date epoch millis");
    }

    @Test
    void toTimestamp_ShouldConvertInstant_ToCorrespondingTimestamp() {
        // GIVEN
        // 2021‑10‑01T00:00:00Z
        long epochMillis = 1_632_072_800_000L;
        Instant instant = Instant.ofEpochMilli(epochMillis);
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(instant, converter);
        // THEN
        assertNotNull(ts, "Timestamp must not be null for a valid Instant input");
        assertEquals(epochMillis, ts.getTime(), "Timestamp epoch millis must match the original Instant epoch millis");
    }

    @Test
    void toTimestamp_ShouldConvertLongEpochMillis_ToCorrespondingTimestamp() {
        // GIVEN
        // 2021‑10‑01T00:00:00Z
        long epochMillis = 1_632_072_800_000L;
        Long epochLong = Long.valueOf(epochMillis);
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(epochLong, converter);
        // THEN
        assertNotNull(ts, "Timestamp must not be null for a valid Long input");
        assertEquals(epochMillis, ts.getTime(), "Timestamp epoch millis must match the original Long epoch millis");
    }

    @Test
    void toTimestamp_ShouldConvertIsoString_ToCorrespondingTimestamp() {
        // GIVEN
        String iso = "2021-06-01T12:00:00Z";
        String expected = "2021-06-01 12:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(iso, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldConvertLocalDateTimeString_ToCorrespondingTimestamp() {
        // GIVEN
        String local = "2021-06-01 12:00:00";
        String expected = "2021-06-01 12:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(local, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldParseInvalidString_ThrowDateTimeParseException() {
        // GIVEN
        String bad = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toTimestamp(bad, converter), "Parsing an invalid date string must throw DateTimeParseException");
    }

    @Test
    void toTimestamp_ShouldThrowIllegalArgumentException_ForUnsupportedType() {
        // GIVEN
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toTimestamp(unsupported, converter), "Unsupported input type should result in IllegalArgumentException");
    }

    @Test
    void toTimestamp_ShouldUseCustomConverter_MockReturnsLong() {
        // GIVEN
        String input = "1234567890";
        // Mock a Converter that returns the Long value 1234567890L when asked to convert the string.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(input), eq(Long.class))).thenReturn(1234567890L);
        // Expected timestamp for 1234567890 milliseconds since epoch.
        String expected = "1970-01-15 06:56:07.890";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(input, mockConverter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldConvertLocalDateTime_ToCorrespondingTimestamp() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
        String expected = "2021-06-01 12:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(ldt, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldConvertOffsetDateTime_ToCorrespondingTimestamp() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
        // -5 hours offset => UTC is 17:00
        String expected = "2021-06-01 17:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(odt, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldConvertZonedDateTime_ToCorrespondingTimestamp() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
        // Europe/Paris is UTC+02 in summer, so UTC instant is 10:00
        String expected = "2021-06-01 10:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(zdt, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldConvertCalendar_ToCorrespondingTimestamp() {
        // GIVEN
        // 2021‑06‑01T12:00:00Z
        long epochMillis = 1_622_548_800_000L;
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        String expected = "2021-06-01 12:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(cal, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldConvertIntegerSeconds_ToCorrespondingTimestamp() {
        // GIVEN
        // seconds since epoch
        Integer seconds = 1_622_548_800;
        long expectedMillis = seconds * 1000L;
        String expected = Timestamp.from(Instant.ofEpochMilli(expectedMillis)).toString();
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(seconds, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldConvertBigDecimal_ToCorrespondingTimestamp() {
        // GIVEN
        BigDecimal bd = new BigDecimal("1622548800000");
        String expected = "2021-06-01 12:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(bd, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldReturnSameInstance_WhenInputIsTimestamp() {
        // GIVEN
        Timestamp original = Timestamp.valueOf("2021-06-01 12:00:00.123");
        // WHEN
        Timestamp result = StringConversions.toTimestamp(original, converter);
        // THEN
        assertSame(original, result, "When a Timestamp is supplied it should be returned unchanged");
    }

    @Test
    void toTimestamp_ShouldConvertSqlDate_ToCorrespondingTimestamp() {
        // GIVEN
        java.sql.Date sqlDate = new java.sql.Date(1_622_548_800_000L);
        String expected = "2021-06-01 12:00:00.0";
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(sqlDate, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(expected, ts.toString());
    }

    @Test
    void toTimestamp_ShouldThrowDateTimeParseException_ForEmptyString() {
        // GIVEN
        String empty = "";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toTimestamp(empty, converter), "Empty string should cause DateTimeParseException");
    }

    @Test
    void toTimestamp_ShouldReturnNull_WhenCustomConverterReturnsNull() {
        // GIVEN
        String input = "12345";
        Converter mockConverter = mock(Converter.class);
        // Simulate a conversion that yields null
        when(mockConverter.convert(eq(input), eq(Long.class))).thenReturn(null);
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(input, mockConverter);
        // THEN
        assertNull(ts, "If the custom converter returns null, the result must be null");
    }

    @Test
    void toTimestamp_ShouldThrowDateTimeParseException_ForWhitespaceString() {
        // GIVEN
        String ws = "   ";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toTimestamp(ws, converter), "Whitespace‑only string should cause DateTimeParseException");
    }
}