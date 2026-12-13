package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DateConversionsTest {

    /** Helper to create a Converter with default options (system default ZoneId). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /** Returns the ZoneId used by the default Converter. */
    private static ZoneId getZoneId(Converter converter) {
        return converter.getOptions().getZoneId();
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_632_072_800_123L); // 2021‑10‑01T00:00:00.123Z

        ZonedDateTime expected = Instant.ofEpochMilli(date.getTime()).atZone(zone);
        ZonedDateTime actual = DateConversions.toZonedDateTime(date, converter);

        assertEquals(expected.toInstant(), actual.toInstant());
        assertEquals(expected.getZone(), actual.getZone());
    }

    @Test
    public void testToLong() {
        Converter converter = defaultConverter();
        Date date = new Date(123456789L);
        long expected = date.getTime();
        long actual = DateConversions.toLong(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        Converter converter = defaultConverter();
        Date date = new Date(1_500L); // 1.5 seconds
        double expected = date.getTime() / 1000.0;
        double actual = DateConversions.toDouble(date, converter);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToSqlDate() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        // 2022‑01‑15 08:30:45.000 UTC
        Date date = new Date(1642235445000L);
        java.sql.Date sqlDate = DateConversions.toSqlDate(date, converter);

        LocalDate expected = Instant.ofEpochMilli(date.getTime())
                .atZone(zone)
                .toLocalDate();

        assertEquals(expected, sqlDate.toLocalDate());
    }

    @Test
    public void testToDate() {
        Converter converter = defaultConverter();
        Date original = new Date(987654321L);
        Date copy = DateConversions.toDate(original, converter);
        assertNotSame(original, copy);
        assertEquals(original.getTime(), copy.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = defaultConverter();
        Date date = new Date(555555555L);
        Timestamp ts = DateConversions.toTimestamp(date, converter);
        assertEquals(date.getTime(), ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter converter = defaultConverter();
        Date date = new Date(1_000_000L);
        Calendar cal = DateConversions.toCalendar(date, converter);
        assertEquals(date.getTime(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = defaultConverter();
        Date date = new Date(1_234_567_890L); // 1.23456789 seconds
        // Assume BigDecimalConversions.GRAND == 1_000_000_000 (seconds → nanos)
        BigDecimal expected = new BigDecimal(date.getTime())
                .divide(BigDecimal.valueOf(1_000_000_000L), 9, RoundingMode.DOWN);
        BigDecimal actual = DateConversions.toBigDecimal(date, converter);
        assertEquals(expected, actual);
        assertEquals(9, actual.scale());
    }

    @Test
    public void testToInstant_regularDate() {
        Converter converter = defaultConverter();
        Date date = new Date(2_000L);
        Instant instant = DateConversions.toInstant(date, converter);
        assertEquals(date.toInstant(), instant);
    }

    @Test
    public void testToInstant_sqlDate() {
        Converter converter = defaultConverter();
        java.sql.Date sqlDate = new java.sql.Date(3_000L);
        Instant instant = DateConversions.toInstant(sqlDate, converter);
        assertEquals(new java.util.Date(sqlDate.getTime()).toInstant(), instant);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_600_000_000_000L);
        OffsetDateTime odt = DateConversions.toOffsetDateTime(date, converter);
        Instant expectedInstant = Instant.ofEpochMilli(date.getTime());
        assertEquals(expectedInstant, odt.toInstant());
        assertEquals(zone.getRules().getOffset(expectedInstant), odt.getOffset());
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_600_000_000_123L);
        LocalDateTime expected = Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDateTime();
        LocalDateTime actual = DateConversions.toLocalDateTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_600_000_000_123L);
        LocalDate expected = Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDate();
        LocalDate actual = DateConversions.toLocalDate(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_600_000_000_123L);
        LocalTime expected = LocalDateTime.ofInstant(date.toInstant(), zone).toLocalTime();
        LocalTime actual = DateConversions.toLocalTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = defaultConverter();
        Date date = new Date(1_600_000_000_123L);
        BigInteger bi = DateConversions.toBigInteger(date, converter);
        assertNotNull(bi);
        // Verify that the BigInteger represents the same epoch milliseconds when converted back.
        Instant instant = Instant.ofEpochMilli(bi.longValue());
        assertEquals(date.toInstant(), instant);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = defaultConverter();
        Date date = new Date(42L);
        AtomicLong al = DateConversions.toAtomicLong(date, converter);
        assertEquals(date.getTime(), al.get());
    }

    @Test
    public void testToYear() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_600_000_000_123L); // 2020‑09‑13…
        Year expected = Year.from(Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDate());
        Year actual = DateConversions.toYear(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToYearMonth() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_600_000_000_123L);
        YearMonth expected = YearMonth.from(Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDate());
        YearMonth actual = DateConversions.toYearMonth(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMonthDay() {
        Converter converter = defaultConverter();
        ZoneId zone = getZoneId(converter);
        Date date = new Date(1_600_000_000_123L);
        MonthDay expected = MonthDay.from(Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDate());
        MonthDay actual = DateConversions.toMonthDay(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToStringFormatting() {
        Converter converter = defaultConverter();
        Date date = new Date(1_600_000_000_123L);
        String formatted = DateConversions.toString(date, converter);
        // The formatter forces exactly three decimal places for the fractional second.
        Instant instant = date.toInstant();
        String expected = DateConversions.MILLIS_FMT.format(instant);
        assertEquals(expected, formatted);
    }

    @Test
    public void testToMap() {
        Converter converter = defaultConverter();
        Date date = new Date(1_600_000_000_123L);
        Map<String, Object> map = DateConversions.toMap(date, converter);
        assertEquals(1, map.size());
        Object value = map.values().iterator().next();
        assertEquals(DateConversions.toString(date, converter), value);
    }
}
