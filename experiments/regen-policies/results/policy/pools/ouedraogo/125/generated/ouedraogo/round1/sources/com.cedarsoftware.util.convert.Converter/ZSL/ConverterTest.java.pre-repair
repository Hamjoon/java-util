package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import com.cedarsoftware.util.convert.Converter.ClassLevel;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ConverterTest {

    /** Simple enum used for EnumSet conversion tests. */
    private enum Day {
        MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
    }

    /** Minimal {@link ConverterOptions} implementation – only overrides the map of user conversions. */
    private static ConverterOptions minimalOptions() {
        return new ConverterOptions() {
            @Override
            public Map<ConversionPair, Convert<?>> getConverterOverrides() {
                return new ConcurrentHashMap<>();
            }
        };
    }

    /** Helper to create a fresh Converter for each test. */
    private static Converter newConverter() {
        return new Converter(minimalOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic primitive / wrapper conversions                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStringToIntegerConversion() {
        Converter conv = newConverter();
        Integer result = conv.convert("12345", Integer.class);
        assertEquals(Integer.valueOf(12345), result);
    }

    @Test
    public void testStringToLongConversion() {
        Converter conv = newConverter();
        Long result = conv.convert("9876543210", Long.class);
        assertEquals(Long.valueOf(9876543210L), result);
    }

    @Test
    public void testStringToBooleanConversion() {
        Converter conv = newConverter();
        Boolean trueVal = conv.convert("true", Boolean.class);
        Boolean falseVal = conv.convert("false", Boolean.class);
        assertTrue(trueVal);
        assertFalse(falseVal);
    }

    @Test
    public void testNullHandlingForObjectTypes() {
        Converter conv = newConverter();
        assertNull(conv.convert(null, String.class));
        assertNull(conv.convert(null, Integer.class));
        assertNull(conv.convert(null, UUID.class));
    }

    @Test
    public void testNullHandlingForPrimitiveTypes() {
        Converter conv = newConverter();
        // int primitive – should return 0
        int intResult = conv.convert(null, int.class);
        assertEquals(0, intResult);
        // boolean primitive – should return false
        boolean boolResult = conv.convert(null, boolean.class);
        assertFalse(boolResult);
        // char primitive – should return '\0'
        char charResult = conv.convert(null, char.class);
        assertEquals('\0', charResult);
    }

    /* ---------------------------------------------------------------------- */
    /*  Collection conversion support                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsCollectionConversionSupported_ArrayToList() {
        Converter conv = newConverter();
        assertTrue(conv.isCollectionConversionSupported(String[].class, List.class));
    }

    @Test
    public void testIsCollectionConversionSupported_ListToArray() {
        Converter conv = newConverter();
        assertTrue(conv.isCollectionConversionSupported(ArrayList.class, String[].class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsCollectionConversionSupported_TargetEnumSetThrows() {
        Converter conv = newConverter();
        // The method is defined to throw IllegalArgumentException when the target is an EnumSet type.
        conv.isCollectionConversionSupported(String[].class, EnumSet.class);
    }

    @Test
    public void testArrayToEnumSetConversion() {
        Converter conv = newConverter();
        Object[] source = {Day.MONDAY, "WEDNESDAY", 5}; // 5 -> SATURDAY (ordinal)
        @SuppressWarnings("unchecked")
        EnumSet<Day> result = (EnumSet<Day>) (Object) conv.convert(source, Day.class);
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(Day.MONDAY));
        assertTrue(result.contains(Day.WEDNESDAY));
        assertTrue(result.contains(Day.SATURDAY));
    }

    @Test
    public void testEnumSetToArrayConversion() {
        Converter conv = newConverter();
        EnumSet<Day> source = EnumSet.of(Day.TUESDAY, Day.THURSDAY);
        Day[] result = conv.convert(source, Day[].class);
        assertArrayEquals(new Day[]{Day.TUESDAY, Day.THURSDAY}, result);
    }

    @Test
    public void testCollectionToCollectionConversion() {
        Converter conv = newConverter();
        List<Integer> source = Arrays.asList(1, 2, 3);
        Set<Integer> result = conv.convert(source, Set.class);
        assertEquals(new HashSet<>(Arrays.asList(1, 2, 3)), result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Direct / simple conversion detection                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsDirectConversionSupported_SimpleTypes() {
        Converter conv = newConverter();
        assertTrue(conv.isDirectConversionSupported(String.class, Integer.class));
        assertTrue(conv.isDirectConversionSupported(Integer.class, String.class));
        // No direct conversion defined between String and UUID (requires map handling)
        assertFalse(conv.isDirectConversionSupported(String.class, UUID.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        Converter conv = newConverter();
        assertTrue(conv.isSimpleTypeConversionSupported(String.class, Integer.class));
        // Collections are excluded
        assertFalse(conv.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    @Test
    public void testIsConversionSupportedFor_ArrayComponentConversion() {
        Converter conv = newConverter();
        // String[] -> Integer[] should be supported because String->Integer exists
        assertTrue(conv.isConversionSupportedFor(String[].class, Integer[].class));
        // String[] -> Boolean[] also supported
        assertTrue(conv.isConversionSupportedFor(String[].class, Boolean[].class));
        // String[] -> Day[] (enum) is NOT a direct conversion – should be false
        assertFalse(conv.isConversionSupportedFor(String[].class, Day[].class));
    }

    /* ---------------------------------------------------------------------- */
    /*  Inheritance based conversion (fallback)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInheritedConversion_NumberToLong() {
        Converter conv = newConverter();
        Number src = Double.valueOf(42.5);
        Long result = conv.convert(src, Long.class);
        // The conversion truncates the decimal part
        assertEquals(Long.valueOf(42L), result);
    }

    @Test
    public void testInheritedConversion_SubclassToSuperclass() {
        Converter conv = newConverter();
        java.sql.Date sqlDate = new java.sql.Date(System.currentTimeMillis());
        // java.sql.Date is a subclass of java.util.Date – conversion should be identity (to Date)
        Date result = conv.convert(sqlDate, Date.class);
        assertEquals(sqlDate, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Custom conversion registration                                          */
    /* ---------------------------------------------------------------------- */

    private static class CustomType {
        final String value;
        CustomType(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomType)) return false;
            return Objects.equals(value, ((CustomType) o).value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
    }

    @Test
    public void testAddCustomConversionOverridesBuiltIn() {
        // Create a ConverterOptions that provides an empty override map,
        // then add a custom conversion after construction.
        Converter conv = newConverter();
        conv.addConversion(String.class, CustomType.class,
                (from, c) -> new CustomType((String) from));

        CustomType ct = conv.convert("hello", CustomType.class);
        assertEquals(new CustomType("hello"), ct);
    }

    @Test
    public void testAddConversionOverridesExisting() {
        // Override the built‑in String→Integer conversion with a custom implementation.
        Converter conv = newConverter();
        conv.addConversion(String.class, Integer.class,
                (from, c) -> Integer.valueOf(((String) from).length());

        Integer result = conv.convert("abcd", Integer.class);
        // Length of "abcd" is 4, not the numeric value 0.
        assertEquals(Integer.valueOf(4), result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Supported conversions introspection                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSupportedConversionsContainsKnownPair() {
        Converter conv = newConverter();
        Map<String, Set<String>> map = conv.getSupportedConversions();
        Set<String> targets = map.get("String");
        assertNotNull(targets);
        // The built‑in conversion from String to Integer must be present.
        assertTrue(targets.contains("Integer"));
    }

    @Test
    public void testAllSupportedConversionsStructure() {
        Converter conv = newConverter();
        Map<Class<?>, Set<Class<?>>> map = conv.allSupportedConversions();
        Set<Class<?>> intTargets = map.get(String.class);
        assertNotNull(intTargets);
        assertTrue(intTargets.contains(Integer.class));
        // Verify that a primitive wrapper (e.g., Long) is also present.
        assertTrue(intTargets.contains(Long.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge Cases for getShortName (array handling)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetShortNameForCustomArray() {
        // java.sql.Date[] has a custom name registered in CUSTOM_ARRAY_NAMES.
        String shortName = Converter.getShortName(java.sql.Date[].class);
        assertEquals("java.sql.Date[]", shortName);
    }

    @Test
    public void testGetShortNameForGenericArray() {
        String shortName = Converter.getShortName(String[].class);
        // Expected format: component simple name + "[]"
        assertEquals("String[]", shortName);
    }

    @Test
    public void testGetShortNameForNonArray() {
        assertEquals("Integer", Converter.getShortName(Integer.class));
        // java.sql.Date is a special case – full name is returned.
        assertEquals("java.sql.Date", Converter.getShortName(java.sql.Date.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  Verify that the internal cache does not interfere with correctness   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRepeatedInheritanceLookupIsConsistent() {
        Converter conv = newConverter();
        // First conversion – builds cache
        Long first = conv.convert(123L, Long.class);
        // Second conversion – should hit cached path
        Long second = conv.convert(456L, Long.class);
        assertEquals(Long.valueOf(123L), first);
        assertEquals(Long.valueOf(456L), second);
    }

    /* ---------------------------------------------------------------------- */
    /*  Verify that attempting to convert to EnumSet directly throws          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToEnumSetDirectlyThrows() {
        Converter conv = newConverter();
        // Trying to convert an array directly to EnumSet.class is illegal.
        conv.convert(new Object[]{Day.MONDAY}, EnumSet.class);
    }
}
