package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.CalendarConversions;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DateConversionsTest {

    /** Helper to build a Converter that uses the supplied ZoneId. */
    private static Converter converterWithZone(ZoneId zone) {
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(zone);
        return new Converter(options);
    }

    /** Fixed instant used for most tests (2021‑03‑14T15:09:26.123Z). */
    private static final long FIXED_EPOCH_MILLIS = 1615734566123L;
    private static final Date FIXED_DATE = new Date(FIXED_EPOCH_MILLIS);
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");

    @Test
    public void testToZonedDateTime_Utc() {
        Converter converter = converterWithZone(UTC);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, converter);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), zdt.toInstant());
        assertEquals(UTC, zdt.getZone());
    }

    @Test
    public void testToZonedDateTime_WithDifferentZone() {
        Converter converter = converterWithZone(NEW_YORK);
        ZonedDateTime zdt = DateConversions.toZonedDateTime(FIXED_DATE, converter);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), zdt.toInstant());
        assertEquals(NEW_YORK, zdt.getZone());
    }

    @Test
    public void testToLong() {
        Converter converter = converterWithZone(UTC);
        long value = DateConversions.toLong(FIXED_DATE, converter);
        assertEquals(FIXED_EPOCH_MILLIS, value);
    }

    @Test
    public void testToDouble() {
        Converter converter = converterWithZone(UTC);
        double d = DateConversions.toDouble(FIXED_DATE, converter);
        assertEquals(FIXED_EPOCH_MILLIS / 1000.0, d, 0.0000001);
    }

    @Test
    public void testToSqlDate() {
        Converter converter = converterWithZone(UTC);
        java.sql.Date sqlDate = DateConversions.toSqlDate(FIXED_DATE, converter);
        LocalDate expected = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(UTC).toLocalDate();
        assertEquals(expected, sqlDate.toLocalDate());
    }

    @Test
    public void testToDate_ReturnsEqualButDistinctInstance() {
        Converter converter = converterWithZone(UTC);
        Date result = DateConversions.toDate(FIXED_DATE, converter);
        assertEquals(FIXED_EPOCH_MILLIS, result.getTime());
        assertNotSame(FIXED_DATE, result);
    }

    @Test
    public void testToTimestamp() {
        Converter converter = converterWithZone(UTC);
        Timestamp ts = DateConversions.toTimestamp(FIXED_DATE, converter);
        assertEquals(FIXED_EPOCH_MILLIS, ts.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter converter = converterWithZone(UTC);
        Calendar cal = DateConversions.toCalendar(FIXED_DATE, converter);
        assertEquals(FIXED_EPOCH_MILLIS, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone(UTC), cal.getTimeZone());
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = converterWithZone(UTC);
        BigDecimal bd = DateConversions.toBigDecimal(FIXED_DATE, converter);
        // Expected calculation mirrors the implementation
        BigDecimal expected = new BigDecimal(FIXED_EPOCH_MILLIS)
                .divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);
        assertEquals(0, bd.compareTo(expected));
        assertEquals(9, bd.scale());
    }

    @Test
    public void testToInstant_WithUtilDate() {
        Converter converter = converterWithZone(UTC);
        Instant instant = DateConversions.toInstant(FIXED_DATE, converter);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToInstant_WithSqlDate() {
        Converter converter = converterWithZone(UTC);
        java.sql.Date sqlDate = new java.sql.Date(FIXED_EPOCH_MILLIS);
        Instant instant = DateConversions.toInstant(sqlDate, converter);
        assertEquals(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = converterWithZone(NEW_YORK);
        OffsetDateTime odt = DateConversions.toOffsetDateTime(FIXED_DATE, converter);
        OffsetDateTime expected = DateConversions.toInstant(FIXED_DATE, converter)
                .atZone(NEW_YORK).toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = converterWithZone(UTC);
        LocalDateTime ldt = DateConversions.toLocalDateTime(FIXED_DATE, converter);
        LocalDateTime expected = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(UTC).toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToLocalDate() {
        Converter converter = converterWithZone(UTC);
        LocalDate ld = DateConversions.toLocalDate(FIXED_DATE, converter);
        LocalDate expected = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(UTC).toLocalDate();
        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalTime() {
        Converter converter = converterWithZone(UTC);
        LocalTime lt = DateConversions.toLocalTime(FIXED_DATE, converter);
        LocalTime expected = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(UTC).toLocalTime();
        assertEquals(expected, lt);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = converterWithZone(UTC);
        BigInteger bi = DateConversions.toBigInteger(FIXED_DATE, converter);
        Instant instant = DateConversions.toInstant(FIXED_DATE, converter);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        assertEquals(expected, bi);
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = converterWithZone(UTC);
        AtomicLong al = DateConversions.toAtomicLong(FIXED_DATE, converter);
        assertEquals(FIXED_EPOCH_MILLIS, al.get());
    }

    @Test
    public void testToYear() {
        Converter converter = converterWithZone(UTC);
        Year year = DateConversions.toYear(FIXED_DATE, converter);
        Year expected = Year.from(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(UTC).toLocalDate());
        assertEquals(expected, year);
    }

    @Test
    public void testToYearMonth() {
        Converter converter = converterWithZone(UTC);
        YearMonth ym = DateConversions.toYearMonth(FIXED_DATE, converter);
        YearMonth expected = YearMonth.from(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(UTC).toLocalDate());
        assertEquals(expected, ym);
    }

    @Test
    public void testToMonthDay() {
        Converter converter = converterWithZone(UTC);
        MonthDay md = DateConversions.toMonthDay(FIXED_DATE, converter);
        MonthDay expected = MonthDay.from(Instant.ofEpochMilli(FIXED_EPOCH_MILLIS).atZone(UTC).toLocalDate());
        assertEquals(expected, md);
    }

    @Test
    public void testToString_FormatsWithThreeFractionDigits() {
        Converter converter = converterWithZone(UTC);
        String formatted = DateConversions.toString(FIXED_DATE, converter);
        // The formatter is defined in the class; we can reuse it to compute expected.
        String expected = DateConversions.MILLIS_FMT.format(FIXED_DATE.toInstant());
        assertEquals(expected, formatted);
        // Verify the pattern contains exactly three decimal places and ends with 'Z'
        assertTrue(formatted.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z"));
    }

    @Test
    public void testToMap_ContainsDateKey() {
        Converter converter = converterWithZone(UTC);
        Map<String, Object> map = DateConversions.toMap(FIXED_DATE, converter);
        assertThat(map, aMapWithSize(1));
        assertTrue(map.containsKey(MapConversions.DATE));
        assertEquals(DateConversions.toString(FIXED_DATE, converter), map.get(MapConversions.DATE));
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInputThrows() {
        Converter converter = converterWithZone(UTC);
        DateConversions.toZonedDateTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInputThrows() {
        Converter converter = converterWithZone(UTC);
        DateConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInputThrows() {
        Converter converter = converterWithZone(UTC);
        DateConversions.toString(null, converter);
    }
}
