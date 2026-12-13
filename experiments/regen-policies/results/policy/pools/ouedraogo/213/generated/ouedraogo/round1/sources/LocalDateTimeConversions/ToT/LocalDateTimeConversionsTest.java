package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateTimeConversionsTest {

    /** Helper to create a mock Converter that returns the supplied ZoneId/TimeZone via its options. */
    private static Converter mockConverter(ZoneId zoneId) {
        // Mock the options object
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));

        // Mock the converter itself
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /** A fixed LocalDateTime used throughout the tests (UTC). */
    private static final LocalDateTime FIXED_LDT = LocalDateTime.of(2022, Month.MARCH, 14, 15, 9, 26, 123_000_000);
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");

    // -------------------------------------------------------------------------
    //  toZonedDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToZonedDateTime_UtcZone() {
        Converter converter = mockConverter(UTC);
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT, zdt.toLocalDateTime());
        assertEquals(UTC, zdt.getZone());
    }

    @Test
    public void testToZonedDateTime_NonUtcZone() {
        Converter converter = mockConverter(NEW_YORK);
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT, zdt.toLocalDateTime());
        assertEquals(NEW_YORK, zdt.getZone());
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_InvalidInput() {
        Converter converter = mockConverter(UTC);
        // Passing a String forces a ClassCastException inside the method
        LocalDateTimeConversions.toZonedDateTime("not a LocalDateTime", converter);
    }

    // -------------------------------------------------------------------------
    //  toOffsetDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToOffsetDateTime_Utc() {
        Converter converter = mockConverter(UTC);
        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT, odt.toLocalDateTime());
        assertEquals(ZoneOffset.UTC, odt.getOffset());
    }

    // -------------------------------------------------------------------------
    //  toInstant
    // -------------------------------------------------------------------------
    @Test
    public void testToInstant_Utc() {
        Converter converter = mockConverter(UTC);
        Instant instant = LocalDateTimeConversions.toInstant(FIXED_LDT, converter);
        Instant expected = FIXED_LDT.atZone(UTC).toInstant();
        assertEquals(expected, instant);
    }

    // -------------------------------------------------------------------------
    //  toLong
    // -------------------------------------------------------------------------
    @Test
    public void testToLong_Utc() {
        Converter converter = mockConverter(UTC);
        long epochMilli = LocalDateTimeConversions.toLong(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(UTC).toInstant().toEpochMilli();
        assertEquals(expected, epochMilli);
    }

    // -------------------------------------------------------------------------
    //  toDouble
    // -------------------------------------------------------------------------
    @Test
    public void testToDouble_Utc() {
        Converter converter = mockConverter(UTC);
        double d = LocalDateTimeConversions.toDouble(FIXED_LDT, converter);
        // InstantConversions.toDouble simply returns epoch milli as double (the library does this)
        double expected = (double) FIXED_LDT.atZone(UTC).toInstant().toEpochMilli();
        assertEquals(expected, d, 0.0);
    }

    // -------------------------------------------------------------------------
    //  toLocalDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalDateTime_Utc() {
        Converter converter = mockConverter(UTC);
        LocalDateTime ldt = LocalDateTimeConversions.toLocalDateTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT, ldt);
    }

    // -------------------------------------------------------------------------
    //  toLocalDate
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalDate_Utc() {
        Converter converter = mockConverter(UTC);
        LocalDate date = LocalDateTimeConversions.toLocalDate(FIXED_LDT, converter);
        assertEquals(FIXED_LDT.toLocalDate(), date);
    }

    // -------------------------------------------------------------------------
    //  toLocalTime
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalTime_Utc() {
        Converter converter = mockConverter(UTC);
        LocalTime time = LocalDateTimeConversions.toLocalTime(FIXED_LDT, converter);
        assertEquals(FIXED_LDT.toLocalTime(), time);
    }

    // -------------------------------------------------------------------------
    //  toAtomicLong
    // -------------------------------------------------------------------------
    @Test
    public void testToAtomicLong_Utc() {
        Converter converter = mockConverter(UTC);
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(UTC).toInstant().toEpochMilli();
        assertEquals(expected, atomic.get());
    }

    // -------------------------------------------------------------------------
    //  toTimestamp
    // -------------------------------------------------------------------------
    @Test
    public void testToTimestamp_Utc() {
        Converter converter = mockConverter(UTC);
        Timestamp ts = LocalDateTimeConversions.toTimestamp(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(UTC).toInstant().toEpochMilli();
        assertEquals(expected, ts.getTime());
    }

    // -------------------------------------------------------------------------
    //  toCalendar
    // -------------------------------------------------------------------------
    @Test
    public void testToCalendar_Utc() {
        Converter converter = mockConverter(UTC);
        Calendar cal = LocalDateTimeConversions.toCalendar(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(UTC).toInstant().toEpochMilli();
        assertEquals(expected, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone(UTC), cal.getTimeZone());
    }

    // -------------------------------------------------------------------------
    //  toSqlDate
    // -------------------------------------------------------------------------
    @Test
    public void testToSqlDate_Utc() {
        Converter converter = mockConverter(UTC);
        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(FIXED_LDT, converter);
        java.sql.Date expected = java.sql.Date.valueOf(FIXED_LDT.toLocalDate());
        assertEquals(expected, sqlDate);
    }

    // -------------------------------------------------------------------------
    //  toDate
    // -------------------------------------------------------------------------
    @Test
    public void testToDate_Utc() {
        Converter converter = mockConverter(UTC);
        Date date = LocalDateTimeConversions.toDate(FIXED_LDT, converter);
        long expected = FIXED_LDT.atZone(UTC).toInstant().toEpochMilli();
        assertEquals(expected, date.getTime());
    }

    // -------------------------------------------------------------------------
    //  toBigInteger
    // -------------------------------------------------------------------------
    @Test
    public void testToBigInteger_Utc() {
        Converter converter = mockConverter(UTC);
        BigInteger bi = LocalDateTimeConversions.toBigInteger(FIXED_LDT, converter);
        // InstantConversions.toBigInteger returns epoch milli as BigInteger
        BigInteger expected = BigInteger.valueOf(FIXED_LDT.atZone(UTC).toInstant().toEpochMilli());
        assertEquals(expected, bi);
    }

    // -------------------------------------------------------------------------
    //  toBigDecimal
    // -------------------------------------------------------------------------
    @Test
    public void testToBigDecimal_Utc() {
        Converter converter = mockConverter(UTC);
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(FIXED_LDT, converter);
        // InstantConversions.toBigDecimal returns epoch milli as BigDecimal
        BigDecimal expected = BigDecimal.valueOf(FIXED_LDT.atZone(UTC).toInstant().toEpochMilli());
        assertEquals(0, expected.compareTo(bd));
    }

    // -------------------------------------------------------------------------
    //  toYear
    // -------------------------------------------------------------------------
    @Test
    public void testToYear_Utc() {
        Converter converter = mockConverter(UTC);
        Year year = LocalDateTimeConversions.toYear(FIXED_LDT, converter);
        assertEquals(Year.of(2022), year);
    }

    // -------------------------------------------------------------------------
    //  toYearMonth
    // -------------------------------------------------------------------------
    @Test
    public void testToYearMonth_Utc() {
        Converter converter = mockConverter(UTC);
        YearMonth ym = LocalDateTimeConversions.toYearMonth(FIXED_LDT, converter);
        assertEquals(YearMonth.of(2022, 3), ym);
    }

    // -------------------------------------------------------------------------
    //  toMonthDay
    // -------------------------------------------------------------------------
    @Test
    public void testToMonthDay_Utc() {
        Converter converter = mockConverter(UTC);
        MonthDay md = LocalDateTimeConversions.toMonthDay(FIXED_LDT, converter);
        assertEquals(MonthDay.of(3, 14), md);
    }

    // -------------------------------------------------------------------------
    //  toString
    // -------------------------------------------------------------------------
    @Test
    public void testToString_Utc() {
        Converter converter = mockConverter(UTC);
        String s = LocalDateTimeConversions.toString(FIXED_LDT, converter);
        assertEquals(FIXED_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), s);
    }

    // -------------------------------------------------------------------------
    //  toMap
    // -------------------------------------------------------------------------
    @Test
    public void testToMap_Utc() {
        Converter converter = mockConverter(UTC);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocalDateTimeConversions.toMap(FIXED_LDT, converter);
        assertThat(map, hasKey("localDateTime"));
        assertEquals(FIXED_LDT.toString(), map.get("localDateTime"));
        assertEquals(1, map.size());
    }

    // -------------------------------------------------------------------------
    //  Edge case: null input (should throw NullPointerException from cast)
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        Converter converter = mockConverter(UTC);
        LocalDateTimeConversions.toZonedDateTime(null, converter);
    }
}
