package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    /* --------------------------------------------------------------------
     * Helper enum used for all tests
     * -------------------------------------------------------------------- */
    private enum Color {
        RED, GREEN, BLUE
    }

    /* --------------------------------------------------------------------
     * 1. List of public (package‑visible) static methods in EnumConversions
     * -------------------------------------------------------------------- */
    // static Map<String, Object> toMap(Object from, Converter converter)
    // static <T extends Enum<T>> EnumSet<T> toEnumSet(Object from, Converter converter, Class<?> target)

    /* --------------------------------------------------------------------
     * 2. Basic functional tests
     * -------------------------------------------------------------------- */

    @Test
    public void testToMapWithValidEnum() {
        Converter converter = new Converter(new ConverterOptions()); // converter not used
        Map<String, Object> map = EnumConversions.toMap(Color.GREEN, converter);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals("GREEN", map.get("name"));
    }

    @Test
    public void testToEnumSetFromCollectionOfEnums() {
        Converter converter = new Converter(new ConverterOptions());
        List<Color> source = Arrays.asList(Color.RED, Color.BLUE);
        EnumSet<Color> result = EnumConversions.toEnumSet(source, converter, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), result);
    }

    @Test
    public void testToEnumSetFromArrayOfStrings() {
        Converter converter = new Converter(new ConverterOptions());
        String[] source = new String[]{"RED", "GREEN"};
        EnumSet<Color> result = EnumConversions.toEnumSet(source, converter, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN), result);
    }

    @Test
    public void testToEnumSetFromArrayOfNumbers() {
        Converter converter = new Converter(new ConverterOptions());
        Integer[] source = new Integer[]{0, 2}; // ordinal 0 -> RED, 2 -> BLUE
        EnumSet<Color> result = EnumConversions.toEnumSet(source, converter, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), result);
    }

    @Test
    public void testToEnumSetMixedTypes() {
        Converter converter = new Converter(new ConverterOptions());
        Object[] source = new Object[]{Color.GREEN, "RED", 2};
        EnumSet<Color> result = EnumConversions.toEnumSet(source, converter, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN, Color.BLUE), result);
    }

    @Test
    public void testToEnumSetEmptyCollection() {
        Converter converter = new Converter(new ConverterOptions());
        List<Color> empty = Collections.emptyList();
        EnumSet<Color> result = EnumConversions.toEnumSet(empty, converter, Color.class);
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------
     * 3. Edge‑case & exception tests
     * -------------------------------------------------------------------- */

    // ----- toMap edge cases -----
    @Test(expected = ClassCastException.class)
    public void testToMapWithNonEnumThrowsClassCastException() {
        Converter converter = new Converter(new ConverterOptions());
        EnumConversions.toMap("not-an-enum", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullThrowsNullPointerException() {
        Converter converter = new Converter(new ConverterOptions());
        EnumConversions.toMap(null, converter);
    }

    // ----- toEnumSet edge cases -----
    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetTargetNotEnum() {
        Converter converter = new Converter(new ConverterOptions());
        List<String> source = Arrays.asList("RED");
        EnumConversions.toEnumSet(source, converter, String.class); // String is not an enum
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetSourceNotCollectionOrArray() {
        Converter converter = new Converter(new ConverterOptions());
        EnumConversions.toEnumSet(12345, converter, Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidStringValue() {
        Converter converter = new Converter(new ConverterOptions());
        String[] source = new String[]{"PURPLE"}; // not a constant of Color
        EnumConversions.toEnumSet(source, converter, Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetNumberOutOfRange() {
        Converter converter = new Converter(new ConverterOptions());
        Integer[] source = new Integer[]{5}; // ordinal > Color.values().length-1
        EnumConversions.toEnumSet(source, converter, Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetNegativeOrdinal() {
        Converter converter = new Converter(new ConverterOptions());
        Integer[] source = new Integer[]{-1};
        EnumConversions.toEnumSet(source, converter, Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetUnsupportedElementType() {
        Converter converter = new Converter(new ConverterOptions());
        Object[] source = new Object[]{new Date()}; // Date cannot be converted to Color
        EnumConversions.toEnumSet(source, converter, Color.class);
    }

    @Test
    public void testToEnumSetIgnoresNullElements() {
        Converter converter = new Converter(new ConverterOptions());
        Object[] source = new Object[]{null, "RED", null, 1};
        EnumSet<Color> result = EnumConversions.toEnumSet(source, converter, Color.class);
        // Expected: RED (from String) and GREEN (ordinal 1)
        assertEquals(EnumSet.of(Color.RED, Color.GREEN), result);
    }

    @Test
    public void testToEnumSetDuplicatesDoNotCauseErrors() {
        Converter converter = new Converter(new ConverterOptions());
        String[] source = new String[]{"RED", "RED", "GREEN", "GREEN"};
        EnumSet<Color> result = EnumConversions.toEnumSet(source, converter, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN), result);
    }
}
