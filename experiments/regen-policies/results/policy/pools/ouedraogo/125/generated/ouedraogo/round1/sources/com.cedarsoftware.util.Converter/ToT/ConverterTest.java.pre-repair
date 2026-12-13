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

    /* -------------------------------------------------------------
     *  Basic convert() usage – success cases
     * ------------------------------------------------------------- */
    @Test
    public void testConvertStringToInteger() {
        Integer i = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
    }

    @Test
    public void testConvertIntegerToString() {
        String s = Converter.convert(456, String.class);
        assertEquals("456", s);
    }

    @Test
    public void testConvertBooleanToString() {
        String s = Converter.convert(true, String.class);
        assertEquals("true", s);
    }

    @Test
    public void testConvertStringToLocalDate() {
        LocalDate date = Converter.convert("2024-04-27", LocalDate.class);
        assertEquals(LocalDate.of(2024, 4, 27), date);
    }

    @Test
    public void testConvertLocalDateToLong() {
        LocalDate ld = LocalDate.of(1970, 1, 2); // 1 day after epoch
        long epochMilli = Converter.convert(ld, long.class);
        assertEquals(86_400_000L, epochMilli);
    }

    /* -------------------------------------------------------------
     *  Null handling for primitive‑returning helpers
     * ------------------------------------------------------------- */
    @Test
    public void testConvert2int_NullInput() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2long_NullInput() {
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));
    }

    @Test
    public void testConvert2float_NullInput() {
        assertEquals(CommonValues.FLOAT_ZERO.floatValue(), Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvert2double_NullInput() {
        assertEquals(CommonValues.DOUBLE_ZERO.doubleValue(), Converter.convert2double(null), 0.0);
    }

    @Test
    public void testConvert2boolean_NullInput() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2char_NullInput() {
        assertEquals('\u0000', Converter.convert2char(null));
    }

    @Test
    public void testConvert2byte_NullInput() {
        assertEquals((byte) 0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2short_NullInput() {
        assertEquals((short) 0, Converter.convert2short(null));
    }

    /* -------------------------------------------------------------
     *  Object‑returning helpers – null input returns null
     * ------------------------------------------------------------- */
    @Test
    public void testConvertToInteger_NullInput() {
        assertNull(Converter.convertToInteger(null));
    }

    @Test
    public void testConvertToLong_NullInput() {
        assertNull(Converter.convertToLong(null));
    }

    @Test
    public void testConvertToDouble_NullInput() {
        assertNull(Converter.convertToDouble(null));
    }

    @Test
    public void testConvertToBoolean_NullInput() {
        assertNull(Converter.convertToBoolean(null));
    }

    @Test
    public void testConvertToCharacter_NullInput() {
        assertNull(Converter.convertToCharacter(null));
    }

    @Test
    public void testConvertToBigDecimal_NullInput() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvertToBigInteger_NullInput() {
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvertToSqlDate_NullInput() {
        assertNull(Converter.convertToSqlDate(null));
    }

    @Test
    public void testConvertToTimestamp_NullInput() {
        assertNull(Converter.convertToTimestamp(null));
    }

    @Test
    public void testConvertToDate_NullInput() {
        assertNull(Converter.convertToDate(null));
    }

    @Test
    public void testConvertToLocalDate_NullInput() {
        assertNull(Converter.convertToLocalDate(null));
    }

    @Test
    public void testConvertToZonedDateTime_NullInput() {
        assertNull(Converter.convertToZonedDateTime(null));
    }

    @Test
    public void testConvertToCalendar_NullInput() {
        assertNull(Converter.convertToCalendar(null));
    }

    /* -------------------------------------------------------------
     *  Helper methods that provide default objects for null input
     * ------------------------------------------------------------- */
    @Test
    public void testConvert2AtomicInteger_NullInput() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvert2AtomicLong_NullInput() {
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvert2AtomicBoolean_NullInput() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    /* -------------------------------------------------------------
     *  String conversion helpers – empty string handling
     * ------------------------------------------------------------- */
    @Test
    public void testConvert2String_NullInput() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToString_NullInput() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2BigDecimal_EmptyString() {
        BigDecimal bd = Converter.convert2BigDecimal("");
        assertEquals(BigDecimal.ZERO, bd);
    }

    @Test
    public void testConvert2BigInteger_EmptyString() {
        BigInteger bi = Converter.convert2BigInteger("");
        assertEquals(BigInteger.ZERO, bi);
    }

    /* -------------------------------------------------------------
     *  isConversionSupported* family
     * ------------------------------------------------------------- */
    @Test
    public void testIsConversionSupportedFor_Known() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
    }

    @Test
    public void testIsConversionSupportedFor_Unknown() {
        // No built‑in conversion from Thread to Integer
        assertFalse(Converter.isConversionSupportedFor(Thread.class, Integer.class));
    }

    @Test
    public void testIsDirectConversionSupported_Known() {
        assertTrue(Converter.isDirectConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsDirectConversionSupported_Inherited() {
        // String -> CharSequence is not a direct conversion; should be false
        assertFalse(Converter.isDirectConversionSupported(String.class, CharSequence.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported_Known() {
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Double.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported_Array() {
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported_Collection() {
        assertFalse(Converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    /* -------------------------------------------------------------
     *  allSupportedConversions / getSupportedConversions
     * ------------------------------------------------------------- */
    @Test
    public void testAllSupportedConversions_NotEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // Spot‑check that String can be converted to at least Integer
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversions_KeysAreClassNames() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        assertFalse(map.isEmpty());
        // Spot‑check same relationship as above using class names
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class.getName()));
    }

    /* -------------------------------------------------------------
     *  addConversion – custom conversion and overriding
     * ------------------------------------------------------------- */
    // Simple POJO used for custom conversion testing
    public static final class CustomHolder {
        private final String value;
        public CustomHolder(String v) { this.value = v; }
        public String getValue() { return value; }
        @Override public boolean equals(Object o) {
            return (o instanceof CustomHolder) && Objects.equals(value, ((CustomHolder) o).value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
    }

    @Test
    public void testAddConversion_NewConversion() {
        Convert<CustomHolder> conv = (from, converter) -> new CustomHolder(String.valueOf(from));
        Convert<?> previous = Converter.addConversion(String.class, CustomHolder.class, conv);
        assertNull(previous); // should be a brand‑new entry

        CustomHolder result = Converter.convert("test-value", CustomHolder.class);
        assertEquals(new CustomHolder("test-value"), result);
    }

    @Test
    public void testAddConversion_OverrideExisting() {
        // Override the existing String -> Integer conversion with a custom one
        Convert<Integer> custom = (from, converter) -> 999;
        Convert<?> old = Converter.addConversion(String.class, Integer.class, custom);
        assertNotNull(old); // there was an existing conversion

        Integer overridden = Converter.convert("any-string", Integer.class);
        assertEquals(Integer.valueOf(999), overridden);
    }

    /* -------------------------------------------------------------
     *  Deprecated date‑to‑millis helpers – they delegate to convert()
     * ------------------------------------------------------------- */
    @Test
    public void testDeprecatedLocalDateToMillis() {
        LocalDate ld = LocalDate.of(1970, 1, 1);
        long millis = Converter.localDateToMillis(ld);
        assertEquals(0L, millis);
    }

    @Test
    public void testDeprecatedLocalDateTimeToMillis() {
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 1);
        long millis = Converter.localDateTimeToMillis(ldt);
        // one second after epoch = 1000 ms
        assertEquals(1000L, millis);
    }

    @Test
    public void testDeprecatedZonedDateTimeToMillis() {
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(2), ZoneOffset.UTC);
        long millis = Converter.zonedDateTimeToMillis(zdt);
        assertEquals(2000L, millis);
    }

    /* -------------------------------------------------------------
     *  Error handling – illegal arguments
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConvert_NullTargetType() {
        Converter.convert("123", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddConversion_NullTarget() {
        Converter.addConversion(String.class, null, (from, conv) -> from);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddConversion_NullSource() {
        Converter.addConversion(null, Integer.class, (from, conv) -> 0);
    }
}
