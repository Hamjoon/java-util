package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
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

public class BigIntegerConversionsTest {

    /** Helper to create a Converter with mocked options (timezone & zoneId). */
    private Converter createConverter(TimeZone tz, ZoneId zid) {
        ConverterOptions opts = Mockito.mock(ConverterOptions.class);
        Mockito.when(opts.getTimeZone()).thenReturn(tz);
        Mockito.when(opts.getZoneId()).thenReturn(zid);
        return new Converter(opts);
    }

    // -------------------------------------------------------------------------
    // toBigDecimal
    // -------------------------------------------------------------------------
    @Test
    public void testToBigDecimal() {
        BigInteger bi = new BigInteger("12345678901234567890");
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());
        BigDecimal result = BigIntegerConversions.toBigDecimal(bi, converter);
        assertEquals(new BigDecimal(bi), result);
    }

    // -------------------------------------------------------------------------
    // toUUID – positive and negative cases
    // -------------------------------------------------------------------------
    @Test
    public void testToUUID_Zero() {
        BigInteger bi = BigInteger.ZERO;
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());
        UUID uuid = BigIntegerConversions.toUUID(bi, converter);
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000000"), uuid);
    }

    @Test
    public void testToUUID_SmallPositive() {
        BigInteger bi = BigInteger.ONE; // hex "1"
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());
        UUID uuid = BigIntegerConversions.toUUID(bi, converter);
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000001"), uuid);
    }

    @Test
    public void testToUUID_NegativeNumberThrows() {
        BigInteger bi = new BigInteger("-5");
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());
        try {
            BigIntegerConversions.toUUID(bi, converter);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert a negative number"));
        }
    }

    // -------------------------------------------------------------------------
    // toInstant – basic conversion
    // -------------------------------------------------------------------------
    @Test
    public void testToInstant_Simple() {
        // 1.5 seconds = 1_500_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(1_500_000_000L);
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());
        Instant instant = BigIntegerConversions.toInstant(nanos, converter);
        assertEquals(Instant.ofEpochSecond(1, 500_000_000), instant);
    }

    // -------------------------------------------------------------------------
    // toDuration – mirrors toInstant
    // -------------------------------------------------------------------------
    @Test
    public void testToDuration_Simple() {
        // 2.75 seconds = 2_750_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(2_750_000_000L);
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());
        Duration duration = BigIntegerConversions.toDuration(nanos, converter);
        assertEquals(Duration.ofSeconds(2, 750_000_000), duration);
    }

    // -------------------------------------------------------------------------
    // toDate / toSqlDate / toTimestamp – all based on toInstant
    // -------------------------------------------------------------------------
    @Test
    public void testToDateAndSqlDateAndTimestamp() {
        // 3 seconds + 200 ms = 3_200_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(3_200_000_000L);
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());

        Date date = BigIntegerConversions.toDate(nanos, converter);
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, converter);
        Timestamp ts = BigIntegerConversions.toTimestamp(nanos, converter);

        long expectedMillis = 3_200L; // 3 seconds *1000 + 200 ms
        assertEquals(expectedMillis, date.getTime());
        assertEquals(expectedMillis, sqlDate.getTime());
        assertEquals(expectedMillis, ts.getTime());
    }

    // -------------------------------------------------------------------------
    // toCalendar – respects supplied TimeZone
    // -------------------------------------------------------------------------
    @Test
    public void testToCalendar_Utc() {
        // 5 seconds = 5_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(5_000_000_000L);
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Converter converter = createConverter(utc, ZoneId.of("UTC"));

        Calendar cal = BigIntegerConversions.toCalendar(nanos, converter);
        assertEquals(utc, cal.getTimeZone());
        assertEquals(5_000L, cal.getTimeInMillis()); // 5 seconds -> 5000 ms
    }

    @Test
    public void testToCalendar_Pacific() {
        // 10 seconds = 10_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(10_000_000_000L);
        TimeZone pacific = TimeZone.getTimeZone("America/Los_Angeles");
        Converter converter = createConverter(pacific, ZoneId.of("America/Los_Angeles"));

        Calendar cal = BigIntegerConversions.toCalendar(nanos, converter);
        assertEquals(pacific, cal.getTimeZone());
        assertEquals(10_000L, cal.getTimeInMillis());
    }

    // -------------------------------------------------------------------------
    // toZonedDateTime – uses the ZoneId from options
    // -------------------------------------------------------------------------
    @Test
    public void testToZonedDateTime_Utc() {
        // epoch + 7 seconds = 7_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(7_000_000_000L);
        Converter converter = createConverter(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC"));
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(Instant.ofEpochSecond(7), zdt.toInstant());
    }

    @Test
    public void testToZonedDateTime_WithOffset() {
        // epoch + 1 second
        BigInteger nanos = BigInteger.valueOf(1_000_000_000L);
        ZoneId paris = ZoneId.of("Europe/Paris");
        Converter converter = createConverter(TimeZone.getTimeZone("Europe/Paris"), paris);
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, converter);
        assertEquals(paris, zdt.getZone());
        assertEquals(Instant.ofEpochSecond(1), zdt.toInstant());
    }

    // -------------------------------------------------------------------------
    // toLocalTime – valid and out‑of‑range values
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalTime_ValidValues() {
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());

        // Midnight (0 nanos)
        LocalTime ltMidnight = BigIntegerConversions.toLocalTime(BigInteger.ZERO, converter);
        assertEquals(LocalTime.MIDNIGHT, ltMidnight);

        // 12,345,678,901 nanoseconds -> 12.345678901 seconds
        BigInteger nanos = BigInteger.valueOf(12_345_678_901L);
        LocalTime lt = BigIntegerConversions.toLocalTime(nanos, converter);
        assertEquals(LocalTime.ofNanoOfDay(12_345_678_901L), lt);
    }

    @Test
    public void testToLocalTime_OutOfRangeThrows() {
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());

        // Exactly 24 hours in nanos (invalid – must be < 24h)
        BigInteger tooBig = BigInteger.valueOf(86_400_000_000_000L);
        try {
            BigIntegerConversions.toLocalTime(tooBig, converter);
            fail("Expected IllegalArgumentException for out‑of‑range nanoseconds");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399999999999"));
        }

        // Negative value
        BigInteger negative = new BigInteger("-1");
        try {
            BigIntegerConversions.toLocalTime(negative, converter);
            fail("Expected IllegalArgumentException for negative nanoseconds");
        } catch (IllegalArgumentException e) {
            // message already verified above
        }
    }

    // -------------------------------------------------------------------------
    // toLocalDate / toLocalDateTime / toOffsetDateTime – derived from ZonedDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalDate_And_LocalDateTime_And_OffsetDateTime() {
        // 0 nanoseconds => epoch 1970‑01‑01T00:00:00Z
        BigInteger nanos = BigInteger.ZERO;
        ZoneId utc = ZoneId.of("UTC");
        Converter converter = createConverter(TimeZone.getTimeZone("UTC"), utc);

        LocalDate ld = BigIntegerConversions.toLocalDate(nanos, converter);
        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(nanos, converter);
        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(nanos, converter);

        assertEquals(LocalDate.of(1970, 1, 1), ld);
        assertEquals(LocalDateTime.of(1970, 1, 1, 0, 0), ldt);
        assertEquals(OffsetDateTime.ofInstant(Instant.EPOCH, utc), odt);
    }

    @Test
    public void testToLocalDate_WithNonUtcZone() {
        // 86400 seconds = 1 day, nanoseconds = 86_400_000_000_000
        // Use a zone with a positive offset (e.g., Asia/Tokyo, +09:00)
        BigInteger nanos = BigInteger.valueOf(86_400_000_000_000L);
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        Converter converter = createConverter(TimeZone.getTimeZone("Asia/Tokyo"), tokyo);

        LocalDate ld = BigIntegerConversions.toLocalDate(nanos, converter);
        // 1970‑01‑02 in Tokyo (because epoch + 1 day)
        assertEquals(LocalDate.of(1970, 1, 2), ld);
    }

    // -------------------------------------------------------------------------
    // toBigDecimal (additional edge case)
    // -------------------------------------------------------------------------
    @Test
    public void testToBigDecimal_Negative() {
        BigInteger bi = new BigInteger("-42");
        Converter converter = createConverter(TimeZone.getDefault(), ZoneId.systemDefault());
        BigDecimal bd = BigIntegerConversions.toBigDecimal(bi, converter);
        assertEquals(new BigDecimal("-42"), bd);
    }
}
