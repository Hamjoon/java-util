package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.mockito.Mockito.*;

public class OffsetDateTimeConversionsTest {

    /** Helper to create a mock Converter that returns a given ZoneId/TimeZone. */
    private Converter mockConverter(ZoneId zoneId) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zoneId);
        when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone(zoneId));
        return converter;
    }

    /** A fixed OffsetDateTime used by all tests (UTC+02:00). */
    private static final OffsetDateTime SAMPLE_ODT =
            OffsetDateTime.of(2023, 5, 20, 15, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(2, 0));

    @Test
    public void testToInstant() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        Instant expected = SAMPLE_ODT.toInstant();
        assertEquals(expected, OffsetDateTimeConversions.toInstant(SAMPLE_ODT, converter));
    }

    @Test
    public void testToLong() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        long expected = SAMPLE_ODT.toInstant().toEpochMilli();
        assertEquals(expected, OffsetDateTimeConversions.toLong(SAMPLE_ODT, converter));
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        LocalDateTime expected = SAMPLE_ODT.atZoneSameInstant(converter.getOptions().getZoneId()).toLocalDateTime();
        assertEquals(expected, OffsetDateTimeConversions.toLocalDateTime(SAMPLE_ODT, converter));
    }

    @Test
    public void testToLocalDate() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        LocalDate expected = SAMPLE_ODT.atZoneSameInstant(converter.getOptions().getZoneId()).toLocalDate();
        assertEquals(expected, OffsetDateTimeConversions.toLocalDate(SAMPLE_ODT, converter));
    }

    @Test
    public void testToLocalTime() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        LocalTime expected = SAMPLE_ODT.atZoneSameInstant(converter.getOptions().getZoneId()).toLocalTime();
        assertEquals(expected, OffsetDateTimeConversions.toLocalTime(SAMPLE_ODT, converter));
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        long epochMilli = SAMPLE_ODT.toInstant().toEpochMilli();
        AtomicLong atomic = OffsetDateTimeConversions.toAtomicLong(SAMPLE_ODT, converter);
        assertEquals(epochMilli, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(SAMPLE_ODT, converter);
        assertEquals(SAMPLE_ODT.toInstant(), ts.toInstant());
    }

    @Test
    public void testToCalendar() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        Calendar cal = OffsetDateTimeConversions.toCalendar(SAMPLE_ODT, converter);
        assertEquals(TimeZone.getTimeZone(ZoneOffset.ofHoursMinutes(2, 0)), cal.getTimeZone());
        assertEquals(SAMPLE_ODT.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        java.sql.Date sqlDate = OffsetDateTimeConversions.toSqlDate(SAMPLE_ODT, converter);
        assertEquals(SAMPLE_ODT.toInstant().toEpochMilli(), sqlDate.getTime());
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = mockConverter(ZoneId.of("America/New_York"));
        ZonedDateTime zdt = OffsetDateTimeConversions.toZonedDateTime(SAMPLE_ODT, converter);
        ZonedDateTime expected = SAMPLE_ODT.toInstant().atZone(ZoneId.of("America/New_York"));
        assertEquals(expected, zdt);
    }

    @Test
    public void testToDate() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        Date date = OffsetDateTimeConversions.toDate(SAMPLE_ODT, converter);
        assertEquals(SAMPLE_ODT.toInstant().toEpochMilli(), date.getTime());
    }

    @Test
    public void testToBigInteger() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        // Assuming InstantConversions.toBigInteger returns the epoch seconds as a BigInteger
        BigInteger bi = OffsetDateTimeConversions.toBigInteger(SAMPLE_ODT, converter);
        assertEquals(BigInteger.valueOf(SAMPLE_ODT.toInstant().getEpochSecond()), bi);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        BigDecimal bd = OffsetDateTimeConversions.toBigDecimal(SAMPLE_ODT, converter);
        Instant instant = SAMPLE_ODT.toInstant();
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToOffsetTime() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        OffsetTime offsetTime = OffsetDateTimeConversions.toOffsetTime(SAMPLE_ODT, converter);
        assertEquals(SAMPLE_ODT.toOffsetTime(), offsetTime);
    }

    @Test
    public void testToString() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        String formatted = OffsetDateTimeConversions.toString(SAMPLE_ODT, converter);
        assertEquals(SAMPLE_ODT.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), formatted);
    }

    @Test
    public void testToMap() {
        Converter converter = mockConverter(ZoneId.of("Europe/Paris"));
        Map<String, Object> map = OffsetDateTimeConversions.toMap(SAMPLE_ODT, converter);
        ZonedDateTime zdt = SAMPLE_ODT.toInstant().atZone(ZoneId.of("Europe/Paris"));

        assertThat(map, aMapWithSize(3));
        assertEquals(zdt.toLocalDate().toString(), map.get(MapConversions.DATE));
        assertEquals(zdt.toLocalTime().toString(), map.get(MapConversions.TIME));
        assertEquals(zdt.getOffset().toString(), map.get(MapConversions.OFFSET));
    }

    @Test
    public void testToDouble() {
        Converter converter = mockConverter(ZoneOffset.ofHoursMinutes(2, 0));
        double d = OffsetDateTimeConversions.toDouble(SAMPLE_ODT, converter);
        Instant instant = SAMPLE_ODT.toInstant();
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
        assertEquals(expected, d, 1e-12);
    }
}
