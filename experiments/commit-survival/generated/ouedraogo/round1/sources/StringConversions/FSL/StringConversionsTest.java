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
import java.util.*;

import static org.junit.Assert.*;

public class StringConversionsTest {

    // a reusable Converter with default options (charset = UTF‑8, zone = UTC, etc.)
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /*-------------------------------------------------
     *  asString
     *-------------------------------------------------*/
    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("hello", StringConversions.asString("hello"));
        assertEquals("123", StringConversions.asString(123));
    }

    /*-------------------------------------------------
     *  toByte
     *-------------------------------------------------*/
    @Test
    public void testToByteValid() {
        assertEquals((byte)0, (byte)StringConversions.toByte("", CONVERTER));
        assertEquals((byte)127, (byte)StringConversions.toByte("127", CONVERTER));
        // decimal string – the method floors the value
        assertEquals((byte)12, (byte)StringConversions.toByte("12.9", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteOutOfRange() {
        StringConversions.toByte("128", CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteNotANumber() {
        StringConversions.toByte("abc", CONVERTER);
    }

    /*-------------------------------------------------
     *  toShort
     *-------------------------------------------------*/
    @Test
    public void testToShortValid() {
        assertEquals((short)0, (short)StringConversions.toShort("", CONVERTER));
        assertEquals((short)32000, (short)StringConversions.toShort("32000", CONVERTER));
        assertEquals((short)12, (short)StringConversions.toShort("12.9", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToShortOutOfRange() {
        StringConversions.toShort("40000", CONVERTER);
    }

    /*-------------------------------------------------
     *  toInt
     *-------------------------------------------------*/
    @Test
    public void testToIntValid() {
        assertEquals(0, (int)StringConversions.toInt("", CONVERTER));
        assertEquals(123456, (int)StringConversions.toInt("123456", CONVERTER));
        assertEquals(12, (int)StringConversions.toInt("12.9", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToIntOutOfRange() {
        StringConversions.toInt("2147483648", CONVERTER);
    }

    /*-------------------------------------------------
     *  toLong
     *-------------------------------------------------*/
    @Test
    public void testToLongValid() {
        assertEquals(0L, (long)StringConversions.toLong("", CONVERTER));
        assertEquals(1234567890123L, (long)StringConversions.toLong("1234567890123", CONVERTER));
        assertEquals(12L, (long)StringConversions.toLong("12.9", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLongOutOfRange() {
        StringConversions.toLong("9223372036854775808", CONVERTER);
    }

    /*-------------------------------------------------
     *  toFloat
     *-------------------------------------------------*/
    @Test
    public void testToFloatValid() {
        assertEquals(0f, StringConversions.toFloat("", CONVERTER), 0f);
        assertEquals(1.23f, StringConversions.toFloat("1.23", CONVERTER), 0.00001f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToFloatInvalid() {
        StringConversions.toFloat("not-a-float", CONVERTER);
    }

    /*-------------------------------------------------
     *  toDouble
     *-------------------------------------------------*/
    @Test
    public void testToDoubleValid() {
        assertEquals(0.0, StringConversions.toDouble("", CONVERTER), 0.0);
        assertEquals(123.456, StringConversions.toDouble("123.456", CONVERTER), 0.000001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDoubleInvalid() {
        StringConversions.toDouble("NaN!", CONVERTER);
    }

    /*-------------------------------------------------
     *  Boolean / AtomicBoolean
     *-------------------------------------------------*/
    @Test
    public void testToBooleanVariousTrueValues() {
        assertTrue(StringConversions.toBoolean("true", CONVERTER));
        assertTrue(StringConversions.toBoolean("TRUE", CONVERTER));
        assertTrue(StringConversions.toBoolean("t", CONVERTER));
        assertTrue(StringConversions.toBoolean("1", CONVERTER));
        assertTrue(StringConversions.toBoolean("y", CONVERTER));
        assertTrue(StringConversions.toBoolean("\"true\"", CONVERTER));
    }

    @Test
    public void testToBooleanFalseAndOther() {
        assertFalse(StringConversions.toBoolean("false", CONVERTER));
        assertFalse(StringConversions.toBoolean("no", CONVERTER));
        assertFalse(StringConversions.toBoolean("", CONVERTER));
    }

    @Test
    public void testToAtomicBoolean() {
        assertTrue(StringConversions.toAtomicBoolean("true", CONVERTER).get());
        assertFalse(StringConversions.toAtomicBoolean("false", CONVERTER).get());
    }

    /*-------------------------------------------------
     *  toCharacter
     *-------------------------------------------------*/
    @Test
    public void testToCharacterSimple() {
        assertEquals('\0', StringConversions.toCharacter("", CONVERTER));
        assertEquals('A', StringConversions.toCharacter("A", CONVERTER));
        assertEquals('A', StringConversions.toCharacter("65", CONVERTER));
        assertEquals('A', StringConversions.toCharacter("\\u0041", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterInvalidNumber() {
        StringConversions.toCharacter("9999999999", CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterBadUnicodeEscape() {
        StringConversions.toCharacter("\\u41", CONVERTER);
    }

    /*-------------------------------------------------
     *  toBigInteger / toBigDecimal
     *-------------------------------------------------*/
    @Test
    public void testToBigInteger() {
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", CONVERTER));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigIntegerInvalid() {
        StringConversions.toBigInteger("xyz", CONVERTER);
    }

    @Test
    public void testToBigDecimal() {
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", CONVERTER));
        assertEquals(new BigDecimal("12345.6789"), StringConversions.toBigDecimal("12345.6789", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigDecimalInvalid() {
        StringConversions.toBigDecimal("abc", CONVERTER);
    }

    /*-------------------------------------------------
     *  URL / URI
     *-------------------------------------------------*/
    @Test
    public void testToURLValid() throws Exception {
        URL url = StringConversions.toURL("http://example.com", CONVERTER);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURLInvalid() {
        StringConversions.toURL("not a url", CONVERTER);
    }

    @Test
    public void testToURLEmpty() {
        assertNull(StringConversions.toURL("", CONVERTER));
    }

    @Test
    public void testToURIValid() {
        URI uri = StringConversions.toURI("http://example.com/path", CONVERTER);
        assertEquals("/path", uri.getPath());
    }

    @Test
    public void testToURIEmpty() {
        assertNull(StringConversions.toURI("", CONVERTER));
    }

    /*-------------------------------------------------
     *  enumToString
     *-------------------------------------------------*/
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, CONVERTER));
        assertEquals("TWO", StringConversions.enumToString(SampleEnum.TWO, CONVERTER));
    }

    /*-------------------------------------------------
     *  UUID
     *-------------------------------------------------*/
    @Test
    public void testToUUIDValid() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUIDInvalid() {
        StringConversions.toUUID("not-a-uuid", CONVERTER);
    }

    /*-------------------------------------------------
     *  Duration
     *-------------------------------------------------*/
    @Test
    public void testToDurationValid() {
        Duration d = StringConversions.toDuration("PT15M", CONVERTER);
        assertEquals(Duration.ofMinutes(15), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDurationInvalid() {
        StringConversions.toDuration("15 minutes", CONVERTER);
    }

    /*-------------------------------------------------
     *  Class
     *-------------------------------------------------*/
    @Test
    public void testToClassValid() {
        Class<?> clazz = StringConversions.toClass("java.lang.String", CONVERTER);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClassInvalid() {
        StringConversions.toClass("non.existent.ClassName", CONVERTER);
    }

    /*-------------------------------------------------
     *  MonthDay
     *-------------------------------------------------*/
    @Test
    public void testToMonthDayIso() {
        MonthDay md = StringConversions.toMonthDay("--12-31", CONVERTER);
        assertEquals(MonthDay.of(12, 31), md);
    }

    @Test
    public void testToMonthDayPattern() {
        MonthDay md = StringConversions.toMonthDay("3.5", CONVERTER);
        assertEquals(MonthDay.of(3, 5), md);
    }

    @Test
    public void testToMonthDayFromDateTime() {
        // Using a full date‑time string; DateUtilities will parse to ZonedDateTime
        MonthDay md = StringConversions.toMonthDay("2021-07-04T10:15:30Z", CONVERTER);
        assertEquals(MonthDay.of(7, 4), md);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToMonthDayInvalid() {
        StringConversions.toMonthDay("invalid", CONVERTER);
    }

    /*-------------------------------------------------
     *  YearMonth
     *-------------------------------------------------*/
    @Test
    public void testToYearMonthIso() {
        YearMonth ym = StringConversions.toYearMonth("2020-09", CONVERTER);
        assertEquals(YearMonth.of(2020, 9), ym);
    }

    @Test
    public void testToYearMonthFromZonedDateTime() {
        YearMonth ym = StringConversions.toYearMonth("2022-03-15T00:00:00Z", CONVERTER);
        assertEquals(YearMonth.of(2022, 3), ym);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearMonthInvalid() {
        StringConversions.toYearMonth("not-a-year-month", CONVERTER);
    }

    /*-------------------------------------------------
     *  Period
     *-------------------------------------------------*/
    @Test
    public void testToPeriodValid() {
        Period p = StringConversions.toPeriod("P2Y3M5D", CONVERTER);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPeriodInvalid() {
        StringConversions.toPeriod("2 years", CONVERTER);
    }

    /*-------------------------------------------------
     *  Date / SqlDate / Timestamp
     *-------------------------------------------------*/
    @Test
    public void testToDate() {
        Date d = StringConversions.toDate("2020-01-02T03:04:05Z", CONVERTER);
        assertNotNull(d);
        Instant i = d.toInstant();
        assertEquals(Instant.parse("2020-01-02T03:04:05Z"), i);
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sd = StringConversions.toSqlDate("2020-01-02T00:00:00Z", CONVERTER);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2020, 1, 2)), sd);
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = StringConversions.toTimestamp("2020-01-02T03:04:05Z", CONVERTER);
        assertEquals(Instant.parse("2020-01-02T03:04:05Z").toEpochMilli(), ts.getTime());
    }

    /*-------------------------------------------------
     *  TimeZone / Calendar
     *-------------------------------------------------*/
    @Test
    public void testToTimeZone() {
        TimeZone tz = StringConversions.toTimeZone("UTC", CONVERTER);
        assertEquals("UTC", tz.getID());
        assertNull(StringConversions.toTimeZone("", CONVERTER));
    }

    @Test
    public void testToCalendar() {
        Calendar cal = StringConversions.toCalendar("2021-12-31T23:59:59Z", CONVERTER);
        assertNotNull(cal);
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
    }

    /*-------------------------------------------------
     *  LocalDate / LocalDateTime / LocalTime
     *-------------------------------------------------*/
    @Test
    public void testToLocalDate() {
        LocalDate ld = StringConversions.toLocalDate("2022-08-15T00:00:00Z", CONVERTER);
        assertEquals(LocalDate.of(2022, 8, 15), ld);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = StringConversions.toLocalDateTime("2022-08-15T12:34:56Z", CONVERTER);
        assertEquals(LocalDateTime.of(2022, 8, 15, 12, 34, 56), ldt);
    }

    @Test
    public void testToLocalTimeDirect() {
        LocalTime lt = StringConversions.toLocalTime("12:34:56", CONVERTER);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    @Test
    public void testToLocalTimeFromZonedString() {
        LocalTime lt = StringConversions.toLocalTime("2022-01-01T07:30:00Z", CONVERTER);
        assertEquals(LocalTime.of(7, 30, 0), lt);
    }

    /*-------------------------------------------------
     *  Locale
     *-------------------------------------------------*/
    @Test
    public void testToLocale() {
        Locale loc = StringConversions.toLocale("en-US", CONVERTER);
        assertEquals(Locale.forLanguageTag("en-US"), loc);
        assertNull(StringConversions.toLocale("", CONVERTER));
    }

    /*-------------------------------------------------
     *  ZonedDateTime / ZoneId / ZoneOffset / OffsetDateTime / OffsetTime
     *-------------------------------------------------*/
    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = StringConversions.toZonedDateTime("2020-01-01T00:00:00Z", CONVERTER);
        assertEquals(ZonedDateTime.parse("2020-01-01T00:00:00Z"), zdt);
    }

    @Test
    public void testToZoneIdValid() {
        ZoneId zid = StringConversions.toZoneId("UTC", CONVERTER);
        assertEquals(ZoneId.of("UTC"), zid);
    }

    @Test
    public void testToZoneIdFallbackToTimeZone() {
        // "GMT" is handled specially; use a different ID that TimeZone can resolve but ZoneId cannot
        ZoneId zid = StringConversions.toZoneId("America/New_York", CONVERTER);
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneIdInvalid() {
        StringConversions.toZoneId("nonexistent/zone", CONVERTER);
    }

    @Test
    public void testToZoneOffsetValid() {
        ZoneOffset zo = StringConversions.toZoneOffset("+02:00", CONVERTER);
        assertEquals(ZoneOffset.ofHours(2), zo);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffsetInvalid() {
        StringConversions.toZoneOffset("invalid", CONVERTER);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2020-01-01T10:15:30+01:00", CONVERTER);
        assertEquals(OffsetDateTime.parse("2020-01-01T10:15:30+01:00"), odt);
    }

    @Test
    public void testToOffsetTimeDirect() {
        OffsetTime ot = StringConversions.toOffsetTime("13:45:30+02:00", CONVERTER);
        assertEquals(OffsetTime.parse("13:45:30+02:00"), ot);
    }

    @Test
    public void testToOffsetTimeFallbackViaDateTime() {
        // Provide a full date‑time; the method should extract the offset time part
        OffsetTime ot = StringConversions.toOffsetTime("2021-05-04T09:20:00+03:00", CONVERTER);
        assertEquals(OffsetTime.of(9, 20, 0, 0, ZoneOffset.ofHours(3)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeInvalid() {
        StringConversions.toOffsetTime("not-a-time", CONVERTER);
    }

    /*-------------------------------------------------
     *  Instant
     *-------------------------------------------------*/
    @Test
    public void testToInstant() {
        Instant i = StringConversions.toInstant("2020-02-02T12:00:00Z", CONVERTER);
        assertEquals(Instant.parse("2020-02-02T12:00:00Z"), i);
    }

    /*-------------------------------------------------
     *  Char / CharArray / CharBuffer / ByteArray / ByteBuffer
     *-------------------------------------------------*/
    @Test
    public void testToCharArray() {
        char[] empty = StringConversions.toCharArray("", CONVERTER);
        assertArrayEquals(new char[0], empty);

        char[] chars = StringConversions.toCharArray("abc", CONVERTER);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars);
    }

    @Test
    public void testToCharacterArray() {
        Character[] expected = new Character[]{'x', 'y', 'z'};
        assertArrayEquals(expected, StringConversions.toCharacterArray("xyz", CONVERTER));
    }

    @Test
    public void testToCharBuffer() {
        CharBuffer buffer = StringConversions.toCharBuffer("buffer", CONVERTER);
        assertEquals("buffer", buffer.toString());
    }

    @Test
    public void testToByteArrayAndByteBuffer() throws Exception {
        String sample = "hello";
        byte[] bytes = StringConversions.toByteArray(sample, CONVERTER);
        assertArrayEquals(sample.getBytes(StandardCharsets.UTF_8), bytes);

        ByteBuffer bb = StringConversions.toByteBuffer(sample, CONVERTER);
        assertArrayEquals(bytes, bb.array());
    }

    @Test
    public void testToByteArrayEmpty() {
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", CONVERTER));
        assertArrayEquals(new byte[0], StringConversions.toByteArray(null, CONVERTER));
    }

    /*-------------------------------------------------
     *  toString, toStringBuffer, toStringBuilder
     *-------------------------------------------------*/
    @Test
    public void testToStringVariants() {
        assertNull(StringConversions.toString(null, CONVERTER));
        assertEquals("abc", StringConversions.toString("abc", CONVERTER));

        assertNull(StringConversions.toStringBuffer(null, CONVERTER));
        assertEquals(new StringBuffer("xyz"), StringConversions.toStringBuffer("xyz", CONVERTER));

        assertNull(StringConversions.toStringBuilder(null, CONVERTER));
        assertEquals(new StringBuilder("builder"), StringConversions.toStringBuilder("builder", CONVERTER));
    }

    /*-------------------------------------------------
     *  Atomic types
     *-------------------------------------------------*/
    @Test
    public void testAtomicTypes() {
        assertEquals(0, StringConversions.toAtomicInteger("", CONVERTER).get());
        assertEquals(123, StringConversions.toAtomicInteger("123", CONVERTER).get());

        assertEquals(0L, StringConversions.toAtomicLong("", CONVERTER).get());
        assertEquals(456L, StringConversions.toAtomicLong("456", CONVERTER).get());
    }

    /*-------------------------------------------------
     *  toYear
     *-------------------------------------------------*/
    @Test
    public void testToYearFromString() {
        assertEquals(Year.of(2021), StringConversions.toYear("2021", CONVERTER));
    }

    @Test
    public void testToYearFromDateTime() {
        assertEquals(Year.of(1999), StringConversions.toYear("1999-12-31T23:59:59Z", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearInvalid() {
        StringConversions.toYear("not-a-year", CONVERTER);
    }
}
