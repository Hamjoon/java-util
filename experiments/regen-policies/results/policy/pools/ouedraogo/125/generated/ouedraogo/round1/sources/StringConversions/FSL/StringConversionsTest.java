package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.junit.Before;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class StringConversionsTest {

    private Converter converter;
    private ConverterOptions options;

    @Before
    public void setUp() {
        converter = mock(Converter.class);
        options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(options.getClassLoader()).thenReturn(ClassLoader.getSystemClassLoader());
    }

    // ------------------------------------------------------------------------
    // Simple scalar conversions
    // ------------------------------------------------------------------------
    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("foo", StringConversions.asString("foo"));
        assertEquals("123", StringConversions.asString(123));
    }

    @Test
    public void testToByte() {
        assertEquals(Byte.valueOf((byte)0), StringConversions.toByte("", converter));
        assertEquals(Byte.valueOf((byte)12), StringConversions.toByte("12", converter));
        // decimal string should be rounded down via BigDecimal
        assertEquals(Byte.valueOf((byte)12), StringConversions.toByte("12.9", converter));
        // out‑of‑range should throw
        try {
            StringConversions.toByte("200", converter);
            fail("Expected IllegalArgumentException for out of range byte");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToShort() {
        assertEquals(Short.valueOf((short)0), StringConversions.toShort("", converter));
        assertEquals(Short.valueOf((short)12345), StringConversions.toShort("12345", converter));
        assertEquals(Short.valueOf((short)12345), StringConversions.toShort("12345.9", converter));
        try {
            StringConversions.toShort("40000", converter);
            fail("Expected IllegalArgumentException for out of range short");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToInt() {
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", converter));
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", converter));
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456.78", converter));
        try {
            StringConversions.toInt("3000000000", converter);
            fail("Expected IllegalArgumentException for out of range int");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToLong() {
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", converter));
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", converter));
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123.99", converter));
        try {
            StringConversions.toLong("9223372036854775808", converter); // Long.MAX_VALUE + 1
            fail("Expected IllegalArgumentException for out of range long");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToFloatAndDouble() {
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", converter));
        assertEquals(Float.valueOf(1.23f), StringConversions.toFloat("1.23", converter));
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", converter));
        assertEquals(Double.valueOf(4.56), StringConversions.toDouble("4.56", converter));
        try {
            StringConversions.toFloat("abc", converter);
            fail("Expected IllegalArgumentException for non‑numeric float");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testAtomicConversions() {
        assertTrue(StringConversions.toAtomicBoolean("true", converter).get());
        assertFalse(StringConversions.toAtomicBoolean("false", converter).get());
        assertEquals(123, StringConversions.toAtomicInteger("123", converter).get());
        assertEquals(456L, StringConversions.toAtomicLong("456", converter).get());
    }

    @Test
    public void testToBoolean() {
        assertTrue(StringConversions.toBoolean("true", converter));
        assertFalse(StringConversions.toBoolean("false", converter));
        assertTrue(StringConversions.toBoolean("TRUE", converter));
        assertTrue(StringConversions.toBoolean("t", converter));
        assertTrue(StringConversions.toBoolean("1", converter));
        assertTrue(StringConversions.toBoolean("y", converter));
        assertTrue(StringConversions.toBoolean("\"true\"", converter));
        assertFalse(StringConversions.toBoolean("no", converter));
    }

    // ------------------------------------------------------------------------
    // Character / String related conversions
    // ------------------------------------------------------------------------
    @Test
    public void testToCharacter() {
        assertEquals('\0', StringConversions.toCharacter("", converter));
        assertEquals('a', StringConversions.toCharacter("a", converter));
        assertEquals('A', StringConversions.toCharacter("65", converter)); // numeric code
        assertEquals('Z', StringConversions.toCharacter("\\u005a", converter));
        try {
            StringConversions.toCharacter("\\uXYZ", converter);
            fail("Expected IllegalArgumentException for malformed unicode");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToBigIntegerAndBigDecimal() {
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", converter));
        assertEquals(BigInteger.valueOf(1234567890123456789L), StringConversions.toBigInteger("1234567890123456789", converter));
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", converter));
        assertEquals(new BigDecimal("12345.6789"), StringConversions.toBigDecimal("12345.6789", converter));
        try {
            StringConversions.toBigInteger("notANumber", converter);
            fail("Expected IllegalArgumentException for bad BigInteger");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToURLAndURI() throws Exception {
        assertNull(StringConversions.toURL("", converter));
        URL url = StringConversions.toURL("http://example.com", converter);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());

        assertNull(StringConversions.toURI("   ", converter));
        URI uri = StringConversions.toURI("http://example.org/path", converter);
        assertEquals("/path", uri.getPath());

        try {
            StringConversions.toURL("ht!tp://bad", converter);
            fail("Expected IllegalArgumentException for malformed URL");
        } catch (IllegalArgumentException ignored) {}
    }

    enum SampleEnum { VALUE_ONE, VALUE_TWO }

    @Test
    public void testEnumToString() {
        assertEquals("VALUE_ONE", StringConversions.enumToString(SampleEnum.VALUE_ONE, converter));
    }

    @Test
    public void testToUUID() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), converter));
        try {
            StringConversions.toUUID("not-a-uuid", converter);
            fail("Expected IllegalArgumentException for bad UUID");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToDuration() {
        Duration d = StringConversions.toDuration("PT2H30M", converter);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d);
        try {
            StringConversions.toDuration("not-a-duration", converter);
            fail("Expected IllegalArgumentException for bad duration");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToClass() {
        Class<?> clazz = StringConversions.toClass("java.lang.String", converter);
        assertEquals(String.class, clazz);
        try {
            StringConversions.toClass("non.existent.ClassName", converter);
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ignored) {}
    }

    // ------------------------------------------------------------------------
    // Temporal conversions
    // ------------------------------------------------------------------------
    @Test
    public void testToMonthDay() {
        // ISO format
        MonthDay md1 = StringConversions.toMonthDay("2023-03-15", converter);
        assertEquals(MonthDay.of(3, 15), md1);
        // mm.dd pattern
        MonthDay md2 = StringConversions.toMonthDay("3.5", converter);
        assertEquals(MonthDay.of(3, 5), md2);
        // via date parsing
        MonthDay md3 = StringConversions.toMonthDay("2023-12-31T10:00:00Z", converter);
        assertEquals(MonthDay.of(12, 31), md3);
        // invalid
        try {
            StringConversions.toMonthDay("invalid", converter);
            fail("Expected IllegalArgumentException for bad MonthDay");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToYearMonth() {
        YearMonth ym1 = StringConversions.toYearMonth("2023-04", converter);
        assertEquals(YearMonth.of(2023, 4), ym1);
        YearMonth ym2 = StringConversions.toYearMonth("2023-04-05T12:00Z", converter);
        assertEquals(YearMonth.of(2023, 4), ym2);
        try {
            StringConversions.toYearMonth("bad", converter);
            fail("Expected IllegalArgumentException for bad YearMonth");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToPeriod() {
        Period p = StringConversions.toPeriod("P2Y3M4D", converter);
        assertEquals(Period.of(2, 3, 4), p);
        try {
            StringConversions.toPeriod("not-a-period", converter);
            fail("Expected IllegalArgumentException for bad Period");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToDateAndSqlDateAndTimestamp() {
        // Use an ISO instant string
        String iso = "2023-01-02T03:04:05Z";
        Date date = StringConversions.toDate(iso, converter);
        assertNotNull(date);
        Instant instant = Instant.parse(iso);
        assertEquals(instant.toEpochMilli(), date.getTime());

        java.sql.Date sqlDate = StringConversions.toSqlDate(iso, converter);
        assertEquals(instant.toEpochMilli(), sqlDate.getTime());

        Timestamp ts = StringConversions.toTimestamp(iso, converter);
        assertEquals(instant.toEpochMilli(), ts.getTime());
    }

    @Test
    public void testToTimeZoneAndCalendar() {
        TimeZone tz = StringConversions.toTimeZone("UTC", converter);
        assertEquals("UTC", tz.getID());

        Calendar cal = StringConversions.toCalendar("2023-06-01T12:00:00Z", converter);
        assertNotNull(cal);
        assertEquals(ZoneId.of("UTC"), cal.getTimeZone().toZoneId());
    }

    @Test
    public void testToLocalDateAndLocalDateTimeAndLocalTime() {
        LocalDate ld = StringConversions.toLocalDate("2023-07-15T00:00:00Z", converter);
        assertEquals(LocalDate.of(2023, 7, 15), ld);

        LocalDateTime ldt = StringConversions.toLocalDateTime("2023-07-15T12:34:56Z", converter);
        assertEquals(LocalDateTime.of(2023, 7, 15, 12, 34, 56), ldt);

        LocalTime lt = StringConversions.toLocalTime("12:34:56", converter);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    @Test
    public void testToLocale() {
        assertNull(StringConversions.toLocale("", converter));
        Locale loc = StringConversions.toLocale("en-US", converter);
        assertEquals(Locale.forLanguageTag("en-US"), loc);
    }

    @Test
    public void testToZonedDateTimeAndInstant() {
        ZonedDateTime zdt = StringConversions.toZonedDateTime("2023-08-01T10:20:30Z", converter);
        assertEquals(ZonedDateTime.ofInstant(Instant.parse("2023-08-01T10:20:30Z"), ZoneId.of("UTC")), zdt);

        Instant inst = StringConversions.toInstant("2023-08-01T10:20:30Z", converter);
        assertEquals(Instant.parse("2023-08-01T10:20:30Z"), inst);
    }

    @Test
    public void testToZoneIdAndZoneOffset() {
        ZoneId zid = StringConversions.toZoneId("America/New_York", converter);
        assertEquals(ZoneId.of("America/New_York"), zid);

        ZoneId zidFallback = StringConversions.toZoneId("GMT+2", converter);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zidFallback);

        ZoneOffset zo = StringConversions.toZoneOffset("+02:00", converter);
        assertEquals(ZoneOffset.of("+02:00"), zo);
        try {
            StringConversions.toZoneOffset("bad-offset", converter);
            fail("Expected IllegalArgumentException for bad ZoneOffset");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testToOffsetDateTimeAndOffsetTime() {
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2023-09-01T11:22:33+02:00", converter);
        assertEquals(OffsetDateTime.parse("2023-09-01T11:22:33+02:00"), odt);

        OffsetTime ot = StringConversions.toOffsetTime("13:45:00+03:00", converter);
        assertEquals(OffsetTime.parse("13:45:00+03:00"), ot);

        // fallback via OffsetDateTime
        OffsetTime ot2 = StringConversions.toOffsetTime("2023-09-01T13:45:00+03:00", converter);
        assertEquals(OffsetTime.of(13, 45, 0, 0, ZoneOffset.ofHours(3)), ot2);
    }

    // ------------------------------------------------------------------------
    // Array / Buffer / StringBuilder conversions
    // ------------------------------------------------------------------------
    @Test
    public void testCharAndByteArrayConversions() {
        char[] chars = StringConversions.toCharArray("abc", converter);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars);

        char[] emptyChars = StringConversions.toCharArray("", converter);
        assertArrayEquals(ArrayUtilities.EMPTY_CHAR_ARRAY, emptyChars);

        Character[] charObjs = StringConversions.toCharacterArray("xyz", converter);
        assertArrayEquals(new Character[]{'x', 'y', 'z'}, charObjs);

        CharBuffer cb = StringConversions.toCharBuffer("hello", converter);
        assertEquals("hello", cb.toString());

        byte[] bytes = StringConversions.toByteArray("Hi", converter);
        assertArrayEquals("Hi".getBytes(StandardCharsets.UTF_8), bytes);

        byte[] emptyBytes = StringConversions.toByteArray("", converter);
        assertArrayEquals(ArrayUtilities.EMPTY_BYTE_ARRAY, emptyBytes);

        ByteBuffer bb = StringConversions.toByteBuffer("Bye", converter);
        assertEquals(ByteBuffer.wrap("Bye".getBytes(StandardCharsets.UTF_8)), bb);
    }

    @Test
    public void testToStringVariants() {
        assertNull(StringConversions.toString(null, converter));
        assertEquals("test", StringConversions.toString("test", converter));

        assertNull(StringConversions.toStringBuffer(null, converter));
        assertEquals(new StringBuffer("buf"), StringConversions.toStringBuffer("buf", converter));

        assertNull(StringConversions.toStringBuilder(null, converter));
        assertEquals(new StringBuilder("builder"), StringConversions.toStringBuilder("builder", converter));
    }

    @Test
    public void testToYear() {
        Year y = StringConversions.toYear("2022", converter);
        assertEquals(Year.of(2022), y);
        Year yFromDate = StringConversions.toYear("2022-03-04T05:06:07Z", converter);
        assertEquals(Year.of(2022), yFromDate);
        assertNull(StringConversions.toYear("", converter));
    }
}
