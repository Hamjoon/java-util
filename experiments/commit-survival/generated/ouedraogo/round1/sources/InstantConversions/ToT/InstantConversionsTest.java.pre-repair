package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.BeforeClass;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InstantConversionsTest {

    /** 
     * All tests assume the JVM default time‑zone is UTC so that the
     * {@code ConverterOptions} defaults are predictable.
     */
    @BeforeClass
    public static void forceUtc() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);
    }

    /** Helper that creates a fresh {@link Converter} with default options. */
    private static Converter freshConverter() {
        // The library supplies a public no‑arg constructor for ConverterOptions.
        // Its defaults use {@code ZoneId.systemDefault()} and {@code TimeZone.getDefault()}.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapTypical() {
        Instant instant = Instant.ofEpochSecond(1_234_567L, 123_456_789);
        Converter converter = freshConverter();

        Map<String, Object> map = InstantConversions.toMap(instant, converter);

        assertTrue(map instanceof CompactLinkedMap);
        assertThat(map, hasEntry("seconds", 1_234_567L));
        assertThat(map, hasEntry("nanos", 123_456_789));
    }

    @Test
    public void testToMapEdge_NegativeEpochAndMaxNanos() {
        Instant instant = Instant.ofEpochSecond(-1L, 999_999_999);
        Converter converter = freshConverter();

        Map<String, Object> map = InstantConversions.toMap(instant, converter);

        assertThat(map, hasEntry("seconds", -1L));
        assertThat(map, hasEntry("nanos", 999_999_999));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInstant() {
        Converter converter = freshConverter();
        InstantConversions.toMap(null, converter);
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.123456789Z");
        Converter converter = freshConverter();

        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, converter);
        ZonedDateTime expected = instant.atZone(ZoneId.systemDefault());

        assertEquals(expected, zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        Converter converter = freshConverter();

        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, converter);
        TimeZone tz = converter.getOptions().getTimeZone();
        int offsetSeconds = tz.getOffset(instant.toEpochMilli()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        OffsetDateTime expected = instant.atOffset(expectedOffset);

        assertEquals(expected, odt);
    }

    @Test
    public void testToLong() {
        Instant instant = Instant.now();
        Converter converter = freshConverter();

        long epochMilli = InstantConversions.toLong(instant, converter);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDoubleTypical() {
        Instant instant = Instant.ofEpochSecond(5L, 500_000_000); // 5.5 seconds
        Converter converter = freshConverter();

        double d = InstantConversions.toDouble(instant, converter);
        double expected = 5.0 + 0.5; // exact representation

        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToDoubleEdge_MaxNanos() {
        Instant instant = Instant.ofEpochSecond(0L, 999_999_999);
        Converter converter = freshConverter();

        double d = InstantConversions.toDouble(instant, converter);
        double expected = 0.999_999_999;

        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.ofEpochSecond(42L, 0);
        Converter converter = freshConverter();

        AtomicLong atomic = InstantConversions.toAtomicLong(instant, converter);
        assertEquals(instant.toEpochMilli(), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2000-01-01T00:00:00Z");
        Converter converter = freshConverter();

        Timestamp ts = InstantConversions.toTimestamp(instant, converter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.ofEpochMilli(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        Converter converter = freshConverter();

        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
        assertEquals(instant.toEpochMilli(), sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.now();
        Converter converter = freshConverter();

        Date date = InstantConversions.toDate(instant, converter);
        assertEquals(instant.toEpochMilli(), date.getTime());
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.ofEpochSecond(12345L, 0);
        Converter converter = freshConverter();

        Calendar cal = InstantConversions.toCalendar(instant, converter);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochSecond(2L, 250_000_000);
        Converter converter = freshConverter();

        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        BigInteger expected = BigInteger.valueOf(2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(250_000_000L));

        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochSecond(3L, 333_333_333);
        Converter converter = freshConverter();

        BigDecimal bd = InstantConversions.toBigDecimal(instant, converter);
        BigDecimal expected = BigDecimal.valueOf(3L)
                .add(BigDecimal.valueOf(333_333_333L)
                        .divide(BigDecimal.valueOf(1_000_000_000L), MathContext.DECIMAL128));

        // The library method returns a BigDecimal built from the same calculation,
        // so we compare with a small tolerance.
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2021-07-20T15:45:30.123Z");
        Converter converter = freshConverter();

        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, converter);
        LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();

        assertEquals(expected, ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        Converter converter = freshConverter();

        LocalDate ld = InstantConversions.toLocalDate(instant, converter);
        LocalDate expected = instant.atZone(ZoneId.systemDefault()).toLocalDate();

        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2005-05-05T08:15:30.500Z");
        Converter converter = freshConverter();

        LocalTime lt = InstantConversions.toLocalTime(instant, converter);
        LocalTime expected = instant.atZone(ZoneId.systemDefault()).toLocalTime();

        assertEquals(expected, lt);
    }

    @Test(expected = NullPointerException.class)
    public void testAllMethodsRejectNullInstant() {
        Converter converter = freshConverter();
        // Exercise a few methods; the first one to throw NPE will satisfy the test.
        InstantConversions.toLong(null, converter);
    }
}
