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
import static org.hamcrest.Matchers.*;

public class BigIntegerConversionsTest {

    /** -----------------------------------------------------------------------
     *  Helper – creates a Converter with default options (no special configuration).
     *  ----------------------------------------------------------------------- */
    private static Converter defaultConverter() {
        // ConverterOptions has a public no‑arg constructor (as used by the library).
        // No special configuration is required for the tests.
        return new Converter(new ConverterOptions());
    }

    /** -----------------------------------------------------------------------
     *  List of public (package‑private static) methods in BigIntegerConversions:
     *
     *  static BigDecimal          toBigDecimal(Object, Converter)
     *  static UUID                toUUID(Object, Converter)
     *  static Date                toDate(Object, Converter)
     *  static java.sql.Date       toSqlDate(Object, Converter)
     *  static Timestamp           toTimestamp(Object, Converter)
     *  static Calendar            toCalendar(Object, Converter)
     *  static ZonedDateTime       toZonedDateTime(Object, Converter)
     *  static LocalTime           toLocalTime(Object, Converter)
     *  static LocalDate           toLocalDate(Object, Converter)
     *  static LocalDateTime       toLocalDateTime(Object, Converter)
     *  static OffsetDateTime      toOffsetDateTime(Object, Converter)
     *  static Instant             toInstant(Object, Converter)
     *  static Duration            toDuration(Object, Converter)
     *  ----------------------------------------------------------------------- */

    /* -------------------------------------------------
     *  1. toBigDecimal
     * ------------------------------------------------- */
    @Test
    public void testToBigDecimal_Basic() {
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bi);
        BigDecimal actual = BigIntegerConversions.toBigDecimal(bi, defaultConverter());
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------
     *  2. toUUID – normal conversion
     * ------------------------------------------------- */
    @Test
    public void testToUUID_Normal() {
        // 128‑bit value (0x000102030405060708090a0b0c0d0e0f)
        BigInteger bi = new BigInteger("0x000102030405060708090a0b0c0d0e0f".replace("0x", ""), 16);
        UUID uuid = BigIntegerConversions.toUUID(bi, defaultConverter());

        // Build the same UUID using the standard constructor for verification
        UUID expected = new UUID(
                0x0001020304050607L,
                0x08090a0b0c0d0e0fL);
        assertEquals(expected, uuid);
    }

    /* -------------------------------------------------
     *  2. toUUID – negative value should throw
     * ------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toUUID(negative, defaultConverter());
    }

    /* -------------------------------------------------
     *  3. toInstant – basic conversion
     * ------------------------------------------------- */
    @Test
    public void testToInstant_Basic() {
        // 5 seconds and 123,456,789 nanoseconds = 5_123_456_789 ns
        BigInteger nanos = BigInteger.valueOf(5_123_456_789L);
        Instant instant = BigIntegerConversions.toInstant(nanos, defaultConverter());

        Instant expected = Instant.ofEpochSecond(5, 123_456_789);
        assertEquals(expected, instant);
    }

    /* -------------------------------------------------
     *  3. toInstant – large value (cross‑second boundary)
     * ------------------------------------------------- */
    @Test
    public void testToInstant_LargeValue() {
        // 2^60 nanoseconds ≈ 1152921504606846976 ns
        BigInteger nanos = BigInteger.valueOf(2).pow(60);
        Instant instant = BigIntegerConversions.toInstant(nanos, defaultConverter());

        // Compute expected using division
        BigInteger[] divRem = nanos.divideAndRemainder(BigIntegerConversions.BILLION);
        Instant expected = Instant.ofEpochSecond(divRem[0].longValue(), divRem[1].intValue());
        assertEquals(expected, instant);
    }

    /* -------------------------------------------------
     *  4. toDuration – basic conversion
     * ------------------------------------------------- */
    @Test
    public void testToDuration_Basic() {
        BigInteger nanos = BigInteger.valueOf(10_000_000_000L); // 10 seconds
        Duration duration = BigIntegerConversions.toDuration(nanos, defaultConverter());

        Duration expected = Duration.ofSeconds(10);
        assertEquals(expected, duration);
    }

    /* -------------------------------------------------
     *  5. toLocalTime – normal value
     * ------------------------------------------------- */
    @Test
    public void testToLocalTime_Normal() {
        // 13:45:30.123456789 => nanoseconds of day
        LocalTime lt = LocalTime.of(13, 45, 30, 123_456_789);
        BigInteger nanos = BigInteger.valueOf(lt.toNanoOfDay());
        LocalTime result = BigIntegerConversions.toLocalTime(nanos, defaultConverter());
        assertEquals(lt, result);
    }

    /* -------------------------------------------------
     *  5. toLocalTime – out‑of‑range (negative)
     * ------------------------------------------------- */
    @Test
    public void testToLocalTime_NegativeThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toLocalTime(negative, defaultConverter());
            fail("Expected IllegalArgumentException for negative nanoseconds");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0"));
        }
    }

    /* -------------------------------------------------
     *  5. toLocalTime – out‑of‑range (too large)
     * ------------------------------------------------- */
    @Test
    public void testToLocalTime_TooLargeThrows() {
        // One nanosecond past the maximum time of day (24h = 86_400_000_000_000 ns)
        BigInteger tooBig = BigInteger.valueOf(86_400_000_000_001L);
        try {
            BigIntegerConversions.toLocalTime(tooBig, defaultConverter());
            fail("Expected IllegalArgumentException for nanoseconds > max of day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be >= 0 && <= 86399999999999"));
        }
    }

    /* -------------------------------------------------
     *  6. toDate – conversion from nanoseconds
     * ------------------------------------------------- */
    @Test
    public void testToDate_Basic() {
        // 1 second after epoch
        BigInteger nanos = BigInteger.valueOf(1_000_000_000L);
        Date date = BigIntegerConversions.toDate(nanos, defaultConverter());

        assertEquals(Date.from(Instant.ofEpochSecond(1)), date);
    }

    /* -------------------------------------------------
     *  7. toSqlDate – conversion
     * ------------------------------------------------- */
    @Test
    public void testToSqlDate_Basic() {
        // 2 days after epoch (in nanoseconds)
        BigInteger nanos = BigInteger.valueOf(2L * 24 * 60 * 60).multiply(BigIntegerConversions.BILLION);
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, defaultConverter());

        // java.sql.Date represents only the date part (midnight UTC)
        assertEquals(java.sql.Date.valueOf(LocalDate.ofEpochDay(2)), sqlDate);
    }

    /* -------------------------------------------------
     *  8. toTimestamp – conversion
     * ------------------------------------------------- */
    @Test
    public void testToTimestamp_Basic() {
        // 2022‑01‑01T12:34:56.789Z => epoch seconds + nanos
        Instant instant = Instant.parse("2022-01-01T12:34:56.789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        Timestamp ts = BigIntegerConversions.toTimestamp(nanos, defaultConverter());

        assertEquals(Timestamp.from(instant), ts);
    }

    /* -------------------------------------------------
     *  9. toCalendar – respects epoch milliseconds
     * ------------------------------------------------- */
    @Test
    public void testToCalendar_Basic() {
        // 1_500_000_000_000 nanoseconds = 1_500_000 milliseconds
        BigInteger epochNanos = BigInteger.valueOf(1_500_000_000_000L);
        Calendar cal = BigIntegerConversions.toCalendar(epochNanos, defaultConverter());

        assertEquals(1_500_000L, cal.getTimeInMillis());
        // Verify that the calendar is using the converter's timezone (default system tz)
        assertEquals(ConverterOptions.getDefault().getTimeZone(), cal.getTimeZone());
    }

    /* -------------------------------------------------
     * 10. toZonedDateTime – basic conversion
     * ------------------------------------------------- */
    @Test
    public void testToZonedDateTime_Basic() {
        Instant instant = Instant.parse("2000-02-29T23:59:59.999999999Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, defaultConverter());

        ZoneId zone = defaultConverter().getOptions().getZoneId();
        assertEquals(instant.atZone(zone), zdt);
    }

    /* -------------------------------------------------
     * 11. toLocalDate – derived from ZonedDateTime
     * ------------------------------------------------- */
    @Test
    public void testToLocalDate_Basic() {
        LocalDate expected = LocalDate.of(2021, 12, 31);
        ZonedDateTime zdt = expected.atStartOfDay(ZoneId.of("UTC"));
        BigInteger nanos = BigInteger.valueOf(zdt.toInstant().getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(zdt.toInstant().getNano()));
        LocalDate result = BigIntegerConversions.toLocalDate(nanos, defaultConverter());
        assertEquals(expected, result);
    }

    /* -------------------------------------------------
     * 12. toLocalDateTime – derived from ZonedDateTime
     * ------------------------------------------------- */
    @Test
    public void testToLocalDateTime_Basic() {
        LocalDateTime expected = LocalDateTime.of(2021, 7, 15, 10, 20, 30, 400_000_000);
        ZonedDateTime zdt = expected.atZone(defaultConverter().getOptions().getZoneId());
        BigInteger nanos = BigInteger.valueOf(zdt.toInstant().getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(zdt.toInstant().getNano()));
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(nanos, defaultConverter());
        assertEquals(expected, result);
    }

    /* -------------------------------------------------
     * 13. toOffsetDateTime – derived from ZonedDateTime
     * ------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_Basic() {
        OffsetDateTime expected = OffsetDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        // Convert to an Instant first, then to nanos
        Instant instant = expected.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(nanos, defaultConverter());

        // The result will be in the converter's default ZoneOffset, not the original -5.
        // To verify correctness we compare the underlying instant.
        assertEquals(instant, result.toInstant());
    }

    /* -------------------------------------------------
     *  Edge case – zero nanoseconds for all conversion paths
     * ------------------------------------------------- */
    @Test
    public void testZeroNanoseconds_AllMethods() {
        BigInteger zero = BigInteger.ZERO;
        Converter conv = defaultConverter();

        assertEquals(BigDecimal.ZERO, BigIntegerConversions.toBigDecimal(zero, conv));
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000000"),
                BigIntegerConversions.toUUID(zero, conv));

        Instant instant = BigIntegerConversions.toInstant(zero, conv);
        assertEquals(Instant.EPOCH, instant);

        assertEquals(Date.from(Instant.EPOCH), BigIntegerConversions.toDate(zero, conv));
        assertEquals(new java.sql.Date(0L), BigIntegerConversions.toSqlDate(zero, conv));
        assertEquals(Timestamp.from(Instant.EPOCH), BigIntegerConversions.toTimestamp(zero, conv));
        assertEquals(Duration.ZERO, BigIntegerConversions.toDuration(zero, conv));

        // LocalTime of 00:00:00
        assertEquals(LocalTime.MIDNIGHT, BigIntegerConversions.toLocalTime(zero, conv));

        // Calendar at epoch millis = 0
        Calendar cal = BigIntegerConversions.toCalendar(zero, conv);
        assertEquals(0L, cal.getTimeInMillis());

        // ZonedDateTime/LocalDate/etc. all represent epoch start
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(zero, conv);
        assertEquals(Instant.EPOCH, zdt.toInstant());

        assertEquals(LocalDate.ofEpochDay(0), BigIntegerConversions.toLocalDate(zero, conv));
        assertEquals(LocalDateTime.ofInstant(Instant.EPOCH, conv.getOptions().getZoneId()),
                BigIntegerConversions.toLocalDateTime(zero, conv));
        assertEquals(OffsetDateTime.ofInstant(Instant.EPOCH, conv.getOptions().getZoneId()),
                BigIntegerConversions.toOffsetDateTime(zero, conv));
    }
}
