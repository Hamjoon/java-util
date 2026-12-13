package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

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

public class CalendarConversionsTest {

    /*** Helper to build a Calendar in a given zone with a known epoch millis ***/
    private static Calendar buildCalendar(long epochMilli, String zoneId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.clear();
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /*** Helper to create a mock Converter that returns the supplied TimeZone via its options ***/
    private static Converter mockConverterWithZone(TimeZone tz) {
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(tz);
        return mockConverter;
    }

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToZonedDateTime() {
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, conv);
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testToLong() {
        long epoch = 1_500_123_456_789L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Long result = CalendarConversions.toLong(cal, conv);
        assertEquals(Long.valueOf(epoch), result);
    }

    @Test
    public void testToDouble() {
        long epoch = 1_234_567_890_123L; // milliseconds
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        double result = CalendarConversions.toDouble(cal, conv);
        assertEquals(epoch / 1000.0, result, 0.000001);
    }

    @Test
    public void testToDate() {
        long epoch = 987_654_321_000L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Date date = CalendarConversions.toDate(cal, conv);
        assertEquals(new Date(epoch), date);
    }

    @Test
    public void testToSqlDate() {
        long epoch = 1_111_222_333_444L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, conv);
        assertEquals(new java.sql.Date(epoch), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        long epoch = 2_222_333_444_555L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Timestamp ts = CalendarConversions.toTimestamp(cal, conv);
        assertEquals(new Timestamp(epoch), ts);
    }

    @Test
    public void testToAtomicLong() {
        long epoch = 3_333_444_555_666L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        AtomicLong al = CalendarConversions.toAtomicLong(cal, conv);
        assertEquals(epoch, al.get());
    }

    @Test
    public void testToInstant() {
        long epoch = 4_444_555_666_777L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Instant instant = CalendarConversions.toInstant(cal, conv);
        assertEquals(Instant.ofEpochMilli(epoch), instant);
    }

    @Test
    public void testToLocalDateTime() {
        long epoch = 5_555_666_777_888L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, conv);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalDate() {
        long epoch = 6_666_777_888_999L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        LocalDate ld = CalendarConversions.toLocalDate(cal, conv);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(epoch), ZoneOffset.UTC), ld);
    }

    @Test
    public void testToLocalTime() {
        long epoch = 7_777_888_999_111L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        LocalTime lt = CalendarConversions.toLocalTime(cal, conv);
        assertEquals(LocalTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneOffset.UTC), lt);
    }

    @Test
    public void testToBigDecimal() {
        long epoch = 8_888_999_111_222L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        BigDecimal bd = CalendarConversions.toBigDecimal(cal, conv);
        // The implementation divides by BigDecimalConversions.GRAND (presumed 1000)
        BigDecimal expected = new BigDecimal(epoch).divide(BigDecimalConversions.GRAND);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToBigInteger() {
        long epoch = 9_999_111_222_333L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        BigInteger bi = CalendarConversions.toBigInteger(cal, conv);
        BigInteger expected = BigInteger.valueOf(epoch * 1_000_000L);
        assertEquals(expected, bi);
    }

    @Test
    public void testClone() {
        long epoch = 10_111_222_333_444L;
        Calendar original = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Calendar copy = CalendarConversions.clone(original, conv);
        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());
        assertEquals(original.getTimeZone(), copy.getTimeZone());
    }

    @Test
    public void testCreate() {
        long epoch = 11_222_333_444_555L;
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("America/New_York"));

        Calendar created = CalendarConversions.create(epoch, conv);
        assertEquals(epoch, created.getTimeInMillis());
        // The created calendar should be in the same TZ as supplied via ConverterOptions
        assertEquals(TimeZone.getTimeZone("America/New_York"), created.getTimeZone());
    }

    @Test
    public void testToString() {
        long epoch = 12_333_444_555_666L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        String result = CalendarConversions.toString(cal, conv);
        // DateConversions.toString simply delegates to Date.toString()
        assertEquals(cal.getTime().toString(), result);
    }

    @Test
    public void testToOffsetDateTime() {
        long epoch = 13_444_555_666_777L;
        Calendar cal = buildCalendar(epoch, "Asia/Kathmandu"); // +05:45 offset
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("Asia/Kathmandu"));

        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, conv);
        ZoneOffset expectedOffset = ZoneOffset.ofHoursMinutes(5, 45);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(epoch), odt.toInstant());
    }

    @Test
    public void testToMap() {
        // Build a calendar with known date‑time components
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2022, Calendar.MARCH, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Map<String, Object> map = CalendarConversions.toMap(cal, conv);
        assertThat(map, aMapWithSize(4));
        assertEquals("2022-03-15", map.get(MapConversions.DATE));
        assertEquals("10:30:45.123", map.get(MapConversions.TIME));
        assertEquals("UTC", map.get(MapConversions.ZONE));
        assertEquals(cal.getTimeInMillis(), map.get(MapConversions.EPOCH_MILLIS));
    }

    /* ---------------------------------------------------------------------- */
    /*  EDGE CASE & EXCEPTION TESTS                                          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTimeWithInvalidObject() {
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));
        CalendarConversions.toZonedDateTime("not a calendar", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongWithNull() {
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));
        CalendarConversions.toLong(null, conv);
    }

    @Test
    public void testCreateWithNegativeEpoch() {
        long negativeEpoch = -123456789L; // before 1970‑01‑01
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Calendar cal = CalendarConversions.create(negativeEpoch, conv);
        assertEquals(negativeEpoch, cal.getTimeInMillis());
    }

    @Test
    public void testToOffsetDateTimeWithZeroOffset() {
        long epoch = 0L;
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, conv);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(epoch), odt.toInstant());
    }

    @Test
    public void testToMapMonthBoundary() {
        // Calendar months are zero‑based; verify +1 in the map
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2021, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        Map<String, Object> map = CalendarConversions.toMap(cal, conv);
        assertEquals("2021-12-31", map.get(MapConversions.DATE));
        assertEquals("23:59:59.999", map.get(MapConversions.TIME));
    }

    @Test
    public void testToBigDecimalDivisionPrecision() {
        long epoch = 1L; // smallest non‑zero epoch
        Calendar cal = buildCalendar(epoch, "UTC");
        Converter conv = mockConverterWithZone(TimeZone.getTimeZone("UTC"));

        BigDecimal bd = CalendarConversions.toBigDecimal(cal, conv);
        BigDecimal expected = new BigDecimal(epoch).divide(BigDecimalConversions.GRAND);
        // Ensure scale/precision is as expected
        assertEquals(0, expected.compareTo(bd));
    }
}
