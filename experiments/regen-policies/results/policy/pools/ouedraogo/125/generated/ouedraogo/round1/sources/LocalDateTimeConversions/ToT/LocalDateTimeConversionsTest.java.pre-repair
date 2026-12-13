package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversionsTest {

    private Converter converter;
    private ConverterOptions options;
    private final ZoneId utcZoneId = ZoneId.of("UTC");
    private final TimeZone utcTimeZone = TimeZone.getTimeZone("UTC");
    private final LocalDateTime sampleLdt = LocalDateTime.of(2023, 3, 25, 12, 34, 56, 789_000_000); // 2023‑03‑25T12:34:56.789

    @Before
    public void setUp() {
        // Mock the Converter and its options – we only need the zone information.
        converter = mock(Converter.class);
        options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(utcZoneId);
        when(options.getTimeZone()).thenReturn(utcTimeZone);
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime expected = ZonedDateTime.of(sampleLdt, utcZoneId);
        ZonedDateTime actual = LocalDateTimeConversions.toZonedDateTime(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(utcTimeZone.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = sampleLdt.atOffset(expectedOffset);
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstant() {
        Instant expected = sampleLdt.atZone(utcZoneId).toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        long expected = sampleLdt.atZone(utcZoneId).toInstant().toEpochMilli();
        long actual = LocalDateTimeConversions.toLong(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        Instant instant = sampleLdt.atZone(utcZoneId).toInstant();
        double expected = InstantConversions.toDouble(instant, converter);
        double actual = LocalDateTimeConversions.toDouble(sampleLdt, converter);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime expected = sampleLdt;
        LocalDateTime actual = LocalDateTimeConversions.toLocalDateTime(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        LocalDate expected = sampleLdt.toLocalDate();
        LocalDate actual = LocalDateTimeConversions.toLocalDate(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime() {
        LocalTime expected = sampleLdt.toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToAtomicLong() {
        long expectedValue = sampleLdt.atZone(utcZoneId).toInstant().toEpochMilli();
        AtomicLong actual = LocalDateTimeConversions.toAtomicLong(sampleLdt, converter);
        assertEquals(expectedValue, actual.get());
    }

    @Test
    public void testToTimestamp() {
        Timestamp expected = Timestamp.from(sampleLdt.atZone(utcZoneId).toInstant());
        Timestamp actual = LocalDateTimeConversions.toTimestamp(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        ZonedDateTime zdt = sampleLdt.atZone(utcZoneId);
        Calendar expected = Calendar.getInstance(utcTimeZone);
        expected.setTimeInMillis(zdt.toInstant().toEpochMilli());

        Calendar actual = LocalDateTimeConversions.toCalendar(sampleLdt, converter);
        assertEquals(expected.getTimeInMillis(), actual.getTimeInMillis());
        assertEquals(expected.getTimeZone(), actual.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date expected = new java.sql.Date(sampleLdt.atZone(utcZoneId).toInstant().toEpochMilli());
        java.sql.Date actual = LocalDateTimeConversions.toSqlDate(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        Date expected = new Date(sampleLdt.atZone(utcZoneId).toInstant().toEpochMilli());
        Date actual = LocalDateTimeConversions.toDate(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigInteger() {
        Instant instant = sampleLdt.atZone(utcZoneId).toInstant();
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);
        BigInteger actual = LocalDateTimeConversions.toBigInteger(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = sampleLdt.atZone(utcZoneId).toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(sampleLdt, converter);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToString() {
        String expected = sampleLdt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String actual = LocalDateTimeConversions.toString(sampleLdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        Map<?, ?> map = LocalDateTimeConversions.toMap(sampleLdt, converter);
        assertThat(map, is(notNullValue()));
        assertThat(map.size(), is(2));
        assertThat(map.get(MapConversions.DATE), is(sampleLdt.toLocalDate().toString()));
        assertThat(map.get(MapConversions.TIME), is(sampleLdt.toLocalTime().toString()));
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsException() {
        // All conversion methods cast the input to LocalDateTime; a null should trigger NPE.
        LocalDateTimeConversions.toZonedDateTime(null, converter);
    }

    @Test
    public void testDifferentTimeZoneOffset() {
        // Use a non‑UTC zone to ensure offset handling works (e.g., America/New_York)
        ZoneId newYork = ZoneId.of("America/New_York");
        TimeZone nyTz = TimeZone.getTimeZone("America/New_York");

        when(options.getZoneId()).thenReturn(newYork);
        when(options.getTimeZone()).thenReturn(nyTz);

        // OffsetDateTime should reflect New York offset at the sample instant.
        ZoneOffset offset = ZoneOffset.ofTotalSeconds(nyTz.getOffset(sampleLdt.atZone(newYork).toInstant().toEpochMilli()) / 1000);
        OffsetDateTime expected = sampleLdt.atOffset(offset);
        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(sampleLdt, converter);
        assertEquals(expected, actual);
    }
}
