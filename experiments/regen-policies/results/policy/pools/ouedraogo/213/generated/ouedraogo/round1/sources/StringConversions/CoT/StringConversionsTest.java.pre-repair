package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversionsTest {

    /* ----------------------------------------------------------------------
       Helper – a mock Converter that supplies a Charset (UTF‑8) and a ZoneId (UTC)
       ---------------------------------------------------------------------- */
    private static Converter mockConverter() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        return converter;
    }

    /* ----------------------------------------------------------------------
       1. asString
       ---------------------------------------------------------------------- */
    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("hello", StringConversions.asString("hello"));
        assertEquals("123", StringConversions.asString(123));
    }

    /* ----------------------------------------------------------------------
       2. toByte – normal, empty, out‑of‑range and non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToByteNormal() {
        Converter c = mockConverter();
        assertEquals(Byte.valueOf((byte) 12), StringConversions.toByte("12", c));
    }

    @Test
    public void testToByteEmpty() {
        Converter c = mockConverter();
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteOutOfRange() {
        Converter c = mockConverter();
        // 200 > Byte.MAX_VALUE (127)
        StringConversions.toByte("200", c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteNonNumeric() {
        Converter c = mockConverter();
        StringConversions.toByte("abc", c);
    }

    /* ----------------------------------------------------------------------
       3. toShort – normal, empty, out‑of‑range, non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToShortNormal() {
        Converter c = mockConverter();
        assertEquals(Short.valueOf((short) 300), StringConversions.toShort("300", c));
    }

    @Test
    public void testToShortEmpty() {
        Converter c = mockConverter();
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToShortOutOfRange() {
        Converter c = mockConverter();
        // 40000 > Short.MAX_VALUE (32767)
        StringConversions.toShort("40000", c);
    }

    /* ----------------------------------------------------------------------
       4. toInt – normal, empty, out‑of‑range, non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToIntNormal() {
        Converter c = mockConverter();
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", c));
    }

    @Test
    public void testToIntEmpty() {
        Converter c = mockConverter();
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToIntOutOfRange() {
        Converter c = mockConverter();
        // 3000000000 > Integer.MAX_VALUE
        StringConversions.toInt("3000000000", c);
    }

    /* ----------------------------------------------------------------------
       5. toLong – normal, empty, out‑of‑range, non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToLongNormal() {
        Converter c = mockConverter();
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", c));
    }

    @Test
    public void testToLongEmpty() {
        Converter c = mockConverter();
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLongOutOfRange() {
        Converter c = mockConverter();
        // value larger than Long.MAX_VALUE
        String tooBig = new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE).toPlainString();
        StringConversions.toLong(tooBig, c);
    }

    /* ----------------------------------------------------------------------
       6. toFloat – normal, empty, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToFloatNormal() {
        Converter c = mockConverter();
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", c));
    }

    @Test
    public void testToFloatEmpty() {
        Converter c = mockConverter();
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToFloatInvalid() {
        Converter c = mockConverter();
        StringConversions.toFloat("not-a-float", c);
    }

    /* ----------------------------------------------------------------------
       7. toDouble – normal, empty, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToDoubleNormal() {
        Converter c = mockConverter();
        assertEquals(Double.valueOf(2.71828), StringConversions.toDouble("2.71828", c));
    }

    @Test
    public void testToDoubleEmpty() {
        Converter c = mockConverter();
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDoubleInvalid() {
        Converter c = mockConverter();
        StringConversions.toDouble("NaNxyz", c);
    }

    /* ----------------------------------------------------------------------
       8. toAtomicBoolean / toAtomicInteger / toAtomicLong
       ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicTypes() {
        Converter c = mockConverter();
        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());

        assertEquals(42, StringConversions.toAtomicInteger("42", c).get());
        assertEquals(1234567890123L, StringConversions.toAtomicLong("1234567890123", c).get());
    }

    /* ----------------------------------------------------------------------
       9. toBoolean – various true/false representations
       ---------------------------------------------------------------------- */
    @Test
    public void testToBooleanVariations() {
        Converter c = mockConverter();
        assertTrue(StringConversions.toBoolean("true", c));
        assertFalse(StringConversions.toBoolean("false", c));
        assertTrue(StringConversions.toBoolean("t", c));
        assertTrue(StringConversions.toBoolean("1", c));
        assertTrue(StringConversions.toBoolean("y", c));
        assertTrue(StringConversions.toBoolean("\"true\"", c));
        assertFalse(StringConversions.toBoolean("no", c));
    }

    /* ----------------------------------------------------------------------
       10. toCharacter – empty, single char, numeric, unicode escape, bad input
       ---------------------------------------------------------------------- */
    @Test
    public void testToCharacterEmpty() {
        Converter c = mockConverter();
        assertEquals('\0', StringConversions.toCharacter("", c));
    }

    @Test
    public void testToCharacterSingle() {
        Converter c = mockConverter();
        assertEquals('Z', StringConversions.toCharacter("Z", c));
    }

    @Test
    public void testToCharacterNumeric() {
        Converter c = mockConverter();
        assertEquals('A', StringConversions.toCharacter("65", c));
    }

    @Test
    public void testToCharacterUnicodeEscape() {
        Converter c = mockConverter();
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterBadUnicode() {
        Converter c = mockConverter();
        StringConversions.toCharacter("\\uXYZ", c);
    }

    /* ----------------------------------------------------------------------
       11. toBigInteger – empty, valid, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToBigIntegerEmpty() {
        Converter c = mockConverter();
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
    }

    @Test
    public void testToBigIntegerValid() {
        Converter c = mockConverter();
        BigInteger expected = new BigInteger("98765432109876543210");
        assertEquals(expected, StringConversions.toBigInteger("98765432109876543210", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigIntegerInvalid() {
        Converter c = mockConverter();
        StringConversions.toBigInteger("not-a-number", c);
    }

    /* ----------------------------------------------------------------------
       12. toBigDecimal – empty, valid, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimalEmpty() {
        Converter c = mockConverter();
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
    }

    @Test
    public void testToBigDecimalValid() {
        Converter c = mockConverter();
        BigDecimal expected = new BigDecimal("12345.6789");
        assertEquals(expected, StringConversions.toBigDecimal("12345.6789", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigDecimalInvalid() {
        Converter c = mockConverter();
        StringConversions.toBigDecimal("abc", c);
    }

    /* ----------------------------------------------------------------------
       13. toURL – valid, empty, malformed
       ---------------------------------------------------------------------- */
    @Test
    public void testToURLValid() throws Exception {
        Converter c = mockConverter();
        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());
    }

    @Test
    public void testToURLEmpty() {
        Converter c = mockConverter();
        assertNull(StringConversions.toURL("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURLMalformed() {
        Converter c = mockConverter();
        StringConversions.toURL("ht!tp://bad^url", c);
    }

    /* ----------------------------------------------------------------------
       14. toURI – valid, empty
       ---------------------------------------------------------------------- */
    @Test
    public void testToURIValid() {
        Converter c = mockConverter();
        URI uri = StringConversions.toURI("http://example.org/path", c);
        assertEquals("/path", uri.getPath());
    }

    @Test
    public void testToURIEmpty() {
        Converter c = mockConverter();
        assertNull(StringConversions.toURI("", c));
    }

    /* ----------------------------------------------------------------------
       15. enumToString
       ---------------------------------------------------------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        Converter c = mockConverter();
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, c));
    }

    /* ----------------------------------------------------------------------
       16. toUUID – valid, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToUUIDValid() {
        Converter c = mockConverter();
        String uuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = StringConversions.toUUID(uuidStr, c);
        assertEquals(UUID.fromString(uuidStr), uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUIDInvalid() {
        Converter c = mockConverter();
        StringConversions.toUUID("not-a-uuid", c);
    }

    /* ----------------------------------------------------------------------
       17. toDuration – decimal seconds, ISO‑8601, invalid, non‑String
       ---------------------------------------------------------------------- */
    @Test
    public void testToDurationDecimal() {
        Converter c = mockConverter();
        Duration d = StringConversions.toDuration("5.75", c);
        assertEquals(Duration.ofSeconds(5, 750_000_000), d);
    }

    @Test
    public void testToDurationIso() {
        Converter c = mockConverter();
        Duration d = StringConversions.toDuration("PT2H30M", c);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDurationInvalid() {
        Converter c = mockConverter();
        StringConversions.toDuration("not-a-duration", c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDurationNonString() {
        Converter c = mockConverter();
        StringConversions.toDuration(12345, c);
    }

    /* ----------------------------------------------------------------------
       18. toClass – existing class, non‑existent
       ---------------------------------------------------------------------- */
    @Test
    public void testToClassExisting() {
        Converter c = mockConverter();
        Class<?> clazz = StringConversions.toClass("java.lang.String", c);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClassNonExisting() {
        Converter c = mockConverter();
        StringConversions.toClass("com.nonexistent.FooBar", c);
    }

    /* ----------------------------------------------------------------------
       19. toMonthDay – MM‑DD pattern, ISO format, fallback via ZonedDateTime, null
       ---------------------------------------------------------------------- */
    @Test
    public void testToMonthDayPattern() {
        Converter c = mockConverter();
        MonthDay md = StringConversions.toMonthDay("12-25", c);
        assertEquals(MonthDay.of(12, 25), md);
    }

    @Test
    public void testToMonthDayIso() {
        Converter c = mockConverter();
        MonthDay md = StringConversions.toMonthDay("--07-04", c);
        assertEquals(MonthDay.of(7, 4), md);
    }

    @Test
    public void testToMonthDayFromZonedDateTime() {
        Converter c = mockConverter();
        // DateUtilities.parseDate can parse this; we rely on its real implementation.
        MonthDay md = StringConversions.toMonthDay("2022-11-03T10:15:30Z", c);
        assertEquals(MonthDay.of(11, 3), md);
    }

    /* ----------------------------------------------------------------------
       20. toYearMonth – standard parsing, fallback via ZonedDateTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToYearMonthStandard() {
        Converter c = mockConverter();
        YearMonth ym = StringConversions.toYearMonth("2021-08", c);
        assertEquals(YearMonth.of(2021, 8), ym);
    }

    @Test
    public void testToYearMonthFromZonedDateTime() {
        Converter c = mockConverter();
        YearMonth ym = StringConversions.toYearMonth("2020-12-31T23:59:59Z", c);
        assertEquals(YearMonth.of(2020, 12), ym);
    }

    /* ----------------------------------------------------------------------
       21. toPeriod – valid ISO‑8601, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToPeriodValid() {
        Converter c = mockConverter();
        Period p = StringConversions.toPeriod("P2Y3M5D", c);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPeriodInvalid() {
        Converter c = mockConverter();
        StringConversions.toPeriod("not-a-period", c);
    }

    /* ----------------------------------------------------------------------
       22. toDate – conversion via ZonedDateTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToDateFromIso() {
        Converter c = mockConverter();
        Date date = StringConversions.toDate("2021-04-01T12:00:00Z", c);
        Instant instant = Instant.parse("2021-04-01T12:00:00Z");
        assertEquals(Date.from(instant), date);
    }

    @Test
    public void testToDateNullResult() {
        Converter c = mockConverter();
        // DateUtilities.parseDate returns null for an unparsable string; we simulate with a bad value.
        Date date = StringConversions.toDate("bad-date-string", c);
        assertNull(date);
    }

    /* ----------------------------------------------------------------------
       23. toSqlDate – simple date, ISO datetime, unparsable
       ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDateSimple() {
        Converter c = mockConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("2022-01-15", c);
        assertEquals(java.sql.Date.valueOf("2022-01-15"), sqlDate);
    }

    @Test
    public void testToSqlDateIso() {
        Converter c = mockConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("2022-01-15T08:30:00Z", c);
        assertEquals(java.sql.Date.valueOf("2022-01-15"), sqlDate);
    }

    @Test
    public void testToSqlDateUnparsable() {
        Converter c = mockConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("not-a-date", c);
        assertNull(sqlDate);
    }

    /* ----------------------------------------------------------------------
       24. toTimestamp – normal case and year‑before‑0001 error
       ---------------------------------------------------------------------- */
    @Test
    public void testToTimestampNormal() {
        Converter c = mockConverter();
        Timestamp ts = StringConversions.toTimestamp("2020-12-31T23:59:59Z", c);
        Instant instant = Instant.parse("2020-12-31T23:59:59Z");
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestampPreYearOne() {
        Converter c = mockConverter();
        // Year 0000 is not supported; use a negative epoch second.
        String early = "-0001-01-01T00:00:00Z";
        StringConversions.toTimestamp(early, c);
    }

    /* ----------------------------------------------------------------------
       25. toTimeZone – valid ID, null/empty
       ---------------------------------------------------------------------- */
    @Test
    public void testToTimeZoneValid() {
        Converter c = mockConverter();
        TimeZone tz = StringConversions.toTimeZone("UTC", c);
        assertEquals("UTC", tz.getID());
    }

    @Test
    public void testToTimeZoneNullOrEmpty() {
        Converter c = mockConverter();
        assertNull(StringConversions.toTimeZone(null, c));
        assertNull(StringConversions.toTimeZone("   ", c));
    }

    /* ----------------------------------------------------------------------
       26. toCalendar – valid date###Test START##
package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversionsTest {

    /* ----------------------------------------------------------------------
       Helper – a mock Converter that supplies a Charset (UTF‑8) and a ZoneId (UTC)
       ---------------------------------------------------------------------- */
    private static Converter mockConverter() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        return converter;
    }

    /* ----------------------------------------------------------------------
       1. asString
       ---------------------------------------------------------------------- */
    @Test
    public void testAsString() {
        assertNull(StringConversions.asString(null));
        assertEquals("hello", StringConversions.asString("hello"));
        assertEquals("123", StringConversions.asString(123));
    }

    /* ----------------------------------------------------------------------
       2. toByte – normal, empty, out‑of‑range and non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToByteNormal() {
        Converter c = mockConverter();
        assertEquals(Byte.valueOf((byte) 12), StringConversions.toByte("12", c));
    }

    @Test
    public void testToByteEmpty() {
        Converter c = mockConverter();
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteOutOfRange() {
        Converter c = mockConverter();
        // 200 > Byte.MAX_VALUE (127)
        StringConversions.toByte("200", c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteNonNumeric() {
        Converter c = mockConverter();
        StringConversions.toByte("abc", c);
    }

    /* ----------------------------------------------------------------------
       3. toShort – normal, empty, out‑of‑range, non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToShortNormal() {
        Converter c = mockConverter();
        assertEquals(Short.valueOf((short) 300), StringConversions.toShort("300", c));
    }

    @Test
    public void testToShortEmpty() {
        Converter c = mockConverter();
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToShortOutOfRange() {
        Converter c = mockConverter();
        // 40000 > Short.MAX_VALUE (32767)
        StringConversions.toShort("40000", c);
    }

    /* ----------------------------------------------------------------------
       4. toInt – normal, empty, out‑of‑range, non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToIntNormal() {
        Converter c = mockConverter();
        assertEquals(Integer.valueOf(123456), StringConversions.toInt("123456", c));
    }

    @Test
    public void testToIntEmpty() {
        Converter c = mockConverter();
        assertEquals(Integer.valueOf(0), StringConversions.toInt("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToIntOutOfRange() {
        Converter c = mockConverter();
        // 3000000000 > Integer.MAX_VALUE
        StringConversions.toInt("3000000000", c);
    }

    /* ----------------------------------------------------------------------
       5. toLong – normal, empty, out‑of‑range, non‑numeric
       ---------------------------------------------------------------------- */
    @Test
    public void testToLongNormal() {
        Converter c = mockConverter();
        assertEquals(Long.valueOf(1234567890123L), StringConversions.toLong("1234567890123", c));
    }

    @Test
    public void testToLongEmpty() {
        Converter c = mockConverter();
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLongOutOfRange() {
        Converter c = mockConverter();
        // value larger than Long.MAX_VALUE
        String tooBig = new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE).toPlainString();
        StringConversions.toLong(tooBig, c);
    }

    /* ----------------------------------------------------------------------
       6. toFloat – normal, empty, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToFloatNormal() {
        Converter c = mockConverter();
        assertEquals(Float.valueOf(3.14f), StringConversions.toFloat("3.14", c));
    }

    @Test
    public void testToFloatEmpty() {
        Converter c = mockConverter();
        assertEquals(Float.valueOf(0f), StringConversions.toFloat("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToFloatInvalid() {
        Converter c = mockConverter();
        StringConversions.toFloat("not-a-float", c);
    }

    /* ----------------------------------------------------------------------
       7. toDouble – normal, empty, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToDoubleNormal() {
        Converter c = mockConverter();
        assertEquals(Double.valueOf(2.71828), StringConversions.toDouble("2.71828", c));
    }

    @Test
    public void testToDoubleEmpty() {
        Converter c = mockConverter();
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDoubleInvalid() {
        Converter c = mockConverter();
        StringConversions.toDouble("NaNxyz", c);
    }

    /* ----------------------------------------------------------------------
       8. toAtomicBoolean / toAtomicInteger / toAtomicLong
       ---------------------------------------------------------------------- */
    @Test
    public void testToAtomicTypes() {
        Converter c = mockConverter();
        assertTrue(StringConversions.toAtomicBoolean("true", c).get());
        assertFalse(StringConversions.toAtomicBoolean("false", c).get());

        assertEquals(42, StringConversions.toAtomicInteger("42", c).get());
        assertEquals(1234567890123L, StringConversions.toAtomicLong("1234567890123", c).get());
    }

    /* ----------------------------------------------------------------------
       9. toBoolean – various true/false representations
       ---------------------------------------------------------------------- */
    @Test
    public void testToBooleanVariations() {
        Converter c = mockConverter();
        assertTrue(StringConversions.toBoolean("true", c));
        assertFalse(StringConversions.toBoolean("false", c));
        assertTrue(StringConversions.toBoolean("t", c));
        assertTrue(StringConversions.toBoolean("1", c));
        assertTrue(StringConversions.toBoolean("y", c));
        assertTrue(StringConversions.toBoolean("\"true\"", c));
        assertFalse(StringConversions.toBoolean("no", c));
    }

    /* ----------------------------------------------------------------------
       10. toCharacter – empty, single char, numeric, unicode escape, bad input
       ---------------------------------------------------------------------- */
    @Test
    public void testToCharacterEmpty() {
        Converter c = mockConverter();
        assertEquals('\0', StringConversions.toCharacter("", c));
    }

    @Test
    public void testToCharacterSingle() {
        Converter c = mockConverter();
        assertEquals('Z', StringConversions.toCharacter("Z", c));
    }

    @Test
    public void testToCharacterNumeric() {
        Converter c = mockConverter();
        assertEquals('A', StringConversions.toCharacter("65", c));
    }

    @Test
    public void testToCharacterUnicodeEscape() {
        Converter c = mockConverter();
        assertEquals('Ω', StringConversions.toCharacter("\\u03A9", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCharacterBadUnicode() {
        Converter c = mockConverter();
        StringConversions.toCharacter("\\uXYZ", c);
    }

    /* ----------------------------------------------------------------------
       11. toBigInteger – empty, valid, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToBigIntegerEmpty() {
        Converter c = mockConverter();
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", c));
    }

    @Test
    public void testToBigIntegerValid() {
        Converter c = mockConverter();
        BigInteger expected = new BigInteger("98765432109876543210");
        assertEquals(expected, StringConversions.toBigInteger("98765432109876543210", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigIntegerInvalid() {
        Converter c = mockConverter();
        StringConversions.toBigInteger("not-a-number", c);
    }

    /* ----------------------------------------------------------------------
       12. toBigDecimal – empty, valid, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimalEmpty() {
        Converter c = mockConverter();
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", c));
    }

    @Test
    public void testToBigDecimalValid() {
        Converter c = mockConverter();
        BigDecimal expected = new BigDecimal("12345.6789");
        assertEquals(expected, StringConversions.toBigDecimal("12345.6789", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToBigDecimalInvalid() {
        Converter c = mockConverter();
        StringConversions.toBigDecimal("abc", c);
    }

    /* ----------------------------------------------------------------------
       13. toURL – valid, empty, malformed
       ---------------------------------------------------------------------- */
    @Test
    public void testToURLValid() throws Exception {
        Converter c = mockConverter();
        URL url = StringConversions.toURL("http://example.com", c);
        assertEquals("http", url.getProtocol());
        assertEquals("example.com", url.getHost());
    }

    @Test
    public void testToURLEmpty() {
        Converter c = mockConverter();
        assertNull(StringConversions.toURL("", c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURLMalformed() {
        Converter c = mockConverter();
        StringConversions.toURL("ht!tp://bad^url", c);
    }

    /* ----------------------------------------------------------------------
       14. toURI – valid, empty
       ---------------------------------------------------------------------- */
    @Test
    public void testToURIValid() {
        Converter c = mockConverter();
        URI uri = StringConversions.toURI("http://example.org/path", c);
        assertEquals("/path", uri.getPath());
    }

    @Test
    public void testToURIEmpty() {
        Converter c = mockConverter();
        assertNull(StringConversions.toURI("", c));
    }

    /* ----------------------------------------------------------------------
       15. enumToString
       ---------------------------------------------------------------------- */
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        Converter c = mockConverter();
        assertEquals("ONE", StringConversions.enumToString(SampleEnum.ONE, c));
    }

    /* ----------------------------------------------------------------------
       16. toUUID – valid, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToUUIDValid() {
        Converter c = mockConverter();
        String uuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = StringConversions.toUUID(uuidStr, c);
        assertEquals(UUID.fromString(uuidStr), uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUIDInvalid() {
        Converter c = mockConverter();
        StringConversions.toUUID("not-a-uuid", c);
    }

    /* ----------------------------------------------------------------------
       17. toDuration – decimal seconds, ISO‑8601, invalid, non‑String
       ---------------------------------------------------------------------- */
    @Test
    public void testToDurationDecimal() {
        Converter c = mockConverter();
        Duration d = StringConversions.toDuration("5.75", c);
        assertEquals(Duration.ofSeconds(5, 750_000_000), d);
    }

    @Test
    public void testToDurationIso() {
        Converter c = mockConverter();
        Duration d = StringConversions.toDuration("PT2H30M", c);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDurationInvalid() {
        Converter c = mockConverter();
        StringConversions.toDuration("not-a-duration", c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDurationNonString() {
        Converter c = mockConverter();
        StringConversions.toDuration(12345, c);
    }

    /* ----------------------------------------------------------------------
       18. toClass – existing class, non‑existent
       ---------------------------------------------------------------------- */
    @Test
    public void testToClassExisting() {
        Converter c = mockConverter();
        Class<?> clazz = StringConversions.toClass("java.lang.String", c);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClassNonExisting() {
        Converter c = mockConverter();
        StringConversions.toClass("com.nonexistent.FooBar", c);
    }

    /* ----------------------------------------------------------------------
       19. toMonthDay – MM‑DD pattern, ISO format, fallback via ZonedDateTime, null
       ---------------------------------------------------------------------- */
    @Test
    public void testToMonthDayPattern() {
        Converter c = mockConverter();
        MonthDay md = StringConversions.toMonthDay("12-25", c);
        assertEquals(MonthDay.of(12, 25), md);
    }

    @Test
    public void testToMonthDayIso() {
        Converter c = mockConverter();
        MonthDay md = StringConversions.toMonthDay("--07-04", c);
        assertEquals(MonthDay.of(7, 4), md);
    }

    @Test
    public void testToMonthDayFromZonedDateTime() {
        Converter c = mockConverter();
        // DateUtilities.parseDate can parse this; we rely on its real implementation.
        MonthDay md = StringConversions.toMonthDay("2022-11-03T10:15:30Z", c);
        assertEquals(MonthDay.of(11, 3), md);
    }

    /* ----------------------------------------------------------------------
       20. toYearMonth – standard parsing, fallback via ZonedDateTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToYearMonthStandard() {
        Converter c = mockConverter();
        YearMonth ym = StringConversions.toYearMonth("2021-08", c);
        assertEquals(YearMonth.of(2021, 8), ym);
    }

    @Test
    public void testToYearMonthFromZonedDateTime() {
        Converter c = mockConverter();
        YearMonth ym = StringConversions.toYearMonth("2020-12-31T23:59:59Z", c);
        assertEquals(YearMonth.of(2020, 12), ym);
    }

    /* ----------------------------------------------------------------------
       21. toPeriod – valid ISO‑8601, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToPeriodValid() {
        Converter c = mockConverter();
        Period p = StringConversions.toPeriod("P2Y3M5D", c);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToPeriodInvalid() {
        Converter c = mockConverter();
        StringConversions.toPeriod("not-a-period", c);
    }

    /* ----------------------------------------------------------------------
       22. toDate – conversion via ZonedDateTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToDateFromIso() {
        Converter c = mockConverter();
        Date date = StringConversions.toDate("2021-04-01T12:00:00Z", c);
        Instant instant = Instant.parse("2021-04-01T12:00:00Z");
        assertEquals(Date.from(instant), date);
    }

    @Test
    public void testToDateNullResult() {
        Converter c = mockConverter();
        // DateUtilities.parseDate returns null for an unparsable string; we simulate with a bad value.
        Date date = StringConversions.toDate("bad-date-string", c);
        assertNull(date);
    }

    /* ----------------------------------------------------------------------
       23. toSqlDate – simple date, ISO datetime, unparsable
       ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDateSimple() {
        Converter c = mockConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("2022-01-15", c);
        assertEquals(java.sql.Date.valueOf("2022-01-15"), sqlDate);
    }

    @Test
    public void testToSqlDateIso() {
        Converter c = mockConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("2022-01-15T08:30:00Z", c);
        assertEquals(java.sql.Date.valueOf("2022-01-15"), sqlDate);
    }

    @Test
    public void testToSqlDateUnparsable() {
        Converter c = mockConverter();
        java.sql.Date sqlDate = StringConversions.toSqlDate("not-a-date", c);
        assertNull(sqlDate);
    }

    /* ----------------------------------------------------------------------
       24. toTimestamp – normal case and year‑before‑0001 error
       ---------------------------------------------------------------------- */
    @Test
    public void testToTimestampNormal() {
        Converter c = mockConverter();
        Timestamp ts = StringConversions.toTimestamp("2020-12-31T23:59:59Z", c);
        Instant instant = Instant.parse("2020-12-31T23:59:59Z");
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestampPreYearOne() {
        Converter c = mockConverter();
        // Year 0000 is not supported; use a negative epoch second.
        String early = "-0001-01-01T00:00:00Z";
        StringConversions.toTimestamp(early, c);
    }

    /* ----------------------------------------------------------------------
       25. toTimeZone – valid ID, null/empty
       ---------------------------------------------------------------------- */
    @Test
    public void testToTimeZoneValid() {
        Converter c = mockConverter();
        TimeZone tz = StringConversions.toTimeZone("UTC", c);
        assertEquals("UTC", tz.getID());
    }

    @Test
    public void testToTimeZoneNullOrEmpty() {
        Converter c = mockConverter();
        assertNull(StringConversions.toTimeZone(null, c));
        assertNull(StringConversions.toTimeZone("   ", c));
    }

    /* ----------------------------------------------------------------------
       26. toCalendar – valid date, year < 2 error, null
       ---------------------------------------------------------------------- */
    @Test
    public void testToCalendarValid() {
        Converter c = mockConverter();
        Calendar cal = StringConversions.toCalendar("2022-03-04T10:20:30Z", c);
        assertNotNull(cal);
        assertEquals(2022, cal.get(Calendar.YEAR));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCalendarYearTooSmall() {
        Converter c = mockConverter();
        // Year 1 (e.g., 0001-01-01) triggers the guard.
        StringConversions.toCalendar("0001-01-01T00:00:00Z", c);
    }

    @Test
    public void testToCalendarNull() {
        Converter c = mockConverter();
        Calendar cal = StringConversions.toCalendar("not-a-date", c);
        assertNull(cal);
    }

    /* ----------------------------------------------------------------------
       27. toLocalDate / toLocalDateTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate() {
        Converter c = mockConverter();
        LocalDate ld = StringConversions.toLocalDate("2020-05-20T15:30:00Z", c);
        assertEquals(LocalDate.of(2020, 5, 20), ld);
    }

    @Test
    public void testToLocalDateTime() {
        Converter c = mockConverter();
        LocalDateTime ldt = StringConversions.toLocalDateTime("2020-05-20T15:30:45Z", c);
        assertEquals(LocalDateTime.of(2020, 5, 20, 15, 30, 45), ldt);
    }

    /* ----------------------------------------------------------------------
       28. toLocalTime – direct parse and fallback via ZonedDateTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTimeDirect() {
        Converter c = mockConverter();
        LocalTime lt = StringConversions.toLocalTime("13:45:30", c);
        assertEquals(LocalTime.of(13, 45, 30), lt);
    }

    @Test
    public void testToLocalTimeFallback() {
        Converter c = mockConverter();
        // Fallback uses ZonedDateTime parsing.
        LocalTime lt = StringConversions.toLocalTime("2021-01-01T09:15:00Z", c);
        assertEquals(LocalTime.of(9, 15, 0), lt);
    }

    /* ----------------------------------------------------------------------
       29. toLocale – empty string and valid language tag
       ---------------------------------------------------------------------- */
    @Test
    public void testToLocaleValid() {
        Converter c = mockConverter();
        Locale loc = StringConversions.toLocale("en-US", c);
        assertEquals(Locale.forLanguageTag("en-US"), loc);
    }

    @Test
    public void testToLocaleEmpty() {
        Converter c = mockConverter();
        assertNull(StringConversions.toLocale("", c));
    }

    /* ----------------------------------------------------------------------
       30. toZonedDateTime – simple ISO string
       ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime() {
        Converter c = mockConverter();
        ZonedDateTime zdt = StringConversions.toZonedDateTime("2021-07-01T12:00:00+02:00", c);
        assertEquals(ZonedDateTime.parse("2021-07-01T12:00:00+02:00"), zdt);
    }

    /* ----------------------------------------------------------------------
       31. toZoneId – valid ID, fallback to TimeZone, unknown ID error
       ---------------------------------------------------------------------- */
    @Test
    public void testToZoneIdValid() {
        Converter c = mockConverter();
        ZoneId zid = StringConversions.toZoneId("America/New_York", c);
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test
    public void testToZoneIdFallback() {
        Converter c = mockConverter();
        // "GMT+2" is not a ZoneId but TimeZone can handle it.
        ZoneId zid = StringConversions.toZoneId("GMT+2", c);
        assertEquals(TimeZone.getTimeZone("GMT+2").toZoneId(), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneIdUnknown() {
        Converter c = mockConverter();
        StringConversions.toZoneId("some-unknown-zone", c);
    }

    /* ----------------------------------------------------------------------
       32. toZoneOffset – valid and invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToZoneOffsetValid() {
        Converter c = mockConverter();
        ZoneOffset zo = StringConversions.toZoneOffset("+05:30", c);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), zo);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffsetInvalid() {
        Converter c = mockConverter();
        StringConversions.toZoneOffset("invalid-offset", c);
    }

    /* ----------------------------------------------------------------------
       33. toOffsetDateTime / toOffsetTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime() {
        Converter c = mockConverter();
        OffsetDateTime odt = StringConversions.toOffsetDateTime("2021-08-15T10:20:30+02:00", c);
        assertEquals(OffsetDateTime.parse("2021-08-15T10:20:30+02:00"), odt);
    }

    @Test
    public void testToOffsetTimeDirect() {
        Converter c = mockConverter();
        OffsetTime ot = StringConversions.toOffsetTime("12:34:56+01:00", c);
        assertEquals(OffsetTime.parse("12:34:56+01:00"), ot);
    }

    @Test
    public void testToOffsetTimeFallback() {
        Converter c = mockConverter();
        // Fallback via OffsetDateTime
        OffsetTime ot = StringConversions.toOffsetTime("2021-09-01T08:15:00+03:00", c);
        assertEquals(OffsetTime.of(8, 15, 0, 0, ZoneOffset.ofHours(3)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeInvalid() {
        Converter c = mockConverter();
        StringConversions.toOffsetTime("not-an-offset-time", c);
    }

    /* ----------------------------------------------------------------------
       34. toInstant – conversion via ZonedDateTime
       ---------------------------------------------------------------------- */
    @Test
    public void testToInstant() {
        Converter c = mockConverter();
        Instant i = StringConversions.toInstant("2022-02-02T02:02:02Z", c);
        assertEquals(Instant.parse("2022-02-02T02:02:02Z"), i);
    }

    /* ----------------------------------------------------------------------
       35. toCharArray / toCharacterArray
       ---------------------------------------------------------------------- */
    @Test
    public void testToCharArray() {
        Converter c = mockConverter();
        char[] arr = StringConversions.toCharArray("abc", c);
        assertArrayEquals(new char[]{'a', 'b', 'c'}, arr);
    }

    @Test
    public void testToCharacterArray() {
        Converter c = mockConverter();
        Character[] arr = StringConversions.toCharacterArray("xyz", c);
        assertArrayEquals(new Character[]{'x', 'y', 'z'}, arr);
    }

    /* ----------------------------------------------------------------------
       36. toCharBuffer
       ---------------------------------------------------------------------- */
    @Test
    public void testToCharBuffer() {
        Converter c = mockConverter();
        CharBuffer cb = StringConversions.toCharBuffer("buffer", c);
        assertEquals("buffer", cb.toString());
    }

    /* ----------------------------------------------------------------------
       37. toByteArray / toByteBuffer
       ---------------------------------------------------------------------- */
    @Test
    public void testToByteArray() {
        Converter c = mockConverter();
        byte[] bytes = StringConversions.toByteArray("AB", c);
        assertArrayEquals("AB".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testToByteArrayEmpty() {
        Converter c = mockConverter();
        byte[] bytes = StringConversions.toByteArray("", c);
        assertArrayEquals(new byte[0], bytes);
    }

    @Test
    public void testToByteBuffer() {
        Converter c = mockConverter();
        ByteBuffer bb = StringConversions.toByteBuffer("Hi", c);
        assertEquals(ByteBuffer.wrap("Hi".getBytes(StandardCharsets.UTF_8)), bb);
    }

    /* ----------------------------------------------------------------------
       38. toString / toStringBuffer / toStringBuilder
       ---------------------------------------------------------------------- */
    @Test
    public void testToString() {
        Converter c = mockConverter();
        assertEquals("test", StringConversions.toString("test", c));
        assertNull(StringConversions.toString(null, c));
    }

    @Test
    public void testToStringBuffer() {
        Converter c = mockConverter();
        StringBuffer sb = StringConversions.toStringBuffer("buf", c);
        assertEquals(new StringBuffer("buf").toString(), sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        Converter c = mockConverter();
        StringBuilder sb = StringConversions.toStringBuilder("builder", c);
        assertEquals(new StringBuilder("builder").toString(), sb.toString());
    }

    /* ----------------------------------------------------------------------
       39. toYear – valid numeric, fallback via ZonedDateTime, invalid
       ---------------------------------------------------------------------- */
    @Test
    public void testToYearNumeric() {
        Converter c = mockConverter();
        Year y = StringConversions.toYear("2025", c);
        assertEquals(Year.of(2025), y);
    }

    @Test
    public void testToYearFromZonedDateTime() {
        Converter c = mockConverter();
        Year y = StringConversions.toYear("2023-06-01T00:00:00Z", c);
        assertEquals(Year.of(2023), y);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearInvalid() {
        Converter c = mockConverter();
        StringConversions.toYear("not-a-year", c);
    }

    /* ----------------------------------------------------------------------
       40. toPattern – compile and verify pattern string
       ---------------------------------------------------------------------- */
    @Test
    public void testToPattern() {
        Converter c = mockConverter();
        Pattern p = StringConversions.toPattern("a*b+", c);
        assertTrue(p.matcher("aaabbb").matches());
    }

    /* ----------------------------------------------------------------------
       41. toCurrency – valid ISO code
       ---------------------------------------------------------------------- */
    @Test
    public void testToCurrency() {
        Converter c = mockConverter();
        Currency cur = StringConversions.toCurrency("USD", c);
        assertEquals(Currency.getInstance("USD"), cur);
    }

    /* ----------------------------------------------------------------------
       42. Edge case: null inputs where applicable
       ---------------------------------------------------------------------- */
    @Test
    public void testNullInputsWhereAllowed() {
        Converter c = mockConverter();
        assertNull(StringConversions.toString(null, c));
        assertNull(StringConversions.toStringBuffer(null, c));
        assertNull(StringConversions.toStringBuilder(null, c));
        assertNull(StringConversions.toURI(null, c));
        assertNull(StringConversions.toTimeZone(null, c));
        assertNull(StringConversions.toLocale(null, c));
        assertNull(StringConversions.toZoneId(null, c));
        assertNull(StringConversions.toZoneOffset(null, c));
    }
}
