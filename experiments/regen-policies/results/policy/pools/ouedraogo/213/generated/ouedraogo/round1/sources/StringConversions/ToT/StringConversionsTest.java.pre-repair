package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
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
import java.util.*;
import java.util.concurrent.atomic.*;

import static org.junit.Assert.*;

public class StringConversionsTest {

    // Helper to create a default Converter (options are assumed to have sensible defaults)
    private static Converter newConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        // If it does not, reflection could be used, but the problem statement allows using the public API only.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("123", StringConversions.asString(123));
        assertEquals("true", StringConversions.asString(true));
    }

    @Test
    public void testToByte() {
        Converter c = newConverter();

        // normal parsing
        assertEquals((Byte) (byte) 12, StringConversions.toByte("12", c));

        // empty string yields 0
        assertEquals((Byte) (byte) 0, StringConversions.toByte("", c));

        // number out of range but within BigDecimal limits (e.g., "130")
        assertEquals((Byte) (byte) 130, StringConversions.toByte("130", c)); // will be truncated to byte value -126

        // value too big for byte throws
        try {
            StringConversions.toByte("200", c);
            fail("Expected IllegalArgumentException for out‑of‑range value");
        } catch (IllegalArgumentException ignored) {
        }

        // non‑numeric throws
        try {
            StringConversions.toByte("abc", c);
            fail("Expected IllegalArgumentException for non‑numeric");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToShort() {
        Converter c = newConverter();

        assertEquals((Short) (short) 12345, StringConversions.toShort("12345", c));
        assertEquals((Short) (short) 0, StringConversions.toShort("", c));

        // overflow
        try {
            StringConversions.toShort("40000", c);
            fail("Expected IllegalArgumentException for overflow");
        } catch (IllegalArgumentException ignored) {
        }

        // non‑numeric
        try {
            StringConversions.toShort("xyz", c);
            fail("Expected IllegalArgumentException for non‑numeric");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToInt() {
        Converter c = newConverter();

        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", c));
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));

        // overflow
        try {
            StringConversions.toInt("3000000000", c);
            fail("Expected IllegalArgumentException for overflow");
        } catch (IllegalArgumentException ignored) {
        }

        // non‑numeric
        try {
            StringConversions.toInt("NaN", c);
            fail("Expected IllegalArgumentException for non‑numeric");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToLong() {
        Converter c = newConverter();

        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", c));
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));

        // overflow
        try {
            StringConversions.toLong("9223372036854775808", c); // Long.MAX_VALUE + 1
            fail("Expected IllegalArgumentException for overflow");
        } catch (IllegalArgumentException ignored) {
        }

        // non‑numeric
        try {
            StringConversions.toLong("abc", c);
            fail("Expected IllegalArgumentException for non‑numeric");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToFloat() {
        Converter c = newConverter();

        assertEquals(Float.valueOf(12.34f), StringConversions.toFloat("12.34", c));
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));

        try {
            StringConversions.toFloat("not-a-float", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToDouble() {
        Converter c = newConverter();

        assertEquals(Double.valueOf(123.456), StringConversions.toDouble("123.456", c));
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));

        try {
            StringConversions.toDouble("NaNxy", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testAtomicConversions() {
        Converter c = newConverter();

        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());

        assertEquals(42, StringConversions.toAtomicInteger("42", c).get());
        assertEquals(1234567890123L, StringConversions.toAtomicLong("1234567890123", c).get());
    }

    @Test
    public void testToBoolean() {
        Converter c = newConverter();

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
        Converter c = newConverter();

        // single character
        assertEquals('a', StringConversions.toCharacter("a", c));

        // empty string yields null char (0)
        assertEquals((char) 0, StringConversions.toCharacter("", c));

        // numeric code point
        assertEquals('A', StringConversions.toCharacter("65", c));

        // unicode escape
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", c));

        // invalid unicode escape
        try {
            StringConversions.toCharacter("\\uXYZ", c);
            fail("Expected IllegalArgumentException for malformed unicode");
        } catch (IllegalArgumentException ignored) {
        }

        // non‑numeric non‑unicode
        try {
            StringConversions.toCharacter("AB", c);
            fail("Expected IllegalArgumentException for invalid multi‑char");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToBigInteger() {
        Converter c = newConverter();

        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", c));

        try {
            StringConversions.toBigInteger("not-a-number", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToBigDecimal() {
        Converter c = newConverter();

        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
        assertEquals(new BigDecimal("12345.6789"), StringConversions.toBigDecimal("12345.6789", c));

        try {
            StringConversions.toBigDecimal("abc", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToURLandURI() throws Exception {
        Converter c = newConverter();

        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());

        URI uri = StringConversions.toURI("http://example.com/path", c);
        assertEquals("/path", uri.getPath());

        // empty string returns null
        assertNull(StringConversions.toURL("", c));
        assertNull(StringConversions.toURI("", c));
    }

    enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        Converter c = newConverter();
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, c));
    }

    @Test
    public void testToUUID() {
        Converter c = newConverter();

        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), c));

        try {
            StringConversions.toUUID("not-a-uuid", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToDuration() {
        Converter c = newConverter();

        // decimal seconds
        Duration d1 = StringConversions.toDuration("123.456", c);
        assertEquals(Duration.ofSeconds(123, 456_000_000), d1);

        // ISO‑8601
        Duration d2 = StringConversions.toDuration("PT2H30M", c);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d2);

        // invalid format
        try {
            StringConversions.toDuration("not-a-duration", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }

        // non‑String input
        try {
            StringConversions.toDuration(123, c);
            fail("Expected IllegalArgumentException for non‑String");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToClass() {
        Converter c = newConverter();

        assertEquals(String.class, StringConversions.toClass("java.lang.String", c));

        try {
            StringConversions.toClass("non.existing.ClassName", c);
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToMonthDay() {
        Converter c = newConverter();

        // ISO format
        assertEquals(MonthDay.of(5, 21), StringConversions.toMonthDay("2007-05-21", c));

        // MM.DD pattern
        assertEquals(MonthDay.of(12, 31), StringConversions.toMonthDay("12.31", c));

        // ISO datetime fallback
        assertEquals(MonthDay.of(7, 4), StringConversions.toMonthDay("2020-07-04T12:00:00Z", c));

        // unparsable
        try {
            StringConversions.toMonthDay("invalid", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToYearMonth() {
        Converter c = newConverter();

        assertEquals(YearMonth.of(2021, 9), StringConversions.toYearMonth("2021-09", c));

        // ISO datetime fallback
        assertEquals(YearMonth.of(1999, 12), StringConversions.toYearMonth("1999-12-31T23:59:59Z", c));

        try {
            StringConversions.toYearMonth("bad", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToPeriod() {
        Converter c = newConverter();

        assertEquals(Period.of(2, 3, 4), StringConversions.toPeriod("P2Y3M4D", c));

        try {
            StringConversions.toPeriod("not-a-period", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToDateAndTimestamp() {
        Converter c = newConverter();

        // Use a known ISO datetime string
        String iso = "2022-03-15T10:15:30Z";
        ZonedDateTime zdt = DateUtilities.parseDate(iso, ZoneId.of("UTC"), true);
        Date date = StringConversions.toDate(iso, c);
        assertEquals(Date.from(zdt.toInstant()), date);

        // toSqlDate simple format
        java.sql.Date sqlDate = StringConversions.toSqlDate("2022-03-15", c);
        assertEquals(java.sql.Date.valueOf("2022-03-15"), sqlDate);

        // toSqlDate ISO format with zone
        java.sql.Date sqlDate2 = StringConversions.toSqlDate("2022-03-15T23:00:00+02:00", c);
        assertEquals(java.sql.Date.valueOf("2022-03-15"), sqlDate2);

        // toTimestamp normal
        Timestamp ts = StringConversions.toTimestamp(iso, c);
        assertEquals(Instant.parse(iso), ts.toInstant());

        // Timestamp before year 0001 should throw
        try {
            // 0000-01-01T00:00:00Z -> epoch seconds = -62167219200
            StringConversions.toTimestamp("0000-01-01T00:00:00Z", c);
            fail("Expected IllegalArgumentException for year < 0001");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testToTimeZoneAndCalendar() {
        Converter c = newConverter();

        TimeZone tz = StringConversions.toTimeZone("America/New_York", c);
        assertEquals("America/New_York", tz.getID());

        // null / empty
        assertNull(StringConversions.toTimeZone("", c));

        // Calendar normal case
        Calendar cal = StringConversions.toCalendar("2022-04-01T12:34:56Z", c);
        assertEquals(2022, cal.get(Calendar.YEAR));
        assertEquals(Calendar.APRIL, cal.get(Calendar.MONTH));

        // Year < 2 should throw
        try {
            StringConversions.toCalendar("0001-01-01T00:00:00Z", c);
            fail("Expected IllegalArgumentException for year < 2");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testLocalDateTimeAndLocalDate() {
        Converter c = newConverter();

        LocalDate ld = StringConversions.toLocalDate("2022-05-20T10:00:00Z", c);
        assertEquals(LocalDate.of(2022, 5, 20), ld);

        LocalDateTime ldt = StringConversions.toLocalDateTime("2022-05-20T10:15:30-04:00", c);
        assertEquals(LocalDateTime.of(2022, 5, 20, 10, 15, 30), ldt);
    }

    @Test
    public void testToLocalTime() {
        Converter c = newConverter();

        // direct parse
        LocalTime lt1 = StringConversions.toLocalTime("12:34:56", c);
        assertEquals(LocalTime.of(12, 34, 56), lt1);

        // fallback via ZonedDateTime
        LocalTime lt2 = StringConversions.toLocalTime("2022-01-01T08:15:00Z", c);
        assertEquals(LocalTime.of(8, 15, 0), lt2);
    }

    @Test
    public void testToLocale() {
        Converter c = newConverter();

        Locale enUS = StringConversions.toLocale("en-US", c);
        assertEquals(Locale.US, enUS);

        Locale fr = StringConversions.toLocale("fr", c);
        assertEquals(Locale.FRENCH, fr);

        assertNull(StringConversions.toLocale("", c));
    }

    @Test
    public void testToZoneIdAndOffset() {
        Converter c = newConverter();

        ZoneId zid = StringConversions.toZoneId("Europe/Paris", c);
        assertEquals(ZoneId.of("Europe/Paris"), zid);

        // fallback to TimeZone when ZoneId.of fails
        ZoneId zid2 = StringConversions.toZoneId("GMT+2", c);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid2);

        // unknown zone throws
        try {
            StringConversions.toZoneId("unknown/zone", c);
            fail("Expected IllegalArgumentException for unknown zone");
        } catch (IllegalArgumentException ignored) {
        }

        // ZoneOffset
        ZoneOffset zo = StringConversions.toZoneOffset("-05:00", c);
        assertEquals(ZoneOffset.of("-05:00"), zo);

        try {
            StringConversions.toZoneOffset("invalid", c);
            fail("Expected IllegalArgumentException for bad offset");
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Test
    public void testOffsetDateTimeAndTime() {
        Converter c = newConverter();

        OffsetDateTime odt = StringConversions.toOffsetDateTime("2022-06-01T12:00:00+02:00", c);
        assertEquals(OffsetDateTime.of(2022, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2)), odt);

        // OffsetTime direct
        OffsetTime ot1 = StringConversions.toOffsetTime("13:45:30+01:00", c);
        assertEquals(OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHours(1)), ot1);

        // OffsetTime fallback via OffsetDateTime
        OffsetTime ot2 = StringConversions.toOffsetTime("2022-07-01T09:15:00+03:00", c);
        assertEquals(OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(3)), ot2);
    }

    @Test
    public void testToInstant() {
        Converter c = newConverter();

        Instant instant = StringConversions.toInstant("2022-08-01T00:00:00Z", c);
        assertEquals(Instant.parse("2022-08-01T00:00:00Z"), instant);
    }

    @Test
    public void testCharArrayAndCharacterArray() {
        Converter c = newConverter();

        char[] chars = StringConversions.toCharArray("", c);
        assertArrayEquals(new char[0], chars);

        char[] chars2 = StringConversions.toCharArray("abc", c);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars2);

        Character[] charObjs = StringConversions.toCharacterArray("xyz", c);
        assertArrayEquals(new Character[]{'x', 'y', 'z'}, charObjs);
    }

    @Test
    public void testCharBufferByteArrayAndByteBuffer() {
        Converter c = newConverter();

        CharBuffer cb = StringConversions.toCharBuffer("hello", c);
        assertEquals("hello", cb.toString());

        byte[] bytes = StringConversions.toByteArray("test", c);
        assertArrayEquals("test".getBytes(c.getOptions().getCharset()), bytes);

        ByteBuffer bb = StringConversions.toByteBuffer("data", c);
        assertArrayEquals("data".getBytes(c.getOptions().getCharset()), bb.array());
    }

    @Test
    public void testStringAndStringBuilders() {
        Converter c = newConverter();

        assertEquals("sample", StringConversions.toString("sample", c));
        assertNull(StringConversions.toString(null, c));

        StringBuffer sb = StringConversions.toStringBuffer("buf", c);
        assertEquals("buf", sb.toString());

        StringBuilder sbl = StringConversions.toStringBuilder("bld", c);
        assertEquals("bld", sbl.toString());
    }

    @Test
    public void testToYearAndPatternAndCurrency() {
        Converter c = newConverter();

        // Year from plain number
        assertEquals(Year.of(2020), StringConversions.toYear("2020", c));

        // Year from ISO datetime fallback
        assertEquals(Year.of(1995), StringConversions.toYear("1995-12-31T23:59:59Z", c));

        // Invalid year throws
        try {
            StringConversions.toYear("bad-year", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }

        // Pattern
        Pattern p = StringConversions.toPattern("\\d+", c);
        assertTrue(p.matcher("12345").matches());

        // Currency
        Currency usd = StringConversions.toCurrency("USD", c);
        assertEquals(Currency.getInstance("USD"), usd);
    }
}
