package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalDateConversionsTest {

    /** -----------------------------------------------------------------
     *  Helper to create a Converter with default options.
     *  The default options are used by the production code; they supply a
     *  ZoneId and a TimeZone that are consistent with the JVM default zone.
     *  ----------------------------------------------------------------- */
    private static Converter createDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /** -----------------------------------------------------------------
     *  1.  List of public‑ish (package‑private static) methods that are
     *      exercised by the tests.
     *
     *  public static Instant          toInstant(Object from, Converter converter)
     *  public static long            toLong(Object from, Converter converter)
     *  public static LocalDateTime   toLocalDateTime(Object from, Converter converter)
     *  public static ZonedDateTime   toZonedDateTime(Object from, Converter converter)
     *  public static OffsetDateTime  toOffsetDateTime(Object from, Converter converter)
     *  public static double          toDouble(Object from, Converter converter)
     *  public static AtomicLong      toAtomicLong(Object from, Converter converter)
     *  public static Timestamp       toTimestamp(Object from, Converter converter)
     *  public static Calendar        toCalendar(Object from, Converter converter)
     *  public static java.sql.Date   toSqlDate(Object from, Converter converter)
     *  public static Date            toDate(Object from, Converter converter)
     *  public static BigInteger      toBigInteger(Object from, Converter converter)
     *  public static BigDecimal      toBigDecimal(Object from, Converter converter)
     *  public static String          toString(Object from, Converter converter)
     *  public static Map<String,Object> toMap(Object from, Converter converter)
     * ----------------------------------------------------------------- */

    /* -----------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ----------------------------------------------------------------- */

    @Test
    public void testToInstant() {
        LocalDate ld = LocalDate.of(2020, 5, 15);
        Converter conv = createDefaultConverter();
        ZoneId zone = conv.getOptions().getZoneId();

        Instant expected = ld.atStartOfDay(zone).toInstant();
        Instant actual = LocalDateConversions.toInstant(ld, conv);

        assertEquals("Instant must represent midnight of the supplied LocalDate in the Converter's zone",
                     expected, actual);
    }

    @Test
    public void testToLong() {
        LocalDate ld = LocalDate.of(1970, 1, 1);
        Converter conv = createDefaultConverter();

        long expected = ld.atStartOfDay(conv.getOptions().getZoneId()).toInstant().toEpochMilli();
        long actual = LocalDateConversions.toLong(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDate ld = LocalDate.of(1999, 12, 31);
        Converter conv = createDefaultConverter();

        LocalDateTime expected = ld.atStartOfDay(conv.getOptions().getZoneId()).toLocalDateTime();
        LocalDateTime actual = LocalDateConversions.toLocalDateTime(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        LocalDate ld = LocalDate.of(2005, 2, 20);
        Converter conv = createDefaultConverter();

        ZonedDateTime expected = ZonedDateTime.of(ld, LocalTime.MIDNIGHT, conv.getOptions().getZoneId());
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        LocalDate ld = LocalDate.of(2010, 7, 4);
        Converter conv = createDefaultConverter();

        TimeZone tz = conv.getOptions().getTimeZone();
        int offsetSeconds = tz.getOffset(System.currentTimeMillis()) / 1000;
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(offsetSeconds);

        OffsetDateTime expected = OffsetDateTime.of(ld, LocalTime.MIDNIGHT, offset);
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        LocalDate ld = LocalDate.of(2021, 1, 1);
        Converter conv = createDefaultConverter();

        double expected = ld.atStartOfDay(conv.getOptions().getZoneId())
                            .toInstant()
                            .toEpochMilli() / 1000d;
        double actual = LocalDateConversions.toDouble(ld, conv);

        assertEquals(expected, actual, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        LocalDate ld = LocalDate.of(1995, 3, 12);
        Converter conv = createDefaultConverter();

        long expected = LocalDateConversions.toLong(ld, conv);
        AtomicLong actual = LocalDateConversions.toAtomicLong(ld, conv);

        assertEquals(expected, actual.get());
    }

    @Test
    public void testToTimestamp() {
        LocalDate ld = LocalDate.of(2000, 2, 29);
        Converter conv = createDefaultConverter();

        long expectedMillis = ld.toEpochDay() * 86_400_000L;
        Timestamp expected = new Timestamp(expectedMillis);
        Timestamp actual = LocalDateConversions.toTimestamp(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        LocalDate ld = LocalDate.of(2015, 11, 5);
        Converter conv = createDefaultConverter();

        ZonedDateTime zdt = LocalDateConversions.toZonedDateTime(ld, conv);
        Calendar cal = LocalDateConversions.toCalendar(ld, conv);

        assertEquals(conv.getOptions().getTimeZone(), cal.getTimeZone());
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        LocalDate ld = LocalDate.of(1999, 1, 1);
        Converter conv = createDefaultConverter();

        long expectedMillis = LocalDateConversions.toLong(ld, conv);
        java.sql.Date expected = new java.sql.Date(expectedMillis);
        java.sql.Date actual = LocalDateConversions.toSqlDate(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        LocalDate ld = LocalDate.of(2022, 12, 31);
        Converter conv = createDefaultConverter();

        long expectedMillis = LocalDateConversions.toLong(ld, conv);
        Date expected = new Date(expectedMillis);
        Date actual = LocalDateConversions.toDate(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        LocalDate ld = LocalDate.of(2001, 9, 9);
        Converter conv = createDefaultConverter();

        // The implementation delegates to InstantConversions; the contract is that the
        // resulting BigInteger represents the same epoch‑millisecond value.
        BigInteger expected = BigInteger.valueOf(LocalDateConversions.toLong(ld, conv));
        BigInteger actual = LocalDateConversions.toBigInteger(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        LocalDate ld = LocalDate.of(2003, 4, 1);
        Converter conv = createDefaultConverter();

        BigDecimal expected = BigDecimal.valueOf(LocalDateConversions.toLong(ld, conv));
        BigDecimal actual = LocalDateConversions.toBigDecimal(ld, conv);

        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToString() {
        LocalDate ld = LocalDate.of(2018, 8, 18);
        Converter conv = createDefaultConverter();

        String expected = ld.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String actual = LocalDateConversions.toString(ld, conv);

        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        LocalDate ld = LocalDate.of(2023, 3, 14);
        Converter conv = createDefaultConverter();

        Map<String, Object> map = LocalDateConversions.toMap(ld, conv);

        // The map must contain exactly one entry whose value equals the ISO string.
        assertThat(map.entrySet(), hasSize(1));
        assertThat(map.values(), contains(ld.toString()));
    }

    /* -----------------------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS
     * ----------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullFrom() {
        Converter conv = createDefaultConverter();
        LocalDateConversions.toInstant(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType() {
        Converter conv = createDefaultConverter();
        LocalDateConversions.toInstant("2020-01-01", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullConverter() {
        LocalDate ld = LocalDate.now();
        LocalDateConversions.toInstant(ld, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullFrom() {
        Converter conv = createDefaultConverter();
        LocalDateConversions.toZonedDateTime(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        Converter conv = createDefaultConverter();
        LocalDateConversions.toZonedDateTime(12345, conv);
    }

    @Test
    public void testToOffsetDateTime_OffsetEdgeCase() {
        // Use a time zone with a known non‑zero offset (e.g., America/New_York)
        ConverterOptions options = new ConverterOptions();
        options.setTimeZone(TimeZone.getTimeZone("America/New_York"));
        options.setZoneId(ZoneId.of("America/New_York"));
        Converter conv = new Converter(options);

        LocalDate ld = LocalDate.of(2021, 11, 7); // Daylight‑saving‑time transition day
        OffsetDateTime odt = LocalDateConversions.toOffsetDateTime(ld, conv);

        // Verify that the offset matches the zone’s offset at the *current* moment
        int offsetSeconds = options.getTimeZone().getOffset(System.currentTimeMillis()) / 1000;
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        assertEquals(expectedOffset, odt.getOffset());
    }

    @Test
    public void testToTimestamp_EpochDayBoundary() {
        // 1970‑01‑01 is epoch day 0; the timestamp should be exactly 0.
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        Converter conv = createDefaultConverter();

        Timestamp ts = LocalDateConversions.toTimestamp(epoch, conv);
        assertEquals(0L, ts.getTime());
    }

    @Test
    public void testToCalendar_TimeZoneConsistency() {
        // Force a specific time zone and verify the Calendar inherits it.
        ConverterOptions options = new ConverterOptions();
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        options.setTimeZone(tz);
        options.setZoneId(ZoneId.of("GMT+02:00"));
        Converter conv = new Converter(options);

        LocalDate ld = LocalDate.of(2000, 1, 1);
        Calendar cal = LocalDateConversions.toCalendar(ld, conv);

        assertEquals(tz, cal.getTimeZone());
    }

    @Test
    public void testToMap_ContainsValueOnly() {
        // Ensure the map contains the string representation even if the constant key
        // is unknown to the test code.
        LocalDate ld = LocalDate.of(2024, 2, 29);
        Converter conv = createDefaultConverter();

        Map<String, Object> map = LocalDateConversions.toMap(ld, conv);
        assertTrue("Map must contain the ISO string of the LocalDate",
                   map.values().contains(ld.toString()));
    }
}
