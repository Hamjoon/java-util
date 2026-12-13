package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toTimestamp_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but the method is kept for symmetry with the template.
        converter = null;
    }

    @Test
    void toTimestamp_fromInstant_returnsEquivalentTimestamp() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        Timestamp ts = DoubleConversions.toTimestamp(now, converter);
        // THEN
        assertEquals(Timestamp.from(now), ts);
    }

    @Test
    void toTimestamp_fromDate_returnsEquivalentTimestamp() {
        // GIVEN
        Date date = new Date();
        // WHEN
        Timestamp ts = DoubleConversions.toTimestamp(date, converter);
        // THEN
        assertEquals(new Timestamp(date.getTime()), ts);
    }

    @Test
    void toTimestamp_fromLocalDateTime_returnsEquivalentTimestamp() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, Month.JANUARY, 15, 10, 30, 45, 123_000_000);
        // The default zone used by the Converter for LocalDateTime → Instant is the system default.
        ZoneId zone = ZoneId.systemDefault();
        Instant expected = ldt.atZone(zone).toInstant();
        // WHEN
        Timestamp ts = DoubleConversions.toTimestamp(ldt, converter);
        // THEN
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    void toTimestamp_fromZonedDateTime_returnsEquivalentTimestamp() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Instant expected = zdt.toInstant();
        // WHEN
        Timestamp ts = DoubleConversions.toTimestamp(zdt, converter);
        // THEN
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    void toTimestamp_fromLongEpochMillis_returnsEquivalentTimestamp() {
        // GIVEN
        long epochMillis = System.currentTimeMillis();
        // WHEN
        Timestamp ts = DoubleConversions.toTimestamp(epochMillis, converter);
        // THEN
        assertEquals(new Timestamp(epochMillis), ts);
    }

    @Test
    void toTimestamp_fromStringIsoInstant_returnsEquivalentTimestamp() {
        // GIVEN
        String iso = "2021-07-20T15:45:30.123Z";
        Instant expected = Instant.parse(iso);
        // WHEN
        Timestamp ts = DoubleConversions.toTimestamp(iso, converter);
        // THEN
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    void toTimestamp_nullInput_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DoubleConversions.toTimestamp(nullObj, converter));
    }

    @Test
    void toTimestamp_fromTimestamp_returnsSameTimestamp() {
        Timestamp source = Timestamp.valueOf("2023-03-15 12:34:56.789");
        Timestamp ts = DoubleConversions.toTimestamp(source, null);
        assertEquals(Timestamp.valueOf("2023-03-15 12:34:56.789"), ts);
    }

    @Test
    void toTimestamp_fromDateEpochMillis_returnsCorrectTimestamp() {
        // 2023‑03‑15T12:34:56.789Z
        Date date = new Date(1678883696789L);
        Timestamp ts = DoubleConversions.toTimestamp(date, null);
        assertEquals(Timestamp.from(Instant.ofEpochMilli(1678883696789L)), ts);
    }

    @Test
    void toTimestamp_fromInstantString_returnsCorrectTimestamp() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        Timestamp ts = DoubleConversions.toTimestamp(instant, null);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    void toTimestamp_fromLocalDateTimeWithMockConverter() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56, 789_000_000);
        // Mock a Converter that converts the LocalDateTime to the exact instant above.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(Instant.parse("2023-03-15T12:34:56.789Z"));
        Timestamp ts = DoubleConversions.toTimestamp(ldt, mockConverter);
        assertEquals(Timestamp.from(Instant.parse("2023-03-15T12:34:56.789Z")), ts);
    }

    @Test
    void toTimestamp_fromInstantWithConverterReturningNull_throwsNPE() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        // Converter that returns null for any conversion request.
        Converter mockConverter = mock(Converter.class, invocation -> null);
        assertThrows(NullPointerException.class, () -> DoubleConversions.toTimestamp(instant, mockConverter));
    }

    @Test
    void toTimestamp_fromSqlDate_returnsMidnightUtcTimestamp() {
        // 2023‑03‑15 00:00:00 UTC
        java.sql.Date sqlDate = new java.sql.Date(1678838400000L);
        Timestamp ts = DoubleConversions.toTimestamp(sqlDate, null);
        assertEquals(Timestamp.from(Instant.ofEpochMilli(1678838400000L)), ts);
    }

    @Test
    void toTimestamp_fromLocalDateWithMockConverter() {
        LocalDate ld = LocalDate.of(1970, 1, 1);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(ld), eq(Instant.class))).thenReturn(Instant.EPOCH);
        Timestamp ts = DoubleConversions.toTimestamp(ld, mockConverter);
        assertEquals(Timestamp.from(Instant.EPOCH), ts);
    }

    @Test
    void toTimestamp_fromLocalTimeWithMockConverter() {
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
        Converter mockConverter = mock(Converter.class);
        // Interpret the time on the epoch date (1970‑01‑01).
        when(mockConverter.convert(eq(lt), eq(Instant.class))).thenReturn(Instant.parse("1970-01-01T12:34:56.789Z"));
        Timestamp ts = DoubleConversions.toTimestamp(lt, mockConverter);
        assertEquals(Timestamp.from(Instant.parse("1970-01-01T12:34:56.789Z")), ts);
    }

    @Test
    void toTimestamp_fromOffsetDateTime_returnsUtcTimestamp() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-03-15T12:34:56.789+02:00");
        Timestamp ts = DoubleConversions.toTimestamp(odt, null);
        assertEquals(Timestamp.from(Instant.parse("2023-03-15T10:34:56.789Z")), ts);
    }

    @Test
    void toTimestamp_fromZonedDateTime_returnsUtcTimestamp() {
        ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T12:34:56.789+02:00[Europe/Paris]");
        Timestamp ts = DoubleConversions.toTimestamp(zdt, null);
        assertEquals(Timestamp.from(Instant.parse("2023-03-15T10:34:56.789Z")), ts);
    }

    @Test
    void toTimestamp_fromGregorianCalendar_returnsCorrectTimestamp() {
        ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T12:34:56.789+02:00[Europe/Paris]");
        Calendar cal = GregorianCalendar.from(zdt);
        Timestamp ts = DoubleConversions.toTimestamp(cal, null);
        assertEquals(Timestamp.from(Instant.parse("2023-03-15T10:34:56.789Z")), ts);
    }

    @Test
    void toTimestamp_fromPlainString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp("2023-03-15T12:34:56.789Z", null));
    }

    @Test
    void toTimestamp_fromDuration_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(Duration.ofHours(5), null));
    }

    @Test
    void toTimestamp_fromDateLongMax_throwsIllegalArgumentException() {
        Date date = new Date(Long.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(date, null));
    }

    @Test
    void toTimestamp_fromDateLongMin_throwsIllegalArgumentException() {
        Date date = new Date(Long.MIN_VALUE);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(date, null));
    }

    @Test
    void toTimestamp_fromNegativeInstant_returnsCorrectTimestamp() {
        // 1969‑12‑31T23:59:59Z
        Instant instant = Instant.ofEpochSecond(-1, 0);
        Timestamp ts = DoubleConversions.toTimestamp(instant, null);
        assertEquals(Timestamp.from(Instant.ofEpochSecond(-1, 0)), ts);
    }

    @Test
    void toTimestamp_fromLocalDate_withoutConverter_throwsIllegalArgumentException() {
        LocalDate ld = LocalDate.of(2023, 3, 15);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(ld, null));
    }

    @Test
    void toTimestamp_fromLocalTime_withoutConverter_throwsIllegalArgumentException() {
        LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(lt, null));
    }

    @Test
    void toTimestamp_fromLocalDateTime_withoutConverter_throwsIllegalArgumentException() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56, 789_000_000);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(ldt, null));
    }

    @Test
    void toTimestamp_converterReturnsWrongType_throwsClassCastException() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56, 789_000_000);
        Converter mockConverter = mock(Converter.class);
        // Return a java.util.Date instead of an Instant (cast to satisfy the generic signature).
        when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn((Instant) (Object) new Date());
        assertThrows(ClassCastException.class, () -> DoubleConversions.toTimestamp(ldt, mockConverter));
    }

    @Test
    void toTimestamp_converterThrowsRuntimeException_propagatesException() {
        LocalDate ld = LocalDate.of(2023, 3, 15);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(ld), eq(Instant.class))).thenThrow(new IllegalStateException("converter broken"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DoubleConversions.toTimestamp(ld, mockConverter));
        assertEquals("converter broken", ex.getMessage());
    }

    @Test
    void toTimestamp_calendarOutOfRange_throwsIllegalArgumentException() {
        Calendar cal = GregorianCalendar.getInstance();
        // out‑of‑range for java.sql.Timestamp
        cal.setTimeInMillis(Long.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(cal, null));
    }
}