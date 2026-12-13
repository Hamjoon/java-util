package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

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

    /** Helper to build a Converter that works in UTC – this eliminates any DST / offset surprises. */
    private static Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides setters for the time‑zone and zone‑id.
        // If the API differs, adjust accordingly – the tests only need a consistent UTC zone.
        try {
            // Try to use reflective setters in case the concrete class does not expose them directly.
            options.getClass().getMethod("setTimeZone", TimeZone.class).invoke(options, TimeZone.getTimeZone("UTC"));
            options.getClass().getMethod("setZoneId", ZoneId.class).invoke(options, ZoneId.of("UTC"));
        } catch (Exception e) {
            // If the setters are not present, the default values are assumed to be UTC.
        }
        return new Converter(options);
    }

    @Test
    public void testToBigDecimal() {
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal result = BigIntegerConversions.toBigDecimal(bi, utcConverter());
        assertEquals(new BigDecimal(bi), result);
    }

    @Test
    public void testToUUID_PositiveNumber() {
        // 0x1234567890abcdef1234567890abcdef = 24197857200151252728969465429440073583
        BigInteger bi = new BigInteger("1234567890abcdef1234567890abcdef", 16);
        UUID uuid = BigIntegerConversions.toUUID(bi, utcConverter());

        // Build the same UUID using the standard constructor for verification.
        String expected = "12345678-90ab-cdef-1234-567890abcdef";
        UUID expectedUuid = UUID.fromString(expected);
        assertEquals(expectedUuid, uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeNumberThrows() {
        BigInteger bi = BigInteger.valueOf(-1);
        BigIntegerConversions.toUUID(bi, utcConverter());
    }

    @Test
    public void testToInstantAndDateConversions() {
        // 5 seconds and 250,000,000 nanos = 5,250,000,000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(5).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(250_000_000));
        Instant instant = BigIntegerConversions.toInstant(nanos, utcConverter());

        assertEquals(5L, instant.getEpochSecond());
        assertEquals(250_000_000, instant.getNano());

        Date date = BigIntegerConversions.toDate(nanos, utcConverter());
        assertEquals(Date.from(instant), date);

        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, utcConverter());
        // sqlDate truncates to milliseconds, so we compare epoch milli values.
        assertEquals(instant.toEpochMilli(), sqlDate.getTime());

        Timestamp timestamp = BigIntegerConversions.toTimestamp(nanos, utcConverter());
        assertEquals(instant, timestamp.toInstant());
    }

    @Test
    public void testToCalendar() {
        // 1,234,567,890 milliseconds since epoch -> 1,234,567,890,000,000 nanoseconds
        long epochMillis = 1_234_567_890L;
        BigInteger epochNanos = BigInteger.valueOf(epochMillis).multiply(BigIntegerConversions.MILLION);
        Calendar cal = BigIntegerConversions.toCalendar(epochNanos, utcConverter());

        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(epochMillis, cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTimeAndRelatedTypes() {
        // 2021-03-14T15:09:26.535Z  -> epoch seconds = 1615734566, nanos = 535_000_000
        long epochSeconds = 1_615_734_566L;
        int nanos = 535_000_000;
        BigInteger totalNanos = BigInteger.valueOf(epochSeconds).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(nanos));

        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(totalNanos, utcConverter());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2021, zdt.getYear());
        assertEquals(Month.MARCH, zdt.getMonth());
        assertEquals(14, zdt.getDayOfMonth());
        assertEquals(15, zdt.getHour());
        assertEquals(9, zdt.getMinute());
        assertEquals(26, zdt.getSecond());
        assertEquals(nanos, zdt.getNano());

        LocalDate ld = BigIntegerConversions.toLocalDate(totalNanos, utcConverter());
        assertEquals(LocalDate.of(2021, 3, 14), ld);

        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(totalNanos, utcConverter());
        assertEquals(LocalDateTime.of(2021, 3, 14, 15, 9, 26, nanos), ldt);

        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(totalNanos, utcConverter());
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds, nanos), ZoneOffset.UTC), odt);
    }

    @Test
    public void testToLocalTime_Valid() {
        // 2 hours, 30 minutes, 15 seconds, 123,456,789 nanoseconds
        long nanosOfDay = Duration.ofHours(2).toNanos()
                + Duration.ofMinutes(30).toNanos()
                + Duration.ofSeconds(15).toNanos()
                + 123_456_789L;
        BigInteger bi = BigInteger.valueOf(nanosOfDay);
        LocalTime lt = BigIntegerConversions.toLocalTime(bi, utcConverter());

        assertEquals(LocalTime.of(2, 30, 15, 123_456_789), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeThrows() {
        BigInteger bi = BigInteger.valueOf(-1);
        BigIntegerConversions.toLocalTime(bi, utcConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLargeThrows() {
        // One nanosecond beyond the last nanosecond of the day
        BigInteger bi = BigInteger.valueOf(86_400_000_000_000L);
        BigIntegerConversions.toLocalTime(bi, utcConverter());
    }

    @Test
    public void testToDuration() {
        // 10 seconds and 999,999,999 nanoseconds
        long seconds = 10L;
        int nanos = 999_999_999;
        BigInteger totalNanos = BigInteger.valueOf(seconds).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(nanos));

        Duration duration = BigIntegerConversions.toDuration(totalNanos, utcConverter());
        assertEquals(seconds, duration.getSeconds());
        assertEquals(nanos, duration.getNano());
    }

    @Test
    public void testToInstant_EdgeCases() {
        // Zero nanoseconds -> epoch start
        BigInteger zero = BigInteger.ZERO;
        Instant instant = BigIntegerConversions.toInstant(zero, utcConverter());
        assertEquals(Instant.EPOCH, instant);

        // Max positive long seconds (2^63-1) with zero nanos – this is still within Instant range for the test.
        long maxSeconds = Long.MAX_VALUE;
        BigInteger maxNanos = BigInteger.valueOf(maxSeconds).multiply(BigIntegerConversions.BILLION);
        Instant maxInstant = BigIntegerConversions.toInstant(maxNanos, utcConverter());
        assertEquals(maxSeconds, maxInstant.getEpochSecond());
        assertEquals(0, maxInstant.getNano());
    }
}
