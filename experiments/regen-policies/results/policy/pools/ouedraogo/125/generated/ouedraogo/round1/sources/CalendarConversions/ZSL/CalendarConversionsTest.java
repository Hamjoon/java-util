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
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CalendarConversionsTest {

    /** Helper to create a Calendar fixed at the given instant and time‑zone. */
    private static Calendar calendarAt(Instant instant, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(instant.toEpochMilli());
        return cal;
    }

    /** Mock a Converter whose options return the supplied time‑zone. */
    private static Converter mockConverterWith(TimeZone tz) {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(tz);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    @Test
    public void testToZonedDateTime_Utc() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        Calendar cal = calendarAt(instant, TimeZone.getTimeZone("UTC"));
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, conv);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(LocalDateTime.ofInstant(instant, ZoneOffset.UTC), zdt.toLocalDateTime());
    }

    @Test
    public void testToZonedDateTime_WithOffset() {
        TimeZone tz = TimeZone.getTimeZone("America/New_York"); // UTC‑5 or UTC‑4 depending on DST
        Instant instant = Instant.parse("2023-01-10T15:00:00Z");
        Calendar cal = calendarAt(instant, tz);
        Converter conv = mockConverterWith(tz);

        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, conv);
        assertEquals(tz.toZoneId(), zdt.getZone());
        assertEquals(LocalDateTime.ofInstant(instant, tz.toZoneId()), zdt.toLocalDateTime());
    }

    @Test
    public void testToLong() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_600_000_000_000L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        Long epoch = CalendarConversions.toLong(cal, conv);
        assertEquals(Long.valueOf(1_600_000_000_000L), epoch);
    }

    @Test
    public void testToDouble() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_500_000L); // 1,500 seconds = 1500.0
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        double seconds = CalendarConversions.toDouble(cal, conv);
        assertEquals(1500.0, seconds, 0.000001);
    }

    @Test
    public void testToDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(123456789L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        Date date = CalendarConversions.toDate(cal, conv);
        assertEquals(new Date(123456789L), date);
    }

    @Test
    public void testToSqlDate() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(987654321L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, conv);
        assertEquals(new java.sql.Date(987654321L), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(555555555L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        Timestamp ts = CalendarConversions.toTimestamp(cal, conv);
        assertEquals(555555555L, ts.getTime());
    }

    @Test
    public void testToAtomicLong() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(42L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        AtomicLong atomic = CalendarConversions.toAtomicLong(cal, conv);
        assertEquals(42L, atomic.get());
    }

    @Test
    public void testToInstant() {
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Calendar cal = calendarAt(instant, TimeZone.getTimeZone("UTC"));
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        Instant result = CalendarConversions.toInstant(cal, conv);
        assertEquals(instant, result);
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2022-12-31T23:59:59.123Z");
        Calendar cal = calendarAt(instant, TimeZone.getTimeZone("UTC"));
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, conv);
        assertEquals(LocalDateTime.ofInstant(instant, ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2021-07-04T10:20:30Z");
        Calendar cal = calendarAt(instant, TimeZone.getTimeZone("UTC"));
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        LocalDate ld = CalendarConversions.toLocalDate(cal, conv);
        assertEquals(LocalDate.ofInstant(instant, ZoneOffset.UTC), ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2021-07-04T10:20:30.456Z");
        Calendar cal = calendarAt(instant, TimeZone.getTimeZone("UTC"));
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        LocalTime lt = CalendarConversions.toLocalTime(cal, conv);
        assertEquals(LocalTime.ofInstant(instant, ZoneOffset.UTC), lt);
    }

    @Test
    public void testToBigDecimal() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_234_567_890L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        BigDecimal bd = CalendarConversions.toBigDecimal(cal, conv);
        // Expected = epochMillis / BigDecimalConversions.GRAND
        BigDecimal expected = new BigDecimal(1_234_567_890L).divide(BigDecimalConversions.GRAND);
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToBigInteger() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(2_000L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        BigInteger bi = CalendarConversions.toBigInteger(cal, conv);
        BigInteger expected = BigInteger.valueOf(2_000L * 1_000_000L);
        assertEquals(expected, bi);
    }

    @Test
    public void testClone() {
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.setTimeInMillis(12345L);
        original.set(Calendar.MILLISECOND, 678);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        Calendar copy = CalendarConversions.clone(original, conv);
        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());
        assertEquals(original.getTimeZone(), copy.getTimeZone());
    }

    @Test
    public void testCreate() {
        long epoch = 1_600_000_123_456L;
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Converter conv = mockConverterWith(tz);

        Calendar cal = CalendarConversions.create(epoch, conv);
        assertEquals(epoch, cal.getTimeInMillis());
        assertEquals(tz, cal.getTimeZone());
    }

    @Test
    public void testToString() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(9_876_543_210L);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));

        String result = CalendarConversions.toString(cal, conv);
        String expected = DateConversions.toString(cal.getTime(), conv);
        assertEquals(expected, result);
    }

    @Test
    public void testToOffsetDateTime() {
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo"); // UTC+9
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        Calendar cal = calendarAt(instant, tz);
        Converter conv = mockConverterWith(tz);

        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, conv);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(instant.toEpochMilli()) / 1000);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(instant.atOffset(expectedOffset), odt);
    }

    @Test
    public void testToMap() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.set(2021, Calendar.AUGUST, 15, 13, 45, 30);
        cal.set(Calendar.MILLISECOND, 250);
        long epoch = cal.getTimeInMillis();

        Converter conv = mockConverterWith(tz);
        Map<String, Object> map = CalendarConversions.toMap(cal, conv);

        assertThat(map, allOf(
                hasEntry(MapConversions.DATE, LocalDate.of(2021, 8, 15).toString()),
                hasEntry(MapConversions.TIME,
                        LocalTime.of(13, 45, 30, 250_000_000).toString()),
                hasEntry(MapConversions.ZONE, tz.toZoneId().toString()),
                hasEntry(MapConversions.EPOCH_MILLIS, epoch)
        ));
        assertEquals(4, map.size());
    }
}
