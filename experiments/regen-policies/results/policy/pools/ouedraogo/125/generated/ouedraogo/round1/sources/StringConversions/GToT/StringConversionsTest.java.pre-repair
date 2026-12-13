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
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringConversionsTest {

    /** Helper to create a Converter with default options (no special configuration needed for these tests). */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /** Simple enum for enumToString tests. */
    private enum SampleEnum { ONE, TWO }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- asString --------------------------------- */
    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("hello", StringConversions.asString("hello"));
        assertEquals("123", StringConversions.asString(123));
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toByte ---------------------------------- */
    @Test
    public void testToByteBasicAndEdgeCases() {
        Converter c = createConverter();

        // empty string => 0
        assertEquals(Byte.valueOf((byte)0), StringConversions.toByte("", c));

        // valid byte string
        assertEquals(Byte.valueOf((byte)12), StringConversions.toByte("12", c));

        // out‑of‑range but numeric – should be handled via toLong and then cast
        assertEquals(Byte.valueOf((byte)127), StringConversions.toByte("127", c)); // max
        assertEquals(Byte.valueOf((byte)-128), StringConversions.toByte("-128", c)); // min

        // value outside byte range but within long range – should be clamped by exception
        try {
            StringConversions.toByte("200", c);
            fail("Expected IllegalArgumentException for value outside byte range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("outside"));
        }

        // non‑numeric string
        try {
            StringConversions.toByte("abc", c);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toShort --------------------------------- */
    @Test
    public void testToShortBasicAndEdgeCases() {
        Converter c = createConverter();

        assertEquals(Short.valueOf((short)0), StringConversions.toShort("", c));
        assertEquals(Short.valueOf((short)12345), StringConversions.toShort("12345", c));

        // out‑of‑range
        try {
            StringConversions.toShort("40000", c);
            fail("Expected IllegalArgumentException for value outside short range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("outside"));
        }

        // non‑numeric
        try {
            StringConversions.toShort("xyz", c);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toInt ----------------------------------- */
    @Test
    public void testToIntBasicAndEdgeCases() {
        Converter c = createConverter();

        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", c));

        // out‑of‑range (greater than Integer.MAX_VALUE)
        try {
            StringConversions.toInt("3000000000", c);
            fail("Expected IllegalArgumentException for value outside int range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("outside"));
        }

        // non‑numeric
        try {
            StringConversions.toInt("1.2.3", c);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toLong ---------------------------------- */
    @Test
    public void testToLongBasicAndEdgeCases() {
        Converter c = createConverter();

        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));
        assertEquals(Long.valueOf(9876543210L), StringConversions.toLong("9876543210", c));

        // non‑numeric
        try {
            StringConversions.toLong("notANumber", c);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toFloat --------------------------------- */
    @Test
    public void testToFloatBasicAndEdgeCases() {
        Converter c = createConverter();

        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", c));

        // invalid number
        try {
            StringConversions.toFloat("abc", c);
            fail("Expected IllegalArgumentException for invalid float");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toDouble -------------------------------- */
    @Test
    public void testToDoubleBasicAndEdgeCases() {
        Converter c = createConverter();

        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));
        assertEquals(Double.valueOf(2.71828), StringConversions.toDouble("2.71828", c));

        // invalid number
        try {
            StringConversions.toDouble("NaNish", c);
            fail("Expected IllegalArgumentException for invalid double");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toAtomicBoolean ------------------------ */
    @Test
    public void testToAtomicBoolean() {
        Converter c = createConverter();

        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());
        // non‑standard true values
        assertTrue(StringConversions.toAtomicBoolean("1", c).get());
        assertTrue(StringConversions.toAtomicBoolean("y", c).get());
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toAtomicInteger ------------------------ */
    @Test
    public void testToAtomicInteger() {
        Converter c = createConverter();

        AtomicInteger ai = StringConversions.toAtomicInteger("123", c);
        assertEquals(123, ai.get());
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toAtomicLong --------------------------- */
    @Test
    public void testToAtomicLong() {
        Converter c = createConverter();

        AtomicLong al = StringConversions.toAtomicLong("9876543210", c);
        assertEquals(9876543210L, al.get());
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toBoolean -------------------------------- */
    @Test
    public void testToBooleanVariousInputs() {
        Converter c = createConverter();

        assertTrue(StringConversions.toBoolean("true", c));
        assertFalse(StringConversions.toBoolean("false", c));
        assertTrue(StringConversions.toBoolean("TRUE", c));
        assertTrue(StringConversions.toBoolean("t", c));
        assertTrue(StringConversions.toBoolean("1", c));
        assertTrue(StringConversions.toBoolean("y", c));
        assertTrue(StringConversions.toBoolean("\"true\"", c));
        assertFalse(StringConversions.toBoolean("random", c));
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toCharacter ---------------------------- */
    @Test
    public void testToCharacterBasicAndEdgeCases() {
        Converter c = createConverter();

        // empty string => '\0'
        assertEquals('\0', StringConversions.toCharacter("", c));

        // single character
        assertEquals('A', StringConversions.toCharacter("A", c));

        // numeric string -> char code
        assertEquals('A', StringConversions.toCharacter("65", c));

        // unicode escape
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", c));

        // malformed unicode escape
        try {
            StringConversions.toCharacter("\\u123", c);
            fail("Expected IllegalArgumentException for malformed unicode escape");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Invalid Unicode escape"));
        }

        // non‑numeric, non‑unicode, multi‑char string
        try {
            StringConversions.toCharacter("ABC", c);
            fail("Expected IllegalArgumentException for non‑parseable character");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to parse"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toBigInteger --------------------------- */
    @Test
    public void testToBigIntegerBasicAndEdgeCases() {
        Converter c = createConverter();

        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
        assertEquals(new BigInteger("12345678901234567890"), StringConversions.toBigInteger("12345678901234567890", c));

        // invalid
        try {
            StringConversions.toBigInteger("notANumber", c);
            fail("Expected IllegalArgumentException for invalid BigInteger");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toBigDecimal --------------------------- */
    @Test
    public void testToBigDecimalBasicAndEdgeCases() {
        Converter c = createConverter();

        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
        assertEquals(new BigDecimal("12345.6789"), StringConversions.toBigDecimal("12345.6789", c));

        // invalid
        try {
            StringConversions.toBigDecimal("abc", c);
            fail("Expected IllegalArgumentException for invalid BigDecimal");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("parseable"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toURL ----------------------------------- */
    @Test
    public void testToURLValidAndInvalid() throws Exception {
        Converter c = createConverter();

        assertNull(StringConversions.toURL("", c));

        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());

        try {
            StringConversions.toURL("ht!tp://bad_url", c);
            fail("Expected IllegalArgumentException for malformed URL");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toURI ----------------------------------- */
    @Test
    public void testToURIValidAndEmpty() {
        Converter c = createConverter();

        assertNull(StringConversions.toURI("", c));

        URI uri = StringConversions.toURI("http://example.com/path", c);
        assertEquals("http", uri.getScheme());
        assertEquals("/path", uri.getPath());
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- enumToString ----------------------------- */
    @Test
    public void testEnumToString() {
        Converter c = createConverter();

        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, c));
        assertEquals("TWO", StringConversions.enumToString(SampleEnum.TWO, c));
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toUUID --------------------------------- */
    @Test
    public void testToUUIDValidAndInvalid() {
        Converter c = createConverter();

        String uuidStr = "123e4567-e89b-12d3-a456-426614174000";
        UUID uuid = StringConversions.toUUID(uuidStr, c);
        assertEquals(UUID.fromString(uuidStr), uuid);

        try {
            StringConversions.toUUID("not-a-uuid", c);
            fail("Expected IllegalArgumentException for malformed UUID");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to convert"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toDuration ----------------------------- */
    @Test
    public void testToDurationValidAndInvalid() {
        Converter c = createConverter();

        Duration d = StringConversions.toDuration("PT20.345S", c);
        assertEquals(Duration.ofMillis(20345), d);

        try {
            StringConversions.toDuration("not-a-duration", c);
            fail("Expected IllegalArgumentException for bad duration");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to parse"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toClass -------------------------------- */
    @Test
    public void testToClassValidAndInvalid() {
        Converter c = createConverter();

        Class<?> clazz = StringConversions.toClass("java.lang.String", c);
        assertEquals(String.class, clazz);

        try {
            StringConversions.toClass("non.existent.ClassName", c);
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- toMonthDay ------------------------------ */
    @Test
    public void testToMonthDayVariousInputs() {
        Converter c = createConverter();

        // ISO-8601
        assertEquals(MonthDay.of(12, 31), StringConversions.toMonthDay("12-31", c));

        // MM.DD pattern
        assertEquals(MonthDay.of(3, 5), StringConversions.toMonthDay("3.5", c));

        // From full date-time string
        assertEquals(MonthDay.of(7, 14), StringConversions.toMonthDay("2023-07-14T10:15:30Z", c));

        // Invalid format
        try {
            StringConversions.toMonthDay("invalid", c);
            fail("Expected IllegalArgumentException for bad month‑day");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to extract Month-Day"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- toYearMonth ----------------------------- */
    @Test
    public void testToYearMonthVariousInputs() {
        Converter c = createConverter();

        // ISO-8601 YearMonth
        assertEquals(YearMonth.of(2022, 11), StringConversions.toYearMonth("2022-11", c));

        // From full date-time string
        assertEquals(YearMonth.of(2023, 07), StringConversions.toYearMonth("2023-07-04T12:00:00Z", c));

        // Invalid
        try {
            StringConversions.toYearMonth("bad", c);
            fail("Expected IllegalArgumentException for bad year‑month");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to extract Year-Month"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toPeriod -------------------------------- */
    @Test
    public void testToPeriodValidAndInvalid() {
        Converter c = createConverter();

        Period p = StringConversions.toPeriod("P2Y3M5D", c);
        assertEquals(Period.of(2, 3, 5), p);

        try {
            StringConversions.toPeriod("not-a-period", c);
            fail("Expected IllegalArgumentException for malformed period");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to parse"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toDate --------------------------------- */
    @Test
    public void testToDateValidAndNull() {
        Converter c = createConverter();

        Date date = StringConversions.toDate("2023-01-01T00:00:00Z", c);
        assertNotNull(date);
        Instant instant = date.toInstant();
        assertEquals(Instant.parse("2023-01-01T00:00:00Z"), instant);

        // unparsable string yields null
        assertNull(StringConversions.toDate("not-a-date", c));
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toSqlDate -------------------------------- */
    @Test
    public void testToSqlDate() {
        Converter c = createConverter();

        java.sql.Date sqlDate = StringConversions.toSqlDate("2022-12-31T00:00:00Z", c);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 12, 31)), sqlDate);
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toTimestamp ------------------------------- */
    @Test
    public void testToTimestamp() {
        Converter c = createConverter();

        Timestamp ts = StringConversions.toTimestamp("2022-12-31T12:34:56Z", c);
        assertEquals(Instant.parse("2022-12-31T12:34:56Z").toEpochMilli(), ts.getTime());
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toTimeZone -------------------------------- */
    @Test
    public void testToTimeZone() {
        Converter c = createConverter();

        assertNull(StringConversions.toTimeZone("   ", c));
        TimeZone tz = StringConversions.toTimeZone("UTC", c);
        assertEquals("UTC", tz.getID());
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toCalendar -------------------------------- */
    @Test
    public void testToCalendar() {
        Converter c = createConverter();

        Calendar cal = StringConversions.toCalendar("2023-03-15T10:20:30Z", c);
        assertNotNull(cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MARCH, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
        // verify zone conversion respects converter options (default zone is system default)
        ZoneId systemZone = ZoneId.systemDefault();
        assertEquals(TimeZone.getTimeZone(systemZone).getID(), cal.getTimeZone().getID());
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toLocalDate ------------------------------- */
    @Test
    public void testToLocalDate() {
        Converter c = createConverter();

        LocalDate ld = StringConversions.toLocalDate("2023-08-01T00:00:00Z", c);
        assertEquals(LocalDate.of(2023, 8, 1), ld);
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toLocalDateTime --------------------------- */
    @Test
    public void testToLocalDateTime() {
        Converter c = createConverter();

        LocalDateTime ldt = StringConversions.toLocalDateTime("2023-08-01T13:45:30Z", c);
        assertEquals(LocalDateTime.of(2023, 8, 1, 13, 45, 30), ldt);
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toLocalTime ------------------------------ */
    @Test
    public void testToLocalTimeParsingAndFallback() {
        Converter c = createConverter();

        // Direct parse
        LocalTime lt = StringConversions.toLocalTime("12:34:56", c);
        assertEquals(LocalTime.of(12, 34, 56), lt);

        // Fallback via ZonedDateTime
        LocalTime lt2 = StringConversions.toLocalTime("2023-09-10T15:20:30Z", c);
        assertEquals(LocalTime.of(15, 20, 30), lt2);
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toLocale -------------------------------- */
    @Test
    public void testToLocale() {
        Converter c = createConverter();

        assertNull(StringConversions.toLocale("", c));
        Locale loc = StringConversions.toLocale("fr-CA", c);
        assertEquals(Locale.forLanguageTag("fr-CA"), loc);
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toZonedDateTime --------------------------- */
    @Test
    public void testToZonedDateTime() {
        Converter c = createConverter();

        ZonedDateTime zdt = StringConversions.toZonedDateTime("2023-11-05T09:15:00Z", c);
        assertEquals(ZonedDateTime.parse("2023-11-05T09:15:00Z"), zdt);
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toZoneId -------------------------------- */
    @Test
    public void testToZoneIdValidAndInvalid() {
        Converter c = createConverter();

        ZoneId zid = StringConversions.toZoneId("America/New_York", c);
        assertEquals(ZoneId.of("America/New_York"), zid);

        // Unknown zone – should throw IllegalArgumentException because fallback yields GMT
        try {
            StringConversions.toZoneId("Invalid/Zone", c);
            fail("Expected IllegalArgumentException for unknown zone");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unknown time-zone ID"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toZoneOffset ------------------------------ */
    @Test
    public void testToZoneOffsetValidAndInvalid() {
        Converter c = createConverter();

        ZoneOffset zo = StringConversions.toZoneOffset("+02:00", c);
        assertEquals(ZoneOffset.ofHours(2), zo);

        try {
            StringConversions.toZoneOffset("badOffset", c);
            fail("Expected IllegalArgumentException for bad offset");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unknown time-zone offset"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toOffsetDateTime -------------------------- */
    @Test
    public void testToOffsetDateTime() {
        Converter c = createConverter();

        OffsetDateTime odt = StringConversions.toOffsetDateTime("2023-04-01T10:00:00+02:00", c);
        assertEquals(OffsetDateTime.parse("2023-04-01T10:00:00+02:00"), odt);
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toOffsetTime ------------------------------ */
    @Test
    public void testToOffsetTimeDirectAndFallback() {
        Converter c = createConverter();

        // Direct ISO_OFFSET_TIME parsing
        OffsetTime ot = StringConversions.toOffsetTime("13:45:30+01:00", c);
        assertEquals(OffsetTime.parse("13:45:30+01:00"), ot);

        // Fallback via OffsetDateTime
        OffsetTime ot2 = StringConversions.toOffsetTime("2023-06-01T08:15:00-04:00", c);
        assertEquals(OffsetTime.of(8, 15, 0, 0, ZoneOffset.ofHours(-4)), ot2);
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- toInstant -------------------------------- */
    @Test
    public void testToInstant() {
        Converter c = createConverter();

        Instant instant = StringConversions.toInstant("2023-12-31T23:59:59Z", c);
        assertEquals(Instant.parse("2023-12-31T23:59:59Z"), instant);
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- toCharArray ------------------------------ */
    @Test
    public void testToCharArray() {
        Converter c = createConverter();

        assertArrayEquals(new char[0], StringConversions.toCharArray("", c));
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, StringConversions.toCharArray("abc", c));
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toCharacterArray -------------------------- */
    @Test
    public void testToCharacterArray() {
        Converter c = createConverter();

        Character[] expected = new Character[] { 'x', 'y', 'z' };
        assertArrayEquals(expected, StringConversions.toCharacterArray("xyz", c));
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- toCharBuffer ----------------------------- */
    @Test
    public void testToCharBuffer() {
        Converter c = createConverter();

        CharBuffer cb = StringConversions.toCharBuffer("hello", c);
        assertEquals("hello", cb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- toByteArray ------------------------------ */
    @Test
    public void testToByteArray() {
        Converter c = createConverter();

        assertArrayEquals(new byte[0], StringConversions.toByteArray("", c));
        assertArrayEquals("test".getBytes(c.getOptions().getCharset()), StringConversions.toByteArray("test", c));
    }

    /* ---------------------------------------------------------------------- */
    /* --------------------------- toByteBuffer ----------------------------- */
    @Test
    public void testToByteBuffer() {
        Converter c = createConverter();

        ByteBuffer bb = StringConversions.toByteBuffer("AB", c);
        assertEquals(2, bb.remaining());
        assertEquals((byte) 'A', bb.get());
        assertEquals((byte) 'B', bb.get());
    }

    /* ---------------------------------------------------------------------- */
    /* ------------------------------ toString ------------------------------ */
    @Test
    public void testToString() {
        Converter c = createConverter();

        assertNull(StringConversions.toString(null, c));
        assertEquals("sample", StringConversions.toString("sample", c));
        assertEquals("123", StringConversions.toString(123, c));
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toStringBuffer ---------------------------- */
    @Test
    public void testToStringBuffer() {
        Converter c = createConverter();

        assertNull(StringConversions.toStringBuffer(null, c));
        StringBuffer sb = StringConversions.toStringBuffer("buf", c);
        assertEquals("buf", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* -------------------------- toStringBuilder --------------------------- */
    @Test
    public void testToStringBuilder() {
        Converter c = createConverter();

        assertNull(StringConversions.toStringBuilder(null, c));
        StringBuilder sb = StringConversions.toStringBuilder("builder", c);
        assertEquals("builder", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* ------------------------------ toYear -------------------------------- */
    @Test
    public void testToYearVariousInputs() {
        Converter c = createConverter();

        // Direct parse
        assertEquals(Year.of(2020), StringConversions.toYear("2020", c));

        // Trimmed whitespace
        assertEquals(Year.of(1999), StringConversions.toYear(" 1999 ", c));

        // Fallback via ZonedDateTime
        assertEquals(Year.of(2025), StringConversions.toYear("2025-06-15T00:00:00Z", c));

        // Invalid string
        try {
            StringConversions.toYear("not-a-year", c);
            fail("Expected IllegalArgumentException for malformed year");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to parse 4-digit year"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* ---------------------------- Helper Methods --------------------------- */
    // No additional helper methods needed for this test suite.
}
