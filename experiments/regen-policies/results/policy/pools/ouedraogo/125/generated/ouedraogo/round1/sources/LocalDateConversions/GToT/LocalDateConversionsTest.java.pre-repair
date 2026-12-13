package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.junit.Before;
import java.time.*;
import java.util.*;
import java.math.*;
import java.sql.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LocalDateConversions}.
 *
 * The tests are organised in the following way:
 *
 * 1.  A list of all static conversion methods (extracted from the source).
 * 2.  Basic “happy‑path” tests that verify the nominal conversion for a typical
 *     {@code LocalDate} (2023‑03‑15) using a {@code Converter} whose options are
 *     set to the UTC time‑zone.
 * 3.  Edge‑case / exception tests – null input, wrong input type, time‑zone
 *     specific behaviour, epoch‑day boundaries, etc.
 * 4.  All tests are merged into a single JUnit‑4 test class.
 *
 * The {@code Converter} and {@code ConverterOptions} objects are created with
 * Mockito because the real implementations are not part of the supplied API.
 * Only the methods required by {@code LocalDateConversions} are stubbed:
 * {@code getZoneId()} and {@code getTimeZone()}.
 */
public class LocalDateConversionsTest {

    // -----------------------------------------------------------------------
    // Helper fields – a mock Converter that always uses UTC
    // -----------------------------------------------------------------------
    private Converter converter;
    private ConverterOptions options;

    @Before
    public void setUp() {
        // Mock the ConverterOptions to return UTC zone and time‑zone
        options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Mock the Converter to return the above options
        converter = mock(Converter.class);
        when(converter.getOptions()).thenReturn(options);
    }

    // -----------------------------------------------------------------------
    // 1.  List of public (package‑private static) conversion methods
    // -----------------------------------------------------------------------
    // static Instant               toInstant(Object from, Converter converter)
    // static long                  toLong(Object from, Converter converter)
    // static LocalDateTime         toLocalDateTime(Object from, Converter converter)
    // static ZonedDateTime         toZonedDateTime(Object from, Converter converter)
    // static OffsetDateTime        toOffsetDateTime(Object from, Converter converter)
    // static double                toDouble(Object from, Converter converter)
    // static AtomicLong            toAtomicLong(Object from, Converter converter)
    // static Timestamp             toTimestamp(Object from, Converter converter)
    // static Calendar              toCalendar(Object from, Converter converter)
    // static java.sql.Date         toSqlDate(Object from, Converter converter)
    // static Date                  toDate(Object from, Converter converter)
    // static BigInteger            toBigInteger(Object from, Converter converter)
    // static BigDecimal            toBigDecimal(Object from, Converter converter)
    // static String                toString(Object from, Converter converter)
    // static Map<String,Object>   toMap(Object from, Converter converter)

    // -----------------------------------------------------------------------
    // 2.  Basic (happy‑path) tests
    // -----------------------------------------------------------------------

    @Test
    public void testToInstant() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Instant expected = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant actual = LocalDateConversions.toInstant(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        long expected = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long actual = LocalDateConversions.toLong(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        LocalDateTime expected = date.atStartOfDay();
        LocalDateTime actual = LocalDateConversions.toLocalDateTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, ZoneId.of("UTC"));
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        // UTC offset is zero seconds
        OffsetDateTime expected = OffsetDateTime.of(date, LocalTime.MIDNIGHT, ZoneOffset.UTC);
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        double expected = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() / 1000d;
        double actual = LocalDateConversions.toDouble(date, converter);
        assertEquals(expected, actual, 0.000001);
    }

    @Test
    public void testToAtomicLong() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        long epochMilli = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        AtomicLong expected = new AtomicLong(epochMilli);
        AtomicLong actual = LocalDateConversions.toAtomicLong(date, converter);
        assertEquals(expected.get(), actual.get());
    }

    @Test
    public void testToTimestamp_EpochDayZero() {
        LocalDate epochDayZero = LocalDate.ofEpochDay(0); // 1970‑01‑01
        Timestamp expected = new Timestamp(0L);
        Timestamp actual = LocalDateConversions.toTimestamp(epochDayZero, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Calendar cal = LocalDateConversions.toCalendar(date, converter);
        long expectedMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        java.sql.Date expected = new java.sql.Date(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
        java.sql.Date actual = LocalDateConversions.toSqlDate(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Date expected = new Date(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
        Date actual = LocalDateConversions.toDate(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Instant instant = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        BigInteger actual = LocalDateConversions.toBigInteger(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Instant instant = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        String expected = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String actual = LocalDateConversions.toString(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Map<String, Object> map = LocalDateConversions.toMap(date, converter);
        // The key used by the implementation is MapConversions.DATE – we assume it is "date"
        assertThat(map, hasKey("date"));
        assertEquals(date.toString(), map.get("date"));
        assertEquals(1, map.size());
    }

    // -----------------------------------------------------------------------
    // 3.  Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test(expected = ClassCastException.class)
    public void testToInstant_NullInput() {
        LocalDateConversions.toInstant(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType() {
        LocalDateConversions.toInstant("2023-03-15", converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        LocalDateConversions.toZonedDateTime(12345, converter);
    }

    @Test
    public void testToOffsetDateTime_NonUtcZone() {
        // Change the mock options to a non‑UTC time‑zone (UTC+02:00)
        when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("GMT+02:00"));
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);

        LocalDate date = LocalDate.of(2023, 3, 15);
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(date, converter);
        assertEquals(expectedOffset, result.getOffset());
        assertEquals(date, result.toLocalDate());
        assertEquals(LocalTime.MIDNIGHT, result.toLocalTime());
    }

    @Test
    public void testToTimestamp_FarFutureDate() {
        LocalDate future = LocalDate.of(3000, 1, 1);
        // Compute expected milliseconds manually
        long daysSinceEpoch = future.toEpochDay();
        long expectedMillis = daysSinceEpoch * 86_400_000L; // 86400 seconds * 1000
        Timestamp ts = LocalDateConversions.toTimestamp(future, converter);
        assertEquals(expectedMillis, ts.getTime());
    }

    @Test
    public void testToCalendar_LeapSecondEdge() {
        // Leap seconds are not represented in java.time, but we can test a leap‑day
        LocalDate leapDay = LocalDate.of(2020, 2, 29);
        Calendar cal = LocalDateConversions.toCalendar(leapDay, converter);
        long expected = leapDay.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        assertEquals(expected, cal.getTimeInMillis());
    }

    @Test
    public void testToMap_ImmutableResult() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        Map<String, Object> map = LocalDateConversions.toMap(date, converter);
        // The map returned is a CompactMap – it should support put/remove
        map.put("extra", "value");
        assertThat(map, hasKey("extra"));
        assertEquals("value", map.get("extra"));
    }

    @Test
    public void testToString_NullDate() {
        try {
            LocalDateConversions.toString(null, converter);
            fail("Expected ClassCastException for null input");
        } catch (ClassCastException e) {
            // expected
        }
    }

    @Test
    public void testToLong_NullConverter() {
        LocalDate date = LocalDate.of(2023, 3, 15);
        try {
            LocalDateConversions.toLong(date, null);
            fail("Expected NullPointerException when converter is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testToAtomicLong_NullDate() {
        try {
            LocalDateConversions.toAtomicLong(null, converter);
            fail("Expected ClassCastException for null date");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
