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

    /* --------------------------------------------------------------
     * Helper to create a plain Converter instance used by most tests.
     * -------------------------------------------------------------- */
    private Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------- asString -------------------------- */
    @Test
    public void testAsString() {
        assertEquals("hello", StringConversions.asString("hello"));
        assertNull(StringConversions.asString(null));
        assertEquals("123", StringConversions.asString(123));
    }

    /* --------------------------- toByte --------------------------- */
    @Test
    public void testToByte_Normal() {
        Converter c = newConverter();
        assertEquals(Byte.valueOf((byte) 7), StringConversions.toByte("7", c));
    }

    @Test
    public void testToByte_EmptyString() {
        Converter c = newConverter();
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte("", c));
    }

    @Test
    public void testToByte_OutOfRangeFallsBackToLong() {
        Converter c = newConverter();
        // 130 is outside byte range, but within long range; should be cast to (byte)130 == -126
        assertEquals(Byte.valueOf((byte) -126), StringConversions.toByte("130", c));
    }

    @Test
    public void testToByte_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toByte("not-a-number", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a byte"));
        }
    }

    /* --------------------------- toShort -------------------------- */
    @Test
    public void testToShort_Normal() {
        Converter c = newConverter();
        assertEquals(Short.valueOf((short) 1234), StringConversions.toShort("1234", c));
    }

    @Test
    public void testToShort_EmptyString() {
        Converter c = newConverter();
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort("", c));
    }

    @Test
    public void testToShort_OutOfRange() {
        Converter c = newConverter();
        // 40000 > Short.MAX_VALUE, should be reduced via toLong then cast
        assertEquals(Short.valueOf((short) -25536), StringConversions.toShort("40000", c));
    }

    @Test
    public void testToShort_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toShort("abc", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a short"));
        }
    }

    /* ---------------------------- toInt --------------------------- */
    @Test
    public void testToInt_Normal() {
        Converter c = newConverter();
        assertEquals(Integer.valueOf(42), StringConversions.toInt("42", c));
    }

    @Test
    public void testToInt_EmptyString() {
        Converter c = newConverter();
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));
    }

    @Test
    public void testToInt_OutOfRange() {
        Converter c = newConverter();
        // value larger than Integer.MAX_VALUE, fallback via toLong then cast
        assertEquals(Integer.valueOf(-1), StringConversions.toInt("2147483648", c));
    }

    @Test
    public void testToInt_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toInt("12.34", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as an int"));
        }
    }

    /* ---------------------------- toLong -------------------------- */
    @Test
    public void testToLong_Normal() {
        Converter c = newConverter();
        assertEquals(Long.valueOf(123456789L), StringConversions.toLong("123456789", c));
    }

    @Test
    public void testToLong_EmptyString() {
        Converter c = newConverter();
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));
    }

    @Test
    public void testToLong_OutOfRangeThrows() {
        Converter c = newConverter();
        try {
            // value beyond Long.MAX_VALUE
            String tooBig = "9223372036854775808";
            StringConversions.toLong(tooBig, c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a long"));
        }
    }

    /* --------------------------- toFloat -------------------------- */
    @Test
    public void testToFloat_Normal() {
        Converter c = newConverter();
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", c));
    }

    @Test
    public void testToFloat_EmptyString() {
        Converter c = newConverter();
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));
    }

    @Test
    public void testToFloat_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toFloat("nanx", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a float"));
        }
    }

    /* --------------------------- toDouble -------------------------- */
    @Test
    public void testToDouble_Normal() {
        Converter c = newConverter();
        assertEquals(Double.valueOf(2.71828), StringConversions.toDouble("2.71828", c));
    }

    @Test
    public void testToDouble_EmptyString() {
        Converter c = newConverter();
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));
    }

    @Test
    public void testToDouble_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toDouble("oops", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a double"));
        }
    }

    /* ------------------------ toAtomicBoolean ---------------------- */
    @Test
    public void testToAtomicBoolean_True() {
        Converter c = newConverter();
        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
    }

    @Test
    public void testToAtomicBoolean_False() {
        Converter c = newConverter();
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());
    }

    /* ------------------------ toAtomicInteger ---------------------- */
    @Test
    public void testToAtomicInteger() {
        Converter c = newConverter();
        assertEquals(5, StringConversions.toAtomicInteger("5", c).get());
    }

    /* ------------------------ toAtomicLong ------------------------- */
    @Test
    public void testToAtomicLong() {
        Converter c = newConverter();
        assertEquals(123L, StringConversions.toAtomicLong("123", c).get());
    }

    /* --------------------------- toBoolean -------------------------- */
    @Test
    public void testToBoolean_VariousTrueValues() {
        Converter c = newConverter();
        assertTrue(StringConversions.toBoolean("true", c));
        assertTrue(StringConversions.toBoolean("TRUE", c));
        assertTrue(StringConversions.toBoolean("t", c));
        assertTrue(StringConversions.toBoolean("1", c));
        assertTrue(StringConversions.toBoolean("y", c));
        assertTrue(StringConversions.toBoolean("\"true\"", c));
    }

    @Test
    public void testToBoolean_VariousFalseValues() {
        Converter c = newConverter();
        assertFalse(StringConversions.toBoolean("false", c));
        assertFalse(StringConversions.toBoolean("FALSE", c));
        assertFalse(StringConversions.toBoolean("no", c));
        assertFalse(StringConversions.toBoolean("0", c));
    }

    /* --------------------------- toCharacter ------------------------ */
    @Test
    public void testToCharacter_EmptyString() {
        Converter c = newConverter();
        assertEquals('\0', StringConversions.toCharacter("", c));
    }

    @Test
    public void testToCharacter_SingleChar() {
        Converter c = newConverter();
        assertEquals('Z', StringConversions.toCharacter("Z", c));
    }

    @Test
    public void testToCharacter_NumericString() {
        Converter c = newConverter();
        assertEquals('A', StringConversions.toCharacter("65", c)); // 65 -> 'A'
    }

    @Test
    public void testToCharacter_UnicodeEscape() {
        Converter c = newConverter();
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", c));
    }

    @Test
    public void testToCharacter_InvalidUnicodeThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toCharacter("\\uXYZ", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid Unicode escape"));
        }
    }

    @Test
    public void testToCharacter_NonNumericNonUnicodeThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toCharacter("abc", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to parse"));
        }
    }

    /* -------------------------- toBigInteger ----------------------- */
    @Test
    public void testToBigInteger_Normal() {
        Converter c = newConverter();
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", c));
    }

    @Test
    public void testToBigInteger_EmptyString() {
        Converter c = newConverter();
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
    }

    @Test
    public void testToBigInteger_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toBigInteger("not-a-number", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a BigInteger"));
        }
    }

    /* -------------------------- toBigDecimal ----------------------- */
    @Test
    public void testToBigDecimal_Normal() {
        Converter c = newConverter();
        assertEquals(new BigDecimal("3.14159"), StringConversions.toBigDecimal("3.14159", c));
    }

    @Test
    public void testToBigDecimal_EmptyString() {
        Converter c = newConverter();
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
    }

    @Test
    public void testToBigDecimal_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toBigDecimal("abc", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not parseable as a BigDecimal"));
        }
    }

    /* ------------------------------ toURL -------------------------- */
    @Test
    public void testToURL_Normal() throws Exception {
        Converter c = newConverter();
        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals(new URL("http://example.com"), url);
    }

    @Test
    public void testToURL_EmptyStringReturnsNull() {
        Converter c = newConverter();
        assertNull(StringConversions.toURL("", c));
    }

    @Test
    public void testToURL_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toURL("ht!tp://bad", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert String"));
        }
    }

    /* ------------------------------ toURI -------------------------- */
    @Test
    public void testToURI_Normal() {
        Converter c = newConverter();
        URI uri = StringConversions.toURI("http://example.org/path", c);
        assertEquals(URI.create("http://example.org/path"), uri);
    }

    @Test
    public void testToURI_EmptyStringReturnsNull() {
        Converter c = newConverter();
        assertNull(StringConversions.toURI("", c));
    }

    /* --------------------------- enumToString ---------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        Converter c = newConverter();
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, c));
    }

    /* ------------------------------ toUUID -------------------------- */
    @Test
    public void testToUUID_Normal() {
        Converter c = newConverter();
        String uuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = StringConversions.toUUID(uuidStr, c);
        assertEquals(UUID.fromString(uuidStr), uuid);
    }

    @Test
    public void testToUUID_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toUUID("not-a-uuid", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to convert"));
        }
    }

    /* ---------------------------- toDuration ----------------------- */
    @Test
    public void testToDuration_Normal() {
        Converter c = newConverter();
        Duration d = StringConversions.toDuration("PT20.345S", c);
        assertEquals(Duration.ofSeconds(20, 345_000_000), d);
    }

    @Test
    public void testToDuration_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toDuration("20 seconds", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to parse"));
        }
    }

    /* ------------------------------ toClass -------------------------- */
    @Test
    public void testToClass_Valid() {
        Converter c = newConverter();
        Class<?> clazz = StringConversions.toClass("java.lang.String", c);
        assertEquals(String.class, clazz);
    }

    @Test
    public void testToClass_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toClass("non.existent.ClassName", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert String"));
        }
    }

    /* --------------------------- toMonthDay ------------------------ */
    @Test
    public void testToMonthDay_ISO() {
        Converter c = newConverter();
        MonthDay md = StringConversions.toMonthDay("--12-25", c);
        assertEquals(MonthDay.of(12, 25), md);
    }

    @Test
    public void testToMonthDay_MMDotD() {
        Converter c = newConverter();
        MonthDay md = StringConversions.toMonthDay("3.14", c);
        assertEquals(MonthDay.of(3, 14), md);
    }

    @Test
    public void testToMonthDay_FromZonedDateTime() {
        Converter c = newConverter();
        // DateUtilities parses many formats; we use a full ISO datetime
        String iso = "2022-07-04T10:15:30Z";
        MonthDay md = StringConversions.toMonthDay(iso, c);
        assertEquals(MonthDay.of(7, 4), md);
    }

    @Test
    public void testToMonthDay_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toMonthDay("invalid", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to extract Month-Day"));
        }
    }

    /* -------------------------- toYearMonth ------------------------ */
    @Test
    public void testToYearMonth_ISO() {
        Converter c = newConverter();
        YearMonth ym = StringConversions.toYearMonth("2023-05", c);
        assertEquals(YearMonth.of(2023, 5), ym);
    }

    @Test
    public void testToYearMonth_FromZonedDateTime() {
        Converter c = newConverter();
        YearMonth ym = StringConversions.toYearMonth("2021-12-31T23:59:59Z", c);
        assertEquals(YearMonth.of(2021, 12), ym);
    }

    @Test
    public void testToYearMonth_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toYearMonth("bad-month-year", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to extract Year-Month"));
        }
    }

    /* ---------------------------- toPeriod -------------------------- */
    @Test
    public void testToPeriod_Normal() {
        Converter c = newConverter();
        Period p = StringConversions.toPeriod("P2Y3M5D", c);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test
    public void testToPeriod_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toPeriod("2 years", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to parse"));
        }
    }

    /* ---------------------------- toDate ---------------------------- */
    @Test
    public void testToDate_FromISO() {
        Converter c = newConverter();
        Date d = StringConversions.toDate("2020-01-02T03:04:05Z", c);
        assertNotNull(d);
        Instant expected = Instant.parse("2020-01-02T03:04:05Z");
        assertEquals(Date.from(expected), d);
    }

    @Test
    public void testToDate_NullResultWhenParseFails() {
        Converter c = newConverter();
        // DateUtilities.parseDate returns null for unparsable strings (e.g., empty)
        assertNull(StringConversions.toDate("", c));
    }

    /* -------------------------- toSqlDate -------------------------- */
    @Test
    public void testToSqlDate_Normal() {
        Converter c = newConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("2021-06-15T00:00:00Z", c);
        assertEquals(java.sql.Date.valueOf("2021-06-15"), sqlDate);
    }

    @Test
    public void testToSqlDate_NullOnBadInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toSqlDate("not-a-date", c));
    }

    /* -------------------------- toTimestamp -------------------------- */
    @Test
    public void testToTimestamp_Normal() {
        Converter c = newConverter();
        Timestamp ts = StringConversions.toTimestamp("2022-12-31T23:59:59Z", c);
        assertEquals(Timestamp.from(Instant.parse("2022-12-31T23:59:59Z")), ts);
    }

    @Test
    public void testToTimestamp_NullOnBadInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toTimestamp("bad", c));
    }

    /* -------------------------- toTimeZone -------------------------- */
    @Test
    public void testToTimeZone_Normal() {
        Converter c = newConverter();
        TimeZone tz = StringConversions.toTimeZone("America/New_York", c);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);
    }

    @Test
    public void testToTimeZone_NullOnEmpty() {
        Converter c = newConverter();
        assertNull(StringConversions.toTimeZone("", c));
    }

    /* -------------------------- toCalendar -------------------------- */
    @Test
    public void testToCalendar_Normal() {
        Converter c = newConverter();
        Calendar cal = StringConversions.toCalendar("2023-03-10T12:30:00Z", c);
        assertNotNull(cal);
        // Calendar should represent the same instant in the converter's zone (default is system zone)
        ZonedDateTime zdt = StringConversions.toZonedDateTime("2023-03-10T12:30:00Z", c);
        ZonedDateTime expected = zdt.withZoneSameInstant(c.getOptions().getZoneId());
        assertEquals(expected.getYear(), cal.get(Calendar.YEAR));
        assertEquals(expected.getMonthValue() - 1, cal.get(Calendar.MONTH));
        assertEquals(expected.getDayOfMonth(), cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void testToCalendar_NullOnBadInput() {
        Converter c = newConverter();
        assertNull(StringConversions.toCalendar("not-a-date", c));
    }

    /* -------------------------- toLocalDate -------------------------- */
    @Test
    public void testToLocalDate_Normal() {
        Converter c = newConverter();
        LocalDate ld = StringConversions.toLocalDate("2024-02-29T00:00:00Z", c);
        assertEquals(LocalDate.of(2024, 2, 29), ld);
    }

    @Test
    public void testToLocalDate_NullOnBad() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocalDate("bad", c));
    }

    /* ------------------------ toLocalDateTime ----------------------- */
    @Test
    public void testToLocalDateTime_Normal() {
        Converter c = newConverter();
        LocalDateTime ldt = StringConversions.toLocalDateTime("2025-07-01T14:45:30Z", c);
        assertEquals(LocalDateTime.ofInstant(Instant.parse("2025-07-01T14:45:30Z"), ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToLocalDateTime_NullOnBad() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocalDateTime("bad", c));
    }

    /* -------------------------- toLocalTime -------------------------- */
    @Test
    public void testToLocalTime_ISO() {
        Converter c = newConverter();
        LocalTime lt = StringConversions.toLocalTime("13:45:20", c);
        assertEquals(LocalTime.of(13, 45, 20), lt);
    }

    @Test
    public void testToLocalTime_FromZonedDateTime() {
        Converter c = newConverter();
        LocalTime lt = StringConversions.toLocalTime("2022-01-01T08:15:30+02:00", c);
        assertEquals(LocalTime.of(8, 15, 30), lt);
    }

    @Test
    public void testToLocalTime_NullOnBad() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocalTime("not-a-time", c));
    }

    /* --------------------------- toLocale --------------------------- */
    @Test
    public void testToLocale_Normal() {
        Converter c = newConverter();
        Locale loc = StringConversions.toLocale("en-US", c);
        assertEquals(Locale.forLanguageTag("en-US"), loc);
    }

    @Test
    public void testToLocale_EmptyStringReturnsNull() {
        Converter c = newConverter();
        assertNull(StringConversions.toLocale("", c));
    }

    /* -------------------------- toZonedDateTime --------------------- */
    @Test
    public void testToZonedDateTime_Normal() {
        Converter c = newConverter();
        ZonedDateTime zdt = StringConversions.toZonedDateTime("2023-11-05T01:30:00-04:00", c);
        assertEquals(ZonedDateTime.parse("2023-11-05T01:30:00-04:00"), zdt);
    }

    @Test
    public void testToZonedDateTime_NullOnBad() {
        Converter c = newConverter();
        assertNull(StringConversions.toZonedDateTime("bad-date", c));
    }

    /* --------------------------- toZoneId --------------------------- */
    @Test
    public void testToZoneId_ValidId() {
        Converter c = newConverter();
        ZoneId zid = StringConversions.toZoneId("Europe/Paris", c);
        assertEquals(ZoneId.of("Europe/Paris"), zid);
    }

    @Test
    public void testToZoneId_FallbackToTimeZone() {
        Converter c = newConverter();
        // "GMT+2" is not a ZoneId but TimeZone can parse it
        ZoneId zid = StringConversions.toZoneId("GMT+2", c);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid);
    }

    @Test
    public void testToZoneId_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toZoneId("unknown/zone", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unknown time-zone ID"));
        }
    }

    /* -------------------------- toZoneOffset ------------------------ */
    @Test
    public void testToZoneOffset_Valid() {
        Converter c = newConverter();
        ZoneOffset zo = StringConversions.toZoneOffset("+02:00", c);
        assertEquals(ZoneOffset.ofHours(2), zo);
    }

    @Test
    public void testToZoneOffset_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toZoneOffset("invalid", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unknown time-zone offset"));
        }
    }

    /* ------------------------ toOffsetDateTime ---------------------- */
    @Test
    public void testToOffsetDateTime_Normal() {
        Converter c = newConverter();
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2022-08-15T10:15:30+01:00", c);
        assertEquals(OffsetDateTime.parse("2022-08-15T10:15:30+01:00"), odt);
    }

    @Test
    public void testToOffsetDateTime_NullOnBad() {
        Converter c = newConverter();
        assertNull(StringConversions.toOffsetDateTime("bad", c));
    }

    /* -------------------------- toOffsetTime ------------------------- */
    @Test
    public void testToOffsetTime_ISO() {
        Converter c = newConverter();
        OffsetTime ot = StringConversions.toOffsetTime("12:34:56+02:00", c);
        assertEquals(OffsetTime.parse("12:34:56+02:00"), ot);
    }

    @Test
    public void testToOffsetTime_FallbackViaOffsetDateTime() {
        Converter c = newConverter();
        // Provide a full date-time; the method should fallback to OffsetDateTime then extract time
        OffsetTime ot = StringConversions.toOffsetTime("2021-12-01T09:30:00+03:00", c);
        assertEquals(OffsetTime.of(9, 30, 0, 0, ZoneOffset.ofHours(3)), ot);
    }

    @Test
    public void testToOffsetTime_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toOffsetTime("not-a-time", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to parse"));
        }
    }

    /* ---------------------------- toInstant -------------------------- */
    @Test
    public void testToInstant_Normal() {
        Converter c = newConverter();
        Instant inst = StringConversions.toInstant("2020-01-01T00:00:00Z", c);
        assertEquals(Instant.parse("2020-01-01T00:00:00Z"), inst);
    }

    @Test
    public void testToInstant_NullOnBad() {
        Converter c = newConverter();
        assertNull(StringConversions.toInstant("bad", c));
    }

    /* -------------------------- toCharArray -------------------------- */
    @Test
    public void testToCharArray_Normal() {
        Converter c = newConverter();
        char[] chars = StringConversions.toCharArray("abc", c);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, chars);
    }

    @Test
    public void testToCharArray_EmptyString() {
        Converter c = newConverter();
        assertArrayEquals(new char[0], StringConversions.toCharArray("", c));
    }

    /* ----------------------- toCharacterArray ----------------------- */
    @Test
    public void testToCharacterArray_Normal() {
        Converter c = newConverter();
        Character[] chars = StringConversions.toCharacterArray("Hi", c);
        assertArrayEquals(new Character[]{'H', 'i'}, chars);
    }

    /* -------------------------- toCharBuffer ------------------------ */
    @Test
    public void testToCharBuffer() {
        Converter c = newConverter();
        CharBuffer buf = StringConversions.toCharBuffer("buffer", c);
        assertEquals("buffer", buf.toString());
    }

    /* --------------------------- toByteArray ------------------------ */
    @Test
    public void testToByteArray_Normal() {
        Converter c = newConverter();
        byte[] bytes = StringConversions.toByteArray("AB", c);
        assertArrayEquals("AB".getBytes(c.getOptions().getCharset()), bytes);
    }

    @Test
    public void testToByteArray_EmptyOrNull() {
        Converter c = newConverter();
        assertArrayEquals(new byte[0], StringConversions.toByteArray("", c));
        assertArrayEquals(new byte[0], StringConversions.toByteArray(null, c));
    }

    /* --------------------------- toByteBuffer ----------------------- */
    @Test
    public void testToByteBuffer() {
        Converter c = newConverter();
        ByteBuffer buffer = StringConversions.toByteBuffer("data", c);
        assertArrayEquals("data".getBytes(c.getOptions().getCharset()), buffer.array());
    }

    /* ------------------------------ toString ------------------------ */
    @Test
    public void testToString_Normal() {
        Converter c = newConverter();
        assertEquals("hello", StringConversions.toString("hello", c));
    }

    @Test
    public void testToString_Null() {
        Converter c = newConverter();
        assertNull(StringConversions.toString(null, c));
    }

    /* -------------------------- toStringBuffer ---------------------- */
    @Test
    public void testToStringBuffer_Normal() {
        Converter c = newConverter();
        StringBuffer sb = StringConversions.toStringBuffer("buf", c);
        assertEquals("buf", sb.toString());
    }

    @Test
    public void testToStringBuffer_Null() {
        Converter c = newConverter();
        assertNull(StringConversions.toStringBuffer(null, c));
    }

    /* -------------------------- toStringBuilder --------------------- */
    @Test
    public void testToStringBuilder_Normal() {
        Converter c = newConverter();
        StringBuilder sb = StringConversions.toStringBuilder("builder", c);
        assertEquals("builder", sb.toString());
    }

    @Test
    public void testToStringBuilder_Null() {
        Converter c = newConverter();
        assertNull(StringConversions.toStringBuilder(null, c));
    }

    /* ------------------------------- toYear -------------------------- */
    @Test
    public void testToYear_Normal() {
        Converter c = newConverter();
        Year y = StringConversions.toYear("2020", c);
        assertEquals(Year.of(2020), y);
    }

    @Test
    public void testToYear_FallbackViaZonedDateTime() {
        Converter c = newConverter();
        Year y = StringConversions.toYear("2021-03-04T00:00:00Z", c);
        assertEquals(Year.of(2021), y);
    }

    @Test
    public void testToYear_InvalidThrows() {
        Converter c = newConverter();
        try {
            StringConversions.toYear("bad-year", c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unable to parse 4-digit year"));
        }
    }
}
