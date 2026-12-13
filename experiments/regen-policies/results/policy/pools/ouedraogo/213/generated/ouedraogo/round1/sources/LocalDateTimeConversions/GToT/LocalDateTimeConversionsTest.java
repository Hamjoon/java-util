package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

@RunWith(MockitoJUnitRunner.class)
public class LocalDateTimeConversionsTest {

    // ----------------------------------------------------------------------
    // Helper objects shared by many tests
    // ----------------------------------------------------------------------
    private static final LocalDateTime SAMPLE_LDT = LocalDateTime.of(2020, Month.MAY, 15,
            10, 30, 45, 123_000_000); // 2020-05-15T10:30:45.123

    @Mock
    private Converter utcConverter;          // Converter that works in UTC
    @Mock
    private Converter nyConverter;           // Converter that works in America/New_York
    @Mock
    private ConverterOptions utcOptions;
    @Mock
    private ConverterOptions nyOptions;

    @Before
    public void setUp() {
        // ---------- UTC Converter ----------
        Mockito.when(utcConverter.getOptions()).thenReturn(utcOptions);
        Mockito.when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(utcOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // ---------- New York Converter ----------
        Mockito.when(nyConverter.getOptions()).thenReturn(nyOptions);
        Mockito.when(nyOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        Mockito.when(nyOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
    }

    // ----------------------------------------------------------------------
    // 1. toZonedDateTime
    // ----------------------------------------------------------------------
    @Test
    public void testToZonedDateTime_Utc() {
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, utcConverter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(SAMPLE_LDT, zdt.toLocalDateTime());
    }

    @Test
    public void testToZonedDateTime_NewYork() {
        ZonedDateTime zdt = LocalDateTimeConversions.toZonedDateTime(SAMPLE_LDT, nyConverter);
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(SAMPLE_LDT, zdt.toLocalDateTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        LocalDateTimeConversions.toZonedDateTime(null, utcConverter);
    }

    // ----------------------------------------------------------------------
    // 2. toOffsetDateTime
    // ----------------------------------------------------------------------
    @Test
    public void testToOffsetDateTime_Utc() {
        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, utcConverter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(SAMPLE_LDT, odt.toLocalDateTime());
    }

    @Test
    public void testToOffsetDateTime_NewYork() {
        OffsetDateTime odt = LocalDateTimeConversions.toOffsetDateTime(SAMPLE_LDT, nyConverter);
        // New York offset on 2020‑05‑15 is -04:00 (EDT)
        assertEquals(ZoneOffset.ofHours(-4), odt.getOffset());
        assertEquals(SAMPLE_LDT, odt.toLocalDateTime());
    }

    // ----------------------------------------------------------------------
    // 3. toInstant
    // ----------------------------------------------------------------------
    @Test
    public void testToInstant_Utc() {
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, utcConverter);
        Instant expected = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant();
        assertEquals(expected, instant);
    }

    @Test
    public void testToInstant_NewYork() {
        Instant instant = LocalDateTimeConversions.toInstant(SAMPLE_LDT, nyConverter);
        Instant expected = SAMPLE_LDT.atZone(ZoneId.of("America/New_York")).toInstant();
        assertEquals(expected, instant);
    }

    // ----------------------------------------------------------------------
    // 4. toLong (epoch milli)
    // ----------------------------------------------------------------------
    @Test
    public void testToLong_Utc() {
        long epochMilli = LocalDateTimeConversions.toLong(SAMPLE_LDT, utcConverter);
        long expected = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals(expected, epochMilli);
    }

    // ----------------------------------------------------------------------
    // 5. toDouble (delegates to InstantConversions.toDouble)
    //    We cannot call InstantConversions directly (not part of the supplied source),
    //    but we know the implementation returns the epoch milli as a double.
    // ----------------------------------------------------------------------
    @Test
    public void testToDouble_Utc() {
        double d = LocalDateTimeConversions.toDouble(SAMPLE_LDT, utcConverter);
        double expected = (double) LocalDateTimeConversions.toLong(SAMPLE_LDT, utcConverter);
        assertEquals(expected, d, 0.0);
    }

    // ----------------------------------------------------------------------
    // 6. toLocalDateTime
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalDateTime() {
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(SAMPLE_LDT, utcConverter);
        assertEquals(SAMPLE_LDT, result);
    }

    // ----------------------------------------------------------------------
    // 7. toLocalDate
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalDate() {
        LocalDate date = LocalDateTimeConversions.toLocalDate(SAMPLE_LDT, utcConverter);
        assertEquals(SAMPLE_LDT.toLocalDate(), date);
    }

    // ----------------------------------------------------------------------
    // 8. toLocalTime
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTime() {
        LocalTime time = LocalDateTimeConversions.toLocalTime(SAMPLE_LDT, utcConverter);
        assertEquals(SAMPLE_LDT.toLocalTime(), time);
    }

    // ----------------------------------------------------------------------
    // 9. toAtomicLong
    // ----------------------------------------------------------------------
    @Test
    public void testToAtomicLong() {
        AtomicLong atomic = LocalDateTimeConversions.toAtomicLong(SAMPLE_LDT, utcConverter);
        assertEquals(LocalDateTimeConversions.toLong(SAMPLE_LDT, utcConverter), atomic.get());
    }

    // ----------------------------------------------------------------------
    // 10. toTimestamp
    // ----------------------------------------------------------------------
    @Test
    public void testToTimestamp_Utc() {
        Timestamp ts = LocalDateTimeConversions.toTimestamp(SAMPLE_LDT, utcConverter);
        Instant expected = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant();
        assertEquals(Timestamp.from(expected), ts);
    }

    // ----------------------------------------------------------------------
    // 11. toCalendar
    // ----------------------------------------------------------------------
    @Test
    public void testToCalendar_Utc() {
        Calendar cal = LocalDateTimeConversions.toCalendar(SAMPLE_LDT, utcConverter);
        long expected = SAMPLE_LDT.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(expected, cal.getTimeInMillis());
    }

    // ----------------------------------------------------------------------
    // 12. toSqlDate
    // ----------------------------------------------------------------------
    @Test
    public void testToSqlDate_Utc() {
        java.sql.Date sqlDate = LocalDateTimeConversions.toSqlDate(SAMPLE_LDT, utcConverter);
        java.sql.Date expected = java.sql.Date.valueOf(SAMPLE_LDT.toLocalDate());
        assertEquals(expected, sqlDate);
    }

    // ----------------------------------------------------------------------
    // 13. toDate
    // ----------------------------------------------------------------------
    @Test
    public void testToDate() {
        Date date = LocalDateTimeConversions.toDate(SAMPLE_LDT, utcConverter);
        long expected = LocalDateTimeConversions.toLong(SAMPLE_LDT, utcConverter);
        assertEquals(new Date(expected), date);
    }

    // ----------------------------------------------------------------------
    // 14. toBigInteger
    // ----------------------------------------------------------------------
    @Test
    public void testToBigInteger() {
        BigInteger bi = LocalDateTimeConversions.toBigInteger(SAMPLE_LDT, utcConverter);
        // Expected: epoch milli as BigInteger (InstantConversions does the same)
        BigInteger expected = BigInteger.valueOf(LocalDateTimeConversions.toLong(SAMPLE_LDT, utcConverter));
        assertEquals(expected, bi);
    }

    // ----------------------------------------------------------------------
    // 15. toBigDecimal
    // ----------------------------------------------------------------------
    @Test
    public void testToBigDecimal() {
        BigDecimal bd = LocalDateTimeConversions.toBigDecimal(SAMPLE_LDT, utcConverter);
        BigDecimal expected = BigDecimal.valueOf(LocalDateTimeConversions.toLong(SAMPLE_LDT, utcConverter));
        assertEquals(expected, bd);
    }

    // ----------------------------------------------------------------------
    // 16. toYear
    // ----------------------------------------------------------------------
    @Test
    public void testToYear() {
        Year year = LocalDateTimeConversions.toYear(SAMPLE_LDT, utcConverter);
        assertEquals(Year.of(2020), year);
    }

    // ----------------------------------------------------------------------
    // 17. toYearMonth
    // ----------------------------------------------------------------------
    @Test
    public void testToYearMonth() {
        YearMonth ym = LocalDateTimeConversions.toYearMonth(SAMPLE_LDT, utcConverter);
        assertEquals(YearMonth.of(2020, 5), ym);
    }

    // ----------------------------------------------------------------------
    // 18. toMonthDay
    // ----------------------------------------------------------------------
    @Test
    public void testToMonthDay() {
        MonthDay md = LocalDateTimeConversions.toMonthDay(SAMPLE_LDT, utcConverter);
        assertEquals(MonthDay.of(5, 15), md);
    }

    // ----------------------------------------------------------------------
    // 19. toString
    // ----------------------------------------------------------------------
    @Test
    public void testToString() {
        String s = LocalDateTimeConversions.toString(SAMPLE_LDT, utcConverter);
        assertEquals(SAMPLE_LDT.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), s);
    }

    // ----------------------------------------------------------------------
    // 20. toMap
    // ----------------------------------------------------------------------
    @Test
    public void testToMap() {
        Map<?, ?> map = LocalDateTimeConversions.toMap(SAMPLE_LDT, utcConverter);
        assertThat(map, aMapWithSize(1));
        // The key is defined in MapConversions.LOCAL_DATE_TIME; we cannot reference it here,
        // but we can verify that the sole value equals the LocalDateTime's ISO string.
        Object value = map.values().iterator().next();
        assertEquals(SAMPLE_LDT.toString(), value);
    }

    // ----------------------------------------------------------------------
    // Edge Cases – null handling for each public method
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        LocalDateTimeConversions.toOffsetDateTime(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        LocalDateTimeConversions.toInstant(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        LocalDateTimeConversions.toLong(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        LocalDateTimeConversions.toDouble(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInput() {
        LocalDateTimeConversions.toLocalDateTime(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        LocalDateTimeConversions.toLocalDate(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput() {
        LocalDateTimeConversions.toLocalTime(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        LocalDateTimeConversions.toAtomicLong(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInput() {
        LocalDateTimeConversions.toTimestamp(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInput() {
        LocalDateTimeConversions.toCalendar(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        LocalDateTimeConversions.toSqlDate(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput() {
        LocalDateTimeConversions.toDate(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        LocalDateTimeConversions.toBigInteger(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        LocalDateTimeConversions.toBigDecimal(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToYear_NullInput() {
        LocalDateTimeConversions.toYear(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToYearMonth_NullInput() {
        LocalDateTimeConversions.toYearMonth(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMonthDay_NullInput() {
        LocalDateTimeConversions.toMonthDay(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        LocalDateTimeConversions.toString(null, utcConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        LocalDateTimeConversions.toMap(null, utcConverter);
    }
}
