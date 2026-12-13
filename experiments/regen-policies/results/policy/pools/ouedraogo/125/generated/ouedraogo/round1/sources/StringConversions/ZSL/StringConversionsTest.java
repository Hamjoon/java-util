package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class StringConversionsTest {

    // Helper to create a default Converter with sane options.
    private Converter createDefaultConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides setters – we assume they exist.
        try {
            options.getClass().getMethod("setCharset", java.nio.charset.Charset.class)
                    .invoke(options, StandardCharsets.UTF_8);
        } catch (Exception ignored) { }
        try {
            options.getClass().getMethod("setZoneId", ZoneId.class)
                    .invoke(options, ZoneId.of("UTC"));
        } catch (Exception ignored) { }
        return new Converter(options);
    }

    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("123", StringConversions.asString(123));
        assertEquals("true", StringConversions.asString(true));
    }

    @Test
    public void testToByte() {
        Converter c = createDefaultConverter();

        // empty string -> 0
        assertEquals(Byte.valueOf((byte)0), StringConversions.toByte("", c));

        // normal value
        assertEquals(Byte.valueOf((byte)127), StringConversions.toByte("127", c));

        // out of range but numeric -> truncated via long conversion
        assertEquals(Byte.valueOf((byte)-126), StringConversions.toByte("130", c));

        // non‑numeric -> exception
        try {
            StringConversions.toByte("abc", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testToShort() {
        Converter c = createDefaultConverter();

        assertEquals(Short.valueOf((short)0), StringConversions.toShort("", c));
        assertEquals(Short.valueOf((short)12345), StringConversions.toShort("12345", c));

        // out of range but numeric
        assertEquals(Short.valueOf((short)-32768), StringConversions.toShort("-32768", c));
        assertEquals(Short.valueOf((short)-32767), StringConversions.toShort("-32769", c)); // truncates via long

        // non‑numeric
        try {
            StringConversions.toShort("xyz", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testToInt() {
        Converter c = createDefaultConverter();

        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));
        assertEquals(Integer.valueOf(42), StringConversions.toInt("42", c));

        // out of range (larger than Integer.MAX_VALUE) but numeric
        assertEquals(Integer.valueOf(-1), StringConversions.toInt("2147483648", c)); // wraps via long

        // non‑numeric
        try {
            StringConversions.toInt("notanumber", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testToLong() {
        Converter c = createDefaultConverter();

        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));
        assertEquals(Long.valueOf(123456789L), StringConversions.toLong("123456789", c));

        // out of range for long (beyond Long.MAX_VALUE) -> exception
        try {
            StringConversions.toLong("9223372036854775808", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testToFloatAndDouble() {
        Converter c = createDefaultConverter();

        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));
        assertEquals(Float.valueOf(1.5f), StringConversions.toFloat("1.5", c));

        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));
        assertEquals(Double.valueOf(2.71828), StringConversions.toDouble("2.71828", c));

        // invalid float
        try {
            StringConversions.toFloat("nanx", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }

        // invalid double
        try {
            StringConversions.toDouble("abc", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testAtomicConversions() {
        Converter c = createDefaultConverter();

        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());

        assertEquals(7, StringConversions.toAtomicInteger("7", c).get());
        assertEquals(1234567890123L, StringConversions.toAtomicLong("1234567890123", c).get());
    }

    @Test
    public void testToBoolean() {
        Converter c = createDefaultConverter();

        assertTrue(StringConversions.toBoolean("true", c));
        assertFalse(StringConversions.toBoolean("false", c));
        assertTrue(StringConversions.toBoolean("TRUE", c));
        assertTrue(StringConversions.toBoolean("t", c));
        assertTrue(StringConversions.toBoolean("1", c));
        assertTrue(StringConversions.toBoolean("y", c));
        assertTrue(StringConversions.toBoolean("\"true\"", c));
        assertFalse(StringConversions.toBoolean("no", c));
    }

    @Test
    public void testToCharacter() {
        Converter c = createDefaultConverter();

        // empty -> 0 char
        assertEquals('\0', StringConversions.toCharacter("", c));

        // single char
        assertEquals('Z', StringConversions.toCharacter("Z", c));

        // numeric code point
        assertEquals('A', StringConversions.toCharacter("65", c));

        // unicode escape
        assertEquals('B', StringConversions.toCharacter("\\u0042", c));

        // invalid unicode escape
        try {
            StringConversions.toCharacter("\\uXYZ", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testBigIntegerAndBigDecimal() {
        Converter c = createDefaultConverter();

        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", c));

        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
        assertEquals(new BigDecimal("3.14159"), StringConversions.toBigDecimal("3.14159", c));

        // invalid BigInteger
        try {
            StringConversions.toBigInteger("notanumber", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }

        // invalid BigDecimal
        try {
            StringConversions.toBigDecimal("abc", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testURLAndURI() throws Exception {
        Converter c = createDefaultConverter();

        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());

        URI uri = StringConversions.toURI("http://example.com/path", c);
        assertEquals("/path", uri.getPath());
    }

    @Test
    public void testEnumToString() {
        Converter c = createDefaultConverter();

        enum Sample { ONE, TWO }
        assertEquals("ONE", StringConversions.enumToString(Sample.ONE, c));
    }

    @Test
    public void testUUID() {
        Converter c = createDefaultConverter();

        String uuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = StringConversions.toUUID(uuidStr, c);
        assertEquals(UUID.fromString(uuidStr), uuid);

        try {
            StringConversions.toUUID("invalid-uuid", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testDuration() {
        Converter c = createDefaultConverter();

        Duration d = StringConversions.toDuration("PT15M", c);
        assertEquals(Duration.ofMinutes(15), d);

        try {
            StringConversions.toDuration("notaduration", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testToClass() {
        Converter c = createDefaultConverter();

        Class<?> clazz = StringConversions.toClass("java.lang.String", c);
        assertEquals(String.class, clazz);
    }

    @Test
    public void testMonthDayParsing() {
        Converter c = createDefaultConverter();

        // ISO format
        MonthDay md1 = StringConversions.toMonthDay("2020-12-25", c);
        assertEquals(MonthDay.of(12, 25), md1);

        // mm.dd pattern
        MonthDay md2 = StringConversions.toMonthDay("3.4", c);
        assertEquals(MonthDay.of(3, 4), md2);

        // via ZonedDateTime (ISO instant)
        MonthDay md3 = StringConversions.toMonthDay("2020-07-01T00:00:00Z", c);
        assertEquals(MonthDay.of(7, 1), md3);
    }

    @Test
    public void testYearMonthParsing() {
        Converter c = createDefaultConverter();

        YearMonth ym1 = StringConversions.toYearMonth("2021-08", c);
        assertEquals(YearMonth.of(2021, 8), ym1);

        YearMonth ym2 = StringConversions.toYearMonth("2021-08-15T12:00:00Z", c);
        assertEquals(YearMonth.of(2021, 8), ym2);
    }

    @Test
    public void testPeriodParsing() {
        Converter c = createDefaultConverter();

        Period p = StringConversions.toPeriod("P2Y3M4D", c);
        assertEquals(Period.of(2, 3, 4), p);

        try {
            StringConversions.toPeriod("invalid", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testDateAndTimeConversions() {
        Converter c = createDefaultConverter();

        // toZonedDateTime / toDate / toSqlDate / toTimestamp / toInstant
        String iso = "2020-01-02T03:04:05Z";
        ZonedDateTime zdt = StringConversions.toZonedDateTime(iso, c);
        assertEquals(Instant.parse(iso), zdt.toInstant());

        Date date = StringConversions.toDate(iso, c);
        assertEquals(Date.from(Instant.parse(iso)), date);

        java.sql.Date sqlDate = StringConversions.toSqlDate(iso, c);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2020, 1, 2)), sqlDate);

        Timestamp ts = StringConversions.toTimestamp(iso, c);
        assertEquals(Timestamp.from(Instant.parse(iso)), ts);

        Instant instant = StringConversions.toInstant(iso, c);
        assertEquals(Instant.parse(iso), instant);
    }

    @Test
    public void testTimeZoneAndZoneId() {
        Converter c = createDefaultConverter();

        TimeZone tz = StringConversions.toTimeZone("UTC", c);
        assertEquals("UTC", tz.getID());

        ZoneId zid = StringConversions.toZoneId("America/New_York", c);
        assertEquals(ZoneId.of("America/New_York"), zid);

        // fallback to TimeZone for unknown but valid ID
        ZoneId zid2 = StringConversions.toZoneId("GMT+2", c);
        assertEquals(ZoneId.of("GMT+2"), zid2);

        // unknown ID -> exception
        try {
            StringConversions.toZoneId("UNKNOWN_ZONE", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testZoneOffsetAndOffsetDateTime() {
        Converter c = createDefaultConverter();

        ZoneOffset offset = StringConversions.toZoneOffset("+02:00", c);
        assertEquals(ZoneOffset.ofHours(2), offset);

        OffsetDateTime odt = StringConversions.toOffsetDateTime("2020-01-01T10:15:30+02:00", c);
        assertEquals(OffsetDateTime.of(2020, 1, 1, 10, 15, 30, 0, ZoneOffset.ofHours(2)), odt);

        OffsetTime ot = StringConversions.toOffsetTime("10:15:30+02:00", c);
        assertEquals(OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(2)), ot);
    }

    @Test
    public void testLocalDateAndTime() {
        Converter c = createDefaultConverter();

        LocalDate ld = StringConversions.toLocalDate("2022-03-04T00:00:00Z", c);
        assertEquals(LocalDate.of(2022, 3, 4), ld);

        LocalDateTime ldt = StringConversions.toLocalDateTime("2022-03-04T12:34:56Z", c);
        assertEquals(LocalDateTime.ofInstant(Instant.parse("2022-03-04T12:34:56Z"), ZoneOffset.UTC), ldt);

        LocalTime lt = StringConversions.toLocalTime("12:34:56", c);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    @Test
    public void testLocaleConversion() {
        Converter c = createDefaultConverter();

        Locale locale = StringConversions.toLocale("en-US", c);
        assertEquals(Locale.forLanguageTag("en-US"), locale);

        assertNull(StringConversions.toLocale("", c));
    }

    @Test
    public void testCharArrayAndBuffers() {
        Converter c = createDefaultConverter();

        char[] chars = StringConversions.toCharArray("abc", c);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars);

        Character[] charObjs = StringConversions.toCharacterArray("xyz", c);
        assertArrayEquals(new Character[]{'x', 'y', 'z'}, charObjs);

        CharBuffer cb = StringConversions.toCharBuffer("hello", c);
        assertEquals("hello", cb.toString());

        byte[] bytes = StringConversions.toByteArray("abc", c);
        assertArrayEquals("abc".getBytes(StandardCharsets.UTF_8), bytes);

        ByteBuffer bb = StringConversions.toByteBuffer("def", c);
        assertArrayEquals("def".getBytes(StandardCharsets.UTF_8), bb.array());

        StringBuilder sb = StringConversions.toStringBuilder("builder", c);
        assertEquals("builder", sb.toString());

        StringBuffer sbb = StringConversions.toStringBuffer("buffer", c);
        assertEquals("buffer", sbb.toString());
    }

    @Test
    public void testCalendarAndYear() {
        Converter c = createDefaultConverter();

        Calendar cal = StringConversions.toCalendar("2021-12-31T23:00:00Z", c);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(12, cal.get(Calendar.MONTH) + 1);
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));

        Year year = StringConversions.toYear("2025", c);
        assertEquals(Year.of(2025), year);

        // year from date string
        Year year2 = StringConversions.toYear("2025-06-01T00:00:00Z", c);
        assertEquals(Year.of(2025), year2);
    }

    @Test
    public void testToStringVariations() {
        Converter c = createDefaultConverter();

        assertNull(StringConversions.toString(null, c));
        assertEquals("test", StringConversions.toString("test", c));
        assertEquals("123", StringConversions.toString(123, c));
    }
}
