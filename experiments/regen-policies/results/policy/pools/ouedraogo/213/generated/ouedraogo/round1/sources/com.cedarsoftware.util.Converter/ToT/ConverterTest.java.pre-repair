package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConverterOptions;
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

    /* ----------------------------------------------------------------------
     *  Test convert(...) – normal conversions, null handling and error cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertStringToInteger() {
        Integer result = Converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testConvertNullToPrimitiveIntReturnsZero() {
        int result = Converter.convert(null, int.class);
        assertEquals(0, result);
    }

    @Test
    public void testConvertNullToWrapperIntegerReturnsNull() {
        Integer result = Converter.convert(null, Integer.class);
        assertNull(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullTargetClassThrowsException() {
        // toType == null should trigger IllegalArgumentException
        Converter.convert("test", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertUnsupportedSourceThrowsException() {
        // No built‑in conversion from Object to Integer
        Converter.convert(new Object(), Integer.class);
    }

    @Test
    public void testConvertDateToTimestamp() {
        Date now = new Date();
        Timestamp ts = Converter.convert(now, Timestamp.class);
        assertNotNull(ts);
        assertEquals(now.getTime(), ts.getTime());
    }

    @Test
    public void testConvertLocalDateToLongEpochMillis() {
        LocalDate ld = LocalDate.of(1970, 1, 2); // one day after epoch
        Long millis = Converter.convert(ld, long.class);
        assertEquals(Long.valueOf(24L * 60 * 60 * 1000), millis);
    }

    /* ----------------------------------------------------------------------
     *  Test the various convenience conversion helpers (convert2X / convertToX)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvert2StringHandlesNullAsEmpty() {
        assertEquals("", Converter.convert2String(null));
        assertEquals("hello", Converter.convert2String("hello"));
    }

    @Test
    public void testConvertToStringReturnsNullWhenInputIsNull() {
        assertNull(Converter.convertToString(null));
        assertEquals("world", Converter.convertToString("world"));
    }

    @Test
    public void testConvert2BigDecimalNullReturnsZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvertToBigDecimalNullReturnsNull() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvert2AtomicIntegerNullCreatesZeroAtomic() {
        assertEquals(0, Converter.convert2AtomicInteger(null).get());
    }

    @Test
    public void testConvert2AtomicBooleanNullCreatesFalseAtomic() {
        assertFalse(Converter.convert2AtomicBoolean(null).get());
    }

    /* ----------------------------------------------------------------------
     *  Test isConversionSupportedFor – includes array component checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsConversionSupportedForSimpleTypes() {
        assertTrue(Converter.isConversionSupportedFor(String.class, Integer.class));
        assertFalse(Converter.isConversionSupportedFor(String.class, UUID.class));
    }

    @Test
    public void testIsConversionSupportedForArrayComponent() {
        // String[] -> Integer[] is supported because String->Integer is supported
        assertTrue(Converter.isConversionSupportedFor(String[].class, Integer[].class));
        // String[] -> LocalDate[] is NOT supported (no direct String->LocalDate component conversion)
        assertFalse(Converter.isConversionSupportedFor(String[].class, LocalDate[].class));
    }

    /* ----------------------------------------------------------------------
     *  Test isSimpleTypeConversionSupported – excludes collections/arrays
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsSimpleTypeConversionSupportedPositive() {
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Double.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupportedNegativeForArray() {
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    @Test
    public void testIsSimpleTypeConversionSupportedNegativeForCollection() {
        assertFalse(Converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    /* ----------------------------------------------------------------------
     *  Test allSupportedConversions / getSupportedConversions
     * ---------------------------------------------------------------------- */

    @Test
    public void testAllSupportedConversionsContainsKnownMapping() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNotNull(map);
        assertTrue(map.containsKey(String.class));
        assertTrue(map.get(String.class).contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversionsContainsStringNames() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertNotNull(map);
        Set<String> targets = map.get("java.lang.String");
        assertNotNull(targets);
        assertTrue(targets.contains("java.lang.Integer"));
    }

    /* ----------------------------------------------------------------------
     *  Test addConversion – custom conversion registration and overriding
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomConversionAndUseIt() {
        // custom conversion: Boolean -> String "yes"/"no"
        Convert<String> boolToString = (from, conv) -> ((Boolean) from) ? "yes" : "no";

        Convert<?> previous = Converter.addConversion(Boolean.class, String.class, boolToString);
        // there should be no previous conversion for Boolean->String
        assertNull(previous);

        // Verify the new conversion works
        assertEquals("yes", Converter.convert(true, String.class));
        assertEquals("no", Converter.convert(false, String.class));
    }

    @Test
    public void testAddConversionOverridesExisting() {
        // Existing conversion String->Integer already exists.
        Convert<Integer> custom = (from, conv) -> 999; // ignore input, always 999
        Convert<?> previous = Converter.addConversion(String.class, Integer.class, custom);
        assertNotNull(previous); // should have overridden the default

        // Now conversion should return 999 regardless of the string content
        assertEquals(Integer.valueOf(999), Converter.convert("12345", Integer.class));

        // Restore original behavior for other tests (optional cleanup)
        // Re‑add the original default conversion using the previously saved instance
        if (previous != null) {
            Converter.addConversion(String.class, Integer.class, (Convert<Integer>) previous);
        }
    }

    /* ----------------------------------------------------------------------
     *  Test deprecated helpers (they delegate to convert(..., long.class))
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeprecatedLocalDateToMillis() {
        LocalDate ld = LocalDate.of(1970, 1, 2);
        long expected = 24L * 60 * 60 * 1000;
        assertEquals(expected, Converter.localDateToMillis(ld));
    }

    @Test
    public void testDeprecatedLocalDateTimeToMillis() {
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 1, 0, 0);
        long expected = 60L * 60 * 1000; // one hour in ms
        assertEquals(expected, Converter.localDateTimeToMillis(ldt));
    }

    @Test
    public void testDeprecatedZonedDateTimeToMillis() {
        ZonedDateTime zdt = ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, java.time.ZoneOffset.UTC);
        assertEquals(0L, Converter.zonedDateTimeToMillis(zdt));
    }

    /* ----------------------------------------------------------------------
     *  Additional primitive helper tests – ensure default values on null
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrimitiveHelpersReturnDefaultsOnNull() {
        assertEquals((char) 0, Converter.convert2char(null));
        assertEquals((byte) 0, Converter.convert2byte(null));
        assertEquals((short) 0, Converter.convert2short(null));
        assertEquals(0, Converter.convert2int(null));
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testWrapperHelpersReturnNullOnNullInput() {
        assertNull(Converter.convertToCharacter(null));
        assertNull(Converter.convertToByte(null));
        assertNull(Converter.convertToShort(null));
        assertNull(Converter.convertToInteger(null));
        assertNull(Converter.convertToLong(null));
        assertNull(Converter.convertToFloat(null));
        assertNull(Converter.convertToDouble(null));
        assertNull(Converter.convertToBoolean(null));
    }

    /* ----------------------------------------------------------------------
     *  Verify that convert(...) works with a custom ConverterOptions instance
     * ---------------------------------------------------------------------- */

    @Test
    public void testConverterWithCustomOptionsDoesNotAffectStaticWrapper() {
        // Create a new underlying converter with custom options (no overrides)
        ConverterOptions options = new DefaultConverterOptions();
        com.cedarsoftware.util.convert.Converter custom = new com.cedarsoftware.util.convert.Converter(options);

        // Use identity method to prove we can pass a custom converter
        String identity = com.cedarsoftware.util.convert.Converter.identity("test", custom);
        assertEquals("test", identity);

        // The static wrapper should still behave identically
        assertEquals(Integer.valueOf(7), Converter.convert("7", Integer.class));
    }
}
