package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /* -----------------------------------------------------------------------
     *  List of public methods (extracted from Converter)
     * -----------------------------------------------------------------------
     *
     *  public static <T> T convert(Object from, Class<T> toType)
     *  public static boolean isConversionSupportedFor(Class<?> source, Class<?> target)
     *  public static boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target)
     *  public static Map<Class<?>, Set<Class<?>>> allSupportedConversions()
     *  public static Map<String, Set<String>> getSupportedConversions()
     *  public static Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction)
     *  public static String convert2String(Object fromInstance)
     *  public static String convertToString(Object fromInstance)
     *  public static BigDecimal convert2BigDecimal(Object fromInstance)
     *  public static BigDecimal convertToBigDecimal(Object fromInstance)
     *  public static BigInteger convert2BigInteger(Object fromInstance)
     *  public static BigInteger convertToBigInteger(Object fromInstance)
     *  public static java.sql.Date convertToSqlDate(Object fromInstance)
     *  public static Timestamp convertToTimestamp(Object fromInstance)
     *  public static Date convertToDate(Object fromInstance)
     *  public static LocalDate convertToLocalDate(Object fromInstance)
     *  public static LocalDateTime convertToLocalDateTime(Object fromInstance)
     *  public static ZonedDateTime convertToZonedDateTime(Object fromInstance)
     *  public static Calendar convertToCalendar(Object fromInstance)
     *  public static char convert2char(Object fromInstance)
     *  public static Character convertToCharacter(Object fromInstance)
     *  public static byte convert2byte(Object fromInstance)
     *  public static Byte convertToByte(Object fromInstance)
     *  public static short convert2short(Object fromInstance)
     *  public static Short convertToShort(Object fromInstance)
     *  public static int convert2int(Object fromInstance)
     *  public static Integer convertToInteger(Object fromInstance)
     *  public static long convert2long(Object fromInstance)
     *  public static Long convertToLong(Object fromInstance)
     *  public static float convert2float(Object fromInstance)
     *  public static Float convertToFloat(Object fromInstance)
     *  public static double convert2double(Object fromInstance)
     *  public static Double convertToDouble(Object fromInstance)
     *  public static boolean convert2boolean(Object fromInstance)
     *  public static Boolean convertToBoolean(Object fromInstance)
     *  public static AtomicInteger convert2AtomicInteger(Object fromInstance)
     *  public static AtomicInteger convertToAtomicInteger(Object fromInstance)
     *  public static AtomicLong convert2AtomicLong(Object fromInstance)
     *  public static AtomicLong convertToAtomicLong(Object fromInstance)
     *  public static AtomicBoolean convert2AtomicBoolean(Object fromInstance)
     *  public static AtomicBoolean convertToAtomicBoolean(Object fromInstance)
     *  @Deprecated public static long localDateToMillis(LocalDate localDate)
     *  @Deprecated public static long localDateTimeToMillis(LocalDateTime localDateTime)
     *  @Deprecated public static long zonedDateTimeToMillis(ZonedDateTime zonedDateTime)
     *
     */

    /* -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testConvertStringToInteger() {
        Integer i = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
    }

    @Test
    public void testConvertStringToLongPrimitive() {
        long l = Converter.convert("456", long.class);
        assertEquals(456L, l);
    }

    @Test
    public void testConvertNullToObjectReturnsNull() {
        assertNull(Converter.convert(null, String.class));
    }

    @Test
    public void testConvertNullToPrimitiveReturnsDefault() {
        assertEquals(0, (int) Converter.convert(null, int.class));
        assertEquals(0L, (long) Converter.convert(null, long.class));
        assertEquals(false, (boolean) Converter.convert(null, boolean.class));
        assertEquals('\u0000', (char) Converter.convert(null, char.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertWithNullTargetThrows() {
        Converter.convert("test", null);
    }

    @Test
    public void testUnsupportedConversionThrows() {
        try {
            // Trying to convert a String to a Thread (unlikely to be supported)
            Converter.convert("abc", Thread.class);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* -----------------------------------------------------------------------
     *  Null‑handling helper methods
     * ----------------------------------------------------------------------- */

    @Test
    public void testConvert2StringNull() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToStringNull() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2BigDecimalNullAndEmpty() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));
    }

    @Test
    public void testConvertToBigDecimalEmptyString() {
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));
    }

    @Test
    public void testConvert2BigIntegerNullAndEmpty() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));
    }

    @Test
    public void testConvertToBigIntegerEmptyString() {
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));
    }

    /* -----------------------------------------------------------------------
     *  Primitive‑to‑wrapper conversion edge cases
     * ----------------------------------------------------------------------- */

    @Test
    public void testConvert2charNull() {
        assertEquals('\u0000', Converter.convert2char(null));
    }

    @Test
    public void testConvert2byteNull() {
        assertEquals((byte)0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2shortNull() {
        assertEquals((short)0, Converter.convert2short(null));
    }

    @Test
    public void testConvert2intNull() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2longNull() {
        assertEquals(0L, Converter.convert2long(null));
    }

    @Test
    public void testConvert2floatNull() {
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvert2doubleNull() {
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);
    }

    @Test
    public void testConvert2booleanNull() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2AtomicIntegerNull() {
        assertEquals(0, Converter.convert2AtomicInteger(null).get());
    }

    @Test
    public void testConvert2AtomicLongNull() {
        assertEquals(0L, Converter.convert2AtomicLong(null).get());
    }

    @Test
    public void testConvert2AtomicBooleanNull() {
        assertFalse(Converter.convert2AtomicBoolean(null).get());
    }

    /* -----------------------------------------------------------------------
     *  Date/Time conversion tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testConvertStringToLocalDate() {
        LocalDate date = Converter.convert("2024-01-15", LocalDate.class);
        assertEquals(LocalDate.of(2024, 1, 15), date);
    }

    @Test
    public void testConvertStringToLocalDateTime() {
        LocalDateTime ldt = Converter.convert("2024-01-15T12:34:56", LocalDateTime.class);
        assertEquals(LocalDateTime.of(2024, 1, 15, 12, 34, 56), ldt);
    }

    @Test
    public void testConvertStringToZonedDateTime() {
        ZonedDateTime zdt = Converter.convert("2024-01-15T12:34:56+01:00[Europe/Paris]", ZonedDateTime.class);
        assertEquals(ZonedDateTime.parse("2024-01-15T12:34:56+01:00[Europe/Paris]"), zdt);
    }

    /* -----------------------------------------------------------------------
     *  isConversionSupportedFor / isSimpleTypeConversionSupported tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testIsConversionSupportedForSimpleTypes() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsConversionSupportedForArray() {
        // String[] -> Integer[] is supported (component conversion + array conversion)
        assertTrue(Converter.isConversionSupportedFor(String[].class, Integer[].class));
        // Array to non‑array should be false
        assertFalse(Converter.isConversionSupportedFor(String[].class, Integer.class));
        // Simple type check must be false for arrays
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    @Test
    public void testIsConversionSupportedForUnsupported() {
        assertFalse(Converter.isConversionSupportedFor(Thread.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Thread.class, String.class));
    }

    /* -----------------------------------------------------------------------
     *  allSupportedConversions / getSupportedConversions sanity checks
     * ----------------------------------------------------------------------- */

    @Test
    public void testAllSupportedConversionsNotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // Spot‑check that String can be converted to at least Integer
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversionsNotEmpty() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        Set<String> targets = map.get("java.lang.String");
        assertNotNull(targets);
        assertTrue(targets.contains("java.lang.Integer"));
    }

    /* -----------------------------------------------------------------------
     *  addConversion custom converter tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testAddCustomConversion() {
        // custom conversion from String to UUID (simple example)
        Convert<UUID> uuidConvert = (from, conv) -> UUID.nameUUIDFromBytes(((String) from).getBytes());

        Convert<?> previous = Converter.addConversion(String.class, UUID.class, uuidConvert);
        assertNull(previous); // there should be no previous conversion for String->UUID

        UUID result = Converter.convert("my-test", UUID.class);
        assertNotNull(result);
        // Deterministic check: same input yields same UUID
        UUID expected = UUID.nameUUIDFromBytes("my-test".getBytes());
        assertEquals(expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddConversionNullTargetThrows() {
        Converter.addConversion(String.class, null, (from, conv) -> null);
    }

    /* -----------------------------------------------------------------------
     *  Deprecated epoch‑millis helper methods
     * ----------------------------------------------------------------------- */

    @Test
    public void testDeprecatedLocalDateToMillis() {
        LocalDate ld = LocalDate.of(2023, 3, 10);
        long viaDeprecated = Converter.localDateToMillis(ld);
        long viaGeneric = Converter.convert(ld, long.class);
        assertEquals(viaGeneric, viaDeprecated);
    }

    @Test
    public void testDeprecatedLocalDateTimeToMillis() {
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 10, 15, 30, 45);
        long viaDeprecated = Converter.localDateTimeToMillis(ldt);
        long viaGeneric = Converter.convert(ldt, long.class);
        assertEquals(viaGeneric, viaDeprecated);
    }

    @Test
    public void testDeprecatedZonedDateTimeToMillis() {
        ZonedDateTime zdt = ZonedDateTime.now();
        long viaDeprecated = Converter.zonedDateTimeToMillis(zdt);
        long viaGeneric = Converter.convert(zdt, long.class);
        assertEquals(viaGeneric, viaDeprecated);
    }

    /* -----------------------------------------------------------------------
     *  Additional conversion sanity checks (covering a few more overloads)
     * ----------------------------------------------------------------------- */

    @Test
    public void testConvertToSqlDate() {
        java.util.Date now = new java.util.Date();
        java.sql.Date sqlDate = Converter.convertToSqlDate(now);
        assertEquals(now.getTime(), sqlDate.getTime());
    }

    @Test
    public void testConvertToTimestamp() {
        java.util.Date now = new java.util.Date();
        Timestamp ts = Converter.convertToTimestamp(now);
        assertEquals(now.getTime(), ts.getTime());
    }

    @Test
    public void testConvertToCalendar() {
        Date now = new Date();
        Calendar cal = Converter.convertToCalendar(now);
        assertNotNull(cal);
        assertEquals(now.getTime(), cal.getTimeInMillis());
    }

    @Test
    public void testConvertToCharacter() {
        Character ch = Converter.convertToCharacter("Z");
        assertEquals(Character.valueOf('Z'), ch);
    }

    @Test
    public void testConvertToBoolean() {
        Boolean b = Converter.convertToBoolean("true");
        assertTrue(b);
        Boolean b2 = Converter.convertToBoolean("false");
        assertFalse(b2);
    }

    @Test
    public void testConvertToAtomicInteger() {
        AtomicInteger ai = Converter.convertToAtomicInteger("42");
        assertEquals(42, ai.get());
    }

    @Test
    public void testConvertToAtomicLong() {
        AtomicLong al = Converter.convertToAtomicLong("1234567890123");
        assertEquals(1234567890123L, al.get());
    }

    @Test
    public void testConvertToAtomicBoolean() {
        AtomicBoolean ab = Converter.convertToAtomicBoolean("true");
        assertTrue(ab.get());
    }
}
