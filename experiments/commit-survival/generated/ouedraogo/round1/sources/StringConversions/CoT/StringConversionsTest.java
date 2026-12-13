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
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

import static org.junit.Assert.*;

public class StringConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – a simple Converter with default options (charset UTF‑8, zone UTC)
     * ---------------------------------------------------------------------- */
    private static final Converter CONVERTER = createDefaultConverter();

    private static Converter createDefaultConverter() {
        // ConverterOptions is not shown, but it has a no‑arg constructor and sensible defaults.
        // If the real library requires explicit settings you can adjust them here.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * 1.  asString(Object)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAsString_Null() {
        assertNull(StringConversions.asString(null));
    }

    @Test
    public void testAsString_NonNull() {
        assertEquals("123", StringConversions.asString(123));
        assertEquals("true", StringConversions.asString(true));
    }

    /* ----------------------------------------------------------------------
     * 2.  toByte(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByte_Valid() {
        assertEquals(Byte.valueOf((byte) 7), StringConversions.toByte("7", CONVERTER));
        assertEquals(Byte.valueOf((byte) -128), StringConversions.toByte("-128", CONVERTER));
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByte_OutOfRange() {
        // 200 is larger than Byte.MAX_VALUE (127) – conversion falls back to toLong()
        // which returns null and triggers IllegalArgumentException
        StringConversions.toByte("200", CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByte_NonNumeric() {
        StringConversions.toByte("abc", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 3.  toShort(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToShort_Valid() {
        assertEquals(Short.valueOf((short) 12345), StringConversions.toShort("12345", CONVERTER));
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToShort_OutOfRange() {
        StringConversions.toShort("40000", CONVERTER); // > Short.MAX_VALUE
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToShort_NonNumeric() {
        StringConversions.toShort("12.34", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 4.  toInt(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInt_Valid() {
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", CONVERTER));
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToInt_OutOfRange() {
        // value larger than Integer.MAX_VALUE
        StringConversions.toInt("3000000000", CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToInt_NonNumeric() {
        StringConversions.toInt("12abc", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 5.  toLong(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLong_Valid() {
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", CONVERTER));
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLong_OutOfRange() {
        // value larger than Long.MAX_VALUE (use a number with 20 digits)
        StringConversions.toLong("99999999999999999999", CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLong_NonNumeric() {
        StringConversions.toLong("12.34.56", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 6.  toFloat(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToFloat_Valid() {
        assertEquals(Float.valueOf(1.23f), StringConversions.toFloat("1.23", CONVERTER));
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToFloat_Invalid() {
        StringConversions.toFloat("not-a-float", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 7.  toDouble(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDouble_Valid() {
        assertEquals(Double.valueOf(3.1415), StringConversions.toDouble("3.1415", CONVERTER));
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDouble_Invalid() {
        StringConversions.toDouble("NaN..", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 8.  toAtomicBoolean / toBoolean
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBoolean_TrueValues() {
        assertTrue(StringConversions.toBoolean("true", CONVERTER));
        assertTrue(StringConversions.toBoolean("TRUE", CONVERTER));
        assertTrue(StringConversions.toBoolean("t", CONVERTER));
        assertTrue(StringConversions.toBoolean("1", CONVERTER));
        assertTrue(StringConversions.toBoolean("y", CONVERTER));
        assertTrue(StringConversions.toBoolean("\"true\"", CONVERTER));
    }

    @Test
    public void testToBoolean_FalseValues() {
        assertFalse(StringConversions.toBoolean("false", CONVERTER));
        assertFalse(StringConversions.toBoolean("FALSE", CONVERTER));
        assertFalse(StringConversions.toBoolean("0", CONVERTER));
        assertFalse(StringConversions.toBoolean("n", CONVERTER));
    }

    @Test
    public void testToAtomicBoolean() {
        assertTrue(StringConversions.toAtomicBoolean("true", CONVERTER).get());
        assertFalse(StringConversions.toAtomicBoolean("false", CONVERTER).get());
    }

    /* ----------------------------------------------------------------------
     * 9.  toCharacter(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCharacter_SingleChar() {
        assertEquals('a', StringConversions.toCharacter("a", CONVERTER));
    }

    @Test
    public void testToCharacter_UnicodeEscape() {
        assertEquals('A', StringConversions.toCharacter("\\u0041", CONVERTER));
    }

    @Test
    public void testToCharacter_DigitString() {
        assertEquals('A', StringConversions.toCharacter("65", CONVERTER)); // 65 -> 'A'
    }

    @Test
    public void testToCharacter_EmptyString() {
        assertEquals('\0', StringConversions.toCharacter("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_InvalidUnicode() {
        StringConversions.toCharacter("\\uXYZ", CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_NonDigitNonUnicode() {
        StringConversions.toCharacter("abc", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 10. toBigInteger(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_Valid() {
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", CONVERTER));
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigInteger_Invalid() {
        StringConversions.toBigInteger("12.34", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 11. toBigDecimal(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal_Valid() {
        assertEquals(new BigDecimal("12345.6789"), StringConversions.toBigDecimal("12345.6789", CONVERTER));
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigDecimal_Invalid() {
        StringConversions.toBigDecimal("abc", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 12. toURL(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToURL_Valid() throws Exception {
        URL url = StringConversions.toURL("http://example.com", CONVERTER);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());
    }

    @Test
    public void testToURL_NullOrEmpty() {
        assertNull(StringConversions.toURL(null, CONVERTER));
        assertNull(StringConversions.toURL("", CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_Invalid() {
        StringConversions.toURL("ht!tp:// bad url", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 13. toURI(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToURI_Valid() {
        URI uri = StringConversions.toURI("http://example.com/path", CONVERTER);
        assertEquals("/path", uri.getPath());
    }

    @Test
    public void testToURI_NullOrEmpty() {
        assertNull(StringConversions.toURI(null, CONVERTER));
        assertNull(StringConversions.toURI("", CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 14. enumToString(Object, Converter)
     * ---------------------------------------------------------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, CONVERTER));
        assertEquals("TWO", StringConversions.enumToString(SampleEnum.TWO, CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 15. toUUID(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToUUID_Valid() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), CONVERTER));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_Invalid() {
        StringConversions.toUUID("not-a-uuid", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 16. toDuration(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDuration_Valid() {
        Duration d = StringConversions.toDuration("PT20.345S", CONVERTER);
        assertEquals(Duration.ofSeconds(20, 345_000_000), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDuration_Invalid() {
        StringConversions.toDuration("20 seconds", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 17. toClass(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToClass_Valid() {
        Class<?> clazz = StringConversions.toClass("java.lang.String", CONVERTER);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClass_NotFound() {
        StringConversions.toClass("com.nonexistent.FooBar", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 18. toMonthDay(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMonthDay_ISO() {
        MonthDay md = StringConversions.toMonthDay("2007-12-03", CONVERTER);
        assertEquals(MonthDay.of(12, 3), md);
    }

    @Test
    public void testToMonthDay_MM_DD_Pattern() {
        MonthDay md = StringConversions.toMonthDay("3.7", CONVERTER); // March 7
        assertEquals(MonthDay.of(3, 7), md);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToMonthDay_Invalid() {
        StringConversions.toMonthDay("invalid-monthday", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 19. toYearMonth(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToYearMonth_ISO() {
        YearMonth ym = StringConversions.toYearMonth("2023-05", CONVERTER);
        assertEquals(YearMonth.of(2023, 5), ym);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearMonth_Invalid() {
        StringConversions.toYearMonth("13/2023", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 20. toPeriod(Object, Converter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToPeriod_Valid() {
        Period p = StringConversions.toPeriod("P2Y3M5D", CONVERTER);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPeriod_Invalid() {
        StringConversions.toPeriod("2 years", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 21. toString / toStringBuffer / toStringBuilder
     * ---------------------------------------------------------------------- */
    @Test
    public void testToString_Null() {
        assertNull(StringConversions.toString(null, CONVERTER));
    }

    @Test
    public void testToString_NonNull() {
        assertEquals("abc", StringConversions.toString("abc", CONVERTER));
    }

    @Test
    public void testToStringBuffer() {
        StringBuffer sb = StringConversions.toStringBuffer("xyz", CONVERTER);
        assertNotNull(sb);
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        StringBuilder sb = StringConversions.toStringBuilder("builder", CONVERTER);
        assertNotNull(sb);
        assertEquals("builder", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * 22. toCharArray / toCharacterArray
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCharArray_NullOrEmpty() {
        assertArrayEquals(new char[0], StringConversions.toCharArray("", CONVERTER));
        assertArrayEquals(new char[0], StringConversions.toCharArray(null, CONVERTER));
    }

    @Test
    public void testToCharArray_NonEmpty() {
        assertArrayEquals(new char[]{'h','e','l','l','o'}, StringConversions.toCharArray("hello", CONVERTER));
    }

    @Test
    public void testToCharacterArray() {
        Character[] expected = new Character[]{'J','a','v','a'};
        assertArrayEquals(expected, StringConversions.toCharacterArray("Java", CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 23. toCharBuffer
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCharBuffer() {
        CharBuffer cb = StringConversions.toCharBuffer("buffer", CONVERTER);
        assertEquals("buffer", cb.toString());
    }

    /* ----------------------------------------------------------------------
     * 24. toByteArray / toByteBuffer
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByteArray_NullOrEmpty() {
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", CONVERTER));
        assertArrayEquals(new byte[0], StringConversions.toByteArray(null, CONVERTER));
    }

    @Test
    public void testToByteArray_NonEmpty() {
        byte[] bytes = StringConversions.toByteArray("abc", CONVERTER);
        assertArrayEquals("abc".getBytes(), bytes);
    }

    @Test
    public void testToByteBuffer() {
        ByteBuffer bb = StringConversions.toByteBuffer("data", CONVERTER);
        assertArrayEquals("data".getBytes(), bb.array());
    }

    /* ----------------------------------------------------------------------
     * 25. toLocale
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocale_Valid() {
        Locale loc = StringConversions.toLocale("en-US", CONVERTER);
        assertEquals(Locale.forLanguageTag("en-US"), loc);
    }

    @Test
    public void testToLocale_Empty() {
        assertNull(StringConversions.toLocale("", CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 26. toZoneId
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZoneId_ValidIANA() {
        ZoneId zid = StringConversions.toZoneId("America/New_York", CONVERTER);
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test
    public void testToZoneId_ValidShort() {
        ZoneId zid = StringConversions.toZoneId("GMT+2", CONVERTER);
        // GMT+2 is interpreted via TimeZone fallback
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneId_Invalid() {
        StringConversions.toZoneId("Not/A_Zone", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 27. toZoneOffset
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZoneOffset_Valid() {
        ZoneOffset offset = StringConversions.toZoneOffset("+02:00", CONVERTER);
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffset_Invalid() {
        StringConversions.toZoneOffset("invalid-offset", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 28. toOffsetDateTime and toOffsetTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_Valid() {
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2023-01-01T10:15:30+02:00", CONVERTER);
        assertEquals(OffsetDateTime.parse("2023-01-01T10:15:30+02:00"), odt);
    }

    @Test
    public void testToOffsetTime_ValidISO() {
        OffsetTime ot = StringConversions.toOffsetTime("12:30:45+01:00", CONVERTER);
        assertEquals(OffsetTime.parse("12:30:45+01:00"), ot);
    }

    @Test
    public void testToOffsetTime_FallbackViaOffsetDateTime() {
        // Provide a full datetime string; method should fallback to OffsetDateTime parsing.
        OffsetTime ot = StringConversions.toOffsetTime("2023-03-01T08:00:00+03:00", CONVERTER);
        assertEquals(OffsetTime.of(8, 0, 0, 0, ZoneOffset.ofHours(3)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_Invalid() {
        StringConversions.toOffsetTime("not-a-time", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 29. toInstant
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInstant_Valid() {
        Instant instant = StringConversions.toInstant("2023-01-01T00:00:00Z", CONVERTER);
        assertEquals(Instant.parse("2023-01-01T00:00:00Z"), instant);
    }

    @Test
    public void testToInstant_Null() {
        assertNull(StringConversions.toInstant("", CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 30. toYear
     * ---------------------------------------------------------------------- */
    @Test
    public void testToYear_ValidFourDigit() {
        Year y = StringConversions.toYear("2022", CONVERTER);
        assertEquals(Year.of(2022), y);
    }

    @Test
    public void testToYear_FromZonedDateTime() {
        // Pass a full ISO date; method should extract the year from ZonedDateTime.
        Year y = StringConversions.toYear("2025-07-15T12:00:00Z", CONVERTER);
        assertEquals(Year.of(2025), y);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYear_Invalid() {
        StringConversions.toYear("not-a-year", CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * 31. toTimeZone
     * ---------------------------------------------------------------------- */
    @Test
    public void testToTimeZone_Valid() {
        TimeZone tz = StringConversions.toTimeZone("UTC", CONVERTER);
        assertEquals(TimeZone.getTimeZone("UTC"), tz);
    }

    @Test
    public void testToTimeZone_NullOrEmpty() {
        assertNull(StringConversions.toTimeZone(null, CONVERTER));
        assertNull(StringConversions.toTimeZone("", CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 32. toCalendar
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar_Valid() {
        Calendar cal = StringConversions.toCalendar("2023-01-01T12:00:00Z", CONVERTER);
        assertNotNull(cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(0, cal.get(Calendar.MONTH)); // January = 0
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testToCalendar_Null() {
        assertNull(StringConversions.toCalendar("", CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 33. toLocalDate / toLocalDateTime / toLocalTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_Valid() {
        LocalDate ld = StringConversions.toLocalDate("2022-12-31T23:59:59Z", CONVERTER);
        assertEquals(LocalDate.of(2022, 12, 31), ld);
    }

    @Test
    public void testToLocalDateTime_Valid() {
        LocalDateTime ldt = StringConversions.toLocalDateTime("2022-12-31T23:59:59Z", CONVERTER);
        assertEquals(LocalDateTime.ofInstant(Instant.parse("2022-12-31T23:59:59Z"), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalTime_Valid() {
        LocalTime lt = StringConversions.toLocalTime("12:34:56", CONVERTER);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    @Test
    public void testToLocalTime_FallbackViaZoned() {
        LocalTime lt = StringConversions.toLocalTime("2023-01-01T08:15:30Z", CONVERTER);
        assertEquals(LocalTime.of(8, 15, 30), lt);
    }

    @Test
    public void testToLocalTime_Null() {
        assertNull(StringConversions.toLocalTime("", CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * 34. toSqlDate / toTimestamp
     * ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_Valid() {
        java.sql.Date sqlDate = StringConversions.toSqlDate("2023-03-10T00:00:00Z", CONVERTER);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2023, 3, 10)), sqlDate);
    }

    @Test
    public void testToTimestamp_Valid() {
        Timestamp ts = StringConversions.toTimestamp("2023-03-10T12:34:56Z", CONVERTER);
        assertEquals(Instant.parse("2023-03-10T12:34:56Z").toEpochMilli(), ts.getTime());
    }

    @Test
    public void testToSqlDate_Null() {
        assertNull(StringConversions.toSqlDate("", CONVERTER));
    }

    @Test
    public void testToTimestamp_Null() {
        assertNull(StringConversions.toTimestamp("", CONVERTER));
    }
}
