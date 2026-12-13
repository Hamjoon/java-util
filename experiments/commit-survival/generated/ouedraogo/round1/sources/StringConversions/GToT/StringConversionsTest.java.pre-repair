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

import static org.junit.Assert.*;

public class StringConversionsTest {

    /* --------------------------------------------------------------------- *
     *  Helper – a minimal Converter with default options                     *
     * --------------------------------------------------------------------- */
    private static Converter newConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // The default options provide a UTF‑8 charset and the system default ZoneId.
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------------- *
     *  1. asString                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("123", StringConversions.asString(123));
        assertEquals("true", StringConversions.asString(true));
    }

    /* --------------------------------------------------------------------- *
     *  2. toByte                                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void testToByte_basic() {
        Converter c = newConverter();
        assertEquals((byte) 0, (byte) StringConversions.toByte("", c));
        assertEquals((byte) 127, (byte) StringConversions.toByte("127", c));
        assertEquals((byte) -128, (byte) StringConversions.toByte("-128", c));
    }

    @Test
    public void testToByte_outOfRange_fallsBackToLong() {
        Converter c = newConverter();
        // 200 is outside byte range, should be parsed as long then cast
        assertEquals((byte) -56, (byte) StringConversions.toByte("200", c)); // 200 - 256 = -56
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByte_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toByte("not-a-number", c);
    }

    /* --------------------------------------------------------------------- *
     *  3. toShort                                                           *
     * --------------------------------------------------------------------- */
    @Test
    public void testToShort_basic() {
        Converter c = newConverter();
        assertEquals((short) 0, (short) StringConversions.toShort("", c));
        assertEquals((short) 32767, (short) StringConversions.toShort("32767", c));
        assertEquals((short) -32768, (short) StringConversions.toShort("-32768", c));
    }

    @Test
    public void testToShort_outOfRange_fallsBackToLong() {
        Converter c = newConverter();
        // 40000 is outside short range, wraps when cast
        assertEquals((short) 4464, (short) StringConversions.toShort("40000", c)); // 40000 - 65536 = -25536 => cast gives 4464
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToShort_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toShort("abc", c);
    }

    /* --------------------------------------------------------------------- *
     *  4. toInt                                                             *
     * --------------------------------------------------------------------- */
    @Test
    public void testToInt_basic() {
        Converter c = newConverter();
        assertEquals(0, (int) StringConversions.toInt("", c));
        assertEquals(12345, (int) StringConversions.toInt("12345", c));
        assertEquals(Integer.MAX_VALUE, (int) StringConversions.toInt(String.valueOf(Integer.MAX_VALUE), c));
        assertEquals(Integer.MIN_VALUE, (int) StringConversions.toInt(String.valueOf(Integer.MIN_VALUE), c));
    }

    @Test
    public void testToInt_outOfRange_fallsBackToLong() {
        Converter c = newConverter();
        // value larger than Integer.MAX_VALUE
        long big = (long) Integer.MAX_VALUE + 10L;
        assertEquals((int) big, (int) StringConversions.toInt(String.valueOf(big), c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToInt_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toInt("not-an-int", c);
    }

    /* --------------------------------------------------------------------- *
     *  5. toLong                                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void testToLong_basic() {
        Converter c = newConverter();
        assertEquals(0L, (long) StringConversions.toLong("", c));
        assertEquals(1234567890123L, (long) StringConversions.toLong("1234567890123", c));
        assertEquals(Long.MAX_VALUE, (long) StringConversions.toLong(String.valueOf(Long.MAX_VALUE), c));
        assertEquals(Long.MIN_VALUE, (long) StringConversions.toLong(String.valueOf(Long.MIN_VALUE), c));
    }

    @Test
    public void testToLong_decimalTruncates() {
        Converter c = newConverter();
        // "12.9" should be truncated to 12
        assertEquals(12L, (long) StringConversions.toLong("12.9", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLong_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toLong("not-a-long", c);
    }

    /* --------------------------------------------------------------------- *
     *  6. toFloat                                                           *
     * --------------------------------------------------------------------- */
    @Test
    public void testToFloat_basic() {
        Converter c = newConverter();
        assertEquals(0f, StringConversions.toFloat("", c), 0f);
        assertEquals(3.14f, StringConversions.toFloat("3.14", c), 0.00001f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToFloat_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toFloat("NaN!", c);
    }

    /* --------------------------------------------------------------------- *
     *  7. toDouble                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void testToDouble_basic() {
        Converter c = newConverter();
        assertEquals(0.0, StringConversions.toDouble("", c), 0.0);
        assertEquals(2.71828, StringConversions.toDouble("2.71828", c), 1e-10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDouble_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toDouble("xyz", c);
    }

    /* --------------------------------------------------------------------- *
     *  8. toAtomicBoolean                                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void testToAtomicBoolean() {
        Converter c = newConverter();
        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());
        assertTrue(StringConversions.toAtomicBoolean("1", c).get());
        assertTrue(StringConversions.toAtomicBoolean("y", c).get());
    }

    /* --------------------------------------------------------------------- *
     *  9. toAtomicInteger                                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void testToAtomicInteger() {
        Converter c = newConverter();
        assertEquals(0, StringConversions.toAtomicInteger("", c).get());
        assertEquals(42, StringConversions.toAtomicInteger("42", c).get());
    }

    /* --------------------------------------------------------------------- *
     * 10. toAtomicLong                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void testToAtomicLong() {
        Converter c = newConverter();
        assertEquals(0L, StringConversions.toAtomicLong("", c).get());
        assertEquals(123456L, StringConversions.toAtomicLong("123456", c).get());
    }

    /* --------------------------------------------------------------------- *
     * 11. toBoolean                                                         *
     * --------------------------------------------------------------------- */
    @Test
    public void testToBoolean_variants() {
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

    /* --------------------------------------------------------------------- *
     * 12. toCharacter                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void testToCharacter_basic() {
        Converter c = newConverter();
        assertEquals('\0', StringConversions.toCharacter("", c));
        assertEquals('A', StringConversions.toCharacter("A", c));
        assertEquals('Z', StringConversions.toCharacter("Z", c));
    }

    @Test
    public void testToCharacter_numericString() {
        Converter c = newConverter();
        assertEquals('A', StringConversions.toCharacter("65", c)); // ASCII 65 = 'A'
    }

    @Test
    public void testToCharacter_unicodeEscape() {
        Converter c = newConverter();
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", c)); // Greek capital omega
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_invalidUnicode() {
        Converter c = newConverter();
        StringConversions.toCharacter("\\uXYZ", c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacter_nonNumericNonUnicode() {
        Converter c = newConverter();
        StringConversions.toCharacter("abc", c);
    }

    /* --------------------------------------------------------------------- *
     * 13. toBigInteger                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_basic() {
        Converter c = newConverter();
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
        assertEquals(BigInteger.valueOf(12345L), StringConversions.toBigInteger("12345", c));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigInteger_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toBigInteger("not-a-number", c);
    }

    /* --------------------------------------------------------------------- *
     * 14. toBigDecimal                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void testToBigDecimal_basic() {
        Converter c = newConverter();
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
        assertEquals(new BigDecimal("3.1415"), StringConversions.toBigDecimal("3.1415", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigDecimal_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toBigDecimal("abc", c);
    }

    /* --------------------------------------------------------------------- *
     * 15. toURL                                                             *
     * --------------------------------------------------------------------- */
    @Test
    public void testToURL_basic() throws Exception {
        Converter c = newConverter();
        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());
    }

    @Test
    public void testToURL_emptyReturnsNull() {
        Converter c = newConverter();
        assertNull(StringConversions.toURL("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toURL("ht!tp:// bad url", c);
    }

    /* --------------------------------------------------------------------- *
     * 16. toURI                                                             *
     * --------------------------------------------------------------------- */
    @Test
    public void testToURI_basic() {
        Converter c = newConverter();
        URI uri = StringConversions.toURI("urn:example:test", c);
        assertEquals("urn", uri.getScheme());
        assertEquals("example:test", uri.getSchemeSpecificPart());
    }

    @Test
    public void testToURI_emptyReturnsNull() {
        Converter c = newConverter();
        assertNull(StringConversions.toURI("", c));
    }

    /* --------------------------------------------------------------------- *
     * 17. enumToString                                                      *
     * --------------------------------------------------------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        Converter c = newConverter();
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, c));
    }

    /* --------------------------------------------------------------------- *
     * 18. toUUID                                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void testToUUID_basic() {
        Converter c = newConverter();
        String uuidStr = "123e4567-e89b-12d3-a456-426614174000";
        UUID uuid = StringConversions.toUUID(uuidStr, c);
        assertEquals(UUID.fromString(uuidStr), uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toUUID("not-a-uuid", c);
    }

    /* --------------------------------------------------------------------- *
     * 19. toDuration                                                        *
     * --------------------------------------------------------------------- */
    @Test
    public void testToDuration_basic() {
        Converter c = newConverter();
        Duration d = StringConversions.toDuration("PT20.345S", c);
        assertEquals(Duration.ofMillis(20345), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDuration_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toDuration("not-a-duration", c);
    }

    /* --------------------------------------------------------------------- *
     * 20. toClass                                                           *
     * --------------------------------------------------------------------- */
    @Test
    public void testToClass_basic() {
        Converter c = newConverter();
        Class<?> cls = StringConversions.toClass("java.lang.String", c);
        assertEquals(String.class, cls);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClass_notFoundThrows() {
        Converter c = newConverter();
        StringConversions.toClass("non.existent.ClassName", c);
    }

    /* --------------------------------------------------------------------- *
     * 21. toMonthDay                                                        *
     * --------------------------------------------------------------------- */
    @Test
    public void testToMonthDay_iso() {
        Converter c = newConverter();
        MonthDay md = StringConversions.toMonthDay("--12-31", c);
        assertEquals(MonthDay.of(12, 31), md);
    }

    @Test
    public void testToMonthDay_mmddPattern() {
        Converter c = newConverter();
        MonthDay md = StringConversions.toMonthDay("3.5", c); // March 5
        assertEquals(MonthDay.of(3, 5), md);
    }

    @Test
    public void testToMonthDay_fromDateTime() {
        Converter c = newConverter();
        // Use a full ISO datetime; the utility will extract month and day.
        MonthDay md = StringConversions.toMonthDay("2022-07-15T10:15:30Z", c);
        assertEquals(MonthDay.of(7, 15), md);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToMonthDay_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toMonthDay("invalid-monthday", c);
    }

    /* --------------------------------------------------------------------- *
     * 22. toYearMonth                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void testToYearMonth_iso() {
        Converter c = newConverter();
        YearMonth ym = StringConversions.toYearMonth("2023-04", c);
        assertEquals(YearMonth.of(2023, 4), ym);
    }

    @Test
    public void testToYearMonth_fromDateTime() {
        Converter c = newConverter();
        YearMonth ym = StringConversions.toYearMonth("2021-11-30T23:59:59Z", c);
        assertEquals(YearMonth.of(2021, 11), ym);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearMonth_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toYearMonth("not-a-yearmonth", c);
    }

    /* --------------------------------------------------------------------- *
     * 23. toPeriod                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void testToPeriod_iso() {
        Converter c = newConverter();
        Period p = StringConversions.toPeriod("P2Y3M5D", c);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPeriod_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toPeriod("bad-period", c);
    }

    /* --------------------------------------------------------------------- *
     * 24. toDate                                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void testToDate_fromZonedDateTime() {
        Converter c = newConverter();
        Date date = StringConversions.toDate("2022-01-01T12:00:00Z", c);
        assertNotNull(date);
        // Verify epoch milliseconds match the expected instant
        Instant instant = Instant.parse("2022-01-01T12:00:00Z");
        assertEquals(Date.from(instant), date);
    }

    @Test
    public void testToDate_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toDate(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 25. toSqlDate                                                         *
     * --------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_basic() {
        Converter c = newConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("2022-12-31T00:00:00Z", c);
        assertEquals(java.sql.Date.valueOf("2022-12-31"), sqlDate);
    }

    @Test
    public void testToSqlDate_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toSqlDate("", c));
    }

    /* --------------------------------------------------------------------- *
     * 26. toTimestamp                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void testToTimestamp_basic() {
        Converter c = newConverter();
        Timestamp ts = StringConversions.toTimestamp("2022-12-31T23:59:59Z", c);
        assertEquals(Timestamp.from(Instant.parse("2022-12-31T23:59:59Z")), ts);
    }

    @Test
    public void testToTimestamp_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toTimestamp("", c));
    }

    /* --------------------------------------------------------------------- *
     * 27. toTimeZone                                                        *
     * --------------------------------------------------------------------- */
    @Test
    public void testToTimeZone_basic() {
        Converter c = newConverter();
        TimeZone tz = StringConversions.toTimeZone("GMT", c);
        assertEquals("GMT", tz.getID());
    }

    @Test
    public void testToTimeZone_nullOrEmpty() {
        Converter c = newConverter();
        assertNull(StringConversions.toTimeZone(null, c));
        assertNull(StringConversions.toTimeZone("", c));
    }

    /* --------------------------------------------------------------------- *
     * 28. toCalendar                                                        *
     * --------------------------------------------------------------------- */
    @Test
    public void testToCalendar_basic() {
        Converter c = newConverter();
        Calendar cal = StringConversions.toCalendar("2022-03-04T10:20:30Z", c);
        assertNotNull(cal);
        assertEquals(2022, cal.get(Calendar.YEAR));
        assertEquals(3, cal.get(Calendar.MONTH) + 1); // Calendar months are 0‑based
        assertEquals(4, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testToCalendar_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toCalendar(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 29. toLocalDate                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_basic() {
        Converter c = newConverter();
        LocalDate ld = StringConversions.toLocalDate("2022-08-15T00:00:00Z", c);
        assertEquals(LocalDate.of(2022, 8, 15), ld);
    }

    @Test
    public void testToLocalDate_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocalDate(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 30. toLocalDateTime                                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_basic() {
        Converter c = newConverter();
        LocalDateTime ldt = StringConversions.toLocalDateTime("2022-08-15T12:34:56Z", c);
        assertEquals(LocalDateTime.of(2022, 8, 15, 12, 34, 56), ldt);
    }

    @Test
    public void testToLocalDateTime_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocalDateTime(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 31. toLocalTime                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void testToLocalTime_iso() {
        Converter c = newConverter();
        LocalTime lt = StringConversions.toLocalTime("12:34:56", c);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    @Test
    public void testToLocalTime_fromZonedDateTime() {
        Converter c = newConverter();
        LocalTime lt = StringConversions.toLocalTime("2022-01-01T09:15:00Z", c);
        assertEquals(LocalTime.of(9, 15, 0), lt);
    }

    @Test
    public void testToLocalTime_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocalTime(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 32. toLocale                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void testToLocale_basic() {
        Converter c = newConverter();
        Locale locale = StringConversions.toLocale("en-US", c);
        assertEquals(Locale.forLanguageTag("en-US"), locale);
    }

    @Test
    public void testToLocale_emptyReturnsNull() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocale("", c));
    }

    /* --------------------------------------------------------------------- *
     * 33. toZonedDateTime                                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_basic() {
        Converter c = newConverter();
        ZonedDateTime zdt = StringConversions.toZonedDateTime("2022-12-31T23:59:59Z", c);
        assertEquals(ZonedDateTime.parse("2022-12-31T23:59:59Z"), zdt);
    }

    @Test
    public void testToZonedDateTime_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toZonedDateTime(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 34. toZoneId                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void testToZoneId_knownId() {
        Converter c = newConverter();
        ZoneId zid = StringConversions.toZoneId("America/New_York", c);
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test
    public void testToZoneId_fallbackToTimeZone() {
        Converter c = newConverter();
        // "GMT+2" is not a ZoneId name but is understood by TimeZone.
        ZoneId zid = StringConversions.toZoneId("GMT+2", c);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneId_unknownThrows() {
        Converter c = newConverter();
        StringConversions.toZoneId("this.is.not.a.zone", c);
    }

    /* --------------------------------------------------------------------- *
     * 35. toZoneOffset                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void testToZoneOffset_basic() {
        Converter c = newConverter();
        ZoneOffset zo = StringConversions.toZoneOffset("+02:00", c);
        assertEquals(ZoneOffset.ofHours(2), zo);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffset_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toZoneOffset("invalid", c);
    }

    /* --------------------------------------------------------------------- *
     * 36. toOffsetDateTime                                                  *
     * --------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_basic() {
        Converter c = newConverter();
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2022-01-01T10:00:00+01:00", c);
        assertEquals(OffsetDateTime.parse("2022-01-01T10:00:00+01:00"), odt);
    }

    @Test
    public void testToOffsetDateTime_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toOffsetDateTime(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 37. toOffsetTime                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void testToOffsetTime_iso() {
        Converter c = newConverter();
        OffsetTime ot = StringConversions.toOffsetTime("11:22:33+02:00", c);
        assertEquals(OffsetTime.parse("11:22:33+02:00"), ot);
    }

    @Test
    public void testToOffsetTime_fallbackViaOffsetDateTime() {
        Converter c = newConverter();
        // Not a pure OffsetTime string; fallback should succeed.
        OffsetTime ot = StringConversions.toOffsetTime("2022-01-01T10:15:30+03:00", c);
        assertEquals(OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(3)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toOffsetTime("bad-time", c);
    }

    /* --------------------------------------------------------------------- *
     * 38. toInstant                                                         *
     * --------------------------------------------------------------------- */
    @Test
    public void testToInstant_basic() {
        Converter c = newConverter();
        Instant instant = StringConversions.toInstant("2022-06-01T12:00:00Z", c);
        assertEquals(Instant.parse("2022-06-01T12:00:00Z"), instant);
    }

    @Test
    public void testToInstant_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toInstant(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 39. toCharArray                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void testToCharArray_basic() {
        Converter c = newConverter();
        char[] chars = StringConversions.toCharArray("abc", c);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars);
    }

    @Test
    public void testToCharArray_empty() {
        Converter c = newConverter();
        char[] chars = StringConversions.toCharArray("", c);
        assertArrayEquals(new char[0], chars);
    }

    /* --------------------------------------------------------------------- *
     * 40. toCharacterArray                                                  *
     * --------------------------------------------------------------------- */
    @Test
    public void testToCharacterArray_basic() {
        Converter c = newConverter();
        Character[] chars = StringConversions.toCharacterArray("xy", c);
        assertArrayEquals(new Character[]{'x', 'y'}, chars);
    }

    /* --------------------------------------------------------------------- *
     * 41. toCharBuffer                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void testToCharBuffer_basic() {
        Converter c = newConverter();
        CharBuffer buf = StringConversions.toCharBuffer("hello", c);
        assertEquals("hello", buf.toString());
    }

    /* --------------------------------------------------------------------- *
     * 42. toByteArray                                                       *
     * --------------------------------------------------------------------- */
    @Test
    public void testToByteArray_basic() throws Exception {
        Converter c = newConverter();
        byte[] bytes = StringConversions.toByteArray("abc", c);
        assertArrayEquals("abc".getBytes(c.getOptions().getCharset()), bytes);
    }

    @Test
    public void testToByteArray_nullOrEmpty() {
        Converter c = newConverter();
        assertArrayEquals(new byte[0], StringConversions.toByteArray(null, c));
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", c));
    }

    /* --------------------------------------------------------------------- *
     * 43. toByteBuffer                                                      *
     * --------------------------------------------------------------------- */
    @Test
    public void testToByteBuffer_basic() throws Exception {
        Converter c = newConverter();
        ByteBuffer buffer = StringConversions.toByteBuffer("data", c);
        assertArrayEquals("data".getBytes(c.getOptions().getCharset()), buffer.array());
    }

    /* --------------------------------------------------------------------- *
     * 44. toString                                                          *
     * --------------------------------------------------------------------- */
    @Test
    public void testToString_basic() {
        Converter c = newConverter();
        assertEquals("test", StringConversions.toString("test", c));
        assertNull(StringConversions.toString(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 45. toStringBuffer                                                    *
     * --------------------------------------------------------------------- */
    @Test
    public void testToStringBuffer_basic() {
        Converter c = newConverter();
        StringBuffer sb = StringConversions.toStringBuffer("buf", c);
        assertEquals("buf", sb.toString());
        assertNull(StringConversions.toStringBuffer(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 46. toStringBuilder                                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void testToStringBuilder_basic() {
        Converter c = newConverter();
        StringBuilder sb = StringConversions.toStringBuilder("builder", c);
        assertEquals("builder", sb.toString());
        assertNull(StringConversions.toStringBuilder(null, c));
    }

    /* --------------------------------------------------------------------- *
     * 47. toYear                                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void testToYear_iso() {
        Converter c = newConverter();
        Year y = StringConversions.toYear("2025", c);
        assertEquals(Year.of(2025), y);
    }

    @Test
    public void testToYear_fromZonedDateTime() {
        Converter c = newConverter();
        Year y = StringConversions.toYear("2023-12-31T23:59:59Z", c);
        assertEquals(Year.of(2023), y);
    }

    @Test
    public void testToYear_nullInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toYear(null, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYear_invalidThrows() {
        Converter c = newConverter();
        StringConversions.toYear("not-a-year", c);
    }
}
