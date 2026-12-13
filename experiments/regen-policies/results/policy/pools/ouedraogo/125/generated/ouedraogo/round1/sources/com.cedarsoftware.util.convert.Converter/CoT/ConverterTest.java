package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import com.cedarsoftware.util.convert.Converter.ClassLevel;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ConverterTest {

    /** Simple enum used for collection‑conversion tests. */
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    /** Dummy class for custom conversion tests. */
    private static final class Dummy {
        final String value;
        Dummy(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            return (o instanceof Dummy) && Objects.equals(value, ((Dummy) o).value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
        @Override public String toString() { return "Dummy[" + value + "]"; }
    }

    /** Minimal {@link ConverterOptions} implementation for tests. */
    private static final ConverterOptions OPTIONS = new ConverterOptions() {
        @Override public Map<ConversionPair, Convert<?>> getConverterOverrides() {
            return new ConcurrentHashMap<>();
        }
    };

    /** Helper to create a fresh {@link Converter} instance for each test. */
    private static Converter newConverter() {
        return new Converter(OPTIONS);
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Public API discovery – basic sanity checks                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetOptionsReturnsSuppliedOptions() {
        Converter converter = newConverter();
        assertSame("getOptions() should return the options supplied to the constructor",
                OPTIONS, converter.getOptions());
    }

    @Test
    public void testConvertStringToInteger() {
        Converter converter = newConverter();
        Integer result = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testConvertNullToPrimitiveIntReturnsZero() {
        Converter converter = newConverter();
        int result = converter.convert(null, int.class);
        assertEquals(0, result);
    }

    @Test
    public void testConvertNullToPrimitiveBooleanReturnsFalse() {
        Converter converter = newConverter();
        boolean result = converter.convert(null, boolean.class);
        assertFalse("null → boolean should be false", result);
    }

    @Test
    public void testConvertNullToObjectReturnsNull() {
        Converter converter = newConverter();
        String result = converter.convert(null, String.class);
        assertNull("null → reference type should be null", result);
    }

    @Test
    public void testAddCustomConversion() {
        Converter converter = newConverter();

        // Register a custom conversion from String → Dummy
        converter.addConversion(String.class, Dummy.class,
                (from, conv, target) -> new Dummy((String) from));

        Dummy expected = new Dummy("custom");
        Dummy actual = converter.convert("custom", Dummy.class);
        assertEquals("custom conversion should produce expected Dummy instance", expected, actual);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertUnsupportedThrowsException() {
        Converter converter = newConverter();
        // No built‑in conversion from Object → UUID, should fail
        converter.convert(new Object(), UUID.class);
    }

    /* --------------------------------------------------------------------- */
    /*  2.  Collection‑conversion support checks                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsCollectionConversionSupportedArrayToList() {
        Converter converter = newConverter();
        assertTrue("int[] → List should be supported",
                converter.isCollectionConversionSupported(int[].class, List.class));
    }

    @Test
    public void testIsCollectionConversionSupportedListToArray() {
        Converter converter = newConverter();
        assertTrue("List → String[] should be supported",
                converter.isCollectionConversionSupported(List.class, String[].class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsCollectionConversionSupportedEnumSetTargetThrows() {
        Converter converter = newConverter();
        // Target is raw EnumSet – API requires a concrete enum class instead
        converter.isCollectionConversionSupported(Day[].class, EnumSet.class);
    }

    @Test
    public void testIsCollectionConversionSupportedNonCollectionReturnsFalse() {
        Converter converter = newConverter();
        assertFalse("String → Integer is not a collection conversion",
                converter.isCollectionConversionSupported(String.class, Integer.class));
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Simple‑type conversion support checks                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsSimpleTypeConversionSupportedPositive() {
        Converter converter = newConverter();
        assertTrue("String → Integer should be a simple type conversion",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupportedNegative() {
        Converter converter = newConverter();
        assertFalse("List → Set is not a simple (non‑collection) conversion",
                converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Direct‑conversion support checks                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsDirectConversionSupportedPositive() {
        Converter converter = newConverter();
        assertTrue("String → Integer is a direct conversion (present in CONVERSION_DB)",
                converter.isDirectConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsDirectConversionSupportedNegative() {
        Converter converter = newConverter();
        assertFalse("String → List is not a direct conversion (requires collection handling)",
                converter.isDirectConversionSupported(String.class, List.class));
    }

    /* --------------------------------------------------------------------- */
    /*  5.  Full conversion‑support checks (including inheritance)           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsConversionSupportedForPositive() {
        Converter converter = newConverter();
        assertTrue("String → Integer is supported (direct)", converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("int[] → List is supported (collection conversion)",
                converter.isConversionSupportedFor(int[].class, List.class));
    }

    @Test
    public void testIsConversionSupportedForNegative() {
        Converter converter = newConverter();
        assertFalse("String → Map is not supported (no direct nor collection path)",
                converter.isConversionSupportedFor(String.class, Map.class));
    }

    /* --------------------------------------------------------------------- */
    /*  6.  Supported‑conversion listings                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAllSupportedConversionsContainsKnownMapping() {
        Converter converter = newConverter();
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull("String source should be present in allSupportedConversions()", targets);
        assertTrue("String → Integer must be listed as a supported conversion",
                targets.contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversionsContainsKnownMappingByName() {
        Converter converter = newConverter();
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get("String");
        assertNotNull("String source name should be present in getSupportedConversions()", targets);
        assertTrue("String → Integer (by name) must be listed",
                targets.contains("Integer"));
    }

    /* --------------------------------------------------------------------- */
    /*  7.  Edge‑case handling for collection‑to‑EnumSet conversion          */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConvertArrayToEnumSetThrowsWhenTargetIsRawEnumSet() {
        // The API requires the target enum class, not EnumSet.class.
        Converter converter = newConverter();
        Day[] days = { Day.MONDAY, Day.FRIDAY };
        // This call should trigger the same IllegalArgumentException that
        // attemptCollectionConversion throws for a raw EnumSet target.
        converter.convert(days, EnumSet.class);
    }

    /* --------------------------------------------------------------------- */
    /*  8.  Verify that primitive wrapper handling works via convert(null) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConvertNullToPrimitiveCharReturnsNullChar() {
        Converter converter = newConverter();
        char result = converter.convert(null, char.class);
        assertEquals("null → char should be '\\0'", '\0', result);
    }

    @Test
    public void testConvertNullToPrimitiveLongReturnsZero() {
        Converter converter = newConverter();
        long result = converter.convert(null, long.class);
        assertEquals("null → long should be 0L", 0L, result);
    }
}
