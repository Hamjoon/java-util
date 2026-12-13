package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class InstantConversionsTest {

    /** Helper to build a mock Converter that returns the supplied ZoneId and TimeZone. */
    private static Converter mockConverter(ZoneId zoneId, TimeZone timeZone) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);
        Mockito.when(options.getTimeZone()).thenReturn(timeZone);

        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    @Test
    public void testToMap() {
        Instant instant = Instant.ofEpochSecond(1_617_000_000L, 123_456_789);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Map<String, Object> map = InstantConversions.toMap(instant, converter);
        assertThat(map, aMapWithSize(2));
        assertEquals(1_617_000_000L, map.get("seconds"));
        assertEquals(123_456_789, map.get("nanos"));
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2023-03-01T12:34:56.789Z");
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter converter = mockConverter(zoneId, TimeZone.getTimeZone("America/New_York"));

        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, converter);
        assertEquals(zoneId, zdt.getZone());
        assertEquals(instant.atZone(zoneId), zdt);
    }

    @Test
    public void testToOffsetDateTime() {
        Instant instant = Instant.parse("2023-03-01T12:00:00Z");
        // GMT+02:00 has an offset of +02:00 (7200 seconds)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Converter converter = mockConverter(ZoneOffset.UTC, tz);

        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, converter);
        assertEquals(ZoneOffset.ofHours(2), odt.getOffset());
        assertEquals(instant.atOffset(ZoneOffset.ofHours(2)), odt);
    }

    @Test
    public void testToLong() {
        Instant instant = Instant.ofEpochMilli(1_632_000_123L);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        long epochMilli = InstantConversions.toLong(instant, converter);
        assertEquals(instant.toEpochMilli(), epochMilli);
    }

    @Test
    public void testToDouble() {
        Instant instant = Instant.ofEpochSecond(1_632_000_123L, 500_000_000); // .5 seconds
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        double d = InstantConversions.toDouble(instant, converter);
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.ofEpochMilli(9_999L);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        AtomicLong al = InstantConversions.toAtomicLong(instant, converter);
        assertEquals(instant.toEpochMilli(), al.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2020-01-02T03:04:05.006Z");
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Timestamp ts = InstantConversions.toTimestamp(instant, converter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.ofEpochMilli(1_600_000_000L);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
        assertEquals(instant.toEpochMilli(), sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.ofEpochMilli(2_500_000L);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        java.util.Date date = InstantConversions.toDate(instant, converter);
        assertEquals(instant.toEpochMilli(), date.getTime());
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.ofEpochMilli(3_300_000L);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        Calendar cal = InstantConversions.toCalendar(instant, converter);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochSecond(1_234_567L, 890_123_456);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochSecond(10L, 250_000_000);
        Converter converter = mockConverter(ZoneOffset.UTC, TimeZone.getTimeZone("UTC"));

        BigDecimal bd = InstantConversions.toBigDecimal(instant, converter);
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano()).divide(BigDecimal.valueOf(1_000_000_000L)));
        // compare with a tolerance because of possible scale differences
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2021-07-20T15:45:30.123Z");
        ZoneId zoneId = ZoneId.of("Europe/Paris"); // UTC+2 in summer
        Converter converter = mockConverter(zoneId, TimeZone.getTimeZone("Europe/Paris"));

        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, converter);
        assertEquals(instant.atZone(zoneId).toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2021-12-31T23:00:00Z");
        ZoneId zoneId = ZoneId.of("Asia/Tokyo"); // UTC+9
        Converter converter = mockConverter(zoneId, TimeZone.getTimeZone("Asia/Tokyo"));

        LocalDate ld = InstantConversions.toLocalDate(instant, converter);
        assertEquals(instant.atZone(zoneId).toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2022-01-01T00:30:15.500Z");
        ZoneId zoneId = ZoneId.of("America/Los_Angeles"); // UTC-8 (standard time)
        Converter converter = mockConverter(zoneId, TimeZone.getTimeZone("America/Los_Angeles"));

        LocalTime lt = InstantConversions.toLocalTime(instant, converter);
        assertEquals(instant.atZone(zoneId).toLocalTime(), lt);
    }
}
