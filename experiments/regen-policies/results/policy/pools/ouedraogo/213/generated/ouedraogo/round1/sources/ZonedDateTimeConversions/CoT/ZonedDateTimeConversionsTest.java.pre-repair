package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

/**
 * JUnit 4 test suite for {@link ZonedDateTimeConversions}.
 *
 * The suite is split in three logical parts:
 *
 * 1. **Public method list** – a quick reference of every static method that
 *    the class exposes.
 * 2. **Basic functionality tests** – one test per method that checks the
 *    “happy‑path” behaviour using a deterministic {@link ZonedDateTime}
 *    instance and a {@link Converter} whose options return UTC.
 * 3. **Edge‑case / exception tests** – tests that verify how the methods react
 *    to {@code null} arguments and to zone‑conversion edge cases (date‑roll‑over,
 *    leap‑day handling, extreme epoch values, etc.).
 *
 * All tests live in the same package as the class under test, therefore they
 * can invoke the package‑private static methods directly.
 */
public class ZonedDateTimeConversionsTest {

    /* --------------------------------------------------------------------- *
     *  1.  PUBLIC METHOD SIGNATURES
     * --------------------------------------------------------------------- */
    // (The list is duplicated here for documentation purposes only.)
    //
    // static long            toLong(Object from, Converter converter)
    // static double          toDouble(Object from, Converter converter)
    // static Instant         toInstant(Object from, Converter converter)
    // static LocalDateTime   toLocalDateTime(Object from, Converter converter)
    // static LocalDate       toLocalDate(Object from, Converter converter)
    // static LocalTime       toLocalTime(Object from, Converter converter)
    // static OffsetDateTime  toOffsetDateTime(Object from, Converter converter)
    // static AtomicLong      toAtomicLong(Object from, Converter converter)
    // static Timestamp       toTimestamp(Object from, Converter converter)
    // static Calendar        toCalendar(Object from, Converter converter)
    // static java.sql.Date   toSqlDate(Object from, Converter converter)
    // static Date            toDate(Object from, Converter converter)
    // static BigInteger      toBigInteger(Object from, Converter converter)
    // static BigDecimal      toBigDecimal(Object from, Converter converter)
    // static Year            toYear(Object from, Converter converter)
    // static YearMonth       toYearMonth(Object from, Converter converter)
    // static MonthDay        toMonthDay(Object from, Converter converter)
    // static String          toString(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)

    /* --------------------------------------------------------------------- *
     *  Helper fields
     * --------------------------------------------------------------------- */
    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        mockConverter = mock(Converter.class);
        mockOptions   = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Default test zone – UTC – makes calculations easy and deterministic.
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    @After
    public void tearDown() {
        // No state to clean up – method left for symmetry and future extensions.
    }

    /* --------------------------------------------------------------------- *
     *  2.  BASIC FUNCTIONALITY TESTS
     * --------------------------------------------------------------------- */

    @Test
    public void testToLong() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneId.of("UTC"));
        long expected = 1_600_000_000_000L;
        assertEquals(expected, ZonedDateTimeConversions.toLong(zdt, mockConverter));
    }

    @Test
    public void testToDouble() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneId.of("UTC"));
        double expected = 1_600_000_000_000L / 1000.0; // InstantConversions.toDouble uses epoch seconds as double.
        assertEquals(expected, ZonedDateTimeConversions.toDouble(zdt, mockConverter), 0.000001);
    }

    @Test
    public void testToInstant() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        assertEquals(instant, ZonedDateTimeConversions.toInstant(zdt, mockConverter));
    }

    @Test
    public void testToLocalDateTime_UtcToOtherZone() {
        ZonedDateTime utc = ZonedDateTime.of(
                LocalDateTime.of(2023, 3, 15, 22, 30),
                ZoneId.of("UTC"));
        // Target zone: America/New_York (UTC‑5 in March)
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        LocalDateTime ldt = ZonedDateTimeConversions.toLocalDateTime(utc, mockConverter);
        // 22:30 UTC = 17:30 New York (same calendar day)
        assertEquals(LocalDateTime.of(2023, 3, 15, 17, 30), ldt);
    }

    @Test
    public void testToLocalDate() {
        ZonedDateTime utc = ZonedDateTime.of(
                LocalDateTime.of(2023, 12, 31, 23, 0),
                ZoneId.of("UTC"));
        // Target zone: Pacific/Honolulu (UTC‑10) – rolls back to previous day.
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("Pacific/Honolulu"));
        LocalDate ld = ZonedDateTimeConversions.toLocalDate(utc, mockConverter);
        assertEquals(LocalDate.of(2023, 12, 31).minusDays(1), ld);
    }

    @Test
    public void testToLocalTime() {
        ZonedDateTime utc = ZonedDateTime.of(
                LocalDateTime.of(2023, 6, 1, 12, 45),
                ZoneId.of("UTC"));
        // Target zone: Asia/Tokyo (UTC+9) – same day, time +9h.
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("Asia/Tokyo"));
        LocalTime lt = ZonedDateTimeConversions.toLocalTime(utc, mockConverter);
        assertEquals(LocalTime.of(21, 45), lt);
    }

    @Test
    public void testToOffsetDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDateTime.of(2022, 11, 5, 10, 15),
                ZoneId.of("Europe/Paris"));
        OffsetDateTime odt = ZonedDateTimeConversions.toOffsetDateTime(zdt, mockConverter);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToAtomicLong() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123456789L), ZoneId.of("UTC"));
        AtomicLong al = ZonedDateTimeConversions.toAtomicLong(zdt, mockConverter);
        assertEquals(123456789L, al.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2021-04-01T12:34:56Z");
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToCalendar_UtcZone() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneId.of("UTC"));
        Calendar cal = ZonedDateTimeConversions.toCalendar(zdt, mockConverter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(1_600_000_000_000L, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate_LeapDay() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDateTime.of(2020, 2, 29, 3, 0),
                ZoneId.of("UTC"));
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);
        assertEquals(java.sql.Date.valueOf("2020-02-29"), sqlDate);
    }

    @Test
    public void testToDate() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(9_999L), ZoneId.of("UTC"));
        Date date = ZonedDateTimeConversions.toDate(zdt, mockConverter);
        assertEquals(new Date(9_999L), date);
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochMilli(42_000L);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        BigInteger bi = ZonedDateTimeConversions.toBigInteger(zdt, mockConverter);
        // InstantConversions.toBigInteger simply returns the epoch milli as a BigInteger.
        assertEquals(BigInteger.valueOf(42_000L), bi);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochMilli(123_456L);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));
        BigDecimal bd = ZonedDateTimeConversions.toBigDecimal(zdt, mockConverter);
        // Expected: same numeric value as epoch milli, as a BigDecimal.
        assertEquals(BigDecimal.valueOf(123_456L), bd);
    }

    @Test
    public void testToYear() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDateTime.of(1999, 12, 31, 23, 59),
                ZoneId.of("UTC"));
        Year y = ZonedDateTimeConversions.toYear(zdt, mockConverter);
        assertEquals(Year.of(1999), y);
    }

    @Test
    public void testToYearMonth() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDateTime.of(2021, 7, 15, 0, 0),
                ZoneId.of("UTC"));
        YearMonth ym = ZonedDateTimeConversions.toYearMonth(zdt, mockConverter);
        assertEquals(YearMonth.of(2021, 7), ym);
    }

    @Test
    public void testToMonthDay() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDateTime.of(2022, 10, 5, 12, 0),
                ZoneId.of("UTC"));
        MonthDay md = ZonedDateTimeConversions.toMonthDay(zdt, mockConverter);
        assertEquals(MonthDay.of(10, 5), md);
    }

    @Test
    public void testToStringFormatting() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDateTime.of(2023, 1, 2, 3, 4, 5),
                ZoneId.of("Europe/Paris"));
        String formatted = ZonedDateTimeConversions.toString(zdt, mockConverter);
        assertEquals(zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME), formatted);
    }

    @Test
    public void testToMapContainsZonedDateTimeString() {
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDateTime.of(2024, 5, 6, 7, 8, 9),
                ZoneId.of("America/Los_Angeles"));
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, mockConverter);
        assertTrue(map.containsKey(MapConversions.ZONED_DATE_TIME));
        assertEquals(ZonedDateTimeConversions.toString(zdt, mockConverter), map.get(MapConversions.ZONED_DATE_TIME));
    }

    /* --------------------------------------------------------------------- *
     *  3.  EDGE‑CASE / EXCEPTION TESTS
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        ZonedDateTimeConversions.toLong(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        ZonedDateTimeConversions.toDouble(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullInput() {
        ZonedDateTimeConversions.toInstant(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInput() {
        ZonedDateTimeConversions.toLocalDateTime(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInput() {
        ZonedDateTimeConversions.toLocalDate(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInput() {
        ZonedDateTimeConversions.toLocalTime(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTime_NullInput() {
        ZonedDateTimeConversions.toOffsetDateTime(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        ZonedDateTimeConversions.toAtomicLong(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInput() {
        ZonedDateTimeConversions.toTimestamp(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInput() {
        ZonedDateTimeConversions.toCalendar(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInput() {
        ZonedDateTimeConversions.toSqlDate(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput() {
        ZonedDateTimeConversions.toDate(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        ZonedDateTimeConversions.toBigInteger(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        ZonedDateTimeConversions.toBigDecimal(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToYear_NullInput() {
        ZonedDateTimeConversions.toYear(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToYearMonth_NullInput() {
        ZonedDateTimeConversions.toYearMonth(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMonthDay_NullInput() {
        ZonedDateTimeConversions.toMonthDay(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        ZonedDateTimeConversions.toString(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        ZonedDateTimeConversions.toMap(null, mockConverter);
    }

    /**
     * Verify that a conversion that crosses the midnight boundary
     * correctly rolls the date when the target zone is far enough away.
     */
    @Test
    public void testZoneConversionCrossesDateBoundary() {
        // 2023‑01‑01T01:00+02:00  == 2022‑12‑31T23:00Z
        ZonedDateTime source = ZonedDateTime.of(
                LocalDateTime.of(2023, 1, 1, 1, 0),
                ZoneId.of("+02:00"));
        // Target zone: -05:00 (New York winter time)
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("-05:00"));

        LocalDate localDate = ZonedDateTimeConversions.toLocalDate(source, mockConverter);
        // Expected local date: 2022‑12‑31 (because 23:00Z is 18:00‑05:00 same day)
        assertEquals(LocalDate.of(2022, 12, 31), localDate);
    }

    /**
     * Test conversion of the minimum representable {@link Instant}.
     * This is an extreme edge case for epoch‑millisecond calculations.
     */
    @Test
    public void testExtremeInstant_Minimum() {
        Instant minInstant = Instant.MIN;                     // -31557014167219200L seconds
        ZonedDateTime zdt = ZonedDateTime.ofInstant(minInstant, ZoneId.of("UTC"));
        // toLong should return the epoch milli value (may be negative)
        long epochMilli = ZonedDateTimeConversions.toLong(zdt, mockConverter);
        assertEquals(minInstant.toEpochMilli(), epochMilli);
    }

    /**
     * Test conversion of the maximum representable {@link Instant}.
     * Ensures that the implementation does not overflow when handling large positive values.
     */
    @Test
    public void testExtremeInstant_Maximum() {
        Instant maxInstant = Instant.MAX;                     // +31556889864403199L seconds
        ZonedDateTime zdt = ZonedDateTime.ofInstant(maxInstant, ZoneId.of("UTC"));
        long epochMilli = ZonedDateTimeConversions.toLong(zdt, mockConverter);
        assertEquals(maxInstant.toEpochMilli(), epochMilli);
    }

    /**
     * Ensure that {@code toMap} never returns a mutable map that
     * unexpectedly contains additional entries.
     */
    @Test
    public void testToMapImmutabilityContract() {
        ZonedDateTime zdt = ZonedDateTime.now(ZoneId.of("UTC"));
        Map<String, Object> map = ZonedDateTimeConversions.toMap(zdt, mockConverter);
        assertEquals(1, map.size());
        // Attempt to modify – should throw UnsupportedOperationException
        try {
            map.put("extra", "value");
            fail("Map should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
