package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

public class CalendarConversionsTest {

    /** Helper that creates a mocked {@link Converter} whose {@link ConverterOptions}
     *  will return the supplied {@link TimeZone}. */
    private static Converter mockConverterWith(TimeZone tz) {
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(tz);
        return mockConverter;
    }

    /** Creates a Calendar set to the supplied epoch milli and the supplied time‑zone. */
    private static Calendar calendarAt(long epochMilli, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    @Test
    public void testToZonedDateTime() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        long epoch = 1_600_000_000_123L; // arbitrary instant
        Calendar cal = calendarAt(epoch, tz);
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, mockConverterWith(tz));

        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
        assertEquals(tz.toZoneId(), zdt.getZone());
    }

    @Test
    public void testToLong() {
        Calendar cal = calendarAt(1_234_567_890L, TimeZone.getTimeZone("UTC"));
        Long l = CalendarConversions.toLong(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        assertEquals(Long.valueOf(1_234_567_890L), l);
    }

    @Test
    public void testToDouble() {
        Calendar cal = calendarAt(2_000L, TimeZone.getTimeZone("UTC"));
        double d = CalendarConversions.toDouble(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        assertEquals(2_000.0 / 1000.0, d, 0.0000001);
    }

    @Test
    public void testToDate() {
        Calendar cal = calendarAt(9_876_543_210L, TimeZone.getTimeZone("UTC"));
        Date d = CalendarConversions.toDate(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        assertEquals(cal.getTime(), d);
    }

    @Test
    public void testToSqlDate() {
        Calendar cal = calendarAt(123_456_789L, TimeZone.getTimeZone("UTC"));
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        assertEquals(new java.sql.Date(123_456_789L), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Calendar cal = calendarAt(987_654_321L, TimeZone.getTimeZone("UTC"));
        Timestamp ts = CalendarConversions.toTimestamp(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        assertEquals(new Timestamp(987_654_321L), ts);
    }

    @Test
    public void testToAtomicLong() {
        Calendar cal = calendarAt(42L, TimeZone.getTimeZone("UTC"));
        AtomicLong al = CalendarConversions.toAtomicLong(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        assertEquals(new AtomicLong(42L), al);
    }

    @Test
    public void testToInstant() {
        Calendar cal = calendarAt(5_555_555L, TimeZone.getTimeZone("UTC"));
        Instant instant = CalendarConversions.toInstant(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        assertEquals(Instant.ofEpochMilli(5_555_555L), instant);
    }

    @Test
    public void testToLocalDateTime() {
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Calendar cal = calendarAt(1_600_000_000_000L, tz);
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, mockConverterWith(tz));
        ZonedDateTime expected = CalendarConversions.toZonedDateTime(cal, mockConverterWith(tz));
        assertEquals(expected.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Calendar cal = calendarAt(1_600_000_123_456L, tz);
        LocalDate ld = CalendarConversions.toLocalDate(cal, mockConverterWith(tz));
        ZonedDateTime expected = CalendarConversions.toZonedDateTime(cal, mockConverterWith(tz));
        assertEquals(expected.toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Calendar cal = calendarAt(1_600_000_123_456L, tz);
        LocalTime lt = CalendarConversions.toLocalTime(cal, mockConverterWith(tz));
        ZonedDateTime expected = CalendarConversions.toZonedDateTime(cal, mockConverterWith(tz));
        assertEquals(expected.toLocalTime(), lt);
    }

    @Test
    public void testToBigDecimal() throws Exception {
        Calendar cal = calendarAt(9_999_999L, TimeZone.getTimeZone("UTC"));
        // Obtain the GRAND constant from BigDecimalConversions via reflection
        Class<?> bdConv = Class.forName("com.cedarsoftware.util.convert.BigDecimalConversions");
        Field grandField = bdConv.getDeclaredField("GRAND");
        grandField.setAccessible(true);
        BigDecimal GRAND = (BigDecimal) grandField.get(null);

        BigDecimal bd = CalendarConversions.toBigDecimal(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        BigDecimal expected = new BigDecimal(9_999_999L).divide(GRAND);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToBigInteger() {
        Calendar cal = calendarAt(7_777L, TimeZone.getTimeZone("UTC"));
        BigInteger bi = CalendarConversions.toBigInteger(cal, mockConverterWith(TimeZone.getTimeZone("UTC")));
        BigInteger expected = BigInteger.valueOf(7_777L * 1_000_000L);
        assertEquals(expected, bi);
    }

    @Test
    public void testClone() {
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.setTimeInMillis(1_111_222_333L);
        Calendar copy = CalendarConversions.clone(original, mockConverterWith(TimeZone.getTimeZone("UTC")));

        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());
        assertEquals(original.getTimeZone(), copy.getTimeZone());
    }

    @Test
    public void testCreate() {
        TimeZone tz = TimeZone.getTimeZone("Europe/London");
        long epoch = 3_333_444_555L;
        Converter conv = mockConverterWith(tz);
        Calendar cal = CalendarConversions.create(epoch, conv);

        assertEquals(tz, cal.getTimeZone());
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToString() throws Exception {
        Calendar cal = calendarAt(1_234_567_890L, TimeZone.getTimeZone("UTC"));
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        String result = CalendarConversions.toString(cal, conv);

        // Delegate to DateConversions.toString via reflection
        Class<?> dc = Class.forName("com.cedarsoftware.util.convert.DateConversions");
        Method toStringMethod = dc.getMethod("toString", Date.class, Converter.class);
        String expected = (String) toStringMethod.invoke(null, cal.getTime(), conv);
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime() {
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles"); // UTC‑8 normally
        Calendar cal = calendarAt(1_600_000_000_000L, tz);
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, mockConverterWith(tz));

        ZoneOffset offset = ZoneOffset.ofTotalSeconds(tz.getOffset(cal.getTimeInMillis()) / 1000);
        OffsetDateTime expected = cal.toInstant().atOffset(offset);
        assertEquals(expected, odt);
    }

    @Test
    public void testToMap() throws Exception {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.set(2022, Calendar.MARCH, 15, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);

        Map<String, Object> map = CalendarConversions.toMap(cal, mockConverterWith(tz));

        // Retrieve constant keys from MapConversions via reflection
        Class<?> mc = Class.forName("com.cedarsoftware.util.convert.MapConversions");
        String DATE = (String) mc.getField("DATE").get(null);
        String TIME = (String) mc.getField("TIME").get(null);
        String ZONE = (String) mc.getField("ZONE").get(null);
        String EPOCH_MILLIS = (String) mc.getField("EPOCH_MILLIS").get(null);

        assertEquals(LocalDate.of(2022, 3, 15).toString(), map.get(DATE));
        assertEquals(LocalTime.of(12, 34, 56, 789_000_000).toString(), map.get(TIME));
        assertEquals(tz.toZoneId().toString(), map.get(ZONE));
        assertEquals(cal.getTimeInMillis(), map.get(EPOCH_MILLIS));
    }
}
