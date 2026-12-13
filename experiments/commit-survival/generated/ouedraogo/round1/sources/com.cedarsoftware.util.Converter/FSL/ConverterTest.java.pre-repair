package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /* -------------------------------------------------
     *  Null‑handling for primitive‑style “convert2*” methods
     * ------------------------------------------------- */

    @Test
    public void testConvert2String_Null() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToString_Null() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2BigDecimal_Null() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvertToBigDecimal_Null() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvert2BigInteger_Null() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
    }

    @Test
    public void testConvertToBigInteger_Null() {
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvert2char_Null() {
        assertEquals((char)0, Converter.convert2char(null));
    }

    @Test
    public void testConvert2byte_Null() {
        assertEquals((byte)0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2short_Null() {
        assertEquals((short)0, Converter.convert2short(null));
    }

    @Test
    public void testConvert2int_Null() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2long_Null() {
        assertEquals(CommonValues.LONG_ZERO, Converter.convert2long(null));
    }

    @Test
    public void testConvert2float_Null() {
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(null));
    }

    @Test
    public void testConvert2double_Null() {
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(null));
    }

    @Test
    public void testConvert2boolean_Null() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2AtomicInteger_Null() {
        assertEquals(0, Converter.convert2AtomicInteger(null).get());
    }

    @Test
    public void testConvert2AtomicLong_Null() {
        assertEquals(0L, Converter.convert2AtomicLong(null).get());
    }

    @Test
    public void testConvert2AtomicBoolean_Null() {
        assertFalse(Converter.convert2AtomicBoolean(null).get());
    }

    /* -------------------------------------------------
     *  Null‑handling for object‑style “convertTo*” methods
     * ------------------------------------------------- */

    @Test
    public void testConvertToCharacter_Null() {
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvertToByte_Null() {
        assertNull(Converter.convertToByte(null));
    }

    @Test
    public void testConvertToShort_Null() {
        assertNull(Converter.convertToShort(null));
    }

    @Test
    public void testConvertToInteger_Null() {
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    public void testConvertToLong_Null() {
        assertNull(Converter.convertToLong(null));
    }

    @Test
    public void testConvertToFloat_Null() {
        assertNull(Converter.convertToFloat(null));
    }

    @Test
    public void testConvertToDouble_Null() {
        assertNull(Converter.convertToDouble(null));
    }

    @Test
    public void testConvertToBoolean_Null() {
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testConvertToAtomicInteger_Null() {
        assertNull(Converter.convertToAtomicInteger(null));
    }

    @Test
    public void testConvertToAtomicLong_Null() {
        assertNull(Converter.convertToAtomicLong(null));
    }

    @Test
    public void testConvertToAtomicBoolean_Null() {
        assertNull(Converter.convertToAtomicBoolean(null));
    }

    @Test
    public void testConvertToSqlDate_Null() {
        assertNull(Converter.convertToSqlDate(null));
    }

    @Test
    public void testConvertToTimestamp_Null() {
        assertNull(Converter.convertToTimestamp(null));
    }

    @Test
    public void testConvertToDate_Null() {
        assertNull(Converter.convertToDate(null));
    }

    @Test
    public void testConvertToLocalDate_Null() {
        assertNull(Converter.convertToLocalDate(null));
    }

    @Test
    public void testConvertToLocalDateTime_Null() {
        assertNull(Converter.convertToLocalDateTime(null));
    }

    @Test
    public void testConvertToZonedDateTime_Null() {
        assertNull(Converter.convertToZonedDateTime(null));
    }

    @Test
    public void testConvertToCalendar_Null() {
        assertNull(Converter.convertToCalendar(null));
    }

    /* -------------------------------------------------
     *  Basic successful conversions (primitive & wrapper)
     * ------------------------------------------------- */

    @Test
    public void testStringToInteger() {
        assertEquals(Integer.valueOf(123), Converter.convertToInteger("123"));
        assertEquals(123, (int) Converter.convert2int("123"));
    }

    @Test
    public void testStringToLong() {
        assertEquals(Long.valueOf(9876543210L), Converter.convertToLong("9876543210"));
        assertEquals(9876543210L, Converter.convert2long("9876543210"));
    }

    @Test
    public void testStringToBoolean() {
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertTrue(Converter.convert2boolean("true"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertFalse(Converter.convert2boolean("false"));
    }

    @Test
    public void testStringToChar() {
        assertEquals(Character.valueOf('X'), Converter.convertToCharacter("X"));
        assertEquals('X', Converter.convert2char("X"));
    }

    @Test
    public void testNumberToString() {
        assertEquals("456", Converter.convert2String(456));
        assertEquals("45.67", Converter.convert2String(45.67));
    }

    @Test
    public void testStringToBigDecimal() {
        BigDecimal expected = new BigDecimal("12345.6789");
        assertEquals(expected, Converter.convertToBigDecimal("12345.6789"));
        assertEquals(expected, Converter.convert2BigDecimal("12345.6789"));
    }

    @Test
    public void testStringToBigInteger() {
        BigInteger expected = new BigInteger("999999999999");
        assertEquals(expected, Converter.convertToBigInteger("999999999999"));
        assertEquals(expected, Converter.convert2BigInteger("999999999999"));
    }

    @Test
    public void testAtomicConversions() {
        AtomicInteger ai = Converter.convertToAtomicInteger(7);
        assertNotNull(ai);
        assertEquals(7, ai.get());

        AtomicLong al = Converter.convertToAtomicLong(123456789L);
        assertNotNull(al);
        assertEquals(123456789L, al.get());

        AtomicBoolean ab = Converter.convertToAtomicBoolean(true);
        assertNotNull(ab);
        assertTrue(ab.get());
    }

    @Test
    public void testDateAndTimeConversions() {
        // java.util.Date -> java.sql.Timestamp
        Date now = new Date();
        Timestamp ts = Converter.convertToTimestamp(now);
        assertNotNull(ts);
        assertEquals(now.getTime(), ts.getTime());

        // java.sql.Timestamp -> java.util.Date
        Date fromTs = Converter.convertToDate(ts);
        assertNotNull(fromTs);
        assertEquals(ts.getTime(), fromTs.getTime());

        // java.util.Date -> LocalDate
        LocalDate ld = Converter.convertToLocalDate(now);
        assertNotNull(ld);
        assertEquals(LocalDate.ofInstant(now.toInstant(), ZoneId.systemDefault()), ld);

        // java.util.Date -> LocalDateTime
        LocalDateTime ldt = Converter.convertToLocalDateTime(now);
        assertNotNull(ldt);
        assertEquals(LocalDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault()), ldt);

        // LocalDate -> ZonedDateTime (via default zone)
        ZonedDateTime zdt = Converter.convertToZonedDateTime(ld);
        assertNotNull(zdt);
        assertEquals(ld.atStartOfDay(ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testCalendarConversion() {
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 15, 12, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        Calendar result = Converter.convertToCalendar(cal);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.getTimeInMillis());
    }

    /* -------------------------------------------------
     *  Deprecated millisecond helpers – they delegate to the generic converter
     * ------------------------------------------------- */

    @Test
    public void testLocalDateToMillis() {
        LocalDate date = LocalDate.of(2020, Month.JANUARY, 1);
        long viaMethod = Converter.localDateToMillis(date);
        long viaGeneric = com.cedarsoftware.util.convert.Converter.getInstance()
                .convert(date, long.class);
        assertEquals(viaGeneric, viaMethod);
    }

    @Test
    public void testLocalDateTimeToMillis() {
        LocalDateTime dateTime = LocalDateTime.of(2020, Month.JANUARY, 1, 12, 34, 56);
        long viaMethod = Converter.localDateTimeToMillis(dateTime);
        long viaGeneric = com.cedarsoftware.util.convert.Converter.getInstance()
                .convert(dateTime, long.class);
        assertEquals(viaGeneric, viaMethod);
    }

    @Test
    public void testZonedDateTimeToMillis() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        long viaMethod = Converter.zonedDateTimeToMillis(zdt);
        long viaGeneric = com.cedarsoftware.util.convert.Converter.getInstance()
                .convert(zdt, long.class);
        assertEquals(viaGeneric, viaMethod);
    }

    /* -------------------------------------------------
     *  Support‑query methods
     * ------------------------------------------------- */

    @Test
    public void testIsConversionSupportedFor() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue(Converter.isConversionSupportedFor(Integer.class, String.class));
        assertFalse(Converter.isConversionSupportedFor(Thread.class, Integer.class));
    }

    @Test
    public void testAllSupportedConversions_NotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // Spot‑check that a known source (String) has at least one target
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
        assertTrue(targets.contains(Boolean.class));
    }

    @Test
    public void testGetSupportedConversions_NotEmpty() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        Set<String> stringTargets = map.get("java.lang.String");
        assertNotNull(stringTargets);
        assertTrue(stringTargets.contains("java.lang.Integer"));
        assertTrue(stringTargets.contains("java.lang.Boolean"));
    }

    /* -------------------------------------------------
     *  Adding a custom conversion and verifying it works
     * ------------------------------------------------- */

    @Test
    public void testAddCustomConversion() {
        // Custom conversion: Double -> String that prefixes "val:"
        com.cedarsoftware.util.convert.Converter internal = com.cedarsoftware.util.convert.Converter.getInstance();

        Convert<String> doubleToString = (from, conv) -> "val:" + ((Double) from).toString();

        // Add the conversion
        internal.addConversion(Double.class, String.class, doubleToString);

        // Verify that the static helper now uses the custom conversion
        String result = Converter.convert2String(3.14);
        assertEquals("val:3.14", result);
    }

    /* -------------------------------------------------
     *  Verify that primitive‑style helpers return the logical zero
     * ------------------------------------------------- */

    @Test
    public void testPrimitiveZeroValues() {
        assertEquals((byte)0, Converter.convert2byte(""));
        assertEquals((short)0, Converter.convert2short(""));
        assertEquals(0, Converter.convert2int(""));
        assertEquals(CommonValues.LONG_ZERO, Converter.convert2long(""));
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(""));
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(""));
        assertFalse(Converter.convert2boolean(""));
        assertEquals((char)0, Converter.convert2char(""));
    }

    /* -------------------------------------------------
     *  Ensure that convert2String returns empty string for empty input
     * ------------------------------------------------- */

    @Test
    public void testConvert2String_EmptyInput() {
        assertEquals("", Converter.convert2String(""));
    }
}
