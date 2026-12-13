package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter as InternalConverter; // alias to avoid name clash
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ConverterTest {

    /*** -----------------------------------------------------------------------
     *  Helper conversion that will be used in a few tests
     *  -----------------------------------------------------------------------*/
    private static final com.cedarsoftware.util.convert.Converter INTERNAL =
            new com.cedarsoftware.util.convert.Converter(new DefaultConverterOptions());

    @Before
    public void resetCustomConversions() {
        // The static Converter.instance is a singleton; we cannot clear its state,
        // but we can be sure that the custom conversion we add in a test does not
        // leak to other tests by removing it after use (see testAddConversion()).
    }

    /*** -----------------------------------------------------------------------
     *  1. convert(Object,Class<T>)
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvert_PrimitiveWrapper() {
        Integer result = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvert_UnsupportedConversionThrows() {
        // Trying to convert an arbitrary Object to Integer should fail
        Converter.convert(new Object(), Integer.class);
    }

    /*** -----------------------------------------------------------------------
     *  2. isConversionSupportedFor(Class,Class)
     *  -----------------------------------------------------------------------*/
    @Test
    public void testIsConversionSupportedFor() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        assertFalse(Converter.isConversionSupportedFor(Object.class, Boolean.class));
    }

    /*** -----------------------------------------------------------------------
     *  3. allSupportedConversions()
     *  -----------------------------------------------------------------------*/
    @Test
    public void testAllSupportedConversions_NotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // Spot‑check that String can be converted to Integer
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
    }

    /*** -----------------------------------------------------------------------
     *  4. getSupportedConversions()
     *  -----------------------------------------------------------------------*/
    @Test
    public void testGetSupportedConversions_NotEmpty() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class.getName()));
    }

    /*** -----------------------------------------------------------------------
     *  5. addConversion(...)
     *  -----------------------------------------------------------------------*/
    @Test
    public void testAddConversion_CustomStringToBoolean() {
        // custom conversion: the string "yes" -> Boolean.TRUE, everything else -> Boolean.FALSE
        Convert<Boolean> yesNoConverter = (from, conv) -> "yes".equalsIgnoreCase(String.valueOf(from));
        Converter instance = new Converter(); // create a fresh instance to avoid polluting the static one
        Convert<?> previous = instance.addConversion(String.class, Boolean.class, yesNoConverter);
        assertNull(previous); // there was no previous conversion for this exact pair

        // Verify conversion works via the static facade (which uses the singleton instance)
        // First, ensure the singleton does NOT have the custom conversion yet.
        assertNull(Converter.convert("yes", Boolean.class)); // default conversion returns null

        // Now add the conversion to the singleton
        Converter.instance.addConversion(String.class, Boolean.class, yesNoConverter);
        Boolean yes = Converter.convert("yes", Boolean.class);
        Boolean no = Converter.convert("no", Boolean.class);
        assertEquals(Boolean.TRUE, yes);
        assertEquals(Boolean.FALSE, no);
    }

    /*** -----------------------------------------------------------------------
     *  6. convert2String / convertToString
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvert2String_NullReturnsEmpty() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToString_NullReturnsNull() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2String_Regular() {
        assertEquals("123", Converter.convert2String(123));
    }

    /*** -----------------------------------------------------------------------
     *  7. convert2BigDecimal / convertToBigDecimal
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvert2BigDecimal_NullZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvertToBigDecimal_NullNull() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvert2BigDecimal_EmptyStringZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));
    }

    @Test
    public void testConvertToBigDecimal_EmptyStringZero() {
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));
    }

    @Test
    public void testConvertToBigDecimal_FromNumber() {
        assertEquals(new BigDecimal("42.5"), Converter.convertToBigDecimal(42.5));
    }

    /*** -----------------------------------------------------------------------
     *  8. convert2BigInteger / convertToBigInteger
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvert2BigInteger_NullZero() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
    }

    @Test
    public void testConvertToBigInteger_NullNull() {
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvert2BigInteger_EmptyStringZero() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));
    }

    @Test
    public void testConvertToBigInteger_FromLong() {
        assertEquals(BigInteger.valueOf(123L), Converter.convertToBigInteger(123L));
    }

    /*** -----------------------------------------------------------------------
     *  9. Date / Timestamp / SQL Date conversions
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvertToDate_Null() {
        assertNull(Converter.convertToDate(null));
    }

    @Test
    public void testConvertToDate_FromLong() {
        long epoch = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date date = Converter.convertToDate(epoch);
        assertEquals(epoch, date.getTime());
    }

    @Test
    public void testConvertToTimestamp_FromDate() {
        Date now = new Date();
        Timestamp ts = Converter.convertToTimestamp(now);
        assertEquals(now.getTime(), ts.getTime());
    }

    @Test
    public void testConvertToSqlDate_FromDate() {
        Date now = new Date();
        java.sql.Date sqlDate = Converter.convertToSqlDate(now);
        // java.sql.Date truncates the time component; we only check that the epoch day matches
        assertEquals((now.getTime() / (24 * 60 * 60 * 1000)), (sqlDate.getTime() / (24 * 60 * 60 * 1000)));
    }

    /*** -----------------------------------------------------------------------
     *  10. Java Time conversions
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvertToLocalDate_FromString() {
        LocalDate ld = Converter.convertToLocalDate("2022-03-15");
        assertEquals(LocalDate.of(2022, 3, 15), ld);
    }

    @Test
    public void testConvertToLocalDateTime_FromString() {
        LocalDateTime ldt = Converter.convertToLocalDateTime("2022-03-15T12:34:56");
        assertEquals(LocalDateTime.of(2022, 3, 15, 12, 34, 56), ldt);
    }

    @Test
    public void testConvertToZonedDateTime_FromString() {
        ZonedDateTime zdt = Converter.convertToZonedDateTime("2022-03-15T12:34:56+02:00[Europe/Paris]");
        ZonedDateTime expected = ZonedDateTime.of(
                2022, 3, 15, 12, 34, 56, 0,
                ZoneId.of("Europe/Paris"));
        assertEquals(expected, zdt);
    }

    @Test
    public void testConvertToCalendar_FromDate() {
        Date now = new Date();
        Calendar cal = Converter.convertToCalendar(now);
        assertEquals(now.getTime(), cal.getTimeInMillis());
    }

    /*** -----------------------------------------------------------------------
     *  11. Primitive / Wrapper conversions (char, byte, short, int, long, float, double, boolean)
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvert2char_NullZero() {
        assertEquals((char) 0, Converter.convert2char(null));
    }

    @Test
    public void testConvert2char_FromString() {
        assertEquals('A', Converter.convert2char("A"));
    }

    @Test
    public void testConvertToCharacter_Null() {
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvert2byte_NullZero() {
        assertEquals((byte) 0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2byte_FromNumber() {
        assertEquals((byte) 127, Converter.convert2byte(127));
    }

    @Test
    public void testConvert2short_NullZero() {
        assertEquals((short) 0, Converter.convert2short(null));
    }

    @Test
    public void testConvert2short_FromNumber() {
        assertEquals((short) 32000, Converter.convert2short(32000));
    }

    @Test
    public void testConvert2int_NullZero() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2int_FromString() {
        assertEquals(42, Converter.convert2int("42"));
    }

    @Test
    public void testConvert2long_NullZero() {
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));
    }

    @Test
    public void testConvert2long_FromString() {
        assertEquals(123456789L, Converter.convert2long("123456789"));
    }

    @Test
    public void testConvert2float_NullZero() {
        assertEquals(CommonValues.FLOAT_ZERO.floatValue(), Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvert2float_FromString() {
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.0001f);
    }

    @Test
    public void testConvert2double_NullZero() {
        assertEquals(CommonValues.DOUBLE_ZERO.doubleValue(), Converter.convert2double(null), 0.0);
    }

    @Test
    public void testConvert2double_FromString() {
        assertEquals(2.71828, Converter.convert2double("2.71828"), 0.000001);
    }

    @Test
    public void testConvert2boolean_NullFalse() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2boolean_FromString() {
        assertTrue(Converter.convert2boolean("true"));
        assertFalse(Converter.convert2boolean("false"));
    }

    /*** -----------------------------------------------------------------------
     *  12. Atomic conversions
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvert2AtomicInteger_NullDefault() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvert2AtomicLong_NullDefault() {
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvert2AtomicBoolean_NullDefault() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    /*** -----------------------------------------------------------------------
     *  13. Deprecated epoch‑millis helpers
     *  -----------------------------------------------------------------------*/
    @Test
    public void testLocalDateToMillis() {
        LocalDate ld = LocalDate.of(1970, 1, 1);
        long millis = Converter.localDateToMillis(ld);
        assertEquals(0L, millis);
    }

    @Test
    public void testLocalDateTimeToMillis() {
        LocalDateTime ldt = LocalDateTime.ofEpochSecond(0, 0, ZoneOffset.UTC);
        long millis = Converter.localDateTimeToMillis(ldt);
        assertEquals(0L, millis);
    }

    @Test
    public void testZonedDateTimeToMillis() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(123456789L), ZoneId.of("UTC"));
        long millis = Converter.zonedDateTimeToMillis(zdt);
        assertEquals(123456789L, millis);
    }

    /*** -----------------------------------------------------------------------
     *  14. Additional edge‑case tests for empty‑string handling
     *  -----------------------------------------------------------------------*/
    @Test
    public void testConvert2int_EmptyString() {
        // Empty string is not a valid integer; expect NumberFormatException
        try {
            Converter.convert2int("");
            fail("Expected NumberFormatException for empty string to int");
        } catch (NumberFormatException ignored) {
        }
    }

    @Test
    public void testConvert2boolean_EmptyString() {
        // Empty string should be interpreted as false (default conversion behaviour)
        assertFalse(Converter.convert2boolean(""));
    }
}
