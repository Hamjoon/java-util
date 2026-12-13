package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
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
import static org.hamcrest.Matchers.*;

public class CalendarConversionsTest {

    private static final long SAMPLE_EPOCH_MILLIS = 1_640_995_200_123L; // 2022-01-01T12:00:00.123Z

    private Calendar createCalendar(long epochMilli, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    @Test
    public void testToZonedDateTime() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, tz);

        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, null);
        assertThat(zdt.getZone(), is(tz.toZoneId()));
        assertThat(zdt.toInstant().toEpochMilli(), is(SAMPLE_EPOCH_MILLIS));
    }

    @Test
    public void testToLong() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        Long result = CalendarConversions.toLong(cal, null);
        assertEquals(Long.valueOf(SAMPLE_EPOCH_MILLIS), result);
    }

    @Test
    public void testToDouble() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        double result = CalendarConversions.toDouble(cal, null);
        assertEquals(SAMPLE_EPOCH_MILLIS / 1000.0, result, 0.000001);
    }

    @Test
    public void testToDate() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        assertEquals(cal.getTime(), CalendarConversions.toDate(cal, null));
    }

    @Test
    public void testToSqlDate() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, null);
        assertEquals(new java.sql.Date(SAMPLE_EPOCH_MILLIS), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        Timestamp ts = CalendarConversions.toTimestamp(cal, null);
        assertEquals(new Timestamp(SAMPLE_EPOCH_MILLIS), ts);
    }

    @Test
    public void testToAtomicLong() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        AtomicLong atomic = CalendarConversions.toAtomicLong(cal, null);
        assertEquals(new AtomicLong(SAMPLE_EPOCH_MILLIS), atomic);
    }

    @Test
    public void testToInstant() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        Instant instant = CalendarConversions.toInstant(cal, null);
        assertEquals(Instant.ofEpochMilli(SAMPLE_EPOCH_MILLIS), instant);
    }

    @Test
    public void testToLocalDateTime() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, null);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(SAMPLE_EPOCH_MILLIS), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalDate() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        LocalDate ld = CalendarConversions.toLocalDate(cal, null);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochMilli(SAMPLE_EPOCH_MILLIS), ZoneOffset.UTC), ld);
    }

    @Test
    public void testToLocalTime() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        LocalTime lt = CalendarConversions.toLocalTime(cal, null);
        assertEquals(LocalTime.ofInstant(Instant.ofEpochMilli(SAMPLE_EPOCH_MILLIS), ZoneOffset.UTC), lt);
    }

    @Test
    public void testToBigDecimal() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        BigDecimal expected = new BigDecimal(SAMPLE_EPOCH_MILLIS).divide(BigDecimalConversions.GRAND);
        assertEquals(0, expected.compareTo(CalendarConversions.toBigDecimal(cal, null)));
    }

    @Test
    public void testToBigInteger() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        BigInteger expected = BigInteger.valueOf(SAMPLE_EPOCH_MILLIS * 1_000_000L);
        assertEquals(expected, CalendarConversions.toBigInteger(cal, null));
    }

    @Test
    public void testClone() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        Calendar clone = CalendarConversions.clone(cal, null);
        assertNotSame(cal, clone);
        assertEquals(cal.getTimeInMillis(), clone.getTimeInMillis());
        assertEquals(cal.getTimeZone(), clone.getTimeZone());
    }

    @Test
    public void testCreate() {
        // Mock Converter and its options to return a known TimeZone
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Mockito.when(mockOptions.getTimeZone()).thenReturn(tz);

        Calendar created = CalendarConversions.create(SAMPLE_EPOCH_MILLIS, mockConverter);
        assertEquals(tz, created.getTimeZone());
        assertEquals(SAMPLE_EPOCH_MILLIS, created.getTimeInMillis());
    }

    @Test
    public void testToString() {
        // Use a real Converter with default options (timezone does not affect Date toString)
        Converter realConverter = new Converter(new ConverterOptions());
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        String expected = DateConversions.toString(cal.getTime(), realConverter);
        String actual = CalendarConversions.toString(cal, realConverter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles"); // UTC-8 (or -7 with DST)
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, tz);
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, null);

        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(SAMPLE_EPOCH_MILLIS) / 1000);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(SAMPLE_EPOCH_MILLIS), odt.toInstant());
    }

    @Test
    public void testToMap() {
        Calendar cal = createCalendar(SAMPLE_EPOCH_MILLIS, TimeZone.getTimeZone("UTC"));
        Map<String, Object> map = CalendarConversions.toMap(cal, null);

        assertThat(map.keySet(), containsInAnyOrder(
                MapConversions.DATE,
                MapConversions.TIME,
                MapConversions.ZONE,
                MapConversions.EPOCH_MILLIS));

        // Verify each value matches what the Calendar holds
        String expectedDate = LocalDate.of(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)).toString();
        String expectedTime = LocalTime.of(
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND),
                cal.get(Calendar.MILLISECOND) * 1_000_000).toString();
        String expectedZone = cal.getTimeZone().toZoneId().toString();
        Long expectedEpoch = cal.getTimeInMillis();

        assertEquals(expectedDate, map.get(MapConversions.DATE));
        assertEquals(expectedTime, map.get(MapConversions.TIME));
        assertEquals(expectedZone, map.get(MapConversions.ZONE));
        assertEquals(expectedEpoch, map.get(MapConversions.EPOCH_MILLIS));
    }
}
