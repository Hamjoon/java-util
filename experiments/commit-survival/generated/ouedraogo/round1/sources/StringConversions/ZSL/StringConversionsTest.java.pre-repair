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
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

import static org.junit.Assert.*;

public class StringConversionsTest {

    /** Simple enum for enumToString testing */
    private enum SampleEnum { ONE, TWO }

    /** Helper to create a Converter with default options */
    private static Converter newConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        // The default options should provide a charset and a zone id.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("123", StringConversions.asString(123));
        assertEquals("test", StringConversions.asString("test"));
    }

    @Test
    public void testToByte() {
        Converter c = newConverter();

        assertEquals(Byte.valueOf((byte)0), StringConversions.toByte("", c));
        assertEquals(Byte.valueOf((byte)10), StringConversions.toByte("10", c));

        // value outside range but convertible via BigDecimal rounding
        assertEquals(Byte.valueOf((byte)127), StringConversions.toByte("127.9", c));
        // negative out of range
        assertEquals(Byte.valueOf((byte)-128), StringConversions.toByte("-128.1", c));

        // value too large should throw
        try {
            StringConversions.toByte("200", c);
            fail("Expected IllegalArgumentException for overflow");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToShort() {
        Converter c = newConverter();

        assertEquals(Short.valueOf((short)0), StringConversions.toShort("", c));
        assertEquals(Short.valueOf((short)12345), StringConversions.toShort("12345", c));

        // out of range but convertible via BigDecimal
        assertEquals(Short.valueOf(Short.MAX_VALUE), StringConversions.toShort("" + Short.MAX_VALUE + ".99", c));
        assertEquals(Short.valueOf(Short.MIN_VALUE), StringConversions.toShort("" + Short.MIN_VALUE + ".01", c));

        try {
            StringConversions.toShort("40000", c);
            fail("Expected IllegalArgumentException for overflow");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToInt() {
        Converter c = newConverter();

        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", c));

        // overflow handling via BigDecimal
        assertEquals(Integer.valueOf(Integer.MAX_VALUE), StringConversions.toInt("" + Integer.MAX_VALUE + ".5", c));
        assertEquals(Integer.valueOf(Integer.MIN_VALUE), StringConversions.toInt("" + Integer.MIN_VALUE + ".5", c));

        try {
            StringConversions.toInt("3000000000", c);
            fail("Expected IllegalArgumentException for overflow");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToLong() {
        Converter c = newConverter();

        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", c));

        // overflow handling via BigDecimal
        assertEquals(Long.valueOf(Long.MAX_VALUE), StringConversions.toLong("" + Long.MAX_VALUE + ".9", c));
        assertEquals(Long.valueOf(Long.MIN_VALUE), StringConversions.toLong("" + Long.MIN_VALUE + ".1", c));

        try {
            // value beyond Long.MAX_VALUE
            StringConversions.toLong("9223372036854775808", c);
            fail("Expected IllegalArgumentException for overflow");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToFloatAndDouble() {
        Converter c = newConverter();

        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", c));

        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));
        assertEquals(Double.valueOf(2.71828), StringConversions.toDouble("2.71828", c));

        try {
            StringConversions.toFloat("not-a-number", c);
            fail("Expected IllegalArgumentException for bad float");
        } catch (IllegalArgumentException ignored) {}

        try {
            StringConversions.toDouble("NaNx", c);
            fail("Expected IllegalArgumentException for bad double");
        } catch (IllegalArgumentException ignored) {}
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
        assertTrue(StringConversions.toBoolean("t", c));
        assertTrue(StringConversions.toBoolean("1", c));
        assertTrue(StringConversions.toBoolean("y", c));
        assertTrue(StringConversions.toBoolean("\"true\"", c));
        assertTrue(StringConversions.toBoolean("TRUE", c));
        assertFalse(StringConversions.toBoolean("no", c));
    }

    @Test
    public void testToCharacter() {
        Converter c = newConverter();

        assertEquals('\0', StringConversions.toCharacter("", c));
        assertEquals('A', StringConversions.toCharacter("A", c));
        assertEquals('Z', StringConversions.toCharacter("90", c)); // 90 -> 'Z'

        // Unicode escape
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", c));

        try {
            StringConversions.toCharacter("abc", c);
            fail("Expected IllegalArgumentException for invalid char");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        Converter c = newConverter();

        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", c));

        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
        assertEquals(new BigDecimal("3.14159"), StringConversions.toBigDecimal("3.14159", c));

        try {
            StringConversions.toBigInteger("not-a-number", c);
            fail("Expected IllegalArgumentException for bad BigInteger");
        } catch (IllegalArgumentException ignored) {}

        try {
            StringConversions.toBigDecimal("abc", c);
            fail("Expected IllegalArgumentException for bad BigDecimal");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToURLAndURI() throws Exception {
        Converter c = newConverter();

        assertNull(StringConversions.toURL("", c));
        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals("http://example.com", url.toString());

        assertNull(StringConversions.toURI("", c));
        URI uri = StringConversions.toURI("http://example.com/path", c);
        assertEquals("http://example.com/path", uri.toString());

        try {
            StringConversions.toURL("ht!tp://bad", c);
            fail("Expected IllegalArgumentException for malformed URL");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testEnumToString() {
        Converter c = newConverter();
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, c));
        assertEquals("TWO", StringConversions.enumToString(SampleEnum.TWO, c));
    }

    @Test
    public void testToUUID() {
        Converter c = newConverter();

        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), c));

        try {
            StringConversions.toUUID("not-a-uuid", c);
            fail("Expected IllegalArgumentException for bad UUID");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToDuration() {
        Converter c = newConverter();

        Duration d = StringConversions.toDuration("PT20.345S", c);
        assertEquals(Duration.ofMillis(20345), d);

        try {
            StringConversions.toDuration("not-a-duration", c);
            fail("Expected IllegalArgumentException for bad Duration");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToClass() {
        Converter c = newConverter();

        Class<?> clazz = StringConversions.toClass("java.lang.String", c);
        assertEquals(String.class, clazz);

        try {
            StringConversions.toClass("non.existent.ClassName", c);
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToMonthDay() {
        Converter c = newConverter();

        // ISO format
        MonthDay md1 = StringConversions.toMonthDay("--12-25", c);
        assertEquals(MonthDay.of(12, 25), md1);

        // Custom MM.DD format
        MonthDay md2 = StringConversions.toMonthDay("3.14", c);
        assertEquals(MonthDay.of(3, 14), md2);

        // Date string parsed via DateUtilities
        MonthDay md3 = StringConversions.toMonthDay("2021-07-04T10:15:30Z", c);
        assertEquals(MonthDay.of(7, 4), md3);
    }

    @Test
    public void testToYearMonth() {
        Converter c = newConverter();

        YearMonth ym1 = StringConversions.toYearMonth("2022-09", c);
        assertEquals(YearMonth.of(2022, 9), ym1);

        // fallback to date parsing
        YearMonth ym2 = StringConversions.toYearMonth("2020-12-31T23:59:59Z", c);
        assertEquals(YearMonth.of(2020, 12), ym2);
    }

    @Test
    public void testToPeriod() {
        Converter c = newConverter();

        Period p = StringConversions.toPeriod("P2Y3M5D", c);
        assertEquals(Period.of(2, 3, 5), p);

        try {
            StringConversions.toPeriod("not-a-period", c);
            fail("Expected IllegalArgumentException for bad Period");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testDateAndTimeConversions() {
        Converter c = newConverter();

        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 15, 12, 30, 45, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        // toZonedDateTime
        ZonedDateTime parsedZdt = StringConversions.toZonedDateTime(iso, c);
        assertEquals(zdt.withZoneSameInstant(parsedZdt.getZone()), parsedZdt);

        // toDate
        Date date = StringConversions.toDate(iso, c);
        assertEquals(Date.from(zdt.toInstant()), date);

        // toSqlDate
        java.sql.Date sqlDate = StringConversions.toSqlDate(iso, c);
        assertEquals(new java.sql.Date(zdt.toInstant().toEpochMilli()), sqlDate);

        // toTimestamp
        Timestamp ts = StringConversions.toTimestamp(iso, c);
        assertEquals(new Timestamp(zdt.toInstant().toEpochMilli()), ts);

        // toInstant
        Instant instant = StringConversions.toInstant(iso, c);
        assertEquals(zdt.toInstant(), instant);

        // toLocalDate / LocalDateTime / LocalTime
        LocalDate ld = StringConversions.toLocalDate(iso, c);
        assertEquals(LocalDate.of(2021, 5, 15), ld);

        LocalDateTime ldt = StringConversions.toLocalDateTime(iso, c);
        assertEquals(LocalDateTime.of(2021, 5, 15, 12, 30, 45), ldt);

        LocalTime lt = StringConversions.toLocalTime("10:20:30", c);
        assertEquals(LocalTime.of(10, 20, 30), lt);

        // fallback local time via datetime string
        LocalTime lt2 = StringConversions.toLocalTime(iso, c);
        assertEquals(LocalTime.of(12, 30, 45), lt2);
    }

    @Test
    public void testToLocale() {
        Converter c = newConverter();

        Locale loc = StringConversions.toLocale("en-US", c);
        assertEquals(Locale.forLanguageTag("en-US"), loc);

        assertNull(StringConversions.toLocale("", c));
    }

    @Test
    public void testToTimeZoneAndCalendar() {
        Converter c = newConverter();

        TimeZone tz = StringConversions.toTimeZone("America/New_York", c);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);

        assertNull(StringConversions.toTimeZone("", c));

        // Calendar conversion
        String iso = "2022-01-01T00:00:00Z";
        Calendar cal = StringConversions.toCalendar(iso, c);
        assertNotNull(cal);
        assertEquals(2022, cal.get(Calendar.YEAR));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void testToZoneIdAndOffset() {
        Converter c = newConverter();

        ZoneId zid = StringConversions.toZoneId("Europe/Paris", c);
        assertEquals(ZoneId.of("Europe/Paris"), zid);

        // fallback to TimeZone when ZoneId.of fails (e.g., "GMT+2")
        ZoneId zid2 = StringConversions.toZoneId("GMT+2", c);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid2);

        try {
            StringConversions.toZoneId("Invalid/Zone", c);
            fail("Expected IllegalArgumentException for unknown zone");
        } catch (IllegalArgumentException ignored) {}

        ZoneOffset zo = StringConversions.toZoneOffset("-05:00", c);
        assertEquals(ZoneOffset.of("-05:00"), zo);

        try {
            StringConversions.toZoneOffset("bad-offset", c);
            fail("Expected IllegalArgumentException for bad offset");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testOffsetDateTimeAndTime() {
        Converter c = newConverter();

        String isoOffset = "2021-08-19T13:45:30+02:00";
        OffsetDateTime odt = StringConversions.toOffsetDateTime(isoOffset, c);
        assertEquals(OffsetDateTime.parse(isoOffset), odt);

        OffsetTime ot = StringConversions.toOffsetTime("13:45:30+02:00", c);
        assertEquals(OffsetTime.parse("13:45:30+02:00"), ot);

        // fallback via OffsetDateTime parsing
        OffsetTime ot2 = StringConversions.toOffsetTime(isoOffset, c);
        assertEquals(odt.toOffsetTime(), ot2);
    }

    @Test
    public void testCharArrayAndBuffers() {
        Converter c = newConverter();

        char[] chars = StringConversions.toCharArray("hello", c);
        assertArrayEquals(new char[]{'h','e','l','l','o'}, chars);

        Character[] charObjs = StringConversions.toCharacterArray("ab", c);
        assertArrayEquals(new Character[]{'a','b'}, charObjs);

        CharBuffer cb = StringConversions.toCharBuffer("buffer", c);
        assertEquals("buffer", cb.toString());

        byte[] bytes = StringConversions.toByteArray("abc", c);
        assertArrayEquals("abc".getBytes(StandardCharsets.UTF_8), bytes);

        ByteBuffer bb = StringConversions.toByteBuffer("xyz", c);
        assertArrayEquals("xyz".getBytes(StandardCharsets.UTF_8), bb.array());
    }

    @Test
    public void testStringBuilders() {
        Converter c = newConverter();

        assertNull(StringConversions.toString(null, c));
        assertEquals("test", StringConversions.toString("test", c));

        StringBuffer sb = StringConversions.toStringBuffer("buf", c);
        assertEquals("buf", sb.toString());

        StringBuilder sbd = StringConversions.toStringBuilder("bld", c);
        assertEquals("bld", sbd.toString());
    }

    @Test
    public void testToYear() {
        Converter c = newConverter();

        // direct parse
        Year y1 = StringConversions.toYear("2023", c);
        assertEquals(Year.of(2023), y1);

        // parse from datetime string
        Year y2 = StringConversions.toYear("2021-12-31T23:59:59Z", c);
        assertEquals(Year.of(2021), y2);
    }
}
