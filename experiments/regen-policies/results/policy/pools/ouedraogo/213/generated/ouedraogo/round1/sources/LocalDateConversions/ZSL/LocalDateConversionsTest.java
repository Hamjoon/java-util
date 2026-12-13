package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateConversionsTest {

    private Converter converter;
    private ConverterOptions options;
    private final ZoneId utcZoneId = ZoneId.of("UTC");
    private final TimeZone utcTimeZone = TimeZone.getTimeZone("UTC");
    private final LocalDate sampleDate = LocalDate.of(2020, 2, 29); // leap day for edge testing

    @Before
    public void setUp() {
        // Mock ConverterOptions to return UTC for both ZoneId and TimeZone
        options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(utcZoneId);
        Mockito.when(options.getTimeZone()).thenReturn(utcTimeZone);

        // Mock Converter to return the mocked options
        converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
    }

    @Test
    public void testToInstant() {
        Instant expected = sampleDate.atStartOfDay(utcZoneId).toInstant();
        Instant actual = LocalDateConversions.toInstant(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        long expected = sampleDate.atStartOfDay(utcZoneId).toInstant().toEpochMilli();
        long actual = LocalDateConversions.toLong(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime expected = LocalDateTime.of(2020, 2, 29, 0, 0);
        LocalDateTime actual = LocalDateConversions.toLocalDateTime(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime expected = ZonedDateTime.of(sampleDate, LocalTime.MIDNIGHT, utcZoneId);
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(utcTimeZone.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(sampleDate, LocalTime.MIDNIGHT, offset);
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        double expected = sampleDate.atStartOfDay(utcZoneId).toInstant().toEpochMilli() / 1000d;
        double actual = LocalDateConversions.toDouble(sampleDate, converter);
        assertEquals(expected, actual, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        long expected = sampleDate.atStartOfDay(utcZoneId).toInstant().toEpochMilli();
        AtomicLong actual = LocalDateConversions.toAtomicLong(sampleDate, converter);
        assertEquals(expected, actual.get());
    }

    @Test
    public void testToTimestamp() {
        long expectedMillis = sampleDate.toEpochDay() * 86400L * 1000L;
        Timestamp expected = new Timestamp(expectedMillis);
        Timestamp actual = LocalDateConversions.toTimestamp(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        ZonedDateTime zdt = ZonedDateTime.of(sampleDate, LocalTime.MIDNIGHT, utcZoneId);
        Calendar calendar = LocalDateConversions.toCalendar(sampleDate, converter);
        assertEquals(utcTimeZone, calendar.getTimeZone());
        assertEquals(zdt.toInstant().toEpochMilli(), calendar.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date expected = java.sql.Date.valueOf(sampleDate);
        java.sql.Date actual = LocalDateConversions.toSqlDate(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        long expectedMillis = sampleDate.atStartOfDay(utcZoneId).toInstant().toEpochMilli();
        Date expected = new Date(expectedMillis);
        Date actual = LocalDateConversions.toDate(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        // The exact conversion is delegated to InstantConversions; we only verify that a non‑null value is returned.
        BigInteger result = LocalDateConversions.toBigInteger(sampleDate, converter);
        assertNotNull(result);
    }

    @Test
    public void testToBigDecimal() {
        // The exact conversion is delegated to InstantConversions; we only verify that a non‑null value is returned.
        BigDecimal result = LocalDateConversions.toBigDecimal(sampleDate, converter);
        assertNotNull(result);
    }

    @Test
    public void testToYear() {
        Year expected = Year.of(2020);
        Year actual = LocalDateConversions.toYear(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        YearMonth expected = YearMonth.of(2020, 2);
        YearMonth actual = LocalDateConversions.toYearMonth(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        MonthDay expected = MonthDay.of(2, 29);
        MonthDay actual = LocalDateConversions.toMonthDay(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        String expected = sampleDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String actual = LocalDateConversions.toString(sampleDate, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = LocalDateConversions.toMap(sampleDate, converter);
        assertThat(map, aMapWithSize(1));
        assertTrue(map.containsValue(sampleDate.toString()));
    }
}
