package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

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

    private Converter converter;
    private ConverterOptions options;

    @Before
    public void setUp() {
        // Mock ConverterOptions to provide needed values
        options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getClassLoader()).thenReturn(ClassLoader.getSystemClassLoader());
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Mock Converter to return the mocked options
        converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
    }

    /* ----------------------------------------------------------------------
     *  asString
     * ---------------------------------------------------------------------- */
    @Test
    public void testAsString_Null() {
        assertNull(StringConversions.asString(null));
    }

    @Test
    public void testAsString_Object() {
        assertEquals("123", StringConversions.asString(123));
    }

    /* ----------------------------------------------------------------------
     *  toByte
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByte_EmptyString() {
        assertEquals((byte) 0, (byte) StringConversions.toByte("", converter));
    }

    @Test
    public void testToByte_ValidNumber() {
        assertEquals((byte) 127, (byte) StringConversions.toByte("127", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByte_OutOfRange() {
        // 200 is outside byte range; falls back to BigDecimal conversion which returns null -> exception
        StringConversions.toByte("200", converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByte_NonNumeric() {
        StringConversions.toByte("abc", converter);
    }

    /* ----------------------------------------------------------------------
     *  toShort
     * ---------------------------------------------------------------------- */
    @Test
    public void testToShort_EmptyString() {
        assertEquals((short) 0, (short) StringConversions.toShort("", converter));
    }

    @Test
    public void testToShort_ValidNumber() {
        assertEquals((short) 32000, (short) StringConversions.toShort("32000", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToShort_OutOfRange() {
        StringConversions.toShort("40000", converter);
    }

    /* ----------------------------------------------------------------------
     *  toInt
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInt_EmptyString() {
        assertEquals(0, (int) StringConversions.toInt("", converter));
    }

    @Test
    public void testToInt_ValidNumber() {
        assertEquals(123456, (int) StringConversions.toInt("123456", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToInt_OutOfRange() {
        StringConversions.toInt("2147483648", converter); // > Integer.MAX_VALUE
    }

    /* ----------------------------------------------------------------------
     *  toLong
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLong_EmptyString() {
        assertEquals(0L, (long) StringConversions.toLong("", converter));
    }

    @Test
    public void testToLong_ValidNumber() {
        assertEquals(1234567890123L, (long) StringConversions.toLong("1234567890123", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLong_OutOfRange() {
        // Value larger than Long.MAX_VALUE
        String huge = new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE).toPlainString();
        StringConversions.toLong(huge, converter);
    }

    /* ----------------------------------------------------------------------
     *  toFloat
     * ---------------------------------------------------------------------- */
    @Test
    public void testToFloat_EmptyString() {
        assertEquals(0f, StringConversions.toFloat("", converter), 0f);
    }

    @Test
    public void testToFloat_ValidNumber() {
        assertEquals(3.14f, StringConversions.toFloat("3.14", converter), 0.0001f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToFloat_Invalid() {
        StringConversions.toFloat("not-a-float", converter);
    }

    /* ----------------------------------------------------------------------
     *  toDouble
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDouble_EmptyString() {
        assertEquals(0.0, StringConversions.toDouble("", converter), 0.0);
    }

    @Test
    public void testToDouble_ValidNumber() {
        assertEquals(2.71828, StringConversions.toDouble("2.71828", converter), 0.000001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDouble_Invalid() {
        StringConversions.toDouble("NaNish", converter);
    }

    /* ----------------------------------------------------------------------
     *  toAtomicBoolean / toBoolean
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBoolean_TrueValues() {
        assertTrue(StringConversions.toBoolean("true", converter));
        assertTrue(StringConversions.toBoolean("TRUE", converter));
        assertTrue(StringConversions.toBoolean("t", converter));
        assertTrue(StringConversions.toBoolean("1", converter));
        assertTrue(StringConversions.toBoolean("y", converter));
        assertTrue(StringConversions.toBoolean("\"true\"", converter));
    }

    @Test
    public void testToBoolean_FalseValues() {
        assertFalse(StringConversions.toBoolean("false", converter));
        assertFalse(StringConversions.toBoolean("FALSE", converter));
        assertFalse(StringConversions.toBoolean("no", converter));
        assertFalse(StringConversions.toBoolean("0", converter));
    }

    @Test
    public void testToAtomicBoolean() {
        assertTrue(StringConversions.toAtomicBoolean("true", converter).get());
        assertFalse(StringConversions.toAtomicBoolean("false", converter).get());
    }

    /* ----------------------------------------------------------------------
     *  toCharacter
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCharacter_EmptyString() {
        assertEquals((char) 0, StringConversions.toCharacter("", converter));
    }

    @Test
    public void testToCharacter_SingleChar() {
        assertEquals('Z', StringConversions.toCharacter("Z", converter));
    }

    @Test
    public void testToCharacter_NumericString() {
        assertEquals('A', StringConversions.toCharacter("65", converter));
    }

    @Test
    public void testToCharacter_UnicodeEscape() {
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_InvalidUnicodeEscape() {
        StringConversions.toCharacter("\\u123", converter); // too short
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_NonDigitNonEscape() {
        StringConversions.toCharacter("abc", converter);
    }

    /* ----------------------------------------------------------------------
     *  toBigInteger
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_EmptyString() {
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", converter));
    }

    @Test
    public void testToBigInteger_Valid() {
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigInteger_Invalid() {
        StringConversions.toBigInteger("12.34", converter);
    }

    /* ----------------------------------------------------------------------
     *  toBigDecimal
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal_EmptyString() {
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", converter));
    }

    @Test
    public void testToBigDecimal_Valid() {
        assertEquals(new BigDecimal("3.14159"), StringConversions.toBigDecimal("3.14159", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigDecimal_Invalid() {
        StringConversions.toBigDecimal("xyz", converter);
    }

    /* ----------------------------------------------------------------------
     *  toURL / toURI
     * ---------------------------------------------------------------------- */
    @Test
    public void testToURL_Valid() throws Exception {
        URL url = StringConversions.toURL("http://example.com", converter);
        assertEquals(new URL("http://example.com"), url);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_Invalid() {
        StringConversions.toURL("ht!tp://bad_url", converter);
    }

    @Test
    public void testToURI_Valid() {
        URI uri = StringConversions.toURI("http://example.com/path", converter);
        assertEquals(URI.create("http://example.com/path"), uri);
    }

    @Test
    public void testToURI_EmptyString() {
        assertNull(StringConversions.toURI("", converter));
    }

    /* ----------------------------------------------------------------------
     *  enumToString
     * ---------------------------------------------------------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, converter));
    }

    /* ----------------------------------------------------------------------
     *  toUUID
     * ---------------------------------------------------------------------- */
    @Test
    public void testToUUID_Valid() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_Invalid() {
        StringConversions.toUUID("not-a-uuid", converter);
    }

    /* ----------------------------------------------------------------------
     *  toDuration
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDuration_Valid() {
        Duration d = Duration.parse("PT15M");
        assertEquals(d, StringConversions.toDuration("PT15M", converter));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDuration_Invalid() {
        StringConversions.toDuration("15 minutes", converter);
    }

    /* ----------------------------------------------------------------------
     *  toClass
     * ---------------------------------------------------------------------- */
    @Test
    public void testToClass_Valid() {
        Class<?> clazz = StringConversions.toClass("java.lang.String", converter);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClass_NotFound() {
        StringConversions.toClass("com.nonexistent.FooBar", converter);
    }

    /* ----------------------------------------------------------------------
     *  toMonthDay
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMonthDay_ISO() {
        MonthDay md = StringConversions.toMonthDay("2007-12-03", converter);
        assertEquals(MonthDay.of(12, 3), md);
    }

    @Test
    public void testToMonthDay_MM_DD_Pattern() {
        MonthDay md = StringConversions.toMonthDay("3.7", converter);
        assertEquals(MonthDay.of(3, 7), md);
    }

    @Test
    public void testToMonthDay_FallbackViaDateUtilities() {
        // DateUtilities.parseDate can handle "July 4, 2020" (depends on implementation)
        // Using an ISO date with time part to force fallback path
        MonthDay md = StringConversions.toMonthDay("2020-07-04T10:15:30Z", converter);
        assertEquals(MonthDay.of(7, 4), md);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToMonthDay_Invalid() {
        StringConversions.toMonthDay("not-a-date", converter);
    }

    /* ----------------------------------------------------------------------
     *  toYearMonth
     * ---------------------------------------------------------------------- */
    @Test
    public void testToYearMonth_ISO() {
        YearMonth ym = StringConversions.toYearMonth("2021-05", converter);
        assertEquals(YearMonth.of(2021, 5), ym);
    }

    @Test
    public void testToYearMonth_FallbackViaDateUtilities() {
        YearMonth ym = StringConversions.toYearMonth("2021-05-15T00:00:00Z", converter);
        assertEquals(YearMonth.of(2021, 5), ym);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearMonth_Invalid() {
        StringConversions.toYearMonth("invalid", converter);
    }

    /* ----------------------------------------------------------------------
     *  toPeriod
     * ---------------------------------------------------------------------- */
    @Test
    public void testToPeriod_Valid() {
        Period p = StringConversions.toPeriod("P2Y3M5D", converter);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPeriod_Invalid() {
        StringConversions.toPeriod("2 years", converter);
    }

    /* ----------------------------------------------------------------------
     *  toDate / toSqlDate / toTimestamp
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDate_Valid() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 1, 15, 12, 30, 0, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        Date date = StringConversions.toDate(iso, converter);
        assertEquals(Date.from(zdt.toInstant()), date);
    }

    @Test
    public void testToDate_NullResult() {
        // Empty string leads to null ZonedDateTime => null Date
        assertNull(StringConversions.toDate("", converter));
    }

    @Test
    public void testToSqlDate_Valid() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        java.sql.Date sqlDate = StringConversions.toSqlDate(iso, converter);
        assertEquals(new java.sql.Date(zdt.toInstant().toEpochMilli()), sqlDate);
    }

    @Test
    public void testToTimestamp_Valid() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        Timestamp ts = StringConversions.toTimestamp(iso, converter);
        assertEquals(new Timestamp(zdt.toInstant().toEpochMilli()), ts);
    }

    /* ----------------------------------------------------------------------
     *  toTimeZone
     * ---------------------------------------------------------------------- */
    @Test
    public void testToTimeZone_Valid() {
        TimeZone tz = StringConversions.toTimeZone("America/New_York", converter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);
    }

    @Test
    public void testToTimeZone_NullOrEmpty() {
        assertNull(StringConversions.toTimeZone(null, converter));
        assertNull(StringConversions.toTimeZone("   ", converter));
    }

    /* ----------------------------------------------------------------------
     *  toCalendar
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar_Valid() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 10, 8, 0, 0, 0, ZoneId.of("UTC"));
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        Calendar cal = StringConversions.toCalendar(iso, converter);
        assertNotNull(cal);
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
        assertEquals(ZoneId.of("UTC"), cal.getTimeZone().toZoneId());
    }

    @Test
    public void testToCalendar_NullInput() {
        assertNull(StringConversions.toCalendar("", converter));
    }

    /* ----------------------------------------------------------------------
     *  toLocalDate / toLocalDateTime / toLocalTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_Valid() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 2, 28, 15, 0, 0, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        LocalDate ld = StringConversions.toLocalDate(iso, converter);
        assertEquals(zdt.toLocalDate(), ld);
    }

    @Test
    public void testToLocalDateTime_Valid() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 2, 28, 15, 45, 30, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        LocalDateTime ldt = StringConversions.toLocalDateTime(iso, converter);
        assertEquals(zdt.toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalTime_DirectParse() {
        LocalTime lt = LocalTime.of(13, 22, 33);
        String iso = lt.toString(); // "13:22:33"
        assertEquals(lt, StringConversions.toLocalTime(iso, converter));
    }

    @Test
    public void testToLocalTime_FallbackToZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 1, 9, 15, 0, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        LocalTime lt = StringConversions.toLocalTime(iso, converter);
        assertEquals(zdt.toLocalTime(), lt);
    }

    @Test
    public void testToLocalTime_NullResult() {
        assertNull(StringConversions.toLocalTime("", converter));
    }

    /* ----------------------------------------------------------------------
     *  toLocale
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocale_Valid() {
        Locale loc = StringConversions.toLocale("en-US", converter);
        assertEquals(Locale.forLanguageTag("en-US"), loc);
    }

    @Test
    public void testToLocale_Empty() {
        assertNull(StringConversions.toLocale("", converter));
    }

    /* ----------------------------------------------------------------------
     *  toZonedDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_Valid() {
        String iso = "2021-08-19T12:34:56Z";
        ZonedDateTime zdt = StringConversions.toZonedDateTime(iso, converter);
        assertEquals(ZonedDateTime.parse(iso), zdt);
    }

    @Test
    public void testToZonedDateTime_Invalid() {
        assertNull(StringConversions.toZonedDateTime("not-a-date", converter));
    }

    /* ----------------------------------------------------------------------
     *  toZoneId
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZoneId_Valid() {
        ZoneId zid = StringConversions.toZoneId("Europe/Paris", converter);
        assertEquals(ZoneId.of("Europe/Paris"), zid);
    }

    @Test
    public void testToZoneId_FallbackToTimeZone() {
        // "GMT+2" is not a standard ZoneId but TimeZone can handle it
        ZoneId zid = StringConversions.toZoneId("GMT+2", converter);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneId_Unknown() {
        StringConversions.toZoneId("NoSuch/Zone", converter);
    }

    /* ----------------------------------------------------------------------
     *  toZoneOffset
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZoneOffset_Valid() {
        ZoneOffset zo = StringConversions.toZoneOffset("+02:00", converter);
        assertEquals(ZoneOffset.ofHours(2), zo);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffset_Invalid() {
        StringConversions.toZoneOffset("invalid", converter);
    }

    /* ----------------------------------------------------------------------
     *  toOffsetDateTime / toOffsetTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_Valid() {
        String iso = "2021-09-01T10:15:30+01:00";
        OffsetDateTime odt = StringConversions.toOffsetDateTime(iso, converter);
        assertEquals(OffsetDateTime.parse(iso), odt);
    }

    @Test
    public void testToOffsetTime_DirectParse() {
        String iso = "13:45:30+02:00";
        OffsetTime ot = StringConversions.toOffsetTime(iso, converter);
        assertEquals(OffsetTime.parse(iso), ot);
    }

    @Test
    public void testToOffsetTime_FallbackViaOffsetDateTime() {
        String iso = "2021-10-05T08:20:00+03:00";
        OffsetTime ot = StringConversions.toOffsetTime(iso, converter);
        assertEquals(OffsetDateTime.parse(iso).toOffsetTime(), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_Invalid() {
        StringConversions.toOffsetTime("bad-time", converter);
    }

    /* ----------------------------------------------------------------------
     *  toInstant
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInstant_Valid() {
        String iso = "2022-01-01T00:00:00Z";
        Instant instant = StringConversions.toInstant(iso, converter);
        assertEquals(Instant.parse(iso), instant);
    }

    @Test
    public void testToInstant_NullResult() {
        assertNull(StringConversions.toInstant("", converter));
    }

    /* ----------------------------------------------------------------------
     *  toCharArray / toCharacterArray / toCharBuffer
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCharArray_NullOrEmpty() {
        assertArrayEquals(new char[0], StringConversions.toCharArray("", converter));
        assertArrayEquals(new char[0], StringConversions.toCharArray(null, converter));
    }

    @Test
    public void testToCharArray_Normal() {
        char[] arr = StringConversions.toCharArray("abc", converter);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, arr);
    }

    @Test
    public void testToCharacterArray() {
        Character[] expected = new Character[]{'x', 'y', 'z'};
        assertArrayEquals(expected, StringConversions.toCharacterArray("xyz", converter));
    }

    @Test
    public void testToCharBuffer() {
        CharBuffer cb = StringConversions.toCharBuffer("hello", converter);
        assertEquals("hello", cb.toString());
    }

    /* ----------------------------------------------------------------------
     *  toByteArray / toByteBuffer
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByteArray_Empty() {
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", converter));
        assertArrayEquals(new byte[0], StringConversions.toByteArray(null, converter));
    }

    @Test
    public void testToByteArray_Normal() {
        byte[] expected = "test".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, StringConversions.toByteArray("test", converter));
    }

    @Test
    public void testToByteBuffer() {
        ByteBuffer bb = StringConversions.toByteBuffer("data", converter);
        byte[] expected = "data".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, bb.array());
    }

    /* ----------------------------------------------------------------------
     *  toString / toStringBuffer / toStringBuilder
     * ---------------------------------------------------------------------- */
    @Test
    public void testToString_Null() {
        assertNull(StringConversions.toString(null, converter));
    }

    @Test
    public void testToString_NonNull() {
        assertEquals("123", StringConversions.toString(123, converter));
    }

    @Test
    public void testToStringBuffer() {
        StringBuffer sb = StringConversions.toStringBuffer("abc", converter);
        assertEquals(new StringBuffer("abc").toString(), sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        StringBuilder sb = StringConversions.toStringBuilder("xyz", converter);
        assertEquals(new StringBuilder("xyz").toString(), sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  toYear
     * ---------------------------------------------------------------------- */
    @Test
    public void testToYear_ValidFourDigit() {
        Year y = StringConversions.toYear("2020", converter);
        assertEquals(Year.of(2020), y);
    }

    @Test
    public void testToYear_WithWhitespace() {
        Year y = StringConversions.toYear("  1999  ", converter);
        assertEquals(Year.of(1999), y);
    }

    @Test
    public void testToYear_FallbackViaZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(1985, 7, 13, 0, 0, 0, 0, ZoneOffset.UTC);
        String iso = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        Year y = StringConversions.toYear(iso, converter);
        assertEquals(Year.of(1985), y);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYear_Invalid() {
        StringConversions.toYear("not-a-year", converter);
    }
}
