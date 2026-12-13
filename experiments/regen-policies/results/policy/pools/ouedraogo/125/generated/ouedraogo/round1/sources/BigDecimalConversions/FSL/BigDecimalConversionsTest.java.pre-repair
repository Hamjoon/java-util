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

public class BigDecimalConversionsTest {

    /** Helper to create a Converter that works with UTC time‑zone. */
    private static Converter utcConverter() {
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        return mockConverter;
    }

    /* ---------- toCalendar ---------- */
    @Test
    public void testToCalendar_WholeAndFractionalSeconds() {
        Converter conv = utcConverter();
        BigDecimal seconds = new BigDecimal("123.456");
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(123456L, cal.getTimeInMillis());
    }

    /* ---------- toInstant ---------- */
    @Test
    public void testToInstant_ExactNanos() {
        Converter conv = utcConverter();
        BigDecimal seconds = new BigDecimal("42.000000123");
        Instant instant = BigDecimalConversions.toInstant(seconds, conv);
        assertEquals(42L, instant.getEpochSecond());
        assertEquals(123L, instant.getNano());
    }

    @Test
    public void testToInstant_NoFraction() {
        Converter conv = utcConverter();
        BigDecimal seconds = new BigDecimal("100");
        Instant instant = BigDecimalConversions.toInstant(seconds, conv);
        assertEquals(100L, instant.getEpochSecond());
        assertEquals(0, instant.getNano());
    }

    /* ---------- toDuration ---------- */
    @Test
    public void testToDuration_WithFraction() {
        Converter conv = utcConverter();
        BigDecimal seconds = new BigDecimal("5.5");
        Duration dur = BigDecimalConversions.toDuration(seconds, conv);
        assertEquals(5L, dur.getSeconds());
        assertEquals(500_000_000L, dur.getNano());
    }

    @Test
    public void testToDuration_ZeroFraction() {
        Converter conv = utcConverter();
        BigDecimal seconds = new BigDecimal("0");
        Duration dur = BigDecimalConversions.toDuration(seconds, conv);
        assertEquals(Duration.ZERO, dur);
    }

    /* ---------- toLocalTime ---------- */
    @Test
    public void testToLocalTime_Midnight() {
        Converter conv = utcConverter();
        BigDecimal seconds = BigDecimal.ZERO; // 0 seconds
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test
    public void testToLocalTime_LastNanosecondOfDay() {
        Converter conv = utcConverter();
        // 86 399.999 999 999 seconds = one nanosecond before next day
        BigDecimal seconds = new BigDecimal("86399.999999999");
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeSecondsThrows() {
        Converter conv = utcConverter();
        BigDecimal seconds = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(seconds, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLargeSecondsThrows() {
        Converter conv = utcConverter();
        // one second beyond the valid range
        BigDecimal seconds = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(seconds, conv);
    }

    /* ---------- toZonedDateTime / toOffsetDateTime / toLocalDate / toLocalDateTime ---------- */
    @Test
    public void testDateTimeConversions_Epoch() {
        Converter conv = utcConverter();
        BigDecimal seconds = BigDecimal.ZERO; // epoch

        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, conv);
        assertEquals(Instant.EPOCH, zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());

        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, conv);
        assertEquals(zdt.toOffsetDateTime(), odt);

        LocalDate ld = BigDecimalConversions.toLocalDate(seconds, conv);
        assertEquals(LocalDate.ofEpochDay(0), ld);

        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, conv);
        assertEquals(LocalDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), ldt);
    }

    @Test
    public void testDateTimeConversions_NonZero() {
        Converter conv = utcConverter();
        // 2021‑04‑01T12:34:56.789Z  -> epoch seconds 1617285296, nanos 789_000_000
        BigDecimal seconds = new BigDecimal("1617285296.789");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, conv);
        assertEquals(Instant.ofEpochSecond(1617285296L, 789_000_000L), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());

        LocalDate ld = BigDecimalConversions.toLocalDate(seconds, conv);
        assertEquals(LocalDate.of(2021, 4, 1), ld);

        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, conv);
        assertEquals(LocalDateTime.of(2021, 4, 1, 12, 34, 56, 789_000_000), ldt);
    }

    /* ---------- toDate / toSqlDate / toTimestamp ---------- */
    @Test
    public void testToDate_TimestampConsistency() {
        Converter conv = utcConverter();
        BigDecimal seconds = new BigDecimal("1622559600.123"); // 2021‑06‑01T10:00:00.123Z

        Date date = BigDecimalConversions.toDate(seconds, conv);
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, conv);
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, conv);

        // All three should represent the same instant (ignoring the millisecond truncation of java.sql.Date)
        assertEquals(date.toInstant(), ts.toInstant());
        assertEquals(date.getTime(), ts.getTime());

        // java.sql.Date drops the time‑of‑day part; it should match the epoch day
        assertEquals(sqlDate.toLocalDate(), Instant.ofEpochSecond(1622559600L).atZone(ZoneOffset.UTC).toLocalDate());
    }

    /* ---------- toBigInteger ---------- */
    @Test
    public void testToBigInteger_TruncatesFraction() {
        Converter conv = utcConverter();
        BigDecimal bd = new BigDecimal("12345.9876");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, conv);
        assertEquals(new BigInteger("12345"), bi);
    }

    /* ---------- toString ---------- */
    @Test
    public void testToString_StripsTrailingZeros() {
        Converter conv = utcConverter();
        BigDecimal bd = new BigDecimal("00123.45000");
        String result = BigDecimalConversions.toString(bd, conv);
        assertEquals("123.45", result);
    }

    @Test
    public void testToString_IntegralValue() {
        Converter conv = utcConverter();
        BigDecimal bd = new BigDecimal("1000.0");
        String result = BigDecimalConversions.toString(bd, conv);
        assertEquals("1000", result);
    }

    /* ---------- toUUID ---------- */
    @Test
    public void testToUUID_ReturnsNonNull() {
        Converter conv = utcConverter();
        // Use a known UUID, convert to BigInteger via its most/least bits, then back.
        UUID original = UUID.randomUUID();
        // Build a positive BigInteger that encodes the UUID (mostSigBits << 64 | leastSigBits)
        BigInteger combined = (new BigInteger(Long.toUnsignedString(original.getMostSignificantBits()))).shiftLeft(64)
                .or(new BigInteger(Long.toUnsignedString(original.getLeastSignificantBits())));
        BigDecimal bd = new BigDecimal(combined);
        UUID result = BigDecimalConversions.toUUID(bd, conv);
        assertNotNull(result);
        // The conversion path is delegated to BigIntegerConversions; we only assert non‑null here.
    }

    /* ---------- secondsAndNanosToDouble ---------- */
    @Test
    public void testSecondsAndNanosToDouble_Basic() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.250000000"), result);
    }

    @Test
    public void testSecondsAndNanosToDouble_ZeroNanos() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(10L, 0L);
        assertEquals(new BigDecimal("10.000000000"), result);
    }

    @Test
    public void testSecondsAndNanosToDouble_MaxNanos() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(0L, 999_999_999L);
        assertEquals(new BigDecimal("0.999999999"), result);
    }
}
