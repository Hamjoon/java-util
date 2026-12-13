package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigIntegerConversionsTest {

    // Mocked Converter and its options – used for all tests
    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        mockConverter = Mockito.mock(Converter.class);
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Use UTC everywhere – makes expected values deterministic
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    /* -----------------------------------------------------------------------
     *  List of public (package‑private static) methods in BigIntegerConversions
     * -----------------------------------------------------------------------
     *
     *  static BigDecimal      toBigDecimal(Object from, Converter converter)
     *  static UUID             toUUID(Object from, Converter converter)
     *  static Date             toDate(Object from, Converter converter)
     *  static java.sql.Date    toSqlDate(Object from, Converter converter)
     *  static Timestamp        toTimestamp(Object from, Converter converter)
     *  static Calendar         toCalendar(Object from, Converter converter)
     *  static ZonedDateTime    toZonedDateTime(Object from, Converter converter)
     *  static LocalTime        toLocalTime(Object from, Converter converter)
     *  static LocalDate        toLocalDate(Object from, Converter converter)
     *  static LocalDateTime    toLocalDateTime(Object from, Converter converter)
     *  static OffsetTime       toOffsetTime(Object from, Converter converter)
     *  static OffsetDateTime   toOffsetDateTime(Object from, Converter converter)
     *  static Instant          toInstant(Object from, Converter converter)
     *  static Duration         toDuration(Object from, Converter converter)
     */

    /* -------------------------- BASIC FUNCTIONAL TESTS -------------------------- */

    @Test
    public void testToBigDecimal() {
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bi);
        assertEquals(expected, BigIntegerConversions.toBigDecimal(bi, mockConverter));
    }

    @Test
    public void testToUUID_PositiveNumber() {
        // 128‑bit value = 0x000102030405060708090a0b0c0d0e0f
        BigInteger bi = new BigInteger("72623859790382856" // decimal of 0x0102030405060708
                + "72340172838076673", 10); // add low 64‑bits
        // Simpler: use a known UUID string and convert to BigInteger
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        BigInteger biFromUuid = new BigInteger(uuid.toString().replaceAll("-", ""), 16);
        UUID result = BigIntegerConversions.toUUID(biFromUuid, mockConverter);
        assertEquals(uuid, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeNumberThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toUUID(negative, mockConverter);
    }

    @Test
    public void testToDate() {
        // 1_500_000_000_000_000_000 nanoseconds = 1_500_000_000 milliseconds = 2017‑07‑14T02:40:00Z
        BigInteger nanos = BigInteger.valueOf(1_500_000_000L).multiply(BigInteger.valueOf(1_000_000L));
        Date date = BigIntegerConversions.toDate(nanos, mockConverter);
        assertEquals(Instant.ofEpochMilli(1_500_000_000L), date.toInstant());
    }

    @Test
    public void testToSqlDate() {
        // 2020‑01‑01 -> epoch milli = 1577836800000
        long epochMilli = 1577836800000L;
        BigInteger nanos = BigInteger.valueOf(epochMilli).multiply(BigInteger.valueOf(1_000_000L));
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, mockConverter);
        assertEquals(LocalDate.of(2020, 1, 1), sqlDate.toLocalDate());
    }

    @Test
    public void testToTimestamp() {
        BigInteger nanos = BigInteger.valueOf(1_600_000_000L).multiply(BigInteger.valueOf(1_000_000L));
        Timestamp ts = BigIntegerConversions.toTimestamp(nanos, mockConverter);
        assertEquals(Instant.ofEpochSecond(1_600_000_000L), ts.toInstant());
    }

    @Test
    public void testToCalendar() {
        BigInteger nanos = BigInteger.valueOf(1_600_000_000L).multiply(BigInteger.valueOf(1_000_000L));
        Calendar cal = BigIntegerConversions.toCalendar(nanos, mockConverter);
        assertEquals(ZoneId.of("UTC"), cal.getTimeZone().toZoneId());
        assertEquals(1_600_000_000L, cal.getTimeInMillis() / 1000L);
    }

    @Test
    public void testToZonedDateTime() {
        BigInteger nanos = BigInteger.valueOf(1_600_000_000L).multiply(BigInteger.valueOf(1_000_000L));
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, mockConverter);
        assertEquals(Instant.ofEpochSecond(1_600_000_000L), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testToLocalTime_Valid() {
        // 12:34:56.789123456 -> nanoseconds of day
        long nanos = LocalTime.of(12, 34, 56, 789_123_456).toNanoOfDay();
        BigInteger bi = BigInteger.valueOf(nanos);
        LocalTime lt = BigIntegerConversions.toLocalTime(bi, mockConverter);
        assertEquals(LocalTime.of(12, 34, 56, 789_123_456), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeThrows() {
        BigInteger bi = BigInteger.valueOf(-1);
        BigIntegerConversions.toLocalTime(bi, mockConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLargeThrows() {
        // 24 hours = 86_400_000_000_000 nanoseconds, which is out of range (max 86_399_999_999_999)
        BigInteger bi = BigInteger.valueOf(86_400_000_000_000L);
        BigIntegerConversions.toLocalTime(bi, mockConverter);
    }

    @Test
    public void testToLocalDate() {
        // Use the same value as testToZonedDateTime (2020‑09‑13T12:26:40Z)
        BigInteger nanos = BigInteger.valueOf(1_600_000_000L).multiply(BigInteger.valueOf(1_000_000L));
        LocalDate ld = BigIntegerConversions.toLocalDate(nanos, mockConverter);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochSecond(1_600_000_000L), ZoneId.of("UTC")), ld);
    }

    @Test
    public void testToLocalDateTime() {
        BigInteger nanos = BigInteger.valueOf(1_600_123_456L).multiply(BigInteger.valueOf(1_000_000L));
        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(nanos, mockConverter);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochSecond(1_600_123_456L), ZoneId.of("UTC")), ldt);
    }

    @Test
    public void testToOffsetTime_Valid() {
        // 01:02:03.004005006 offset UTC
        long totalNanos = LocalTime.of(1, 2, 3, 4_005_006).toNanoOfDay();
        BigInteger bi = BigInteger.valueOf(totalNanos);
        OffsetTime ot = BigIntegerConversions.toOffsetTime(bi, mockConverter);
        assertEquals(OffsetTime.of(LocalTime.of(1, 2, 3, 4_005_006), ZoneOffset.UTC), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_NegativeThrows() {
        BigInteger bi = BigInteger.valueOf(-10);
        BigIntegerConversions.toOffsetTime(bi, mockConverter);
    }

    @Test
    public void testToOffsetDateTime() {
        BigInteger nanos = BigInteger.valueOf(1_600_123_456L).multiply(BigInteger.valueOf(1_000_000L));
        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(nanos, mockConverter);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1_600_123_456L), ZoneId.of("UTC")), odt);
    }

    @Test
    public void testToInstant() {
        // 123456789 seconds + 987654321 nanoseconds
        BigInteger seconds = BigInteger.valueOf(123_456_789L);
        BigInteger nanos = BigInteger.valueOf(987_654_321L);
        BigInteger total = seconds.multiply(BigIntegerConversions.BILLION).add(nanos);
        Instant instant = BigIntegerConversions.toInstant(total, mockConverter);
        assertEquals(Instant.ofEpochSecond(123_456_789L, 987_654_321L), instant);
    }

    @Test
    public void testToDuration() {
        // 10 seconds + 500 ms
        BigInteger totalNanos = BigInteger.valueOf(10L).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(500_000_000L));
        Duration duration = BigIntegerConversions.toDuration(totalNanos, mockConverter);
        assertEquals(Duration.ofSeconds(10, 500_000_000L), duration);
    }

    /* --------------------------- EDGE & EXCEPTION CASES --------------------------- */

    @Test
    public void testToSQLDate_EpochStart() {
        // 1970‑01‑01
        BigInteger nanos = BigInteger.ZERO;
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, mockConverter);
        assertEquals(LocalDate.of(1970, 1, 1), sqlDate.toLocalDate());
    }

    @Test
    public void testToCalendar_LargeFutureDate() {
        // 3000‑01‑01T00:00:00Z
        Instant future = LocalDate.of(3000, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant();
        BigInteger nanos = BigInteger.valueOf(future.getEpochSecond()).multiply(BigIntegerConversions.BILLION);
        Calendar cal = BigIntegerConversions.toCalendar(nanos, mockConverter);
        assertEquals(Year.of(3000).atMonth(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant(),
                cal.toInstant());
    }

    @Test
    public void testToLocalTime_Zero() {
        BigInteger zero = BigInteger.ZERO;
        LocalTime lt = BigIntegerConversions.toLocalTime(zero, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test
    public void testToOffsetTime_Zero() {
        BigInteger zero = BigInteger.ZERO;
        OffsetTime ot = BigIntegerConversions.toOffsetTime(zero, mockConverter);
        assertEquals(OffsetTime.of(LocalTime.MIDNIGHT, ZoneOffset.UTC), ot);
    }

    @Test
    public void testToInstant_MaxLongSeconds() {
        // Use a value that fits into long seconds but large nanoseconds part
        long maxSeconds = Long.MAX_VALUE / 1_000_000_000L; // keep within long range
        BigInteger total = BigInteger.valueOf(maxSeconds).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(123));
        Instant instant = BigIntegerConversions.toInstant(total, mockConverter);
        assertEquals(Instant.ofEpochSecond(maxSeconds, 123), instant);
    }

    @Test
    public void testToDuration_NegativeInput() {
        // Duration can be negative – ensure method handles it correctly
        BigInteger totalNanos = BigInteger.valueOf(-5_000_000_000L); // -5 seconds
        Duration duration = BigIntegerConversions.toDuration(totalNanos, mockConverter);
        assertEquals(Duration.ofSeconds(-5), duration);
    }
}
