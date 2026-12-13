package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InstantConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper to build a Converter mock that returns the supplied ZoneId and
     * TimeZone via its ConverterOptions mock.
     * ---------------------------------------------------------------------- */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        // Mock the ConverterOptions
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);

        // Mock the Converter itself
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /* ----------------------------------------------------------------------
     * 1. toMap()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMapBasic() {
        Instant instant = Instant.ofEpochSecond(12345L, 678_000_000);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) InstantConversions.toMap(instant, converter);
        assertEquals(2, map.size());
        assertEquals(12345L, map.get("seconds"));
        assertEquals(678_000_000, map.get("nanos"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInstant() {
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());
        InstantConversions.toMap(null, converter);
    }

    /* ----------------------------------------------------------------------
     * 2. toZonedDateTime()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTimeUsesConverterZone() {
        Instant instant = Instant.parse("2023-03-25T12:34:56Z");
        ZoneId customZone = ZoneId.of("America/New_York");
        Converter converter = mockConverter(customZone, TimeZone.getTimeZone(customZone));

        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, converter);
        assertEquals(customZone, zdt.getZone());
        assertEquals(LocalDateTime.of(2023, 3, 25, 8, 34, 56), zdt.toLocalDateTime()); // EST = UTC‑5
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTimeNullInstant() {
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());
        InstantConversions.toZonedDateTime(null, converter);
    }

    /* ----------------------------------------------------------------------
     * 3. toOffsetDateTime()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTimeUsesTimeZoneOffset() {
        Instant instant = Instant.parse("2023-06-01T15:00:00Z");
        // Use a TimeZone with +02:00 offset (e.g., Europe/Paris in summer)
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        ZoneId zid = tz.toZoneId();
        Converter converter = mockConverter(zid, tz);

        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, converter);
        // Expected offset is +02:00 (7200 seconds)
        assertEquals(ZoneOffset.ofHours(2), odt.getOffset());
        assertEquals(LocalDateTime.of(2023, 6, 1, 17, 0, 0), odt.toLocalDateTime());
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTimeNullInstant() {
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());
        InstantConversions.toOffsetDateTime(null, converter);
    }

    /* ----------------------------------------------------------------------
     * 4. toLong()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLongMatchesEpochMilli() {
        Instant instant = Instant.ofEpochMilli(1_600_000_123_456L);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        long millis = InstantConversions.toLong(instant, converter);
        assertEquals(1_600_000_123_456L, millis);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNullInstant() {
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());
        InstantConversions.toLong(null, converter);
    }

    /* ----------------------------------------------------------------------
     * 5. toDouble()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDoubleWithNanos() {
        Instant instant = Instant.ofEpochSecond(10L, 500_000_000); // 10.5 seconds
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        double d = InstantConversions.toDouble(instant, converter);
        assertEquals(10.5, d, 1e-12);
    }

    @Test
    public void testToDoubleNegativeInstant() {
        Instant instant = Instant.ofEpochSecond(-5L, 250_000_000); // -4.75 seconds
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        double d = InstantConversions.toDouble(instant, converter);
        assertEquals(-4.75, d, 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNullInstant() {
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());
        InstantConversions.toDouble(null, converter);
    }

    /* ----------------------------------------------------------------------
     * 6. toAtomicLong()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.ofEpochMilli(9_999L);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        AtomicLong atomic = InstantConversions.toAtomicLong(instant, converter);
        assertEquals(9_999L, atomic.get());
    }

    /* ----------------------------------------------------------------------
     * 7. toTimestamp()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToTimestamp() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        Timestamp ts = InstantConversions.toTimestamp(instant, converter);
        assertEquals(instant.toEpochMilli(), ts.getTime());
        assertEquals(instant.getNano(), ts.getNanos());
    }

    /* ----------------------------------------------------------------------
     * 8. toSqlDate()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate() {
        Instant instant = Instant.ofEpochMilli(1_234_567_890L);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
        assertEquals(1_234_567_890L, sqlDate.getTime());
    }

    /* ----------------------------------------------------------------------
     * 9. toDate()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDate() {
        Instant instant = Instant.ofEpochMilli(2_000L);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        java.util.Date date = InstantConversions.toDate(instant, converter);
        assertEquals(2_000L, date.getTime());
    }

    /* ----------------------------------------------------------------------
     * 10. toCalendar()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar() {
        Instant instant = Instant.ofEpochMilli(5_555_555L);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        Calendar cal = InstantConversions.toCalendar(instant, converter);
        assertEquals(5_555_555L, cal.getTimeInMillis());
    }

    /* ----------------------------------------------------------------------
     * 11. toBigInteger()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochSecond(3L, 400_000_000);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        BigInteger expected = BigInteger.valueOf(3L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(400_000_000L));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigIntegerNegativeSeconds() {
        Instant instant = Instant.ofEpochSecond(-2L, 250_000_000);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        BigInteger expected = BigInteger.valueOf(-2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(250_000_000L));
        assertEquals(expected, bi);
    }

    /* ----------------------------------------------------------------------
     * 12. toBigDecimal()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochSecond(7L, 123_456_789);
        Converter converter = mockConverter(ZoneId.systemDefault(), TimeZone.getDefault());

        BigDecimal bd = InstantConversions.toBigDecimal(instant, converter);
        // Use the same conversion logic as the class under test for verification
        double expected = BigDecimal.valueOf(7L)
                .add(BigDecimal.valueOf(123_456_789).divide(BigDecimal.valueOf(1_000_000_000)));
        assertEquals(expected, bd.doubleValue(), 1e-12);
    }

    /* ----------------------------------------------------------------------
     * 13. toLocalDateTime()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2022-12-31T23:59:59Z");
        ZoneId zone = ZoneId.of("Asia/Tokyo"); // UTC+9
        Converter converter = mockConverter(zone, TimeZone.getTimeZone(zone));

        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, converter);
        assertEquals(LocalDateTime.of(2023, 1, 1, 8, 59, 59), ldt);
    }

    /* ----------------------------------------------------------------------
     * 14. toLocalDate()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2020-02-29T12:00:00Z");
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = mockConverter(zone, TimeZone.getTimeZone(zone));

        LocalDate ld = InstantConversions.toLocalDate(instant, converter);
        assertEquals(LocalDate.of(2020, 2, 29), ld);
    }

    /* ----------------------------------------------------------------------
     * 15. toLocalTime()
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2021-07-01T03:15:30Z");
        ZoneId zone = ZoneId.of("America/Los_Angeles"); // UTC‑8 (or -7 with DST)
        Converter converter = mockConverter(zone, TimeZone.getTimeZone(zone));

        LocalTime lt = InstantConversions.toLocalTime(instant, converter);
        // For July 1, Los Angeles is PDT (UTC‑7)
        assertEquals(LocalTime.of(20, 15, 30), lt);
    }

    /* ----------------------------------------------------------------------
     * 16. Null handling for the remaining methods (they all cast to Instant)
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        InstantConversions.toLong(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        InstantConversions.toDouble(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        InstantConversions.toAtomicLong(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestampNull() {
        InstantConversions.toTimestamp(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDateNull() {
        InstantConversions.toSqlDate(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToDateNull() {
        InstantConversions.toDate(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNull() {
        InstantConversions.toCalendar(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        InstantConversions.toBigInteger(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        InstantConversions.toBigDecimal(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTimeNull() {
        InstantConversions.toLocalDateTime(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateNull() {
        InstantConversions.toLocalDate(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNull() {
        InstantConversions.toLocalTime(null, mockConverter(ZoneId.systemDefault(), TimeZone.getDefault()));
    }

    /* ----------------------------------------------------------------------
     * Summary of public static methods in InstantConversions (extracted):
     *
     *  Map               toMap(Object, Converter)
     *  ZonedDateTime     toZonedDateTime(Object, Converter)
     *  OffsetDateTime    toOffsetDateTime(Object, Converter)
     *  long              toLong(Object, Converter)
     *  double            toDouble(Object, Converter)
     *  AtomicLong        toAtomicLong(Object, Converter)
     *  Timestamp         toTimestamp(Object, Converter)
     *  java.sql.Date     toSqlDate(Object, Converter)
     *  Date              toDate(Object, Converter)
     *  Calendar          toCalendar(Object, Converter)
     *  BigInteger        toBigInteger(Object, Converter)
     *  BigDecimal        toBigDecimal(Object, Converter)
     *  LocalDateTime     toLocalDateTime(Object, Converter)
     *  LocalDate         toLocalDate(Object, Converter)
     *  LocalTime         toLocalTime(Object, Converter)
     * ---------------------------------------------------------------------- */
}
