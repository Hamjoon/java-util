package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DateConversionsTest {

    /** Helper to build a Converter that uses UTC for all zone‑related operations. */
    private static Converter utcConverter() {
        // The public API of ConverterOptions is not shown, but it is reasonable to assume a
        // default constructor and a setter for the ZoneId exist.
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.of("UTC"));
        return new Converter(options);
    }

    /** A deterministic instant used across all tests (2023‑01‑02T03:04:05.006Z). */
    private static final long FIXED_EPOCH_MILLIS = Instant.parse("2023-01-02T03:04:05.006Z").toEpochMilli();

    private static final java.util.Date FIXED_DATE = new java.util.Date(FIXED_EPOCH_MILLIS);

    @Test
    public void testToZonedDateTime() {
        Converter conv = utcConverter();
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, conv);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2023, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(2, zdt.getDayOfMonth());
        assertEquals(3, zdt.getHour());
        assertEquals(4, zdt.getMinute());
        assertEquals(5, zdt.getSecond());
        assertEquals(6, zdt.getNano() / 1_000_000);
    }

    @Test
    public void testToLong() {
        Converter conv = utcConverter();
        long millis = DateConversions.toLong(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, millis);
    }

    @Test
    public void testToDouble() {
        Converter conv = utcConverter();
        double seconds = DateConversions.toDouble(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS / 1000.0, seconds, 0.000001);
    }

    @Test
    public void testToSqlDate() {
        Converter conv = utcConverter();
        Date sqlDate = DateConversions.toSqlDate(FIXED_DATE, conv);
        // java.sql.Date represents only the date part, time is truncated.
        assertEquals("2023-01-02", sqlDate.toString());
    }

    @Test
    public void testToDate() {
        Converter conv = utcConverter();
        java.util.Date date = DateConversions.toDate(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, date.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter conv = utcConverter();
        Timestamp ts = DateConversions.toTimestamp(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, ts.getTime());
        // Timestamp holds nanos as well; verify they are preserved.
        assertEquals(6_000_000, ts.getNanos());
    }

    @Test
    public void testToCalendar() {
        Converter conv = utcConverter();
        Calendar cal = DateConversions.toCalendar(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, cal.getTimeInMillis());
        assertEquals(ZoneId.of("UTC"), cal.getTimeZone().toZoneId());
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = utcConverter();
        BigDecimal bd = DateConversions.toBigDecimal(FIXED_DATE, conv);
        // The conversion divides by 1_000_000_000 (BigDecimalConversions.GRAND) with 9 scale.
        BigDecimal expected = new BigDecimal(FIXED_EPOCH_MILLIS)
                .divide(new BigDecimal("1000000000"), 9, java.math.RoundingMode.DOWN);
        assertEquals(0, bd.compareTo(expected));
        assertEquals(9, bd.scale());
    }

    @Test
    public void testToInstant_WithUtilDate() {
        Converter conv = utcConverter();
        Instant instant = DateConversions.toInstant(FIXED_DATE, conv);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToInstant_WithSqlDate() {
        Converter conv = utcConverter();
        java.sql.Date sqlDate = new java.sql.Date(FIXED_EPOCH_MILLIS);
        Instant instant = DateConversions.toInstant(sqlDate, conv);
        // sqlDate is a subclass of java.util.Date, but the method creates a new java.util.Date
        // to avoid the “date only” semantics.
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = utcConverter();
        OffsetDateTime odt = DateConversions.toOffsetDateTime(FIXED_DATE, conv);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(2023, odt.getYear());
        assertEquals(1, odt.getMonthValue());
        assertEquals(2, odt.getDayOfMonth());
        assertEquals(3, odt.getHour());
        assertEquals(4, odt.getMinute());
        assertEquals(5, odt.getSecond());
        assertEquals(6, odt.getNano() / 1_000_000);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = utcConverter();
        LocalDateTime ldt = DateConversions.toLocalDateTime(FIXED_DATE, conv);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), ZoneId.of("UTC")), ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = utcConverter();
        LocalDate ld = DateConversions.toLocalDate(FIXED_DATE, conv);
        assertEquals(LocalDate.of(2023, 1, 2), ld);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = utcConverter();
        LocalTime lt = DateConversions.toLocalTime(FIXED_DATE, conv);
        assertEquals(LocalTime.of(3, 4, 5, 6_000_000), lt);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = utcConverter();
        // The exact conversion performed by InstantConversions.toBigInteger is not visible,
        // but we can assert that the result is non‑null and equals the epoch seconds as a BigInteger.
        Instant instant = DateConversions.toInstant(FIXED_DATE, conv);
        BigInteger bi = DateConversions.toBigInteger(FIXED_DATE, conv);
        assertNotNull(bi);
        // Assuming InstantConversions.toBigInteger returns the epoch seconds.
        assertEquals(BigInteger.valueOf(instant.getEpochSecond()), bi);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = utcConverter();
        AtomicLong al = DateConversions.toAtomicLong(FIXED_DATE, conv);
        assertEquals(FIXED_EPOCH_MILLIS, al.get());
    }

    @Test
    public void testToYear() {
        Converter conv = utcConverter();
        Year year = DateConversions.toYear(FIXED_DATE, conv);
        assertEquals(Year.of(2023), year);
    }

    @Test
    public void testToYearMonth() {
        Converter conv = utcConverter();
        YearMonth ym = DateConversions.toYearMonth(FIXED_DATE, conv);
        assertEquals(YearMonth.of(2023, 1), ym);
    }

    @Test
    public void testToMonthDay() {
        Converter conv = utcConverter();
        MonthDay md = DateConversions.toMonthDay(FIXED_DATE, conv);
        assertEquals(MonthDay.of(1, 2), md);
    }

    @Test
    public void testToStringFormatting() {
        Converter conv = utcConverter();
        String formatted = DateConversions.toString(FIXED_DATE, conv);
        // The formatter forces exactly three decimal places for the fraction of a second.
        DateTimeFormatter fmt = DateConversions.MILLIS_FMT;
        String expected = fmt.format(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS));
        assertEquals(expected, formatted);
        // Verify the pattern contains a trailing ".006"
        assertTrue(formatted.endsWith(".006Z"));
    }

    @Test
    public void testToMap() {
        Converter conv = utcConverter();
        Map<String, Object> map = DateConversions.toMap(FIXED_DATE, conv);
        assertNotNull(map);
        assertEquals(1, map.size());
        // MapConversions.DATE is a constant string, but we can safely check the only key.
        String key = map.keySet().iterator().next();
        assertEquals(DateConversions.toString(FIXED_DATE, conv), map.get(key));
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsException() {
        Converter conv = utcConverter();
        // All conversion methods cast the input to Date; passing null should NPE.
        DateConversions.toLong(null, conv);
    }
}
