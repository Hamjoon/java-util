package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class InstantConversionsTest {

    /** Helper to create a Converter with default options (system default zone & timezone). */
    private static Converter createDefaultConverter() {
        // The ConverterOptions class in the library provides a no‑arg constructor that
        // initialises the zoneId and timeZone to the system defaults.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /** Helper to create a Converter that uses a specific ZoneId / TimeZone. */
    private static Converter createConverter(ZoneId zoneId, TimeZone timeZone) {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class exposes setters for these fields.
        // If they are not present, reflection would be required – the library in current
        // version does provide them.
        options.setZoneId(zoneId);
        options.setTimeZone(timeZone);
        return new Converter(options);
    }

    /* ---------------------------------------------------------------------- */
    /*  List of methods (package‑private static)                              */
    /* ---------------------------------------------------------------------- */
    // static Map toMap(Object from, Converter converter)
    // static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static long toLong(Object from, Converter converter)
    // static double toDouble(Object from, Converter converter)
    // static AtomicLong toAtomicLong(Object from, Converter converter)
    // static Timestamp toTimestamp(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Date toDate(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static LocalDate toLocalDate(Object from, Converter converter)
    // static LocalTime toLocalTime(Object from, Converter converter)

    /* ---------------------------------------------------------------------- */
    /*  Basic functional tests                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToMap_EpochInstant() {
        Instant instant = Instant.EPOCH; // 1970‑01‑01T00:00:00Z
        Converter conv = createDefaultConverter();

        Map result = InstantConversions.toMap(instant, conv);
        assertEquals(2, result.size());
        assertEquals(0L, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    @Test
    public void testToMap_NonZeroInstant() {
        Instant instant = Instant.ofEpochSecond(1_234_567L, 123_456_789);
        Converter conv = createDefaultConverter();

        Map result = InstantConversions.toMap(instant, conv);
        assertEquals(1_234_567L, result.get("seconds"));
        assertEquals(123_456_789, result.get("nanos"));
    }

    @Test
    public void testToZonedDateTime_UsesConverterZone() {
        Instant instant = Instant.parse("2023-03-25T12:34:56Z");
        ZoneId zone = ZoneId.of("America/New_York");
        Converter conv = createConverter(zone, TimeZone.getTimeZone(zone));

        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, conv);
        assertEquals(zone, zdt.getZone());
        // 12:34:56Z is 08:34:56 in New York (UTC‑4) on that date
        assertEquals(LocalDateTime.of(2023, 3, 25, 8, 34, 56), zdt.toLocalDateTime());
    }

    @Test
    public void testToOffsetDateTime_CorrectOffset() {
        Instant instant = Instant.parse("2022-12-31T23:00:00Z");
        // GMT+02:00 (e.g., Europe/Berlin in winter)
        ZoneId zone = ZoneId.of("Europe/Berlin");
        TimeZone tz = TimeZone.getTimeZone(zone);
        Converter conv = createConverter(zone, tz);

        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, conv);
        // Offset should be +02:00 (7200 seconds)
        assertEquals(ZoneOffset.ofHours(2), odt.getOffset());
        // Local date‑time should be 2023‑01‑01T01:00
        assertEquals(LocalDateTime.of(2023, 1, 1, 1, 0), odt.toLocalDateTime());
    }

    @Test
    public void testToLong_EpochAndMillis() {
        Instant instant = Instant.ofEpochMilli(1_600_000_000_123L);
        Converter conv = createDefaultConverter();

        long epochMilli = InstantConversions.toLong(instant, conv);
        assertEquals(1_600_000_000_123L, epochMilli);
    }

    @Test
    public void testToDouble_Precision() {
        Instant instant = Instant.ofEpochSecond(1_234_567L, 987_654_321);
        Converter conv = createDefaultConverter();

        double d = InstantConversions.toDouble(instant, conv);
        // Expected value: seconds + nanos / 1_000_000_000
        double expected = 1_234_567d + 987_654_321d / 1_000_000_000d;
        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.ofEpochMilli(42L);
        Converter conv = createDefaultConverter();

        AtomicLong al = InstantConversions.toAtomicLong(instant, conv);
        assertEquals(42L, al.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2020-05-20T15:30:45.123Z");
        Converter conv = createDefaultConverter();

        Timestamp ts = InstantConversions.toTimestamp(instant, conv);
        assertEquals(instant.toEpochMilli(), ts.getTime());
        assertEquals(123, ts.getNanos() % 1_000_000); // milliseconds part is stored in nanos
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.ofEpochMilli(0L);
        Converter conv = createDefaultConverter();

        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, conv);
        assertEquals(0L, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.ofEpochMilli(9_999L);
        Converter conv = createDefaultConverter();

        Date date = InstantConversions.toDate(instant, conv);
        assertEquals(9_999L, date.getTime());
    }

    @Test
    public void testToCalendar_MatchesEpochMilli() {
        Instant instant = Instant.ofEpochMilli(1_234_567_890L);
        Converter conv = createDefaultConverter();

        Calendar cal = InstantConversions.toCalendar(instant, conv);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigInteger_NanosecondPrecision() {
        Instant instant = Instant.ofEpochSecond(2L, 500_000_000); // 2.5 seconds
        Converter conv = createDefaultConverter();

        BigInteger bi = InstantConversions.toBigInteger(instant, conv);
        // 2 seconds * 1_000_000_000 + 500_000_000 = 2_500_000_000
        assertEquals(BigInteger.valueOf(2_500_000_000L), bi);
    }

    @Test
    public void testToBigDecimal_PreservesScale() {
        Instant instant = Instant.ofEpochSecond(3L, 250_000_000); // 3.25 seconds
        Converter conv = createDefaultConverter();

        BigDecimal bd = InstantConversions.toBigDecimal(instant, conv);
        BigDecimal expected = new BigDecimal("3.25");
        // Using compareTo to ignore possible trailing zeros
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2021-08-15T10:20:30Z");
        ZoneId zone = ZoneId.of("Asia/Tokyo"); // UTC+9
        Converter conv = createConverter(zone, TimeZone.getTimeZone(zone));

        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, conv);
        assertEquals(LocalDateTime.of(2021, 8, 15, 19, 20, 30), ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2021-12-31T23:00:00Z");
        ZoneId zone = ZoneId.of("Pacific/Auckland"); // UTC+13 (DST)
        Converter conv = createConverter(zone, TimeZone.getTimeZone(zone));

        LocalDate ld = InstantConversions.toLocalDate(instant, conv);
        // Should roll over to next calendar day
        assertEquals(LocalDate.of(2022, 1, 1), ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2022-01-01T00:15:00Z");
        ZoneId zone = ZoneId.of("Europe/London"); // UTC+0 (winter)
        Converter conv = createConverter(zone, TimeZone.getTimeZone(zone));

        LocalTime lt = InstantConversions.toLocalTime(instant, conv);
        assertEquals(LocalTime.of(0, 15), lt);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toMap(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toOffsetDateTime(null, conv);
    }

    @Test
    public void testToLong_MaxAndMinInstant() {
        Converter conv = createDefaultConverter();

        Instant max = Instant.MAX;
        Instant min = Instant.MIN;

        long maxMillis = InstantConversions.toLong(max, conv);
        long minMillis = InstantConversions.toLong(min, conv);

        assertEquals(max.toEpochMilli(), maxMillis);
        assertEquals(min.toEpochMilli(), minMillis);
    }

    @Test
    public void testToDouble_MaxInstant() {
        Converter conv = createDefaultConverter();
        Instant max = Instant.MAX;

        double d = InstantConversions.toDouble(max, conv);
        // The double representation will be huge; we only assert that it is positive and finite.
        assertTrue(d > 0);
        assertFalse(Double.isInfinite(d));
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toLong(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toAtomicLong(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toTimestamp(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toSqlDate(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toDate(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toCalendar(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toBigInteger(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toBigDecimal(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toLocalDateTime(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toLocalDate(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInstant() {
        Converter conv = createDefaultConverter();
        InstantConversions.toLocalTime(null, conv);
    }

    @Test
    public void testToOffsetDateTime_DifferentTimeZones() {
        Instant instant = Instant.parse("2021-06-01T12:00:00Z");

        // UTC
        Converter utcConv = createConverter(ZoneId.of("UTC"), TimeZone.getTimeZone("UTC"));
        OffsetDateTime utcOdt = InstantConversions.toOffsetDateTime(instant, utcConv);
        assertEquals(ZoneOffset.UTC, utcOdt.getOffset());

        // GMT‑5 (America/New_York in summer, offset -04:00)
        ZoneId nyZone = ZoneId.of("America/New_York");
        TimeZone nyTz = TimeZone.getTimeZone(nyZone);
        Converter nyConv = createConverter(nyZone, nyTz);
        OffsetDateTime nyOdt = InstantConversions.toOffsetDateTime(instant, nyConv);
        assertEquals(ZoneOffset.ofHours(-4), nyOdt.getOffset());
        assertEquals(LocalDateTime.of(2021, 6, 1, 8, 0), nyOdt.toLocalDateTime());
    }
}
