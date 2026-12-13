package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ConverterTest {

    // -------------------------------------------------------------------------
    // 1.  List of public static methods (signatures) in Converter
    // -------------------------------------------------------------------------
    // public static <T> T convert(Object from, Class<T> toType)
    // public static boolean isConversionSupportedFor(Class<?> source, Class<?> target)
    // public static boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target)
    // public static Map<Class<?>, Set<Class<?>>> allSupportedConversions()
    // public static Map<String, Set<String>> getSupportedConversions()
    // public static Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction)
    // public static String convert2String(Object fromInstance)
    // public static String convertToString(Object fromInstance)
    // public static BigDecimal convert2BigDecimal(Object fromInstance)
    // public static BigDecimal convertToBigDecimal(Object fromInstance)
    // public static BigInteger convert2BigInteger(Object fromInstance)
    // public static BigInteger convertToBigInteger(Object fromInstance)
    // public static java.sql.Date convertToSqlDate(Object fromInstance)
    // public static Timestamp convertToTimestamp(Object fromInstance)
    // public static Date convertToDate(Object fromInstance)
    // public static LocalDate convertToLocalDate(Object fromInstance)
    // public static LocalDateTime convertToLocalDateTime(Object fromInstance)
    // public static ZonedDateTime convertToZonedDateTime(Object fromInstance)
    // public static Calendar convertToCalendar(Object fromInstance)
    // public static char convert2char(Object fromInstance)
    // public static Character convertToCharacter(Object fromInstance)
    // public static byte convert2byte(Object fromInstance)
    // public static Byte convertToByte(Object fromInstance)
    // public static short convert2short(Object fromInstance)
    // public static Short convertToShort(Object fromInstance)
    // public static int convert2int(Object fromInstance)
    // public static Integer convertToInteger(Object fromInstance)
    // public static long convert2long(Object fromInstance)
    // public static Long convertToLong(Object fromInstance)
    // public static float convert2float(Object fromInstance)
    // public static Float convertToFloat(Object fromInstance)
    // public static double convert2double(Object fromInstance)
    // public static Double convertToDouble(Object fromInstance)
    // public static boolean convert2boolean(Object fromInstance)
    // public static Boolean convertToBoolean(Object fromInstance)
    // public static AtomicInteger convert2AtomicInteger(Object fromInstance)
    // public static AtomicInteger convertToAtomicInteger(Object fromInstance)
    // public static AtomicLong convert2AtomicLong(Object fromInstance)
    // public static AtomicLong convertToAtomicLong(Object fromInstance)
    // public static AtomicBoolean convert2AtomicBoolean(Object fromInstance)
    // public static AtomicBoolean convertToAtomicBoolean(Object fromInstance)
    // @Deprecated public static long localDateToMillis(LocalDate localDate)
    // @Deprecated public static long localDateTimeToMillis(LocalDateTime localDateTime)
    // @Deprecated public static long zonedDateTimeToMillis(ZonedDateTime zonedDateTime)

    // -------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConvertStringToInteger() {
        Integer result = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testConvertStringToIntPrimitive() {
        int result = Converter.convert("456", int.class);
        assertEquals(456, result);
    }

    @Test
    public void testConvertNullToObjectReturnsNull() {
        assertNull(Converter.convert(null, String.class));
    }

    @Test
    public void testConvertNullToPrimitiveReturnsDefault() {
        assertEquals(0, Converter.convert(null, int.class));
        assertEquals(0L, Converter.convert(null, long.class));
        assertEquals(0.0f, Converter.convert(null, float.class), 0.0f);
        assertEquals(0.0d, Converter.convert(null, double.class), 0.0d);
        assertEquals(false, Converter.convert(null, boolean.class));
        assertEquals('\u0000', Converter.convert(null, char.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertWithNullTargetThrows() {
        Converter.convert("123", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedConversionThrows() {
        // Object cannot be converted to Integer directly
        Converter.convert(new Object(), Integer.class);
    }

    @Test
    public void testIsConversionSupportedForSimpleTypes() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsSimpleTypeConversionForArrayReturnsFalse() {
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    @Test
    public void testAllSupportedConversionsNotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
    }

    @Test
    public void testGetSupportedConversionsNotEmpty() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case & null‑handling tests for the convenience methods
    // -------------------------------------------------------------------------

    @Test
    public void testConvert2StringNullReturnsEmpty() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToStringNullReturnsNull() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2BigDecimalNullReturnsZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvert2BigIntegerNullReturnsZero() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
    }

    @Test
    public void testConvertToBigDecimalNullReturnsNull() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvertToBigIntegerNullReturnsNull() {
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvertToSqlDateNull() {
        assertNull(Converter.convertToSqlDate(null));
    }

    @Test
    public void testConvertToTimestampNull() {
        assertNull(Converter.convertToTimestamp(null));
    }

    @Test
    public void testConvertToDateNull() {
        assertNull(Converter.convertToDate(null));
    }

    @Test
    public void testConvertToLocalDateNull() {
        assertNull(Converter.convertToLocalDate(null));
    }

    @Test
    public void testConvertToLocalDateTimeNull() {
        assertNull(Converter.convertToLocalDateTime(null));
    }

    @Test
    public void testConvertToZonedDateTimeNull() {
        assertNull(Converter.convertToZonedDateTime(null));
    }

    @Test
    public void testConvertToCalendarNull() {
        assertNull(Converter.convertToCalendar(null));
    }

    @Test
    public void testConvert2charNullReturnsZeroChar() {
        assertEquals('\u0000', Converter.convert2char(null));
    }

    @Test
    public void testConvertToCharacterNullReturnsNull() {
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvert2byteNullReturnsZero() {
        assertEquals((byte)0, Converter.convert2byte(null));
    }

    @Test
    public void testConvertToByteNullReturnsNull() {
        assertNull(Converter.convertToByte(null));
    }

    @Test
    public void testConvert2shortNullReturnsZero() {
        assertEquals((short)0, Converter.convert2short(null));
    }

    @Test
    public void testConvertToShortNullReturnsNull() {
        assertNull(Converter.convertToShort(null));
    }

    @Test
    public void testConvert2intNullReturnsZero() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvertToIntegerNullReturnsNull() {
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    public void testConvert2longNullReturnsCommonZero() {
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));
    }

    @Test
    public void testConvertToLongNullReturnsNull() {
        assertNull(Converter.convertToLong(null));
    }

    @Test
    public void testConvert2floatNullReturnsCommonZero() {
        assertEquals(CommonValues.FLOAT_ZERO.floatValue(), Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvertToFloatNullReturnsNull() {
        assertNull(Converter.convertToFloat(null));
    }

    @Test
    public void testConvert2doubleNullReturnsCommonZero() {
        assertEquals(CommonValues.DOUBLE_ZERO.doubleValue(), Converter.convert2double(null), 0.0d);
    }

    @Test
    public void testConvertToDoubleNullReturnsNull() {
        assertNull(Converter.convertToDouble(null));
    }

    @Test
    public void testConvert2booleanNullReturnsFalse() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvertToBooleanNullReturnsNull() {
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testConvert2AtomicIntegerNullReturnsZeroAtomic() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvertToAtomicIntegerNullReturnsNull() {
        assertNull(Converter.convertToAtomicInteger(null));
    }

    @Test
    public void testConvert2AtomicLongNullReturnsZeroAtomic() {
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvertToAtomicLongNullReturnsNull() {
        assertNull(Converter.convertToAtomicLong(null));
    }

    @Test
    public void testConvert2AtomicBooleanNullReturnsFalseAtomic() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    @Test
    public void testConvertToAtomicBooleanNullReturnsNull() {
        assertNull(Converter.convertToAtomicBoolean(null));
    }

    // -------------------------------------------------------------------------
    // 4.  Deprecated epoch‑conversion helpers
    // -------------------------------------------------------------------------

    @Test
    public void testLocalDateToMillisEpoch() {
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        assertEquals(0L, Converter.localDateToMillis(epoch));
    }

    @Test
    public void testLocalDateTimeToMillisEpoch() {
        LocalDateTime epoch = LocalDateTime.ofEpochSecond(0, 0, ZoneOffset.UTC);
        assertEquals(0L, Converter.localDateTimeToMillis(epoch));
    }

    @Test
    public void testZonedDateTimeToMillisEpoch() {
        ZonedDateTime epoch = ZonedDateTime.ofInstant(Instant.ofEpochMilli(0), ZoneOffset.UTC);
        assertEquals(0L, Converter.zonedDateTimeToMillis(epoch));
    }

    // -------------------------------------------------------------------------
    // 5.  Custom conversion registration & cleanup
    // -------------------------------------------------------------------------

    private Convert<?> previousConversion = null;
    private static final Class<?> SOURCE = String.class;
    private static final Class<?> TARGET = Dummy.class;

    // Simple dummy class for custom conversion testing
    public static class Dummy {
        private final String value;
        Dummy(String v) { this.value = v; }
        public String getValue() { return value; }
    }

    @Before
    public void registerCustomConversion() {
        // Preserve any existing conversion so we can restore it later
        previousConversion = Converter.addConversion(SOURCE, TARGET,
                (from, conv) -> new Dummy(String.valueOf(from)));
    }

    @After
    public void restorePreviousConversion() {
        // Restore the original conversion (or remove if none existed)
        if (previousConversion != null) {
            Converter.addConversion(SOURCE, TARGET, previousConversion);
        } else {
            // No previous conversion – remove by adding a conversion that throws
            // (the library does not provide a direct remove, so we replace with a
            //  conversion that always fails, ensuring later tests are not polluted)
            Converter.addConversion(SOURCE, TARGET,
                    (from, conv) -> { throw new IllegalArgumentException("Removed"); });
        }
    }

    @Test
    public void testAddConversionAndUseIt() {
        Dummy d = Converter.convert("custom-value", Dummy.class);
        assertNotNull(d);
        assertEquals("custom-value", d.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCustomConversionRemovedThrows() {
        // First, remove the conversion by restoring a failing one
        Converter.addConversion(SOURCE, TARGET,
                (from, conv) -> { throw new IllegalArgumentException("Removed"); });
        // This should now throw
        Converter.convert("anything", Dummy.class);
    }

    // -------------------------------------------------------------------------
    // 6.  Additional realistic conversion examples
    // -------------------------------------------------------------------------

    @Test
    public void testStringToLocalDate() {
        LocalDate date = Converter.convert("2023-08-15", LocalDate.class);
        assertEquals(LocalDate.of(2023, 8, 15), date);
    }

    @Test
    public void testStringToTimestamp() {
        Timestamp ts = Converter.convert("2023-08-15T12:34:56.789Z", Timestamp.class);
        assertNotNull(ts);
        // Verify the epoch milliseconds roughly match the input string
        assertEquals(Instant.parse("2023-08-15T12:34:56.789Z").toEpochMilli(),
                ts.getTime());
    }

    @Test
    public void testMapToUUID() {
        Map<String, Object> map = Map.of(
                "mostSigBits", 0x123456789ABCDEFL,
                "leastSigBits", 0x0FEDCBA987654321L);
        java.util.UUID uuid = Converter.convert(map, java.util.UUID.class);
        assertNotNull(uuid);
        assertEquals(0x123456789ABCDEFL, uuid.getMostSignificantBits());
        assertEquals(0x0FEDCBA987654321L, uuid.getLeastSignificantBits());
    }

    @Test
    public void testConvertToCalendarAndBack() {
        Calendar cal = Converter.convertToCalendar(1622548800000L);
        assertNotNull(cal);
        assertEquals(1622548800000L, cal.getTimeInMillis());

        // Convert back to long via generic convert()
        long millis = Converter.convert(cal, long.class);
        assertEquals(1622548800000L, millis);
    }
}
