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

public class OffsetDateTimeConversionsTest {

    /*** Helper to create a mock Converter that returns UTC options ***/
    private static Converter mockUtcConverter() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        return converter;
    }

    /*** 1. List of public (package‑private) static methods in OffsetDateTimeConversions ***/
    // static Instant          toInstant(Object from, Converter converter)
    // static long             toLong(Object from, Converter converter)
    // static LocalDateTime    toLocalDateTime(Object from, Converter converter)
    // static LocalDate        toLocalDate(Object from, Converter converter)
    // static LocalTime        toLocalTime(Object from, Converter converter)
    // static AtomicLong       toAtomicLong(Object from, Converter converter)
    // static Timestamp        toTimestamp(Object from, Converter converter)
    // static Calendar         toCalendar(Object from, Converter converter)
    // static java.sql.Date    toSqlDate(Object from, Converter converter)
    // static ZonedDateTime    toZonedDateTime(Object from, Converter converter)
    // static Date             toDate(Object from, Converter converter)
    // static BigInteger       toBigInteger(Object from, Converter converter)
    // static BigDecimal       toBigDecimal(Object from, Converter converter)
    // static OffsetTime       toOffsetTime(Object from, Converter converter)
    // static String           toString(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)
    // static double           toDouble(Object from, Converter converter)

    /*** 2. Basic functional tests for each method ***/

    @Test
    public void testToInstant() {
        OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        Instant i = OffsetDateTimeConversions.toInstant(odt, conv);
        assertEquals(odt.toInstant(), i);
    }

    @Test
    public void testToLong() {
        OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        long expected = odt.toInstant().toEpochMilli();
        assertEquals(expected, OffsetDateTimeConversions.toLong(odt, conv));
    }

    @Test
    public void testToLocalDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        LocalDateTime ldt = OffsetDateTimeConversions.toLocalDateTime(odt, conv);
        assertEquals(odt.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        LocalDate ld = OffsetDateTimeConversions.toLocalDate(odt, conv);
        assertEquals(odt.toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 999_000_000, ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        LocalTime lt = OffsetDateTimeConversions.toLocalTime(odt, conv);
        assertEquals(odt.toLocalTime(), lt);
    }

    @Test
    public void testToAtomicLong() {
        OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        AtomicLong al = OffsetDateTimeConversions.toAtomicLong(odt, conv);
        assertEquals(odt.toInstant().toEpochMilli(), al.get());
    }

    @Test
    public void testToTimestamp() {
        OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(odt, conv);
        assertEquals(Timestamp.from(odt.toInstant()), ts);
    }

    @Test
    public void testToCalendar() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(odt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(1_500_000_000_000L), ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        java.sql.Date sqlDate = OffsetDateTimeConversions.toSqlDate(odt, conv);
        assertEquals(odt.toInstant().toEpochMilli(), sqlDate.getTime());
    }

    @Test
    public void testToZonedDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 7, 15, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
        Converter conv = mockUtcConverter(); // options set to UTC
        ZonedDateTime zdt = OffsetDateTimeConversions.toZonedDateTime(odt, conv);
        // Result should be the same instant, but with UTC zone
        assertEquals(odt.toInstant(), zdt.toInstant());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
    }

    @Test
    public void testToDate() {
        OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        Date date = OffsetDateTimeConversions.toDate(odt, conv);
        assertEquals(odt.toInstant().toEpochMilli(), date.getTime());
    }

    @Test
    public void testToBigInteger() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L, 123_456_789), ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        BigInteger bi = OffsetDateTimeConversions.toBigInteger(odt, conv);
        // Expected: seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(odt.toInstant().getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(odt.toInstant().getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L, 500_000_000), ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        BigDecimal bd = OffsetDateTimeConversions.toBigDecimal(odt, conv);
        // Expected: seconds + nanos/1_000_000_000
        BigDecimal expected = BigDecimal.valueOf(odt.toInstant().getEpochSecond())
                .add(BigDecimal.valueOf(odt.toInstant().getNano()).movePointLeft(9));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToOffsetTime() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 3, 20, 10, 15, 30, 0, ZoneOffset.ofHours(2));
        Converter conv = mockUtcConverter();
        OffsetTime ot = OffsetDateTimeConversions.toOffsetTime(odt, conv);
        assertEquals(odt.toOffsetTime(), ot);
    }

    @Test
    public void testToString() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 2, 3, 4, 5, 0, ZoneOffset.ofHoursMinutes(5, 30));
        Converter conv = mockUtcConverter();
        String s = OffsetDateTimeConversions.toString(odt, conv);
        assertEquals(odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), s);
    }

    @Test
    public void testToMap() {
        OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 23, 59, 59, 0, ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, conv);
        assertThat(map.keySet(), containsInAnyOrder("date", "time", "offset"));
        assertEquals(odt.toLocalDate().toString(), map.get("date"));
        assertEquals(odt.toLocalTime().toString(), map.get("time"));
        assertEquals(odt.getOffset().toString(), map.get("offset"));
    }

    @Test
    public void testToDouble() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L, 250_000_000), ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        double d = OffsetDateTimeConversions.toDouble(odt, conv);
        double expected = odt.toInstant().getEpochSecond() + odt.toInstant().getNano() / 1_000_000_000d;
        assertEquals(expected, d, 1e-12);
    }

    /*** 3. Edge‑case and exception tests ***/

    @Test(expected = ClassCastException.class)
    public void testToInstant_NullInput() {
        Converter conv = mockUtcConverter();
        OffsetDateTimeConversions.toInstant(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToInstant_WrongType() {
        Converter conv = mockUtcConverter();
        OffsetDateTimeConversions.toInstant("not an OffsetDateTime", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToInstant_NullConverter() {
        OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTimeConversions.toInstant(odt, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullConverterOptions() {
        // Converter returns null options – Calendar constructor will throw NPE
        Converter conv = Mockito.mock(Converter.class);
        Mockito.when(conv.getOptions()).thenReturn(null);
        OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTimeConversions.toCalendar(odt, conv);
    }

    @Test
    public void testToMap_EmptyOffsetDateTime() {
        // Using epoch start with UTC offset
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        Map<String, Object> map = OffsetDateTimeConversions.toMap(odt, conv);
        assertEquals("1970-01-01", map.get("date"));
        assertEquals("00:00", map.get("time")); // LocalTime.toString() for midnight is "00:00"
        assertEquals("Z", map.get("offset"));
    }

    @Test
    public void testToString_ZeroOffset() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        String result = OffsetDateTimeConversions.toString(odt, conv);
        assertTrue(result.endsWith("Z"));
    }

    @Test
    public void testToAtomicLong_NegativeEpochMilli() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(-123456789L), ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        AtomicLong al = OffsetDateTimeConversions.toAtomicLong(odt, conv);
        assertEquals(-123456789L, al.get());
    }

    @Test
    public void testToTimestamp_NanosecondPrecisionTruncation() {
        // Timestamp stores nanoseconds up to millisecond precision
        OffsetDateTime odt = OffsetDateTime.of(2022, 4, 1, 12, 0, 0, 987_654_321, ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        Timestamp ts = OffsetDateTimeConversions.toTimestamp(odt, conv);
        // The nanos part should be truncated to milliseconds
        assertEquals(987_654_321 / 1_000_000 * 1_000_000, ts.getNanos());
    }

    @Test
    public void testToDouble_LargeValues() {
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.ofEpochSecond(Long.MAX_VALUE / 1_000_000_000L - 1, 999_999_999), ZoneOffset.UTC);
        Converter conv = mockUtcConverter();
        double d = OffsetDateTimeConversions.toDouble(odt, conv);
        double expected = odt.toInstant().getEpochSecond() + odt.toInstant().getNano() / 1_000_000_000d;
        assertEquals(expected, d, 1e-6);
    }
}
