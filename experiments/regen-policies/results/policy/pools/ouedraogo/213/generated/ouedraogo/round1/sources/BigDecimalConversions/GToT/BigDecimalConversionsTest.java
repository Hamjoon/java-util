package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

import static org.junit.Assert.*;

public class BigDecimalConversionsTest {

    /** Helper that creates a Converter with default options (system default time‑zone). */
    private static Converter defaultConverter() {
        // ConverterOptions has a no‑arg constructor that defaults to the system time‑zone.
        // If the library provides setters, they are not required for the basic tests.
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /* toCalendar – basic conversion                                           */
    @Test
    public void testToCalendar_Basic() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("1.5"); // 1.5 seconds → 1500 ms
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        assertEquals(1500L, cal.getTimeInMillis());
    }

    /* ---------------------------------------------------------------------- */
    /* toInstant – check epoch second and nanos                               */
    @Test
    public void testToInstant_Basic() {
        Converter conv = defaultConverter();
        // 12345.678901234 seconds
        BigDecimal seconds = new BigDecimal("12345.678901234");
        Instant instant = BigDecimalConversions.toInstant(seconds, conv);
        assertEquals(12345L, instant.getEpochSecond());
        assertEquals(678_901_234_000L, instant.getNano());
    }

    /* ---------------------------------------------------------------------- */
    /* toDuration – same logic as toInstant but returns Duration              */
    @Test
    public void testToDuration_Basic() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("10.000000001");
        Duration dur = BigDecimalConversions.toDuration(seconds, conv);
        assertEquals(10L, dur.getSeconds());
        assertEquals(1L, dur.getNano());
    }

    /* ---------------------------------------------------------------------- */
    /* toLocalTime – normal case and edge cases                               */
    @Test
    public void testToLocalTime_Valid() {
        Converter conv = defaultConverter();
        // 12:34:56.123456789  => 45296.123456789 seconds
        BigDecimal seconds = new BigDecimal("45296.123456789");
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.of(12, 34, 56, 123_456_789), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(seconds, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        Converter conv = defaultConverter();
        // One second beyond the last nanosecond of the day
        BigDecimal seconds = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(seconds, conv);
    }

    /* ---------------------------------------------------------------------- */
    /* toLocalDate – derived from ZonedDateTime (epoch 0 → 1970‑01‑01)        */
    @Test
    public void testToLocalDate_EpochZero() {
        Converter conv = defaultConverter();
        BigDecimal seconds = BigDecimal.ZERO;
        LocalDate ld = BigDecimalConversions.toLocalDate(seconds, conv);
        assertEquals(LocalDate.of(1970, 1, 1), ld);
    }

    /* ---------------------------------------------------------------------- */
    /* toLocalDateTime – epoch zero                                           */
    @Test
    public void testToLocalDateTime_EpochZero() {
        Converter conv = defaultConverter();
        BigDecimal seconds = BigDecimal.ZERO;
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, conv);
        assertEquals(LocalDateTime.ofInstant(Instant.EPOCH, conv.getOptions().getZoneId()), ldt);
    }

    /* ---------------------------------------------------------------------- */
    /* toOffsetTime – valid conversion and error handling                     */
    @Test
    public void testToOffsetTime_Valid() {
        Converter conv = defaultConverter();
        // 05:06:07.890123456 → 18367.890123456 seconds
        BigDecimal seconds = new BigDecimal("18367.890123456");
        OffsetTime ot = BigDecimalConversions.toOffsetTime(seconds, conv);
        LocalTime expected = LocalTime.of(5, 6, 7, 890_123_456);
        assertEquals(expected, ot.toLocalTime());
        // The offset must match the converter's zone offset at epoch (usually 0)
        assertEquals(conv.getOptions().getZoneId().getRules().getOffset(Instant.EPOCH), ot.getOffset());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_Negative() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("-1");
        BigDecimalConversions.toOffsetTime(seconds, conv);
    }

    /* ---------------------------------------------------------------------- */
    /* toOffsetDateTime – round‑trip through Instant → ZonedDateTime → Offset */
    @Test
    public void testToOffsetDateTime_Basic() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("1609459200.123456789"); // 2021‑01‑01T00:00:00Z + 123456789ns
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, conv);
        Instant instant = Instant.ofEpochSecond(1609459200L, 123_456_789L);
        assertEquals(instant, odt.toInstant());
        assertEquals(conv.getOptions().getZoneId(), odt.getOffset().getRules().getOffset(instant).getId().startsWith("Z") ? ZoneOffset.UTC : odt.getOffset());
    }

    /* ---------------------------------------------------------------------- */
    /* toZonedDateTime – verify zone is applied                               */
    @Test
    public void testToZonedDateTime_Basic() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("0"); // epoch
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, conv);
        assertEquals(Instant.EPOCH, zdt.toInstant());
        assertEquals(conv.getOptions().getZoneId(), zdt.getZone());
    }

    /* ---------------------------------------------------------------------- */
    /* toDate – simple wrapper around Instant → Date                         */
    @Test
    public void testToDate_Basic() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("0");
        Date date = BigDecimalConversions.toDate(seconds, conv);
        assertEquals(Date.from(Instant.EPOCH), date);
    }

    /* ---------------------------------------------------------------------- */
    /* toSqlDate – should drop time‑of‑day (midnight)                         */
    @Test
    public void testToSqlDate_Basic() {
        Converter conv = defaultConverter();
        // 2022‑03‑14T15:09:26Z → 2022‑03‑14
        BigDecimal seconds = new BigDecimal("1647274166");
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, conv);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 3, 14)), sqlDate);
    }

    /* ---------------------------------------------------------------------- */
    /* toTimestamp – wrapper around Instant → Timestamp                       */
    @Test
    public void testToTimestamp_Basic() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("0.5"); // 500 ms
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, conv);
        assertEquals(500L, ts.getTime());
        assertEquals(0, ts.getNanos()); // Timestamp stores nanos separate from millis; 0 here is fine
    }

    /* ---------------------------------------------------------------------- */
    /* toBigInteger – straightforward conversion                               */
    @Test
    public void testToBigInteger_Basic() {
        Converter conv = defaultConverter();
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, conv);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    /* ---------------------------------------------------------------------- */
    /* toString – strip trailing zeros                                         */
    @Test
    public void testToString_StripTrailingZeros() {
        Converter conv = defaultConverter();
        BigDecimal bd = new BigDecimal("123.45000");
        String s = BigDecimalConversions.toString(bd, conv);
        assertEquals("123.45", s);
    }

    /* ---------------------------------------------------------------------- */
    /* toUUID – conversion via BigIntegerConversions; we only verify that a
       deterministic UUID is produced for a known input. */
    @Test
    public void testToUUID_Basic() {
        Converter conv = defaultConverter();
        // Use the value 0 – the resulting UUID should be UUID(0,0) if the library follows the usual convention.
        BigDecimal bd = BigDecimal.ZERO;
        UUID uuid = BigDecimalConversions.toUUID(bd, conv);
        assertNotNull(uuid);
        assertEquals(new UUID(0L, 0L), uuid);
    }

    /* ---------------------------------------------------------------------- */
    /* secondsAndNanosToDouble – combine seconds and nanos into BigDecimal      */
    @Test
    public void testSecondsAndNanosToDouble() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), result);
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case for secondsAndNanosToDouble with max nanos (just below 1 s)   */
    @Test
    public void testSecondsAndNanosToDouble_MaxNanos() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(10L, 999_999_999L);
        assertEquals(new BigDecimal("10.999999999"), result);
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge test – zero seconds and zero nanos */
    @Test
    public void testSecondsAndNanosToDouble_Zero() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(BigDecimal.ZERO, result);
    }
}
