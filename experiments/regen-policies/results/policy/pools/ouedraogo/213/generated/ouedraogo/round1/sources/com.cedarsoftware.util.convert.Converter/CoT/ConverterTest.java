package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassValueMap;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import com.cedarsoftware.util.convert.Converter.ClassLevel;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /** Simple implementation of ConverterOptions that provides an empty overrides map. */
    private static final ConverterOptions OPTIONS = new ConverterOptions() {
        @Override
        public Map<ConversionPair, Convert<?>> getConverterOverrides() {
            return new HashMap<>();
        }
    };

    /** A tiny custom class used for testing user‑added conversions. */
    private static final class Custom {
        final String value;
        Custom(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            return (o instanceof Custom) && Objects.equals(value, ((Custom)o).value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
        @Override public String toString() { return "Custom[" + value + "]"; }
    }

    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    /* ----------------------------------------------------------------------
     *  Public API – simple accessor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetOptionsReturnsConstructorArgument() {
        Converter conv = new Converter(OPTIONS);
        assertSame("getOptions() must return the same instance passed to the constructor",
                OPTIONS, conv.getOptions());
    }

    @Test
    public void testPairCreationAndAccessors() {
        ConversionPair pair = Converter.pair(String.class, Integer.class);
        assertEquals(String.class, pair.getSource());
        assertEquals(Integer.class, pair.getTarget());
        // Equality & hashCode contract
        ConversionPair same = Converter.pair(String.class, Integer.class);
        assertEquals(pair, same);
        assertEquals(pair.hashCode(), same.hashCode());
        ConversionPair different = Converter.pair(Integer.class, String.class);
        assertNotEquals(pair, different);
    }

    /* ----------------------------------------------------------------------
     *  convert(...) – basic and edge‑case conversions
     * ---------------------------------------------------------------------- */

    @Test
    public void testConvertNullToObjectReturnsNull() {
        Converter conv = new Converter(OPTIONS);
        assertNull(conv.convert(null, String.class));
        assertNull(conv.convert(null, Integer.class)); // wrapper type
    }

    @Test
    public void testConvertNullToPrimitiveDefaults() {
        Converter conv = new Converter(OPTIONS);
        assertEquals(0, conv.convert(null, int.class).intValue());
        assertEquals(0L, conv.convert(null, long.class).longValue());
        assertEquals(0.0f, conv.convert(null, float.class).floatValue(), 0.0f);
        assertEquals(0.0d, conv.convert(null, double.class).doubleValue(), 0.0d);
        assertEquals(false, conv.convert(null, boolean.class));
        assertEquals('\u0000', conv.convert(null, char.class).charValue());
    }

    @Test
    public void testConvertStringToInteger() {
        Converter conv = new Converter(OPTIONS);
        Integer result = conv.convert("12345", Integer.class);
        assertEquals(Integer.valueOf(12345), result);
    }

    @Test
    public void testConvertUnsupportedThrowsIllegalArgumentException() {
        Converter conv = new Converter(OPTIONS);
        try {
            conv.convert(new Object(), UUID.class); // no direct conversion for Object -> UUID
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unsupported conversion"));
        }
    }

    @Test
    public void testConvertNullToTypeThrowsWhenTargetIsNull() {
        Converter conv = new Converter(OPTIONS);
        try {
            conv.convert("anything", null);
            fail("Expected IllegalArgumentException when target type is null");
        } catch (IllegalArgumentException e) {
            assertEquals("toType cannot be null", e.getMessage());
        }
    }

    @Test
    public void testEnumSetConversionFromArray() {
        Converter conv = new Converter(OPTIONS);
        Day[] days = { Day.MONDAY, Day.WEDNESDAY, Day.FRIDAY };
        @SuppressWarnings("unchecked")
        EnumSet<Day> set = (EnumSet<Day>) (Object) conv.convert(days, Day.class);
        assertEquals(EnumSet.of(Day.MONDAY, Day.WEDNESDAY, Day.FRIDAY), set);
    }

    /* ----------------------------------------------------------------------
     *  isCollectionConversionSupported(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsCollectionConversionSupportedArrayToList() {
        assertTrue(Converter.isCollectionConversionSupported(String[].class, List.class));
    }

    @Test
    public void testIsCollectionConversionSupportedEnumSetTargetThrows() {
        try {
            Converter.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet target");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("To convert to EnumSet"));
        }
    }

    @Test
    public void testIsCollectionConversionSupportedUnsupportedSource() {
        // Primitive type is not a collection/array, should be false
        assertFalse(Converter.isCollectionConversionSupported(int.class, List.class));
    }

    /* ----------------------------------------------------------------------
     *  Simple type conversion support queries
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsSimpleTypeConversionSupportedPositive() {
        Converter conv = new Converter(OPTIONS);
        assertTrue(conv.isSimpleTypeConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupportedNegativeForCollections() {
        Converter conv = new Converter(OPTIONS);
        assertFalse(conv.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    /* ----------------------------------------------------------------------
     *  Full conversion‑support queries (including arrays)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsConversionSupportedForArrayToArrayWithComponentConversion() {
        Converter conv = new Converter(OPTIONS);
        assertTrue(conv.isConversionSupportedFor(String[].class, Integer[].class));
    }

    @Test
    public void testIsConversionSupportedForArrayToArraySameComponentReturnsFalse() {
        Converter conv = new Converter(OPTIONS);
        // No special array‑to‑array conversion when component types are identical
        assertFalse(conv.isConversionSupportedFor(Integer[].class, Integer[].class));
    }

    /* ----------------------------------------------------------------------
     *  addConversion(...) – user defined conversion
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomConversion() {
        Converter conv = new Converter(OPTIONS);
        // Register a conversion from String to Custom
        conv.addConversion(String.class, Custom.class,
                (from, c) -> new Custom((String) from));

        Custom result = conv.convert("myValue", Custom.class);
        assertEquals(new Custom("myValue"), result);
    }

    /* ----------------------------------------------------------------------
     *  getSupportedConversions() – sanity check of the public map
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSupportedConversionsContainsKnownEntry() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        // The built‑in conversion from String to Integer must be present.
        Set<String> targets = map.get("String");
        assertNotNull("String should be a source key", targets);
        assertThat(targets, hasItem("Integer"));
    }

    /* ----------------------------------------------------------------------
     *  allSupportedConversions() – ensure the method returns a non‑empty map
     * ---------------------------------------------------------------------- */

    @Test
    public void testAllSupportedConversionsNonEmpty() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertFalse("The map of supported conversions should not be empty", map.isEmpty());
        // Spot‑check that String → Integer is present.
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
    }
}
