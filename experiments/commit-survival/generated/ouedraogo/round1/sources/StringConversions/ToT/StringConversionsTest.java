package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class StringConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Mock Converter and its options – only the methods used inside StringConversions need stubbing
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);

        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getClassLoader()).thenReturn(Thread.currentThread().getContextClassLoader());
        when(mockOptions.getCharset()).thenReturn(Charset.forName("UTF-8"));
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

    /* -------------------------------------------------
       1. asString
       ------------------------------------------------- */
    @Test
    public void testAsString_NullAndNonNull() {
        assertNull(StringConversions.asString(null));
        assertEquals("hello", StringConversions.asString("hello"));
        assertEquals("123", StringConversions.asString(123));
    }

    /* -------------------------------------------------
       2. toByte
       ------------------------------------------------- */
    @Test
    public void testToByte_Typical() {
        assertEquals(Byte.valueOf((byte) 5), StringConversions.toByte("5", mockConverter));
    }

    @Test
    public void testToByte_EmptyStringReturnsZero() {
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte("", mockConverter));
    }

    @Test
    public void testToByte_DecimalWithinRange() {
        // 1.9 should be rounded down to 1
        assertEquals(Byte.valueOf((byte) 1), StringConversions.toByte("1.9", mockConverter));
    }

    @Test
    public void testToByte_OutOfRangeThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toByte("128", mockConverter);
    }

    /* -------------------------------------------------
       3. toShort
       ------------------------------------------------- */
    @Test
    public void testToShort_Typical() {
        assertEquals(Short.valueOf((short) 12345), StringConversions.toShort("12345", mockConverter));
    }

    @Test
    public void testToShort_EmptyStringReturnsZero() {
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort("", mockConverter));
    }

    @Test
    public void testToShort_DecimalWithinRange() {
        assertEquals(Short.valueOf((short) 2), StringConversions.toShort("2.7", mockConverter));
    }

    @Test
    public void testToShort_OutOfRangeThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toShort("40000", mockConverter); // exceeds Short.MAX_VALUE
    }

    /* -------------------------------------------------
       4. toInt
       ------------------------------------------------- */
    @Test
    public void testToInt_Typical() {
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", mockConverter));
    }

    @Test
    public void testToInt_EmptyStringReturnsZero() {
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", mockConverter));
    }

    @Test
    public void testToInt_DecimalWithinRange() {
        assertEquals(Integer.valueOf(3), StringConversions.toInt("3.9", mockConverter));
    }

    @Test
    public void testToInt_OutOfRangeThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toInt("3000000000", mockConverter); // > Integer.MAX_VALUE
    }

    /* -------------------------------------------------
       5. toLong
       ------------------------------------------------- */
    @Test
    public void testToLong_Typical() {
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", mockConverter));
    }

    @Test
    public void testToLong_EmptyStringReturnsZero() {
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", mockConverter));
    }

    @Test
    public void testToLong_DecimalWithinRange() {
        assertEquals(Long.valueOf(9L), StringConversions.toLong("9.9", mockConverter));
    }

    @Test
    public void testToLong_OutOfRangeThrows() {
        thrown.expect(IllegalArgumentException.class);
        // Long.MAX_VALUE + 1
        String big = new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE).toPlainString();
        StringConversions.toLong(big, mockConverter);
    }

    /* -------------------------------------------------
       6. toFloat
       ------------------------------------------------- */
    @Test
    public void testToFloat_Typical() {
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", mockConverter));
    }

    @Test
    public void testToFloat_EmptyStringReturnsZero() {
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", mockConverter));
    }

    @Test
    public void testToFloat_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toFloat("not-a-float", mockConverter);
    }

    /* -------------------------------------------------
       7. toDouble
       ------------------------------------------------- */
    @Test
    public void testToDouble_Typical() {
        assertEquals(Double.valueOf(2.71828), StringConversions.toDouble("2.71828", mockConverter));
    }

    @Test
    public void testToDouble_EmptyStringReturnsZero() {
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", mockConverter));
    }

    @Test
    public void testToDouble_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toDouble("NaNstring", mockConverter);
    }

    /* -------------------------------------------------
       8. toAtomicBoolean
       ------------------------------------------------- */
    @Test
    public void testToAtomicBoolean_VariousTrueValues() {
        assertTrue(StringConversions.toAtomicBoolean("true", mockConverter).get());
        assertTrue(StringConversions.toAtomicBoolean("TRUE", mockConverter).get());
        assertTrue(StringConversions.toAtomicBoolean("t", mockConverter).get());
        assertTrue(StringConversions.toAtomicBoolean("1", mockConverter).get());
        assertTrue(StringConversions.toAtomicBoolean("y", mockConverter).get());
        assertTrue(StringConversions.toAtomicBoolean("\"true\"", mockConverter).get());
    }

    @Test
    public void testToAtomicBoolean_FalseValues() {
        assertFalse(StringConversions.toAtomicBoolean("false", mockConverter).get());
        assertFalse(StringConversions.toAtomicBoolean("FALSE", mockConverter).get());
        assertFalse(StringConversions.toAtomicBoolean("0", mockConverter).get());
        assertFalse(StringConversions.toAtomicBoolean("no", mockConverter).get());
    }

    /* -------------------------------------------------
       9. toAtomicInteger & toAtomicLong
       ------------------------------------------------- */
    @Test
    public void testToAtomicInteger() {
        assertEquals(42, StringConversions.toAtomicInteger("42", mockConverter).get());
    }

    @Test
    public void testToAtomicLong() {
        assertEquals(999L, StringConversions.toAtomicLong("999", mockConverter).get());
    }

    /* -------------------------------------------------
       10. toBoolean
       ------------------------------------------------- */
    @Test
    public void testToBoolean_ExactMatches() {
        assertTrue(StringConversions.toBoolean("true", mockConverter));
        assertFalse(StringConversions.toBoolean("false", mockConverter));
    }

    @Test
    public void testToBoolean_IgnoresCaseAndShorthand() {
        assertTrue(StringConversions.toBoolean("TrUe", mockConverter));
        assertTrue(StringConversions.toBoolean("t", mockConverter));
        assertTrue(StringConversions.toBoolean("1", mockConverter));
        assertTrue(StringConversions.toBoolean("y", mockConverter));
        assertTrue(StringConversions.toBoolean("\"true\"", mockConverter));
        assertFalse(StringConversions.toBoolean("f", mockConverter));
        assertFalse(StringConversions.toBoolean("0", mockConverter));
    }

    /* -------------------------------------------------
       11. toCharacter
       ------------------------------------------------- */
    @Test
    public void testToCharacter_EmptyReturnsZero() {
        assertEquals((char)0, StringConversions.toCharacter("", mockConverter));
    }

    @Test
    public void testToCharacter_SingleChar() {
        assertEquals('Z', StringConversions.toCharacter("Z", mockConverter));
    }

    @Test
    public void testToCharacter_NumericString() {
        assertEquals('A', StringConversions.toCharacter("65", mockConverter));
    }

    @Test
    public void testToCharacter_UnicodeEscape() {
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", mockConverter));
    }

    @Test
    public void testToCharacter_InvalidNumericThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toCharacter("999999999999999999999", mockConverter);
    }

    @Test
    public void testToCharacter_InvalidUnicodeThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toCharacter("\\uXYZ", mockConverter);
    }

    /* -------------------------------------------------
       12. toBigInteger
       ------------------------------------------------- */
    @Test
    public void testToBigInteger_Typical() {
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", mockConverter));
    }

    @Test
    public void testToBigInteger_EmptyReturnsZero() {
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", mockConverter));
    }

    @Test
    public void testToBigInteger_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toBigInteger("not-a-number", mockConverter);
    }

    /* -------------------------------------------------
       13. toBigDecimal
       ------------------------------------------------- */
    @Test
    public void testToBigDecimal_Typical() {
        assertEquals(new BigDecimal("3.14159"), StringConversions.toBigDecimal("3.14159", mockConverter));
    }

    @Test
    public void testToBigDecimal_EmptyReturnsZero() {
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", mockConverter));
    }

    @Test
    public void testToBigDecimal_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toBigDecimal("abc", mockConverter);
    }

    /* -------------------------------------------------
       14. toURL
       ------------------------------------------------- */
    @Test
    public void testToURL_Typical() throws Exception {
        URL url = StringConversions.toURL("https://example.com/path", mockConverter);
        assertEquals("https", url.getProtocol());
        assertEquals("example.com", url.getHost());
        assertEquals("/path", url.getPath());
    }

    @Test
    public void testToURL_EmptyReturnsNull() {
        assertNull(StringConversions.toURL("", mockConverter));
    }

    @Test
    public void testToURL_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toURL("ht!tp://bad url", mockConverter);
    }

    /* -------------------------------------------------
       15. toURI
       ------------------------------------------------- */
    @Test
    public void testToURI_Typical() {
        URI uri = StringConversions.toURI("urn:example:test", mockConverter);
        assertEquals("urn", uri.getScheme());
        assertEquals("example:test", uri.getSchemeSpecificPart());
    }

    @Test
    public void testToURI_EmptyReturnsNull() {
        assertNull(StringConversions.toURI("", mockConverter));
    }

    /* -------------------------------------------------
       16. enumToString
       ------------------------------------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, mockConverter));
        assertEquals("TWO", StringConversions.enumToString(SampleEnum.TWO, mockConverter));
    }

    /* -------------------------------------------------
       17. toUUID
       ------------------------------------------------- */
    @Test
    public void testToUUID_Typical() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, StringConversions.toUUID(uuid.toString(), mockConverter));
    }

    @Test
    public void testToUUID_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toUUID("not-a-uuid", mockConverter);
    }

    /* -------------------------------------------------
       18. toDuration
       ------------------------------------------------- */
    @Test
    public void testToDuration_Typical() {
        Duration d = StringConversions.toDuration("PT2H30M", mockConverter);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d);
    }

    @Test
    public void testToDuration_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toDuration("2 days", mockConverter);
    }

    /* -------------------------------------------------
       19. toClass
       ------------------------------------------------- */
    @Test
    public void testToClass_Typical() {
        Class<?> cls = StringConversions.toClass("java.lang.String", mockConverter);
        assertEquals(String.class, cls);
    }

    @Test
    public void testToClass_NotFoundThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toClass("com.nonexistent.FooBar", mockConverter);
    }

    /* -------------------------------------------------
       20. toMonthDay
       ------------------------------------------------- */
    @Test
    public void testToMonthDay_ISOParse() {
        MonthDay md = StringConversions.toMonthDay("--12-25", mockConverter);
        assertEquals(MonthDay.of(12, 25), md);
    }

    @Test
    public void testToMonthDay_MMdPattern() {
        MonthDay md = StringConversions.toMonthDay("3.14", mockConverter);
        assertEquals(MonthDay.of(3, 14), md);
    }

    @Test
    public void testToMonthDay_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toMonthDay("invalid", mockConverter);
    }

    /* -------------------------------------------------
       21. toYearMonth
       ------------------------------------------------- */
    @Test
    public void testToYearMonth_ISOParse() {
        YearMonth ym = StringConversions.toYearMonth("2023-07", mockConverter);
        assertEquals(YearMonth.of(2023, 7), ym);
    }

    @Test
    public void testToYearMonth_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toYearMonth("2023/07", mockConverter);
    }

    /* -------------------------------------------------
       22. toPeriod
       ------------------------------------------------- */
    @Test
    public void testToPeriod_Typical() {
        Period p = StringConversions.toPeriod("P1Y2M3D", mockConverter);
        assertEquals(Period.of(1, 2, 3), p);
    }

    @Test
    public void testToPeriod_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toPeriod("not-a-period", mockConverter);
    }

    /* -------------------------------------------------
       23. toDate / toSqlDate / toTimestamp
       ------------------------------------------------- */
    @Test
    public void testToDate_FromISOInstant() {
        Date date = StringConversions.toDate("2020-01-02T03:04:05Z", mockConverter);
        Instant expected = Instant.parse("2020-01-02T03:04:05Z");
        assertEquals(Date.from(expected), date);
    }

    @Test
    public void testToSqlDate() {
        java.sql.Date sqlDate = StringConversions.toSqlDate("2020-01-02T00:00:00Z", mockConverter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2020, 1, 2)), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Timestamp ts = StringConversions.toTimestamp("2020-01-02T03:04:05Z", mockConverter);
        assertEquals(Timestamp.from(Instant.parse("2020-01-02T03:04:05Z")), ts);
    }

    /* -------------------------------------------------
       24. toTimeZone
       ------------------------------------------------- */
    @Test
    public void testToTimeZone_Typical() {
        TimeZone tz = StringConversions.toTimeZone("America/New_York", mockConverter);
        assertEquals(TimeZone.getTimeZone("America/New_York").getID(), tz.getID());
    }

    @Test
    public void testToTimeZone_NullOrEmptyReturnsNull() {
        assertNull(StringConversions.toTimeZone(null, mockConverter));
        assertNull(StringConversions.toTimeZone("   ", mockConverter));
    }

    /* -------------------------------------------------
       25. toCalendar
       ------------------------------------------------- */
    @Test
    public void testToCalendar() {
        Calendar cal = StringConversions.toCalendar("2021-12-31T23:59:59Z", mockConverter);
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(12, cal.get(Calendar.MONTH) + 1); // MONTH is zero‑based
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(59, cal.get(Calendar.MINUTE));
        assertEquals(59, cal.get(Calendar.SECOND));
    }

    /* -------------------------------------------------
       26. toLocalDate / toLocalDateTime / toLocalTime
       ------------------------------------------------- */
    @Test
    public void testToLocalDate() {
        LocalDate ld = StringConversions.toLocalDate("2022-08-15T00:00:00Z", mockConverter);
        assertEquals(LocalDate.of(2022, 8, 15), ld);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = StringConversions.toLocalDateTime("2022-08-15T12:34:56Z", mockConverter);
        assertEquals(LocalDateTime.of(2022, 8, 15, 12, 34, 56), ldt);
    }

    @Test
    public void testToLocalTime_ExactParse() {
        LocalTime lt = StringConversions.toLocalTime("12:34:56", mockConverter);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    @Test
    public void testToLocalTime_FromZonedDateTime() {
        LocalTime lt = StringConversions.toLocalTime("2022-08-15T12:34:56Z", mockConverter);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    /* -------------------------------------------------
       27. toLocale
       ------------------------------------------------- */
    @Test
    public void testToLocale_Typical() {
        Locale loc = StringConversions.toLocale("en-US", mockConverter);
        assertEquals(Locale.forLanguageTag("en-US"), loc);
    }

    @Test
    public void testToLocale_EmptyReturnsNull() {
        assertNull(StringConversions.toLocale("", mockConverter));
    }

    /* -------------------------------------------------
       28. toZonedDateTime
       ------------------------------------------------- */
    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = StringConversions.toZonedDateTime("2022-01-01T10:20:30+02:00", mockConverter);
        assertEquals(ZonedDateTime.parse("2022-01-01T10:20:30+02:00"), zdt);
    }

    /* -------------------------------------------------
       29. toZoneId
       ------------------------------------------------- */
    @Test
    public void testToZoneId_ValidId() {
        ZoneId zid = StringConversions.toZoneId("Europe/Paris", mockConverter);
        assertEquals(ZoneId.of("Europe/Paris"), zid);
    }

    @Test
    public void testToZoneId_FallbackToTimeZone() {
        // "GMT+2" is not a ZoneId, but TimeZone can handle it
        ZoneId zid = StringConversions.toZoneId("GMT+2", mockConverter);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid);
    }

    @Test
    public void testToZoneId_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toZoneId("not-a-zone", mockConverter);
    }

    /* -------------------------------------------------
       30. toZoneOffset
       ------------------------------------------------- */
    @Test
    public void testToZoneOffset_Typical() {
        ZoneOffset offset = StringConversions.toZoneOffset("+02:00", mockConverter);
        assertEquals(ZoneOffset.ofHours(2), offset);
    }

    @Test
    public void testToZoneOffset_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toZoneOffset("invalid", mockConverter);
    }

    /* -------------------------------------------------
       31. toOffsetDateTime / toOffsetTime
       ------------------------------------------------- */
    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2022-03-04T05:06:07+01:00", mockConverter);
        assertEquals(OffsetDateTime.parse("2022-03-04T05:06:07+01:00"), odt);
    }

    @Test
    public void testToOffsetTime_ExactParse() {
        OffsetTime ot = StringConversions.toOffsetTime("12:34:56+02:00", mockConverter);
        assertEquals(OffsetTime.parse("12:34:56+02:00"), ot);
    }

    @Test
    public void testToOffsetTime_FromOffsetDateTimeFallback() {
        OffsetTime ot = StringConversions.toOffsetTime("2022-03-04T12:00:00+03:00", mockConverter);
        assertEquals(OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(3)), ot);
    }

    @Test
    public void testToOffsetTime_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toOffsetTime("not-a-time", mockConverter);
    }

    /* -------------------------------------------------
       32. toInstant
       ------------------------------------------------- */
    @Test
    public void testToInstant() {
        Instant instant = StringConversions.toInstant("2020-01-01T00:00:00Z", mockConverter);
        assertEquals(Instant.parse("2020-01-01T00:00:00Z"), instant);
    }

    /* -------------------------------------------------
       33. toCharArray / toCharacterArray / toCharBuffer
       ------------------------------------------------- */
    @Test
    public void testToCharArray_Typical() {
        char[] arr = StringConversions.toCharArray("abc", mockConverter);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, arr);
    }

    @Test
    public void testToCharArray_EmptyReturnsEmptyArray() {
        assertArrayEquals(new char[0], StringConversions.toCharArray("", mockConverter));
    }

    @Test
    public void testToCharacterArray_Typical() {
        Character[] arr = StringConversions.toCharacterArray("xy", mockConverter);
        assertArrayEquals(new Character[]{'x', 'y'}, arr);
    }

    @Test
    public void testToCharBuffer() {
        CharBuffer cb = StringConversions.toCharBuffer("buffer", mockConverter);
        assertEquals("buffer", cb.toString());
    }

    /* -------------------------------------------------
       34. toByteArray / toByteBuffer
       ------------------------------------------------- */
    @Test
    public void testToByteArray_Typical() {
        byte[] bytes = StringConversions.toByteArray("hello", mockConverter);
        assertArrayEquals("hello".getBytes(Charset.forName("UTF-8")), bytes);
    }

    @Test
    public void testToByteArray_EmptyReturnsEmptyArray() {
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", mockConverter));
    }

    @Test
    public void testToByteBuffer() {
        ByteBuffer bb = StringConversions.toByteBuffer("data", mockConverter);
        assertArrayEquals("data".getBytes(Charset.forName("UTF-8")), bb.array());
    }

    /* -------------------------------------------------
       35. toString / toStringBuffer / toStringBuilder
       ------------------------------------------------- */
    @Test
    public void testToString_Typical() {
        assertEquals("test", StringConversions.toString("test", mockConverter));
        assertNull(StringConversions.toString(null, mockConverter));
    }

    @Test
    public void testToStringBuffer() {
        StringBuffer sb = StringConversions.toStringBuffer("buf", mockConverter);
        assertEquals(new StringBuffer("buf").toString(), sb.toString());
        assertNull(StringConversions.toStringBuffer(null, mockConverter));
    }

    @Test
    public void testToStringBuilder() {
        StringBuilder sb = StringConversions.toStringBuilder("builder", mockConverter);
        assertEquals(new StringBuilder("builder").toString(), sb.toString());
        assertNull(StringConversions.toStringBuilder(null, mockConverter));
    }

    /* -------------------------------------------------
       36. toYear
       ------------------------------------------------- */
    @Test
    public void testToYear_Typical() {
        Year y = StringConversions.toYear("2025", mockConverter);
        assertEquals(Year.of(2025), y);
    }

    @Test
    public void testToYear_TrimAndParse() {
        Year y = StringConversions.toYear("  1999  ", mockConverter);
        assertEquals(Year.of(1999), y);
    }

    @Test
    public void testToYear_FromZonedDateTimeFallback() {
        Year y = StringConversions.toYear("2020-06-15T00:00:00Z", mockConverter);
        assertEquals(Year.of(2020), y);
    }

    @Test
    public void testToYear_InvalidThrows() {
        thrown.expect(IllegalArgumentException.class);
        StringConversions.toYear("not-a-year", mockConverter);
    }
}
