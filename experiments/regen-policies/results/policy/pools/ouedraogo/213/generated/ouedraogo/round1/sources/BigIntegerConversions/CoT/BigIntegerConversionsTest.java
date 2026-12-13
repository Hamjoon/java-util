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

    /**
     * Helper to create a Converter with default options (system zone / timezone).
     */
    private Converter createDefaultConverter() {
        // The real Converter class is final and expects a ConverterOptions instance.
        // We use the public constructor; the default options should contain the system default ZoneId.
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------------- */
    /*  List of package‑private static conversion methods (treated as public) */
    /* --------------------------------------------------------------------- */
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static UUID toUUID(Object from, Converter converter)
    // static Date toDate(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Timestamp toTimestamp(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)
    // static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    // static LocalTime toLocalTime(Object from, Converter converter)
    // static LocalDate toLocalDate(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static OffsetTime toOffsetTime(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static Instant toInstant(Object from, Converter converter)
    // static Duration toDuration(Object from, Converter converter)

    /* --------------------------- */
    /*  Basic functionality tests */
    /* --------------------------- */

    @Test
    public void testToBigDecimal() {
        Converter converter = createDefaultConverter();
        BigInteger source = new BigInteger("12345678901234567890");
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, converter);
        assertEquals(new BigDecimal(source), result);
    }

    @Test
    public void testToUUID_Zero() {
        Converter converter = createDefaultConverter();
        BigInteger source = BigInteger.ZERO;
        UUID uuid = BigIntegerConversions.toUUID(source, converter);
        // All‑zero UUID string is "00000000-0000-0000-0000-000000000000"
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000000"), uuid);
    }

    @Test
    public void testToUUID_RandomPositive() {
        Converter converter = createDefaultConverter();
        // 128‑bit positive value (fits into UUID)
        BigInteger source = new BigInteger("1234567890abcdef1234567890abcdef", 16);
        UUID uuid = BigIntegerConversions.toUUID(source, converter);
        // Verify that the generated UUID has the same hex representation (ignoring hyphens)
        String expectedHex = String.format("%032x", source);
        String actualHex = uuid.toString().replace("-", "");
        assertEquals(expectedHex, actualHex);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeThrows() {
        Converter converter = createDefaultConverter();
        BigInteger source = new BigInteger("-1");
        BigIntegerConversions.toUUID(source, converter);
    }

    @Test
    public void testToInstantAndDate() {
        Converter converter = createDefaultConverter();
        // 2.5 seconds = 2_500_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(2_500_000_000L);
        Instant instant = BigIntegerConversions.toInstant(nanos, converter);
        assertEquals(2L, instant.getEpochSecond());
        assertEquals(500_000_000, instant.getNano());

        Date date = BigIntegerConversions.toDate(nanos, converter);
        // Date works with milliseconds, so we expect 2_500 ms = 2500 ms
        assertEquals(2_500L, date.getTime());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = createDefaultConverter();
        BigInteger nanos = BigInteger.valueOf(1_234_567_890_123_456L); // 1_234_567_890 ms + 123_456 µs
        Timestamp ts = BigIntegerConversions.toTimestamp(nanos, converter);
        Instant expected = Instant.ofEpochSecond(1_234_567L, 890_123_456);
        assertEquals(expected, ts.toInstant());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = createDefaultConverter();
        // Represent 2022‑03‑15 00:00:00.000 UTC as nanoseconds since epoch
        LocalDate localDate = LocalDate.of(2022, 3, 15);
        long epochMilli = localDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        BigInteger nanos = BigInteger.valueOf(epochMilli).multiply(BigIntegerConversions.MILLION);
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, converter);
        assertEquals(java.sql.Date.valueOf(localDate), sqlDate);
    }

    @Test
    public void testToCalendar() {
        Converter converter = createDefaultConverter();
        // 2021‑12‑31 23:59:59.999 UTC => epoch millis = ...
        Instant instant = Instant.parse("2021-12-31T23:59:59.999Z");
        BigInteger nanos = BigInteger.valueOf(instant.toEpochMilli()).multiply(BigIntegerConversions.MILLION);
        Calendar cal = BigIntegerConversions.toCalendar(nanos, converter);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = createDefaultConverter();
        Instant instant = Instant.parse("2020-01-01T12:34:56.789Z");
        BigInteger nanos = BigInteger.valueOf(instant.toEpochMilli()).multiply(BigIntegerConversions.MILLION);
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, converter);
        assertEquals(instant.atZone(converter.getOptions().getZoneId()), zdt);
    }

    @Test
    public void testToLocalTime_Valid() {
        Converter converter = createDefaultConverter();
        // 13:45:30.123456789 => nanoseconds of day = ...
        LocalTime lt = LocalTime.of(13, 45, 30, 123_456_789);
        BigInteger nanos = BigInteger.valueOf(lt.toNanoOfDay());
        LocalTime result = BigIntegerConversions.toLocalTime(nanos, converter);
        assertEquals(lt, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeThrows() {
        Converter converter = createDefaultConverter();
        BigInteger nanos = BigInteger.valueOf(-1);
        BigIntegerConversions.toLocalTime(nanos, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLargeThrows() {
        Converter converter = createDefaultConverter();
        // 24 hours = 86_400_000_000_000 ns, which is one nanosecond beyond the valid range
        BigInteger nanos = BigInteger.valueOf(86_400_000_000_000L);
        BigIntegerConversions.toLocalTime(nanos, converter);
    }

    @Test
    public void testToLocalDateAndLocalDateTime() {
        Converter converter = createDefaultConverter();
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 7, 20,
                15, 30, 45, 123_456_789,
                converter.getOptions().getZoneId());
        BigInteger nanos = BigInteger.valueOf(zdt.toInstant().toEpochMilli()).multiply(BigIntegerConversions.MILLION);
        LocalDate ld = BigIntegerConversions.toLocalDate(nanos, converter);
        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(nanos, converter);
        assertEquals(zdt.toLocalDate(), ld);
        assertEquals(zdt.toLocalDateTime(), ldt);
    }

    @Test
    public void testToOffsetTime_Valid() {
        Converter converter = createDefaultConverter();
        // 01:02:03.004005006 offset time
        LocalTime lt = LocalTime.of(1, 2, 3, 4_005_006);
        BigInteger nanos = BigInteger.valueOf(lt.toNanoOfDay());
        OffsetTime ot = BigIntegerConversions.toOffsetTime(nanos, converter);
        // The offset part comes from the converter's zone; we verify the local time part.
        assertEquals(lt, ot.toLocalTime());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_NegativeThrows() {
        Converter converter = createDefaultConverter();
        BigInteger nanos = BigInteger.valueOf(-10);
        BigIntegerConversions.toOffsetTime(nanos, converter);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = createDefaultConverter();
        ZonedDateTime zdt = ZonedDateTime.now(converter.getOptions().getZoneId()).withNano(0);
        BigInteger nanos = BigInteger.valueOf(zdt.toInstant().toEpochMilli()).multiply(BigIntegerConversions.MILLION);
        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(nanos, converter);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToDuration() {
        Converter converter = createDefaultConverter();
        // 5 seconds + 250 ms = 5_250_000_000 ns
        BigInteger nanos = BigInteger.valueOf(5_250_000_000L);
        Duration dur = BigIntegerConversions.toDuration(nanos, converter);
        assertEquals(Duration.ofSeconds(5, 250_000_000), dur);
    }

    @Test
    public void testToInstant_EdgeZero() {
        Converter converter = createDefaultConverter();
        BigInteger nanos = BigInteger.ZERO;
        Instant instant = BigIntegerConversions.toInstant(nanos, converter);
        assertEquals(Instant.EPOCH, instant);
    }

    @Test
    public void testToInstant_LargeValue() {
        Converter converter = createDefaultConverter();
        // 2^60 nanoseconds (~1152921504 seconds)
        BigInteger nanos = BigInteger.ONE.shiftLeft(60);
        Instant instant = BigIntegerConversions.toInstant(nanos, converter);
        // Verify that seconds part matches expected division by 1_000_000_000
        BigInteger[] parts = nanos.divideAndRemainder(BigIntegerConversions.BILLION);
        assertEquals(parts[0].longValue(), instant.getEpochSecond());
        assertEquals(parts[1].intValue(), instant.getNano());
    }

    /* --------------------------------------------------- */
    /*  Additional edge‑case tests for boundary conditions */
    /* --------------------------------------------------- */

    @Test
    public void testLocalTime_MaxValid() {
        Converter converter = createDefaultConverter();
        // 23:59:59.999999999 => 86_399_999_999_999 nanoseconds
        long maxNanos = 86_399_999_999_999L;
        BigInteger source = BigInteger.valueOf(maxNanos);
        LocalTime lt = BigIntegerConversions.toLocalTime(source, converter);
        assertEquals(LocalTime.MAX, lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testOffsetTime_TooLargeThrows() {
        Converter converter = createDefaultConverter();
        // 24 hours in nanoseconds (invalid for a time‑of‑day)
        BigInteger tooBig = BigInteger.valueOf(86_400_000_000_000L);
        BigIntegerConversions.toOffsetTime(tooBig, converter);
    }
}
