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
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class StringConversionsTest {

    // Helper to create a default Converter instance (options are assumed to have sensible defaults)
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("hello", StringConversions.asString("hello"));
        assertEquals("123", StringConversions.asString(123));
    }

    @Test
    public void testToByte() {
        Converter c = createConverter();
        assertEquals(Byte.valueOf((byte)0), StringConversions.toByte("", c));
        assertEquals(Byte.valueOf((byte)5), StringConversions.toByte("5", c));
        // value out of range but parseable as BigDecimal within byte range
        assertEquals(Byte.valueOf((byte)127), StringConversions.toByte("127", c));
        // value outside byte range should cause IllegalArgumentException
        try {
            StringConversions.toByte("200", c);
            fail("Expected IllegalArgumentException for out-of-range byte");
        } catch (IllegalArgumentException ignored) {}
        // non‑numeric string -> exception
        try {
            StringConversions.toByte("abc", c);
            fail("Expected IllegalArgumentException for non‑numeric byte");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToShort() {
        Converter c = createConverter();
        assertEquals(Short.valueOf((short)0), StringConversions.toShort("", c));
        assertEquals(Short.valueOf((short)12345), StringConversions.toShort("12345", c));
        // out of range
        try {
            StringConversions.toShort("40000", c);
            fail("Expected IllegalArgumentException for out‑of‑range short");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToInt() {
        Converter c = createConverter();
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));
        assertEquals(Integer.valueOf(-42), StringConversions.toInt("-42", c));
        // overflow
        try {
            StringConversions.toInt("3000000000", c);
            fail("Expected IllegalArgumentException for overflow int");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToLong() {
        Converter c = createConverter();
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));
        assertEquals(Long.valueOf(Long.MAX_VALUE), StringConversions.toLong(String.valueOf(Long.MAX_VALUE), c));
        // decimal with fraction should be rounded down
        assertEquals(Long.valueOf(123L), StringConversions.toLong("123.999", c));
        // out of range
        try {
            StringConversions.toLong("9223372036854775808", c);
            fail("Expected IllegalArgumentException for out‑of‑range long");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToFloatAndDouble() {
        Converter c = createConverter();
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", c));
        try {
            StringConversions.toFloat("not-a-float", c);
            fail("Expected IllegalArgumentException for bad float");
        } catch (IllegalArgumentException ignored) {}

        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));
        assertEquals(Double.valueOf(-2.71828), StringConversions.toDouble("-2.71828", c));
        try {
            StringConversions.toDouble("NaNx", c);
            fail("Expected IllegalArgumentException for bad double");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testAtomicConversions() {
        Converter c = createConverter();
        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());

        assertEquals(7, StringConversions.toAtomicInteger("7", c).get());
        assertEquals(1234567890123L, StringConversions.toAtomicLong("1234567890123", c).get());
    }

    @Test
    public void testToBoolean() {
        Converter c = createConverter();
        assertTrue(StringConversions.toBoolean("true", c));
        assertFalse(StringConversions.toBoolean("false", c));
        assertTrue(StringConversions.toBoolean("TRUE", c));
        assertTrue(StringConversions.toBoolean("t", c));
        assertTrue(StringConversions.toBoolean("1", c));
        assertTrue(StringConversions.toBoolean("y", c));
        assertFalse(StringConversions.toBoolean("no", c));
    }

    @Test
    public void testToCharacter() {
        Converter c = createConverter();
        assertEquals('a', StringConversions.toCharacter("a", c));
        assertEquals('\0', StringConversions.toCharacter("", c));
        assertEquals('A', StringConversions.toCharacter("65", c)); // ASCII code
        assertEquals('\u00A9', StringConversions.toCharacter("\\u00A9", c));
        try {
            StringConversions.toCharacter("not-a-char", c);
            fail("Expected IllegalArgumentException for invalid unicode escape");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        Converter c = createConverter();
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", c));

        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
        assertEquals(new BigDecimal("3.14159"), StringConversions.toBigDecimal("3.14159", c));
    }

    @Test
    public void testToURLAndURI() throws Exception {
        Converter c = createConverter();
        URL url = StringConversions.toURL("https://example.com/path", c);
        assertEquals("https", url.getProtocol());
        assertEquals("example.com", url.getHost());

        URI uri = StringConversions.toURI("mailto:user@example.com", c);
        assertEquals("mailto", uri.getScheme());
        assertEquals("user@example.com", uri.getSchemeSpecificPart());
    }

    @Test
    public void testEnumToString() {
        Converter c = createConverter();
        String name = StringConversions.enumToString(Thread.State.NEW, c);
        assertEquals("NEW", name);
    }

    @Test
    public void testToUUID() {
        Converter c = createConverter();
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), c));
        try {
            StringConversions.toUUID("not-a-uuid", c);
            fail("Expected IllegalArgumentException for bad UUID");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToDuration() {
        Converter c = createConverter();
        // decimal seconds
        Duration d1 = StringConversions.toDuration("123.456", c);
        assertEquals(Duration.ofSeconds(123, 456_000_000), d1);

        // ISO‑8601
        Duration d2 = StringConversions.toDuration("PT2H30M", c);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d2);

        // invalid format
        try {
            StringConversions.toDuration("invalid", c);
            fail("Expected IllegalArgumentException for bad duration");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToClass() {
        Converter c = createConverter();
        Class<?> clazz = StringConversions.toClass("java.lang.Integer", c);
        assertEquals(Integer.class, clazz);
        try {
            StringConversions.toClass("non.existent.ClassName", c);
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToMonthDay() {
        Converter c = createConverter();
        // ISO format
        assertEquals(MonthDay.of(12, 25), StringConversions.toMonthDay("12-25", c));
        // MM.DD pattern
        assertEquals(MonthDay.of(3, 5), StringConversions.toMonthDay("3.5", c));
        // Date string parsed via DateUtilities
        // Using a known date: 2020-07-04T12:00:00Z
        assertEquals(MonthDay.of(7, 4), StringConversions.toMonthDay("2020-07-04T12:00:00Z", c));
        // Invalid
        try {
            StringConversions.toMonthDay("bad-input", c);
            fail("Expected IllegalArgumentException for bad month‑day");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToYearMonth() {
        Converter c = createConverter();
        assertEquals(YearMonth.of(2021, 9), StringConversions.toYearMonth("2021-09", c));
        // Using a full datetime string
        assertEquals(YearMonth.of(2020, 12), StringConversions.toYearMonth("2020-12-31T23:59:59Z", c));
        try {
            StringConversions.toYearMonth("not-a-yearmonth", c);
            fail("Expected IllegalArgumentException for bad year‑month");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToPeriod() {
        Converter c = createConverter();
        assertEquals(Period.of(2, 3, 4), StringConversions.toPeriod("P2Y3M4D", c));
        try {
            StringConversions.toPeriod("bad-period", c);
            fail("Expected IllegalArgumentException for bad period");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToDateAndSqlDate() {
        Converter c = createConverter();
        // ISO datetime
        ZonedDateTime zdt = ZonedDateTime.parse("2022-08-15T10:15:30+02:00");
        Date date = StringConversions.toDate(zdt.toString(), c);
        assertEquals(Date.from(zdt.toInstant()), date);

        // Simple sql date
        java.sql.Date sqlDate1 = StringConversions.toSqlDate("2022-08-15", c);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 8, 15)), sqlDate1);

        // ISO datetime to sql date
        java.sql.Date sqlDate2 = StringConversions.toSqlDate("2022-08-15T23:59:59Z", c);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 8, 15)), sqlDate2);
    }

    @Test
    public void testToTimestamp() {
        Converter c = createConverter();
        Instant instant = Instant.parse("2021-01-01T00:00:00Z");
        Timestamp ts = StringConversions.toTimestamp(instant.toString(), c);
        assertEquals(Timestamp.from(instant), ts);

        // Before year 1 should throw
        Instant before = Instant.parse("0000-12-31T23:59:59Z");
        try {
            StringConversions.toTimestamp(before.toString(), c);
            fail("Expected IllegalArgumentException for timestamp before year 1");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToTimeZoneAndCalendar() {
        Converter c = createConverter();
        TimeZone tz = StringConversions.toTimeZone("America/New_York", c);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);

        // Calendar with a normal year
        ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 10, 12, 0, 0, 0, ZoneId.of("UTC"));
        Calendar cal = StringConversions.toCalendar(zdt.toString(), c);
        assertEquals(2022, cal.get(Calendar.YEAR));
        assertEquals(5, cal.get(Calendar.MONTH) + 1);
        assertEquals(10, cal.get(Calendar.DAY_OF_MONTH));

        // Year < 2 should throw
        ZonedDateTime early = ZonedDateTime.of(1, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        try {
            StringConversions.toCalendar(early.toString(), c);
            fail("Expected IllegalArgumentException for calendar year < 2");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testLocalDateTimeAndLocalDate() {
        Converter c = createConverter();
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 14, 9, 26, 53, 0, ZoneId.of("UTC"));
        LocalDate ld = StringConversions.toLocalDate(zdt.toString(), c);
        assertEquals(LocalDate.of(2023, 3, 14), ld);
        LocalDateTime ldt = StringConversions.toLocalDateTime(zdt.toString(), c);
        assertEquals(LocalDateTime.of(2023, 3, 14, 9, 26, 53), ldt);
    }

    @Test
    public void testToLocalTime() {
        Converter c = createConverter();
        // direct parse
        assertEquals(LocalTime.of(13, 45, 30), StringConversions.toLocalTime("13:45:30", c));
        // fallback via ZonedDateTime
        assertEquals(LocalTime.of(2, 30), StringConversions.toLocalTime("2022-01-01T02:30:00+01:00", c));
    }

    @Test
    public void testToLocale() {
        Converter c = createConverter();
        Locale locale = StringConversions.toLocale("en-US", c);
        assertEquals(Locale.forLanguageTag("en-US"), locale);
        assertNull(StringConversions.toLocale("", c));
    }

    @Test
    public void testToZoneIdAndZoneOffset() {
        Converter c = createConverter();
        ZoneId zid = StringConversions.toZoneId("Europe/Paris", c);
        assertEquals(ZoneId.of("Europe/Paris"), zid);

        // fallback to TimeZone (e.g., GMT+2)
        ZoneId zid2 = StringConversions.toZoneId("GMT+02:00", c);
        assertEquals(ZoneId.of("GMT+02:00"), zid2);

        // Invalid -> exception
        try {
            StringConversions.toZoneId("nonexistent/zone", c);
            fail("Expected IllegalArgumentException for unknown zone");
        } catch (IllegalArgumentException ignored) {}

        ZoneOffset zo = StringConversions.toZoneOffset("+02:00", c);
        assertEquals(ZoneOffset.ofHours(2), zo);
        try {
            StringConversions.toZoneOffset("invalid", c);
            fail("Expected IllegalArgumentException for bad offset");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testOffsetDateTimeAndOffsetTime() {
        Converter c = createConverter();
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2022-10-05T14:30:00+02:00", c);
        assertEquals(OffsetDateTime.of(2022, 10, 5, 14, 30, 0, 0, ZoneOffset.ofHours(2)), odt);

        OffsetTime ot = StringConversions.toOffsetTime("15:45:30+01:00", c);
        assertEquals(OffsetTime.of(15, 45, 30, 0, ZoneOffset.ofHours(1)), ot);

        // fallback via OffsetDateTime
        OffsetTime ot2 = StringConversions.toOffsetTime("2022-10-05T14:30:00+02:00", c);
        assertEquals(OffsetTime.of(14, 30, 0, 0, ZoneOffset.ofHours(2)), ot2);
    }

    @Test
    public void testToInstant() {
        Converter c = createConverter();
        Instant instant = StringConversions.toInstant("2022-01-01T00:00:00Z", c);
        assertEquals(Instant.parse("2022-01-01T00:00:00Z"), instant);
    }

    @Test
    public void testCharArrayAndCharacterArray() {
        Converter c = createConverter();
        char[] chars = StringConversions.toCharArray("abc", c);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars);

        Character[] charsObj = StringConversions.toCharacterArray("xyz", c);
        assertArrayEquals(new Character[]{'x', 'y', 'z'}, charsObj);
    }

    @Test
    public void testCharBuffer() {
        Converter c = createConverter();
        CharBuffer buffer = StringConversions.toCharBuffer("buffer", c);
        assertEquals("buffer", buffer.toString());
    }

    @Test
    public void testByteArrayAndByteBuffer() {
        Converter c = createConverter();
        byte[] bytes = StringConversions.toByteArray("AB", c);
        assertArrayEquals(new byte[]{'A', 'B'}, bytes);

        ByteBuffer bb = StringConversions.toByteBuffer("CD", c);
        assertEquals(2, bb.remaining());
        assertEquals((byte)'C', bb.get());
        assertEquals((byte)'D', bb.get());
    }

    @Test
    public void testStringConversionsToStringAndBuilders() {
        Converter c = createConverter();
        assertEquals("test", StringConversions.toString("test", c));
        assertNull(StringConversions.toString(null, c));

        StringBuffer sb = StringConversions.toStringBuffer("buf", c);
        assertEquals("buf", sb.toString());

        StringBuilder sbd = StringConversions.toStringBuilder("bld", c);
        assertEquals("bld", sbd.toString());
    }

    @Test
    public void testToYearAndPatternAndCurrency() {
        Converter c = createConverter();
        assertEquals(Year.of(2020), StringConversions.toYear("2020", c));
        // fallback via ZonedDateTime
        assertEquals(Year.of(1999), StringConversions.toYear("1999-12-31T23:59:59Z", c));

        Pattern p = StringConversions.toPattern("  \\d+  ", c);
        assertTrue(p.matcher("12345").matches());

        Currency cur = StringConversions.toCurrency("USD", c);
        assertEquals(Currency.getInstance("USD"), cur);
    }
}
