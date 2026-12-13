package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toTimestamp_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private Converter converter;

    /**
     * The {@link Converter} used for the majority of test cases (default configuration).
     */
    private Converter defaultConverter;

    /**
     * Preserve the original default time‑zone so we can restore it after each test.
     */
    private TimeZone originalDefaultZone;

    /**
     * Runs before each test method – creates a fresh {@link Converter}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Preserve and force UTC for deterministic date‑time handling.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // The library provides a no‑arg constructor that uses default options.
//         converter = new Converter();
        // separate instance, but both have default settings
//         defaultConverter = new Converter();
    }

    /**
     * Runs after each test method – clears the reference to help GC.
     */
    @AfterEach
    void teardownAfterEach() {
        // Restore the original default zone.
        TimeZone.setDefault(originalDefaultZone);
        defaultConverter = null;
        converter = null;
    }

    /**
     * {@code null} input must result in {@code null}.
     */
    @Test
    void toTimestamp_NullInput_ReturnsNull() {
        Timestamp ts = StringConversions.toTimestamp(null, defaultConverter);
        assertNull(ts, "Converting null should produce a null Timestamp");
    }

    /**
     * Converting a {@link java.util.Date} must keep the same epoch milliseconds.
     */
    @Test
    void toTimestamp_DateInput_ReturnsEquivalentTimestamp() {
        // Arrange
        long now = System.currentTimeMillis();
        Date date = new Date(now);
        // Act
        Timestamp ts = StringConversions.toTimestamp(date, converter);
        // Assert
        assertNotNull(ts, "Timestamp should not be null for a Date input");
        assertEquals(now, ts.getTime(), "Timestamp epoch millis must match the Date epoch millis");
    }

    /**
     * Converting a {@link java.time.Instant} must keep the same epoch milliseconds.
     */
    @Test
    void toTimestamp_InstantInput_ReturnsEquivalentTimestamp() {
        // Arrange
        Instant instant = Instant.now();
        // Act
        Timestamp ts = StringConversions.toTimestamp(instant, converter);
        // Assert
        assertNotNull(ts, "Timestamp should not be null for an Instant input");
        assertEquals(instant.toEpochMilli(), ts.getTime(), "Timestamp epoch millis must match the Instant epoch millis");
    }

    @Test
    void toTimestamp_NullConverter_ThrowsNPE() {
        Date now = new Date();
        assertThrows(NullPointerException.class, () -> StringConversions.toTimestamp(now, null), "Passing a null Converter should throw NullPointerException");
    }

    @Test
    void toTimestamp_NullFromAndNullConverter_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> StringConversions.toTimestamp(null, null), "Both arguments null should result in NullPointerException");
    }

    @Test
    void toTimestamp_SqlTimestampInput_ReturnsEqualTimestamp() {
        Timestamp original = Timestamp.valueOf("2023-01-15 12:34:56.789");
        Timestamp ts = StringConversions.toTimestamp(original, defaultConverter);
        assertNotNull(ts);
        assertEquals(original.getTime(), ts.getTime(), "Timestamp created from a java.sql.Timestamp should be equal to the original");
    }

    @Test
    void toTimestamp_LongEpochMillis_ReturnsCorrectTimestamp() {
        Long epoch = 1673787296789L;
        Timestamp ts = StringConversions.toTimestamp(epoch, defaultConverter);
        assertNotNull(ts);
        assertEquals(epoch.longValue(), ts.getTime());
    }

    @Test
    void toTimestamp_IntegerEpochSeconds_ReturnsCorrectTimestamp() {
        // corresponds to 2023-01-15T12:34:56Z
        Integer seconds = 1_673_787_296;
        Timestamp ts = StringConversions.toTimestamp(seconds, defaultConverter);
        assertNotNull(ts);
        assertEquals(seconds.longValue() * 1000L, ts.getTime());
    }

    @Test
    void toTimestamp_DoubleEpochMillis_TruncatesFraction() {
        // fractional part should be ignored
        Double epoch = 1673787296789.123;
        Timestamp ts = StringConversions.toTimestamp(epoch, defaultConverter);
        assertNotNull(ts);
        assertEquals(1673787296789L, ts.getTime(), "Fractional part of Double epoch should be truncated");
    }

    @Test
    void toTimestamp_ShortUnsupported_ReturnsNull() {
        Short unsupported = Short.valueOf((short) 12345);
        Timestamp ts = StringConversions.toTimestamp(unsupported, defaultConverter);
        assertNull(ts, "Unsupported numeric type (Short) should result in null");
    }

    @Test
    void toTimestamp_Iso8601String_ReturnsCorrectTimestamp() {
        String iso = "2023-01-15T12:34:56.789Z";
        Timestamp ts = StringConversions.toTimestamp(iso, defaultConverter);
        assertNotNull(ts);
        assertEquals(Instant.parse(iso).toEpochMilli(), ts.getTime());
    }

    @Test
    void toTimestamp_InvalidIsoString_ReturnsNull() {
        String bad = "2023-13-40T99:99:99Z";
        Timestamp ts = StringConversions.toTimestamp(bad, defaultConverter);
        assertNull(ts, "Malformed ISO‑8601 string should yield null");
    }

    @Test
    void toTimestamp_CustomPatternString_ReturnsCorrectTimestamp() {
        // Simulate a converter configured with pattern "dd/MM/yyyy HH:mm:ss"
        Converter mock = mock(Converter.class);
        String input = "15/01/2023 12:34:56";
        // The mock will return a LocalDateTime parsed with the custom pattern.
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 12, 34, 56);
        when(mock.convert(eq(input), any())).thenReturn(ldt);
        Timestamp ts = StringConversions.toTimestamp(input, mock);
        assertNotNull(ts);
        // The library converts the LocalDateTime using the default zone (UTC in our test).
        long expected = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        assertEquals(expected, ts.getTime(), "Timestamp should represent the custom‑formatted date‑time");
    }

    @Test
    void toTimestamp_StrictPatternInvalid_ThrowsDateTimeParseException() {
        // Mock a converter that throws DateTimeParseException for an invalid string.
        Converter mock = mock(Converter.class);
        String bad = "31-02-2023 25:61:61";
        when(mock.convert(eq(bad), any())).thenThrow(new DateTimeParseException("Invalid", bad, 0));
        assertThrows(DateTimeParseException.class, () -> StringConversions.toTimestamp(bad, mock), "Strict pattern parsing error should propagate as DateTimeParseException");
    }

    @Test
    void toTimestamp_LocalDateTime_AssumesDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000);
        Timestamp ts = StringConversions.toTimestamp(ldt, defaultConverter);
        assertNotNull(ts);
        // default zone forced to UTC
        long expected = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        assertEquals(expected, ts.getTime(), "LocalDateTime should be interpreted in the default zone (UTC) and converted");
    }

    @Test
    void toTimestamp_LocalDate_StartOfDay() {
        LocalDate ld = LocalDate.of(2023, 1, 15);
        Timestamp ts = StringConversions.toTimestamp(ld, defaultConverter);
        assertNotNull(ts);
        long expected = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        assertEquals(expected, ts.getTime(), "LocalDate should become start‑of‑day UTC");
    }

    @Test
    void toTimestamp_ZonedDateTime_WithOffset() {
        ZonedDateTime zdt = ZonedDateTime.parse("2023-01-15T12:34:56.789+02:00[Europe/Paris]");
        Timestamp ts = StringConversions.toTimestamp(zdt, defaultConverter);
        assertNotNull(ts);
        long expected = zdt.toInstant().toEpochMilli();
        assertEquals(expected, ts.getTime(), "ZonedDateTime with offset must be normalized to UTC");
    }

    @Test
    void toTimestamp_OffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-15T12:34:56.789-05:00");
        Timestamp ts = StringConversions.toTimestamp(odt, defaultConverter);
        assertNotNull(ts);
        long expected = odt.toInstant().toEpochMilli();
        assertEquals(expected, ts.getTime(), "OffsetDateTime should be converted to its UTC instant");
    }

    @Test
    void toTimestamp_SqlDate_AtMidnightUtc() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-01-15");
        Timestamp ts = StringConversions.toTimestamp(sqlDate, defaultConverter);
        assertNotNull(ts);
        long expected = sqlDate.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        assertEquals(expected, ts.getTime(), "java.sql.Date should be treated as midnight UTC");
    }

    @Test
    void toTimestamp_Calendar_UtcInstance() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1673787296789L);
        Timestamp ts = StringConversions.toTimestamp(cal, defaultConverter);
        assertNotNull(ts);
        assertEquals(1673787296789L, ts.getTime());
    }

    @Test
    void toTimestamp_NegativeEpochDate() {
        // 1969‑12‑31T00:00:00Z
        Date pre1970 = new Date(-86_400_000L);
        Timestamp ts = StringConversions.toTimestamp(pre1970, defaultConverter);
        assertNotNull(ts);
        assertEquals(-86_400_000L, ts.getTime(), "Negative epoch values (pre‑1970) must be preserved");
    }

    @Test
    void toTimestamp_UnsupportedObject_ReturnsNull() {
        Object unknown = new Object();
        Timestamp ts = StringConversions.toTimestamp(unknown, defaultConverter);
        assertNull(ts, "Unsupported source object should lead to null Timestamp");
    }

    @Test
    void toTimestamp_InstantMax_ThrowsDateTimeException() {
        // Instant.MAX cannot be represented as epoch milliseconds.
        assertThrows(DateTimeException.class, () -> StringConversions.toTimestamp(Instant.MAX, defaultConverter), "Instant.MAX should cause DateTimeException when converting to Timestamp");
    }

    @Test
    void toTimestamp_LongMaxOverflow_ThrowsDateTimeException() {
        Long overflow = Long.MAX_VALUE;
        assertThrows(DateTimeException.class, () -> StringConversions.toTimestamp(overflow, defaultConverter), "Epoch millis beyond Instant range must throw DateTimeException");
    }

    @Test
    void toTimestamp_ConverterThrowsRuntimeException_Propagates() {
        Converter mock = mock(Converter.class);
        String input = "2023-01-15T12:34:56Z";
        when(mock.convert(eq(input), any())).thenThrow(new RuntimeException("Conversion failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toTimestamp(input, mock));
        assertEquals("Conversion failure", ex.getMessage(), "RuntimeException from Converter must propagate unchanged");
    }
}