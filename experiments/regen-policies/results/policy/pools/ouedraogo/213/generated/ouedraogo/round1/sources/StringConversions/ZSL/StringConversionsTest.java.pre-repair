package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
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
import java.util.Calendar;
import java.util.Currency;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class StringConversionsTest {

    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /** Simple enum used for enumToString test */
    private enum SampleEnum { ONE, TWO }

    /* ---------- asString ---------- */
    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("test", StringConversions.asString("test"));
        assertEquals("123", StringConversions.asString(123));
    }

    /* ---------- Byte conversion ---------- */
    @Test
    public void testToByte() {
        assertEquals((byte) 0, (byte) StringConversions.toByte("", CONVERTER));
        assertEquals((byte) 5, (byte) StringConversions.toByte("5", CONVERTER));
        assertEquals((byte) -128, (byte) StringConversions.toByte("-128", CONVERTER));

        // value outside byte range should throw
        try {
            StringConversions.toByte("200", CONVERTER);
            fail("Expected IllegalArgumentException for out‑of‑range byte");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- Short conversion ---------- */
    @Test
    public void testToShort() {
        assertEquals((short) 0, (short) StringConversions.toShort("", CONVERTER));
        assertEquals((short) 12345, (short) StringConversions.toShort("12345", CONVERTER));

        // out‑of‑range short
        try {
            StringConversions.toShort("40000", CONVERTER);
            fail("Expected IllegalArgumentException for out‑of‑range short");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- Integer conversion ---------- */
    @Test
    public void testToInt() {
        assertEquals(0, (int) StringConversions.toInt("", CONVERTER));
        assertEquals(2147483647, (int) StringConversions.toInt("2147483647", CONVERTER));

        // out‑of‑range int
        try {
            StringConversions.toInt("3000000000", CONVERTER);
            fail("Expected IllegalArgumentException for out‑of‑range int");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- Long conversion ---------- */
    @Test
    public void testToLong() {
        assertEquals(0L, (long) StringConversions.toLong("", CONVERTER));
        assertEquals(9223372036854775807L, (long) StringConversions.toLong("9223372036854775807", CONVERTER));

        // out‑of‑range long
        try {
            StringConversions.toLong("9223372036854775808", CONVERTER);
            fail("Expected IllegalArgumentException for out‑of‑range long");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- Float conversion ---------- */
    @Test
    public void testToFloat() {
        assertEquals(0f, StringConversions.toFloat("", CONVERTER), 0f);
        assertEquals(3.14f, StringConversions.toFloat("3.14", CONVERTER), 0.00001f);

        try {
            StringConversions.toFloat("not-a-float", CONVERTER);
            fail("Expected IllegalArgumentException for invalid float");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- Double conversion ---------- */
    @Test
    public void testToDouble() {
        assertEquals(0.0, StringConversions.toDouble("", CONVERTER), 0.0);
        assertEquals(2.71828, StringConversions.toDouble("2.71828", CONVERTER), 0.000001);

        try {
            StringConversions.toDouble("NaN!", CONVERTER);
            fail("Expected IllegalArgumentException for invalid double");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- Atomic types ---------- */
    @Test
    public void testAtomicConversions() {
        AtomicBoolean ab = StringConversions.toAtomicBoolean("true", CONVERTER);
        assertTrue(ab.get());

        AtomicInteger ai = StringConversions.toAtomicInteger("42", CONVERTER);
        assertEquals(42, ai.get());

        AtomicLong al = StringConversions.toAtomicLong("123456789", CONVERTER);
        assertEquals(123456789L, al.get());
    }

    /* ---------- Boolean conversion ---------- */
    @Test
    public void testToBoolean() {
        assertTrue(StringConversions.toBoolean("true", CONVERTER));
        assertFalse(StringConversions.toBoolean("false", CONVERTER));
        assertTrue(StringConversions.toBoolean("TRUE", CONVERTER));
        assertTrue(StringConversions.toBoolean("t", CONVERTER));
        assertTrue(StringConversions.toBoolean("1", CONVERTER));
        assertTrue(StringConversions.toBoolean("y", CONVERTER));
        assertTrue(StringConversions.toBoolean("\"true\"", CONVERTER));
        assertFalse(StringConversions.toBoolean("no", CONVERTER));
    }

    /* ---------- Character conversion ---------- */
    @Test
    public void testToCharacter() {
        assertEquals('\0', StringConversions.toCharacter("", CONVERTER));
        assertEquals('Z', StringConversions.toCharacter("Z", CONVERTER));

        // numeric code point
        assertEquals('A', StringConversions.toCharacter("65", CONVERTER));

        // unicode escape
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", CONVERTER));

        // invalid unicode escape
        try {
            StringConversions.toCharacter("\\u123", CONVERTER);
            fail("Expected IllegalArgumentException for malformed unicode escape");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- BigInteger conversion ---------- */
    @Test
    public void testToBigInteger() {
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", CONVERTER));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", CONVERTER));

        try {
            StringConversions.toBigInteger("not-a-number", CONVERTER);
            fail("Expected IllegalArgumentException for invalid BigInteger");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- BigDecimal conversion ---------- */
    @Test
    public void testToBigDecimal() {
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", CONVERTER));
        assertEquals(new BigDecimal("3.14159"), StringConversions.toBigDecimal("3.14159", CONVERTER));

        try {
            StringConversions.toBigDecimal("abc", CONVERTER);
            fail("Expected IllegalArgumentException for invalid BigDecimal");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- URL & URI conversion ---------- */
    @Test
    public void testToURLandURI() throws Exception {
        assertNull(StringConversions.toURL("", CONVERTER));
        URL url = StringConversions.toURL("http://example.com", CONVERTER);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());

        URI uri = StringConversions.toURI("http://example.org/path", CONVERTER);
        assertEquals("/path", uri.getPath());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURLInvalid() {
        StringConversions.toURL("ht!tp://bad_url", CONVERTER);
    }

    /* ---------- Enum to String ---------- */
    @Test
    public void testEnumToString() {
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, CONVERTER));
    }

    /* ---------- UUID conversion ---------- */
    @Test
    public void testToUUID() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), CONVERTER));

        try {
            StringConversions.toUUID("not-a-uuid", CONVERTER);
            fail("Expected IllegalArgumentException for invalid UUID");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ---------- Duration conversion ---------- */
    @Test
    public void testToDurationDecimal() {
        Duration d = StringConversions.toDuration("123.456", CONVERTER);
        assertEquals(123, d.getSeconds());
        assertEquals(456_000_000, d.getNano());
    }

    @Test
    public void testToDurationISO() {
        Duration d = StringConversions.toDuration("PT2H30M", CONVERTER);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDurationInvalid() {
        StringConversions.toDuration("not-a-duration", CONVERTER);
    }

    /* ---------- Class conversion ---------- */
    @Test
    public void testToClass() {
        Class<?> clazz = StringConversions.toClass("java.lang.String", CONVERTER);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClassNotFound() {
        StringConversions.toClass("non.existent.ClassName", CONVERTER);
    }

    /* ---------- MonthDay conversion ---------- */
    @Test
    public void testToMonthDayIso() {
        MonthDay md = StringConversions.toMonthDay("2007-12-03", CONVERTER);
        assertEquals(MonthDay.of(12, 3), md);
    }

    @Test
    public void testToMonthDayMdPattern() {
        MonthDay md = StringConversions.toMonthDay("12.03", CONVERTER);
        assertEquals(MonthDay.of(12, 3), md);
    }

    @Test
    public void testToMonthDayFromZonedDateTime() {
        MonthDay md = StringConversions.toMonthDay("2020-07-15T00:00:00Z", CONVERTER);
        assertEquals(MonthDay.of(7, 15), md);
    }

    /* ---------- YearMonth conversion ---------- */
    @Test
    public void testToYearMonthIso() {
        YearMonth ym = StringConversions.toYearMonth("2021-04", CONVERTER);
        assertEquals(YearMonth.of(2021, 4), ym);
    }

    @Test
    public void testToYearMonthFromZonedDateTime() {
        YearMonth ym = StringConversions.toYearMonth("2020-11-01T12:00:00Z", CONVERTER);
        assertEquals(YearMonth.of(2020, 11), ym);
    }

    /* ---------- Period conversion ---------- */
    @Test
    public void testToPeriod() {
        Period p = StringConversions.toPeriod("P2Y3M4D", CONVERTER);
        assertEquals(Period.of(2, 3, 4), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPeriodInvalid() {
        StringConversions.toPeriod("not-a-period", CONVERTER);
    }

    /* ---------- Date and Timestamp conversion ---------- */
    @Test
    public void testToDate() {
        ZonedDateTime zdt = ZonedDateTime.parse("2022-03-04T10:15:30Z");
        Date date = StringConversions.toDate(zdt.toString(), CONVERTER);
        assertNotNull(date);
        assertEquals(zdt.toInstant().toEpochMilli(), date.getTime());
    }

    @Test
    public void testToSqlDateSimple() {
        java.sql.Date sqlDate = StringConversions.toSqlDate("2020-01-02", CONVERTER);
        assertEquals(java.sql.Date.valueOf("2020-01-02"), sqlDate);
    }

    @Test
    public void testToSqlDateIso() {
        java.sql.Date sqlDate = StringConversions.toSqlDate("2020-01-02T15:30:00Z", CONVERTER);
        assertEquals(java.sql.Date.valueOf("2020-01-02"), sqlDate);
    }

    @Test
    public void testToTimestampValid() {
        Timestamp ts = StringConversions.toTimestamp("2020-01-01T00:00:00Z", CONVERTER);
        assertNotNull(ts);
        assertEquals(Instant.parse("2020-01-01T00:00:00Z"), ts.toInstant());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestampBeforeYearOne() {
        // Year 0000 is before year 1; this should trigger the guard in toTimestamp
        StringConversions.toTimestamp("-0001-01-01T00:00:00Z", CONVERTER);
    }

    /* ---------- TimeZone and Calendar conversion ---------- */
    @Test
    public void testToTimeZone() {
        TimeZone tz = StringConversions.toTimeZone("UTC", CONVERTER);
        assertEquals("UTC", tz.getID());

        assertNull(StringConversions.toTimeZone("", CONVERTER));
    }

    @Test
    public void testToCalendar() {
        Calendar cal = StringConversions.toCalendar("2020-05-06T12:00:00Z", CONVERTER);
        assertNotNull(cal);
        assertEquals(2020, cal.get(Calendar.YEAR));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCalendarYearTooLow() {
        // Year 0001 triggers the year < 2 guard
        StringConversions.toCalendar("0001-01-01T00:00:00Z", CONVERTER);
    }

    /* ---------- LocalDate / LocalDateTime / LocalTime ---------- */
    @Test
    public void testToLocalDate() {
        LocalDate ld = StringConversions.toLocalDate("2021-12-31T23:59:59Z", CONVERTER);
        assertEquals(LocalDate.of(2021, 12, 31), ld);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = StringConversions.toLocalDateTime("2021-12-31T23:59:59Z", CONVERTER);
        assertEquals(LocalDateTime.of(2021, 12, 31, 23, 59, 59), ldt);
    }

    @Test
    public void testToLocalTimeDirect() {
        LocalTime lt = StringConversions.toLocalTime("10:20:30", CONVERTER);
        assertEquals(LocalTime.of(10, 20, 30), lt);
    }

    @Test
    public void testToLocalTimeFromZoned() {
        LocalTime lt = StringConversions.toLocalTime("2022-01-01T15:45:00Z", CONVERTER);
        assertEquals(LocalTime.of(15, 45, 0), lt);
    }

    /* ---------- Locale conversion ---------- */
    @Test
    public void testToLocale() {
        Locale loc = StringConversions.toLocale("en-US", CONVERTER);
        assertEquals("en", loc.getLanguage());
        assertEquals("US", loc.getCountry());

        assertNull(StringConversions.toLocale("", CONVERTER));
    }

    /* ---------- ZoneId and ZoneOffset ---------- */
    @Test
    public void testToZoneIdValid() {
        ZoneId zid = StringConversions.toZoneId("America/New_York", CONVERTER);
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneIdInvalidGmt() {
        // "GMT" is treated as unknown and causes IllegalArgumentException per implementation
        StringConversions.toZoneId("GMT", CONVERTER);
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

    /* ---------- OffsetDateTime and OffsetTime ---------- */
    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2022-03-04T10:15:30+02:00", CONVERTER);
        assertEquals(OffsetDateTime.of(2022, 3, 4, 10, 15, 30, 0, ZoneOffset.ofHours(2)), odt);
    }

    @Test
    public void testToOffsetTimeDirect() {
        OffsetTime ot = StringConversions.toOffsetTime("12:34:56+01:00", CONVERTER);
        assertEquals(OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(1)), ot);
    }

    @Test
    public void testToOffsetTimeFallback() {
        // Fallback through OffsetDateTime parsing
        OffsetTime ot = StringConversions.toOffsetTime("2022-01-01T08:30:00+03:00", CONVERTER);
        assertEquals(OffsetTime.of(8, 30, 0, 0, ZoneOffset.ofHours(3)), ot);
    }

    /* ---------- Instant conversion ---------- */
    @Test
    public void testToInstant() {
        Instant instant = StringConversions.toInstant("2022-03-04T10:15:30Z", CONVERTER);
        assertEquals(Instant.parse("2022-03-04T10:15:30Z"), instant);
    }

    /* ---------- Char array and buffers ---------- */
    @Test
    public void testToCharArray() {
        char[] empty = StringConversions.toCharArray("", CONVERTER);
        assertArrayEquals(ArrayUtilities.EMPTY_CHAR_ARRAY, empty);

        char[] chars = StringConversions.toCharArray("abc", CONVERTER);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars);
    }

    @Test
    public void testToCharacterArray() {
        Character[] arr = StringConversions.toCharacterArray("AB", CONVERTER);
        assertArrayEquals(new Character[]{'A', 'B'}, arr);
    }

    @Test
    public void testToCharBuffer() {
        CharBuffer cb = StringConversions.toCharBuffer("hello", CONVERTER);
        assertEquals("hello", cb.toString());
    }

    /* ---------- Byte array and ByteBuffer ---------- */
    @Test
    public void testToByteArray() {
        byte[] empty = StringConversions.toByteArray("", CONVERTER);
        assertArrayEquals(ArrayUtilities.EMPTY_BYTE_ARRAY, empty);

        byte[] bytes = StringConversions.toByteArray("abc", CONVERTER);
        assertEquals(3, bytes.length);
    }

    @Test
    public void testToByteBuffer() {
        ByteBuffer buf = StringConversions.toByteBuffer("xyz", CONVERTER);
        assertEquals(3, buf.remaining());
        assertEquals((byte) 'x', buf.get());
    }

    /* ---------- String, StringBuffer, StringBuilder ---------- */
    @Test
    public void testToStringVariants() {
        assertNull(StringConversions.toString(null, CONVERTER));
        assertEquals("test", StringConversions.toString("test", CONVERTER));

        assertEquals(new StringBuffer("buf"), StringConversions.toStringBuffer("buf", CONVERTER));
        assertEquals(new StringBuilder("builder"), StringConversions.toStringBuilder("builder", CONVERTER));
    }

    /* ---------- Year conversion ---------- */
    @Test
    public void testToYear() {
        Year y = StringConversions.toYear("2020", CONVERTER);
        assertEquals(Year.of(2020), y);

        // fallback using ZonedDateTime
        Year y2 = StringConversions.toYear("2020-06-15T00:00:00Z", CONVERTER);
        assertEquals(Year.of(2020), y2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearInvalid() {
        StringConversions.toYear("not-a-year", CONVERTER);
    }

    /* ---------- Pattern conversion ---------- */
    @Test
    public void testToPattern() {
        Pattern p = StringConversions.toPattern("\\d+", CONVERTER);
        assertTrue(p.matcher("12345").matches());
    }

    /* ---------- Currency conversion ---------- */
    @Test
    public void testToCurrency() {
        Currency usd = StringConversions.toCurrency("USD", CONVERTER);
        assertEquals(Currency.getInstance("USD"), usd);
    }
}
