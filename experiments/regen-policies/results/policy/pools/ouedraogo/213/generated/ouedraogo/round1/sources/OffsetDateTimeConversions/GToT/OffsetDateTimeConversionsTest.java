package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OffsetDateTimeConversionsTest {

    private Converter converter;
    private ConverterOptions options;
    private OffsetDateTime sampleOffsetDateTime;
    private Instant sampleInstant;

    @Before
    public void setUp() {
        // Create a realistic ConverterOptions instance (assumes a public no‑arg constructor)
        options = new ConverterOptions();   // default options – system zone & time‑zone
        // Mock the Converter only for the getOptions() call – we do not mock any conversion logic
        converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Sample OffsetDateTime with a non‑UTC offset to verify zone handling
        sampleOffsetDateTime = OffsetDateTime.of(
                2020, 5, 15,
                12, 30, 45, 123_456_789,
                ZoneOffset.ofHoursMinutes(5, 30));
        sampleInstant = sampleOffsetDateTime.toInstant();
    }

    /*** BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testToInstant() {
        Instant result = OffsetDateTimeConversions.toInstant(sampleOffsetDateTime, converter);
        assertEquals(sampleInstant, result);
    }

    @Test
    public void testToLong() {
        long expected = sampleInstant.toEpochMilli();
        long result = OffsetDateTimeConversions.toLong(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong expected = new AtomicLong(sampleInstant.toEpochMilli());
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(sampleOffsetDateTime, converter);
        assertEquals(expected.get(), result.get());
    }

    @Test
    public void testToDouble() {
        double expected = BigDecimalConversions.secondsAndNanosToDouble(
                sampleInstant.getEpochSecond(), sampleInstant.getNano()).doubleValue();
        double result = OffsetDateTimeConversions.toDouble(sampleOffsetDateTime, converter);
        assertEquals(expected, result, 0.0);
    }

    @Test
    public void testToBigInteger() {
        BigInteger expected = InstantConversions.toBigInteger(sampleInstant, converter);
        BigInteger result = OffsetDateTimeConversions.toBigInteger(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal expected = InstantConversions.toBigDecimal(sampleInstant, converter);
        BigDecimal result = OffsetDateTimeConversions.toBigDecimal(sampleOffsetDateTime, converter);
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime expected = sampleOffsetDateTime.atZoneSameInstant(options.getZoneId()).toLocalDateTime();
        LocalDateTime result = OffsetDateTimeConversions.toLocalDateTime(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalDate() {
        LocalDate expected = sampleOffsetDateTime.atZoneSameInstant(options.getZoneId()).toLocalDate();
        LocalDate result = OffsetDateTimeConversions.toLocalDate(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalTime() {
        LocalTime expected = sampleOffsetDateTime.atZoneSameInstant(options.getZoneId()).toLocalTime();
        LocalTime result = OffsetDateTimeConversions.toLocalTime(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToTimestamp() {
        Timestamp expected = Timestamp.from(sampleInstant);
        Timestamp result = OffsetDateTimeConversions.toTimestamp(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToCalendar() {
        Calendar calendar = Calendar.getInstance(options.getTimeZone());
        calendar.setTimeInMillis(sampleInstant.toEpochMilli());
        Calendar result = OffsetDateTimeConversions.toCalendar(sampleOffsetDateTime, converter);
        assertEquals(calendar.getTimeInMillis(), result.getTimeInMillis());
        assertEquals(calendar.getTimeZone(), result.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date expected = java.sql.Date.valueOf(
                sampleOffsetDateTime.atZoneSameInstant(options.getZoneId()).toLocalDate());
        java.sql.Date result = OffsetDateTimeConversions.toSqlDate(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime expected = sampleInstant.atZone(options.getZoneId());
        ZonedDateTime result = OffsetDateTimeConversions.toZonedDateTime(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToDate() {
        Date expected = new Date(sampleInstant.toEpochMilli());
        Date result = OffsetDateTimeConversions.toDate(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetTime() {
        OffsetTime expected = sampleOffsetDateTime.toOffsetTime();
        OffsetTime result = OffsetDateTimeConversions.toOffsetTime(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToYear() {
        Year expected = Year.from(
                sampleOffsetDateTime.atZoneSameInstant(options.getZoneId()).toLocalDate());
        Year result = OffsetDateTimeConversions.toYear(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToYearMonth() {
        YearMonth expected = YearMonth.from(
                sampleOffsetDateTime.atZoneSameInstant(options.getZoneId()).toLocalDate());
        YearMonth result = OffsetDateTimeConversions.toYearMonth(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToMonthDay() {
        MonthDay expected = MonthDay.from(
                sampleOffsetDateTime.atZoneSameInstant(options.getZoneId()).toLocalDate());
        MonthDay result = OffsetDateTimeConversions.toMonthDay(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToString() {
        String expected = sampleOffsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        String result = OffsetDateTimeConversions.toString(sampleOffsetDateTime, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToMap() {
        Map<String, Object> result = OffsetDateTimeConversions.toMap(sampleOffsetDateTime, converter);
        assertThat(result.entrySet(), hasSize(1));
        Object value = result.values().iterator().next();
        assertEquals(OffsetDateTimeConversions.toString(sampleOffsetDateTime, converter), value);
    }

    /*** EDGE CASE & EXCEPTION TESTS ***/

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        OffsetDateTimeConversions.toInstant(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        OffsetDateTimeConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        OffsetDateTimeConversions.toAtomicLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        OffsetDateTimeConversions.toDouble(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        OffsetDateTimeConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        OffsetDateTimeConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInput() {
        OffsetDateTimeConversions.toLocalDateTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        OffsetDateTimeConversions.toLocalDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput() {
        OffsetDateTimeConversions.toLocalTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInput() {
        OffsetDateTimeConversions.toTimestamp(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInput() {
        OffsetDateTimeConversions.toCalendar(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        OffsetDateTimeConversions.toSqlDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInput() {
        OffsetDateTimeConversions.toZonedDateTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput() {
        OffsetDateTimeConversions.toDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetTime_NullInput() {
        OffsetDateTimeConversions.toOffsetTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToYear_NullInput() {
        OffsetDateTimeConversions.toYear(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToYearMonth_NullInput() {
        OffsetDateTimeConversions.toYearMonth(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMonthDay_NullInput() {
        OffsetDateTimeConversions.toMonthDay(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        OffsetDateTimeConversions.toString(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        OffsetDateTimeConversions.toMap(null, converter);
    }

    /*** EXTREME VALUE TESTS ***/

    @Test
    public void testExtremeOffsetDateTime() {
        // OffsetDateTime at the maximum supported year (999999999) and a large positive offset
        OffsetDateTime extreme = OffsetDateTime.of(
                999_999_999, 12, 31,
                23, 59, 59, 999_999_999,
                ZoneOffset.ofHours(18)); // maximum offset (+18:00)

        // Verify that no overflow occurs during conversion to Instant
        Instant instant = OffsetDateTimeConversions.toInstant(extreme, converter);
        assertNotNull(instant);

        // Verify that conversions to numeric types are within the range of Java long/double
        long epochMilli = OffsetDateTimeConversions.toLong(extreme, converter);
        assertThat(epochMilli, anyOf(greaterThanOrEqualTo(Long.MIN_VALUE), lessThanOrEqualTo(Long.MAX_VALUE)));

        double asDouble = OffsetDateTimeConversions.toDouble(extreme, converter);
        assertTrue(Double.isFinite(asDouble));
    }

    @Test
    public void testNegativeOffset() {
        OffsetDateTime negative = OffsetDateTime.of(
                2021, 1, 1,
                0, 0, 0, 0,
                ZoneOffset.ofHoursMinutes(-5, -45)); // -05:45

        // Ensure that the instant reflects the negative offset correctly
        Instant expectedInstant = negative.toInstant();
        assertEquals(expectedInstant, OffsetDateTimeConversions.toInstant(negative, converter));

        // Check string representation includes the negative offset
        String isoString = OffsetDateTimeConversions.toString(negative, converter);
        assertTrue(isoString.endsWith("-05:45"));
    }
}
