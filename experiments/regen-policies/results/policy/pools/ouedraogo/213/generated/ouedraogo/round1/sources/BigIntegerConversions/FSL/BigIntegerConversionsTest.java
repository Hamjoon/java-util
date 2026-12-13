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
import java.util.UUID;

import static org.junit.Assert.*;

public class BigIntegerConversionsTest {

    /** Helper that creates a Converter with the default options (system zone). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToBigDecimal() {
        BigInteger bigInt = BigInteger.valueOf(123456789L);
        BigDecimal result = BigIntegerConversions.toBigDecimal(bigInt, defaultConverter());
        assertEquals(new BigDecimal(bigInt), result);
    }

    @Test
    public void testToUUID_PositiveNumber() {
        // 0x0f0e0d0c0b0a09080706050403020100
        BigInteger bigInt = new BigInteger("0f0e0d0c0b0a09080706050403020100", 16);
        UUID uuid = BigIntegerConversions.toUUID(bigInt, defaultConverter());
        assertEquals("0f0e0d0c-0b0a-0908-0706-050403020100", uuid.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeNumber() {
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toUUID(negative, defaultConverter());
    }

    @Test
    public void testToInstant_AndToDate_Timestamp() {
        // 1_500_000_000 nanoseconds = 1.5 seconds
        BigInteger nanos = BigInteger.valueOf(1_500_000_000L);
        Instant instant = BigIntegerConversions.toInstant(nanos, defaultConverter());
        assertEquals(Instant.ofEpochSecond(1, 500_000_000), instant);

        Date date = BigIntegerConversions.toDate(nanos, defaultConverter());
        assertEquals(Date.from(instant), date);

        Timestamp timestamp = BigIntegerConversions.toTimestamp(nanos, defaultConverter());
        assertEquals(Timestamp.from(instant), timestamp);
    }

    @Test
    public void testToSqlDate() {
        // 2020-01-01T00:00:00Z -> epoch milli = 1577836800000
        long epochMilli = LocalDate.of(2020, 1, 1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli();
        BigInteger nanos = BigInteger.valueOf(epochMilli).multiply(BigIntegerConversions.MILLION);
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, defaultConverter());
        assertEquals(java.sql.Date.valueOf("2020-01-01"), sqlDate);
    }

    @Test
    public void testToCalendar() {
        // 2021-03-14T15:09:26.123Z -> epoch milli = 1615734566123
        long epochMilli = Instant.parse("2021-03-14T15:09:26.123Z").toEpochMilli();
        BigInteger nanos = BigInteger.valueOf(epochMilli).multiply(BigIntegerConversions.MILLION);
        Calendar cal = BigIntegerConversions.toCalendar(nanos, defaultConverter());

        assertEquals(epochMilli, cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime_ToLocalDate_ToLocalDateTime() {
        Instant now = Instant.now();
        BigInteger nanos = BigInteger.valueOf(now.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(now.getNano()));
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, defaultConverter());
        assertEquals(now, zdt.toInstant());

        LocalDate ld = BigIntegerConversions.toLocalDate(nanos, defaultConverter());
        assertEquals(zdt.toLocalDate(), ld);

        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(nanos, defaultConverter());
        assertEquals(zdt.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalTime_Valid() {
        // 12:34:56.789 -> nanos of day
        long nanosOfDay = ((12L * 60 + 34) * 60 + 56) * 1_000_000_000L + 789_000_000L;
        BigInteger big = BigInteger.valueOf(nanosOfDay);
        LocalTime lt = BigIntegerConversions.toLocalTime(big, defaultConverter());
        assertEquals(LocalTime.of(12, 34, 56, 789_000_000), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toLocalTime(negative, defaultConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        // One nanosecond beyond the last instant of the day
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_000L); // 24h in nanos
        BigIntegerConversions.toLocalTime(tooLarge, defaultConverter());
    }

    @Test
    public void testToOffsetTime() {
        // Use a known instant: 2022-02-22T10:20:30.400Z
        Instant instant = Instant.parse("2022-02-22T10:20:30.400Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        OffsetTime ot = BigIntegerConversions.toOffsetTime(nanos, defaultConverter());

        ZoneId zone = defaultConverter().getOptions().getZoneId();
        OffsetTime expected = OffsetTime.ofInstant(instant, zone);
        assertEquals(expected, ot);
    }

    @Test
    public void testToOffsetDateTime() {
        // 2023-07-01T08:15:00Z
        Instant instant = Instant.parse("2023-07-01T08:15:00Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(nanos, defaultConverter());

        ZoneId zone = defaultConverter().getOptions().getZoneId();
        OffsetDateTime expected = instant.atZone(zone).toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToDuration() {
        // 5 seconds + 250 milliseconds
        BigInteger nanos = BigInteger.valueOf(5).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(250_000_000L));
        Duration dur = BigIntegerConversions.toDuration(nanos, defaultConverter());
        assertEquals(Duration.ofSeconds(5, 250_000_000L), dur);
    }

    @Test
    public void testToInstant_EdgeCases() {
        // Zero nanoseconds
        BigInteger zero = BigInteger.ZERO;
        Instant instant = BigIntegerConversions.toInstant(zero, defaultConverter());
        assertEquals(Instant.EPOCH, instant);

        // Negative nanoseconds (allowed by Instant)
        BigInteger negative = BigInteger.valueOf(-1_000_000_000L); // -1 second
        Instant negInstant = BigIntegerConversions.toInstant(negative, defaultConverter());
        assertEquals(Instant.ofEpochSecond(-1, 0), negInstant);
    }
}
