package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.junit.Before;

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

import static org.mockito.Mockito.*;

public class CalendarConversionsTest {

    private Calendar utcCalendar;
    private Calendar estCalendar;
    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Before
    public void setUp() {
        // UTC calendar set to 2022‑01‑01T12:34:56.789Z
        utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCalendar.clear();
        utcCalendar.set(2022, Calendar.JANUARY, 1, 12, 34, 56);
        utcCalendar.set(Calendar.MILLISECOND, 789);

        // EST calendar (UTC‑05:00) set to same instant
        estCalendar = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        estCalendar.clear();
        estCalendar.setTimeInMillis(utcCalendar.getTimeInMillis());

        // mock Converter – only needed for create() which calls getOptions().getTimeZone()
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    // --------------------------------------------------------------------
    // 1. List of public static methods (package‑private but visible to tests)
    // --------------------------------------------------------------------
    // static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    // static Long toLong(Object from, Converter converter)
    // static double toDouble(Object from, Converter converter)
    // static Date toDate(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Timestamp toTimestamp(Object from, Converter converter)
    // static AtomicLong toAtomicLong(Object from, Converter converter)
    // static Instant toInstant(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static LocalDate toLocalDate(Object from, Converter converter)
    // static LocalTime toLocalTime(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static Calendar clone(Object from, Converter converter)
    // static Calendar create(long epochMilli, Converter converter)
    // static String toString(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static Map<String, Object> toMap(Object from, Converter converter)

    // --------------------------------------------------------------------
    // Basic functionality tests
    // --------------------------------------------------------------------
    @Test
    public void testToZonedDateTime_Utc() {
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(utcCalendar, mockConverter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
        assertEquals(789_000_000, zdt.getNano());
    }

    @Test
    public void testToZonedDateTime_Est() {
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(estCalendar, mockConverter);
        // EST offset on 2022‑01‑01 is -05:00
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        // 12:34:56 UTC => 07:34:56 EST
        assertEquals(7, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
    }

    @Test
    public void testToLong() {
        Long epoch = CalendarConversions.toLong(utcCalendar, mockConverter);
        assertEquals(utcCalendar.getTimeInMillis(), epoch.longValue());
    }

    @Test
    public void testToDouble() {
        double seconds = CalendarConversions.toDouble(utcCalendar, mockConverter);
        assertEquals(utcCalendar.getTimeInMillis() / 1000.0, seconds, 0.000001);
    }

    @Test
    public void testToDate() {
        Date d = CalendarConversions.toDate(utcCalendar, mockConverter);
        assertEquals(utcCalendar.getTime(), d);
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(utcCalendar, mockConverter);
        assertEquals(utcCalendar.getTimeInMillis(), sqlDate.getTime());
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = CalendarConversions.toTimestamp(utcCalendar, mockConverter);
        assertEquals(utcCalendar.getTimeInMillis(), ts.getTime());
        assertEquals(utcCalendar.get(Calendar.MILLISECOND) * 1_000_000, ts.getNanos());
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong al = CalendarConversions.toAtomicLong(utcCalendar, mockConverter);
        assertEquals(utcCalendar.getTimeInMillis(), al.get());
    }

    @Test
    public void testToInstant() {
        Instant instant = CalendarConversions.toInstant(utcCalendar, mockConverter);
        assertEquals(utcCalendar.toInstant(), instant);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(utcCalendar, mockConverter);
        assertEquals(LocalDateTime.ofInstant(utcCalendar.toInstant(), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalDate() {
        LocalDate ld = CalendarConversions.toLocalDate(utcCalendar, mockConverter);
        assertEquals(LocalDate.of(2022, 1, 1), ld);
    }

    @Test
    public void testToLocalTime() {
        LocalTime lt = CalendarConversions.toLocalTime(utcCalendar, mockConverter);
        assertEquals(LocalTime.of(12, 34, 56, 789_000_000), lt);
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal bd = CalendarConversions.toBigDecimal(utcCalendar, mockConverter);
        // BigDecimalConversions.GRAND = 1_000_000_000 (assumed from library)
        // Since we don't have the actual constant, we verify the relationship:
        // bd * GRAND == epochMillis
        BigDecimal expected = new BigDecimal(utcCalendar.getTimeInMillis()).divide(BigDecimalConversions.GRAND);
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToBigInteger() {
        BigInteger bi = CalendarConversions.toBigInteger(utcCalendar, mockConverter);
        assertEquals(BigInteger.valueOf(utcCalendar.getTimeInMillis() * 1_000_000L), bi);
    }

    @Test
    public void testClone() {
        Calendar cloned = CalendarConversions.clone(utcCalendar, mockConverter);
        assertNotSame(utcCalendar, cloned);
        assertEquals(utcCalendar.getTimeInMillis(), cloned.getTimeInMillis());
        assertEquals(utcCalendar.getTimeZone(), cloned.getTimeZone());
    }

    @Test
    public void testCreate() {
        long epoch = 1_640_995_496_789L; // 2022‑01‑01T12:34:56.789Z
        Calendar created = CalendarConversions.create(epoch, mockConverter);
        assertEquals(epoch, created.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), created.getTimeZone());
    }

    @Test
    public void testToString() {
        // DateConversions.toString formats the Date using ISO‑8601; we check round‑trip
        String s = CalendarConversions.toString(utcCalendar, mockConverter);
        Date parsed = DateConversions.fromString(s, mockConverter);
        assertEquals(utcCalendar.getTimeInMillis(), parsed.getTime());
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(utcCalendar, mockConverter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(2022, odt.getYear());
        assertEquals(1, odt.getMonthValue());
        assertEquals(1, odt.getDayOfMonth());
        assertEquals(12, odt.getHour());
        assertEquals(34, odt.getMinute());
        assertEquals(56, odt.getSecond());
        assertEquals(789_000_000, odt.getNano());
    }

    @Test
    public void testToMap() {
        Map<String, Object> map = CalendarConversions.toMap(utcCalendar, mockConverter);
        assertThat(map, hasKey(MapConversions.DATE));
        assertThat(map, hasKey(MapConversions.TIME));
        assertThat(map, hasKey(MapConversions.ZONE));
        assertThat(map, hasKey(MapConversions.EPOCH_MILLIS));

        assertEquals("2022-01-01", map.get(MapConversions.DATE));
        assertEquals("12:34:56.789", map.get(MapConversions.TIME));
        assertEquals("UTC", map.get(MapConversions.ZONE));
        assertEquals(utcCalendar.getTimeInMillis(), map.get(MapConversions.EPOCH_MILLIS));
    }

    // --------------------------------------------------------------------
    // Edge‑case and exception tests
    // --------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_NonCalendar() {
        CalendarConversions.toZonedDateTime("not a calendar", mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTime_NullFrom() {
        CalendarConversions.toZonedDateTime(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testCreate_NullConverter() {
        CalendarConversions.create(0L, null);
    }

    @Test
    public void testCreate_NegativeEpoch() {
        long negative = -1L;
        Calendar cal = CalendarConversions.create(negative, mockConverter);
        assertEquals(negative, cal.getTimeInMillis());
    }

    @Test
    public void testToMap_TimeZoneEffect() {
        // Switch timezone to Asia/Tokyo and verify the ZONE entry
        Calendar tokyoCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        tokyoCal.clear();
        tokyoCal.setTimeInMillis(utcCalendar.getTimeInMillis());

        Map<String, Object> map = CalendarConversions.toMap(tokyoCal, mockConverter);
        assertEquals("Asia/Tokyo", map.get(MapConversions.ZONE));
    }

    @Test(expected = ClassCastException.class)
    public void testClone_NonCalendar() {
        CalendarConversions.clone(12345, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testClone_NullFrom() {
        CalendarConversions.clone(null, mockConverter);
    }
}
