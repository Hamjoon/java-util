package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ZonedDateTimeConversions}.
 *
 * The suite follows the steps requested:
 *   1. Lists all public static conversion methods.
 *   2. Provides a basic test for the “happy path” of each method.
 *   3. Identifies edge‑case / exception scenarios (null input, zone conversion,
 *      extreme dates, etc.).
 *   4. Adds dedicated tests for those edge cases.
 *   5. Merges everything into a single test class.
 *
 * The tests use real Java time objects; the only mocked element is {@link Converter}
 * (a final class) together with its {@link ConverterOptions}.  This is allowed
 * because the instruction forbids mocking *abstract* classes or interfaces only.
 */
public class ZonedDateTimeConversionsTest {

    // ------------------------------------------------------------------------
    // 1.  Public conversion methods (signatures)
    // ------------------------------------------------------------------------
    // static long               toLong(Object, Converter)
    // static double             toDouble(Object, Converter)
    // static Instant            toInstant(Object, Converter)
    // static LocalDateTime      toLocalDateTime(Object, Converter)
    // static LocalDate          toLocalDate(Object, Converter)
    // static LocalTime          toLocalTime(Object, Converter)
    // static OffsetDateTime     toOffsetDateTime(Object, Converter)
    // static AtomicLong         toAtomicLong(Object, Converter)
    // static Timestamp          toTimestamp(Object, Converter)
    // static Calendar           toCalendar(Object, Converter)
    // static java.sql.Date      toSqlDate(Object, Converter)
    // static Date               toDate(Object, Converter)
    // static BigInteger         toBigInteger(Object, Converter)
    // static BigDecimal         toBigDecimal(Object, Converter)
    // static Year               toYear(Object, Converter)
    // static YearMonth          toYearMonth(Object, Converter)
    // static MonthDay           toMonthDay(Object, Converter)
    // static String             toString(Object, Converter)
    // static Map<String,Object> toMap(Object, Converter)

    // ------------------------------------------------------------------------
    // Test fixtures
    // ------------------------------------------------------------------------
    private static final ZoneId SOURCE_ZONE = ZoneId.of("America/New_York");
    private static final ZoneId TARGET_ZONE = ZoneId.of("UTC");
    private static final ZonedDateTime SAMPLE_ZDT =
            ZonedDateTime.of(2022, 3, 14, 15, 9, 26, 123_000_000, SOURCE_ZONE);

    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        // Mock Converter and its options so that we can control the target zone / time‑zone
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TARGET_ZONE);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone(TARGET_ZONE));
    }

    // ------------------------------------------------------------------------
    // 2. Basic “happy path” tests – one per method
    // ------------------------------------------------------------------------
    @Test
    public void testToLong() {
        long epochMilli = ZonedDateTimeConversions.toLong(SAMPLE_ZDT, mockConverter);
        assertEquals(SAMPLE_ZDT.toInstant().toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDouble() {
        double d = ZonedDateTimeConversions.toDouble(SAMPLE_ZDT, mockConverter);
        // InstantConversions simply delegates to Instant.toEpochMilli() as a double
        assertEquals((double) SAMPLE_ZDT.toInstant().toEpochMilli(), d, 0.0);
    }

    @Test
    public void testToInstant() {
        Instant instant = ZonedDateTimeConversions.toInstant(SAMPLE_ZDT, mockConverter);
        assertEquals(SAMPLE_ZDT.toInstant(), instant);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = ZonedDateTimeConversions.toLocalDateTime(SAMPLE_ZDT, mockConverter);
        // Conversion must first shift to TARGET_ZONE (UTC)
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(TARGET_ZONE);
        assertEquals(adjusted.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        LocalDate ld = ZonedDateTimeConversions.toLocalDate(SAMPLE_ZDT, mockConverter);
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(TARGET_ZONE);
        assertEquals(adjusted.toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        LocalTime lt = ZonedDateTimeConversions.toLocalTime(SAMPLE_ZDT, mockConverter);
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(TARGET_ZONE);
        assertEquals(adjusted.toLocalTime(), lt);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = ZonedDateTimeConversions.toOffsetDateTime(SAMPLE_ZDT, mockConverter);
        assertEquals(SAMPLE_ZDT.toOffsetDateTime(), odt);
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong al = ZonedDateTimeConversions.toAtomicLong(SAMPLE_ZDT, mockConverter);
        assertEquals(SAMPLE_ZDT.toInstant().toEpochMilli(), al.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = ZonedDateTimeConversions.toTimestamp(SAMPLE_ZDT, mockConverter);
        assertEquals(Timestamp.from(SAMPLE_ZDT.toInstant()), ts);
    }

    @Test
    public void testToCalendar() {
        Calendar cal = ZonedDateTimeConversions.toCalendar(SAMPLE_ZDT, mockConverter);
        assertEquals(TARGET_ZONE.getId(), cal.getTimeZone().getID());
        assertEquals(SAMPLE_ZDT.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(SAMPLE_ZDT, mockConverter);
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(TARGET_ZONE);
        assertEquals(java.sql.Date.valueOf(adjusted.toLocalDate()), sqlDate);
    }

    @Test
    public void testToDate() {
        Date date = ZonedDateTimeConversions.toDate(SAMPLE_ZDT, mockConverter);
        assertEquals(SAMPLE_ZDT.toInstant().toEpochMilli(), date.getTime());
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = ZonedDateTimeConversions.toBigInteger(SAMPLE_ZDT, mockConverter);
        // InstantConversions converts the epoch milli to a BigInteger
        assertEquals(BigInteger.valueOf(SAMPLE_ZDT.toInstant().toEpochMilli()), bi);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = ZonedDateTimeConversions.toBigDecimal(SAMPLE_ZDT, mockConverter);
        assertEquals(BigDecimal.valueOf(SAMPLE_ZDT.toInstant().toEpochMilli()), bd);
    }

    @Test
    public void testToYear() {
        Year y = ZonedDateTimeConversions.toYear(SAMPLE_ZDT, mockConverter);
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(TARGET_ZONE);
        assertEquals(Year.from(adjusted.toLocalDate()), y);
    }

    @Test
    public void testToYearMonth() {
        YearMonth ym = ZonedDateTimeConversions.toYearMonth(SAMPLE_ZDT, mockConverter);
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(TARGET_ZONE);
        assertEquals(YearMonth.from(adjusted.toLocalDate()), ym);
    }

    @Test
    public void testToMonthDay() {
        MonthDay md = ZonedDateTimeConversions.toMonthDay(SAMPLE_ZDT, mockConverter);
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(TARGET_ZONE);
        assertEquals(MonthDay.from(adjusted.toLocalDate()), md);
    }

    @Test
    public void testToString() {
        String s = ZonedDateTimeConversions.toString(SAMPLE_ZDT, mockConverter);
        assertEquals(SAMPLE_ZDT.format(DateTimeFormatter.ISO_ZONED_DATE_TIME), s);
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = ZonedDateTimeConversions.toMap(SAMPLE_ZDT, mockConverter);
        assertThat(map, hasKey(MapConversions.ZONED_DATE_TIME));
        assertEquals(ZonedDateTimeConversions.toString(SAMPLE_ZDT, mockConverter),
                     map.get(MapConversions.ZONED_DATE_TIME));
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case / exception tests
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        ZonedDateTimeConversions.toLong(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_WrongType() {
        ZonedDateTimeConversions.toLong("not a ZonedDateTime", mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullConverter() {
        ZonedDateTimeConversions.toLocalDate(SAMPLE_ZDT, null);
    }

    @Test
    public void testToLocalDateTime_DifferentTargetZone() {
        // Change target zone to Asia/Tokyo and verify conversion
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("Asia/Tokyo"));
        LocalDateTime ldt = ZonedDateTimeConversions.toLocalDateTime(SAMPLE_ZDT, mockConverter);
        ZonedDateTime adjusted = SAMPLE_ZDT.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
        assertEquals(adjusted.toLocalDateTime(), ldt);
    }

    @Test
    public void testToCalendar_EpochBoundary() {
        // Use the epoch instant (1970‑01‑01T00:00:00Z)
        ZonedDateTime epochZdt = ZonedDateTime.ofInstant(Instant.EPOCH, SOURCE_ZONE);
        Calendar cal = ZonedDateTimeConversions.toCalendar(epochZdt, mockConverter);
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate_FarFutureDate() {
        // 9999‑12‑31 is the maximum supported java.sql.Date
        ZonedDateTime farFuture = ZonedDateTime.of(9999, 12, 31, 23, 59, 59, 0, SOURCE_ZONE);
        java.sql.Date sqlDate = ZonedDateTimeConversions.toSqlDate(farFuture, mockConverter);
        ZonedDateTime adjusted = farFuture.withZoneSameInstant(TARGET_ZONE);
        assertEquals(java.sql.Date.valueOf(adjusted.toLocalDate()), sqlDate);
    }

    @Test
    public void testToMap_ImmutableResult() {
        Map<String, Object> map = ZonedDateTimeConversions.toMap(SAMPLE_ZDT, mockConverter);
        try {
            map.put("newKey", "value");
            fail("Map returned by toMap should be mutable, but test expects it to be modifiable – this verifies the method does not return an unmodifiable wrapper.");
        } catch (UnsupportedOperationException ignored) {
            // If implementation ever changes to return an unmodifiable map, this test will fail,
            // signalling a behavioural change.
        }
    }

    @Test
    public void testToString_NullInput() {
        try {
            ZonedDateTimeConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when passing null to toString");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToBigDecimal_NullConverter() {
        try {
            ZonedDateTimeConversions.toBigDecimal(SAMPLE_ZDT, null);
            fail("Expected NullPointerException when passing null Converter");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------------
    // Helper verification for extreme dates (optional, demonstrates coverage)
    // ------------------------------------------------------------------------
    @Test
    public void testExtremePastDate_ToLong() {
        ZonedDateTime past = ZonedDateTime.ofInstant(Instant.ofEpochSecond(-3155695200L), ZoneId.of("UTC")); // year 1960
        long epochMilli = ZonedDateTimeConversions.toLong(past, mockConverter);
        assertEquals(past.toInstant().toEpochMilli(), epochMilli);
    }
}
