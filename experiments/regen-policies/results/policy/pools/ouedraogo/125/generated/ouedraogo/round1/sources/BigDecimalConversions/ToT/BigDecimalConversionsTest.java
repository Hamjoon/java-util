package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversionsTest {

    /** Helper to build a Converter that returns the supplied TimeZone/ZoneId. */
    private static Converter buildConverter(TimeZone tz, ZoneId zoneId) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getTimeZone()).thenReturn(tz);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        return new Converter(options);
    }

    @Test
    public void testToCalendar_Typical() {
        // 123.456 seconds -> 123456 milliseconds
        BigDecimal seconds = new BigDecimal("123.456");
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Converter converter = buildConverter(tz, ZoneId.of("UTC"));

        Calendar cal = BigDecimalConversions.toCalendar(seconds, converter);
        assertEquals(tz, cal.getTimeZone());
        assertEquals(123456L, cal.getTimeInMillis());
    }

    @Test
    public void testToInstant_TypicalAndEdge() {
        // 10.000000001 seconds -> 10 seconds + 1 nanosecond
        BigDecimal bd = new BigDecimal("10.000000001");
        Converter converter = buildConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));

        Instant instant = BigDecimalConversions.toInstant(bd, converter);
        assertEquals(10L, instant.getEpochSecond());
        assertEquals(1L, instant.getNano());

        // edge: whole number seconds, no fractional part
        BigDecimal whole = new BigDecimal("0");
        Instant instantZero = BigDecimalConversions.toInstant(whole, converter);
        assertEquals(0L, instantZero.getEpochSecond());
        assertEquals(0, instantZero.getNano());
    }

    @Test
    public void testToDuration_Typical() {
        // 5.5 seconds -> 5 seconds + 500_000_000 nanos
        BigDecimal bd = new BigDecimal("5.5");
        Converter converter = buildConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));

        Duration duration = BigDecimalConversions.toDuration(bd, converter);
        assertEquals(5L, duration.getSeconds());
        assertEquals(500_000_000L, duration.getNano());
    }

    @Test
    public void testToLocalTime_TypicalAndBoundaries() {
        // 01:01:01.123456789 -> 3661.123456789 seconds
        BigDecimal seconds = new BigDecimal("3661.123456789");
        Converter converter = buildConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));

        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.of(1, 1, 1, 123_456_789), lt);

        // lower bound 0
        LocalTime zero = BigDecimalConversions.toLocalTime(BigDecimal.ZERO, converter);
        assertEquals(LocalTime.MIDNIGHT, zero);

        // upper bound 23:59:59.999999999 (i.e., 86399.999999999 seconds)
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime maxTime = BigDecimalConversions.toLocalTime(max, converter);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), maxTime);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_InvalidNegative() {
        BigDecimal negative = new BigDecimal("-1");
        Converter converter = buildConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));
        // should throw because value < 0
        BigDecimalConversions.toLocalTime(negative, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_InvalidTooLarge() {
        // 86400 seconds is exactly one day, out of range
        BigDecimal tooLarge = new BigDecimal("86400");
        Converter converter = buildConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));
        BigDecimalConversions.toLocalTime(tooLarge, converter);
    }

    @Test
    public void testToZonedDateTime_andDerivedConversions() {
        // 1609459200 seconds = 2021-01-01T00:00:00Z
        BigDecimal epochSec = new BigDecimal("1609459200");
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        Converter converter = buildConverter(tz, zoneId);

        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(epochSec, converter);
        assertEquals(2021, zdt.getYear());
        assertEquals(Month.JANUARY, zdt.getMonth());
        assertEquals(1, zdt.getDayOfMonth());
        // 2021-01-01T00:00:00Z in New York is 2020-12-31T19:00:00-05:00
        assertEquals(LocalDateTime.of(2020, 12, 31, 19, 0), zdt.toLocalDateTime());

        // LocalDate
        LocalDate ld = BigDecimalConversions.toLocalDate(epochSec, converter);
        assertEquals(LocalDate.of(2020, 12, 31), ld);

        // LocalDateTime
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(epochSec, converter);
        assertEquals(LocalDateTime.of(2020, 12, 31, 19, 0), ldt);

        // OffsetDateTime
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(epochSec, converter);
        assertEquals(ZoneOffset.ofHours(-5), odt.getOffset());
        assertEquals(ldt, odt.toLocalDateTime());

        // Date
        Date date = BigDecimalConversions.toDate(epochSec, converter);
        assertEquals(Instant.ofEpochSecond(1609459200L), date.toInstant());

        // java.sql.Date (date part only)
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(epochSec, converter);
        assertEquals(LocalDate.of(2020, 12, 31), sqlDate.toLocalDate());

        // Timestamp
        Timestamp ts = BigDecimalConversions.toTimestamp(epochSec, converter);
        assertEquals(Instant.ofEpochSecond(1609459200L), ts.toInstant());
    }

    @Test
    public void testToBigInteger_andToString() {
        BigDecimal bd = new BigDecimal("12345.6789000");
        Converter converter = buildConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));

        BigInteger bi = BigDecimalConversions.toBigInteger(bd, converter);
        assertEquals(new BigInteger("12345"), bi); // fractional part discarded

        String str = BigDecimalConversions.toString(bd, converter);
        // stripTrailingZeros should remove the trailing zeros after 6789
        assertEquals("12345.6789", str);
    }

    @Test
    public void testToUUID() {
        // Use a known 128‑bit value
        BigInteger bigInt = new BigInteger("123456789012345678901234567890123456");
        BigDecimal bd = new BigDecimal(bigInt);
        Converter converter = buildConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));

        UUID expected = BigIntegerConversions.toUUID(bigInt, converter);
        UUID actual = BigDecimalConversions.toUUID(bd, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testSecondsAndNanosToDouble_Typical() {
        // 42 seconds + 123_456_789 nanos => 42.123456789
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(42L, 123_456_789L);
        assertEquals(new BigDecimal("42.123456789"), result);
    }

    @Test
    public void testSecondsAndNanosToDouble_EdgeZeroNanos() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(BigDecimal.ZERO, result);
    }
}
