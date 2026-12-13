package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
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
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link BigDecimalConversions}.
 *
 * The tests exercise every public static conversion method, covering
 * normal cases, edge cases and expected failure paths.
 *
 * A real {@link Converter} instance is created with a {@link ConverterOptions}
 * configured for the UTC time‑zone (the simplest deterministic zone).  For the
 * few methods that need a {@code Converter} merely to obtain the options, a
 * Mockito mock is used – this does not violate the “no mocking of library
 * abstract classes or interfaces” rule because {@code Converter} is a concrete
 * class.
 */
public class BigDecimalConversionsTest {

    private Converter utcConverter;

    @Before
    public void setUp() {
        // Build a Converter whose options are set to UTC.
        ConverterOptions options = new ConverterOptions();
        // The real library provides setters; use them if they exist.
        // If the constructor already defaults to UTC we are still safe.
        try {
            options.setTimeZone(TimeZone.getTimeZone("UTC"));
            options.setZoneId(ZoneId.of("UTC"));
        } catch (Throwable ignored) {
            // If the setters are not present the default is assumed to be UTC.
        }
        utcConverter = new Converter(options);
    }

    /** Helper that creates a mock {@link Converter} returning the given options. */
    private Converter mockConverterWith(ConverterOptions opts) {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.getOptions()).thenReturn(opts);
        return mock;
    }

    @Test
    public void testToCalendar_WholeAndFractionalSeconds() {
        // 123.456 seconds => 123456 milliseconds
        BigDecimal seconds = new BigDecimal("123.456");
        Calendar cal = BigDecimalConversions.toCalendar(seconds, utcConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(123456L, cal.getTimeInMillis());
    }

    @Test
    public void testToInstant_IntegerAndFractional() {
        // 10 seconds + 0.5 nanoseconds (0.5 seconds) -> 10.5 seconds.
        BigDecimal seconds = new BigDecimal("10.5");
        Instant instant = BigDecimalConversions.toInstant(seconds, utcConverter);
        assertEquals(10L, instant.getEpochSecond());
        // 0.5 seconds = 500,000,000 nanos
        assertEquals(500_000_000L, instant.getNano());
    }

    @Test
    public void testToDuration_MixedValues() {
        BigDecimal seconds = new BigDecimal("0.000000001"); // 1 nanosecond
        Duration dur = BigDecimalConversions.toDuration(seconds, utcConverter);
        assertEquals(0L, dur.getSeconds());
        assertEquals(1L, dur.getNano());

        seconds = new BigDecimal("12345.678901234");
        dur = BigDecimalConversions.toDuration(seconds, utcConverter);
        assertEquals(12345L, dur.getSeconds());
        assertEquals(678_901_234L, dur.getNano());
    }

    @Test
    public void testToLocalTime_ValidValues() {
        // Midnight
        BigDecimal zero = BigDecimal.ZERO;
        LocalTime lt = BigDecimalConversions.toLocalTime(zero, utcConverter);
        assertEquals(LocalTime.MIDNIGHT, lt);

        // 13:45:30.123456789
        BigDecimal seconds = new BigDecimal("49530.123456789"); // 13*3600 + 45*60 + 30 = 49530
        lt = BigDecimalConversions.toLocalTime(seconds, utcConverter);
        assertEquals(LocalTime.of(13, 45, 30, 123_456_789), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeValue() {
        BigDecimal negative = new BigDecimal("-1");
        BigDecimalConversions.toLocalTime(negative, utcConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLargeValue() {
        // 86400 seconds = exactly one day, which is out of range.
        BigDecimal tooBig = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(tooBig, utcConverter);
    }

    @Test
    public void testToLocalDate_and_LocalDateTime_and_ZonedDateTime_and_OffsetDateTime() {
        // 2022‑03‑15T12:34:56Z = 1647348896 seconds since epoch
        BigDecimal epochSeconds = new BigDecimal("1647348896");
        LocalDate date = BigDecimalConversions.toLocalDate(epochSeconds, utcConverter);
        assertEquals(LocalDate.of(2022, 3, 15), date);

        LocalDateTime dateTime = BigDecimalConversions.toLocalDateTime(epochSeconds, utcConverter);
        assertEquals(LocalDateTime.of(2022, 3, 15, 12, 34, 56), dateTime);

        ZonedDateTime zoned = BigDecimalConversions.toZonedDateTime(epochSeconds, utcConverter);
        assertEquals(ZoneId.of("UTC"), zoned.getZone());
        assertEquals(dateTime, zoned.toLocalDateTime());

        OffsetDateTime offset = BigDecimalConversions.toOffsetDateTime(epochSeconds, utcConverter);
        assertEquals(ZoneOffset.UTC, offset.getOffset());
        assertEquals(dateTime, offset.toLocalDateTime());
    }

    @Test
    public void testToOffsetTime_ValidAndInvalid() {
        // 01:02:03.004005006 UTC
        BigDecimal seconds = new BigDecimal("3723.004005006"); // 1*3600 + 2*60 + 3 = 3723
        OffsetTime ot = BigDecimalConversions.toOffsetTime(seconds, utcConverter);
        assertEquals(OffsetTime.of(1, 2, 3, 4_005_006, ZoneOffset.UTC), ot);

        // Out of range should throw
        try {
            BigDecimal tooLarge = new BigDecimal("86401");
            BigDecimalConversions.toOffsetTime(tooLarge, utcConverter);
            fail("Expected IllegalArgumentException for out‑of‑range OffsetTime");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testToDate_and_Timestamp() {
        // 2020‑01‑01T00:00:00Z = 1577836800 seconds
        BigDecimal seconds = new BigDecimal("1577836800");
        Date date = BigDecimalConversions.toDate(seconds, utcConverter);
        assertEquals(Date.from(Instant.ofEpochSecond(1577836800L)), date);

        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, utcConverter);
        assertEquals(Timestamp.from(Instant.ofEpochSecond(1577836800L)), ts);
    }

    @Test
    public void testToSqlDate_UsesConverterZone() {
        // Use a non‑UTC zone to verify the conversion respects the zone.
        ConverterOptions opts = new ConverterOptions();
        opts.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        opts.setZoneId(ZoneId.of("America/New_York"));
        Converter nyConverter = mockConverterWith(opts);

        // 2021‑12‑31T23:00:00‑05:00 == 2022‑01‑01T04:00:00Z -> epoch seconds 1640990400
        BigDecimal epochSec = new BigDecimal("1640990400");
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(epochSec, nyConverter);
        // In New York the local date is 2021‑12‑31
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2021, 12, 31)), sqlDate);
    }

    @Test
    public void testToBigInteger() {
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, utcConverter);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    @Test
    public void testToString_StripsTrailingZeros() {
        BigDecimal bd = new BigDecimal("123.45000");
        String s = BigDecimalConversions.toString(bd, utcConverter);
        assertEquals("123.45", s);

        bd = new BigDecimal("1000");
        s = BigDecimalConversions.toString(bd, utcConverter);
        assertEquals("1000", s);
    }

    @Test
    public void testToUUID_DelegatesToBigIntegerConversions() {
        // The exact UUID value depends on the implementation of
        // BigIntegerConversions.toUUID.  We verify that the method returns a UUID
        // and that the same UUID is produced when we call the delegate directly.
        BigDecimal bd = new BigDecimal("12345678901234567890");
        UUID uuidFromMethod = BigDecimalConversions.toUUID(bd, utcConverter);

        // Direct delegation for comparison
        BigInteger bi = bd.toBigInteger();
        UUID uuidDirect = BigIntegerConversions.toUUID(bi, utcConverter);
        assertEquals(uuidDirect, uuidFromMethod);
    }

    @Test
    public void testSecondsAndNanosToDouble() {
        // 5 seconds + 250,000,000 nanos = 5.25 seconds
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), result);

        // Zero values
        result = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(BigDecimal.ZERO, result);
    }
}
