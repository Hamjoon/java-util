package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    /** Sample enum used for all tests. */
    private enum Color { RED, GREEN, BLUE }

    /* ----------------------------------------------------------------------
     *  Extraction of public method signatures from EnumConversions
     *  (for documentation purpose only – the tests below exercise them)
     * ---------------------------------------------------------------------- */
    // static Map<String,Object> toMap(Object from, Converter converter)
    // static <T extends Enum<T>> EnumSet<T> toEnumSet(Object from, Class<?> target)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMapBasic() {
        Map<String, Object> result = EnumConversions.toMap(Color.GREEN, null);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("GREEN", result.get("name"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullEnum() {
        EnumConversions.toMap(null, null); // should NPE when .name() is invoked
    }

    @Test
    public void testToEnumSetFromEnumCollection() {
        List<Color> list = Arrays.asList(Color.RED, Color.BLUE);
        EnumSet<Color> set = EnumConversions.toEnumSet(list, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetFromStringCollection() {
        List<String> list = Arrays.asList("RED", "GREEN");
        EnumSet<Color> set = EnumConversions.toEnumSet(list, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN), set);
    }

    @Test
    public void testToEnumSetFromNumberCollection() {
        List<Integer> list = Arrays.asList(0, 2); // 0 -> RED, 2 -> BLUE
        EnumSet<Color> set = EnumConversions.toEnumSet(list, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetMixedCollection() {
        List<Object> list = Arrays.asList("GREEN", 0, Color.BLUE, null);
        EnumSet<Color> set = EnumConversions.toEnumSet(list, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetEmptyCollection() {
        List<Color> empty = Collections.emptyList();
        EnumSet<Color> set = EnumConversions.toEnumSet(empty, Color.class);
        assertTrue(set.isEmpty());
    }

    @Test
    public void testToEnumSetFromEnumArray() {
        Color[] array = new Color[]{Color.GREEN, Color.BLUE};
        EnumSet<Color> set = EnumConversions.toEnumSet(array, Color.class);
        assertEquals(EnumSet.of(Color.GREEN, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetFromStringArray() {
        String[] array = new String[]{"RED", "BLUE"};
        EnumSet<Color> set = EnumConversions.toEnumSet(array, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetFromNumberArray() {
        Integer[] array = new Integer[]{1, 2}; // 1 -> GREEN, 2 -> BLUE
        EnumSet<Color> set = EnumConversions.toEnumSet(array, Color.class);
        assertEquals(EnumSet.of(Color.GREEN, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetEmptyArray() {
        Color[] array = new Color[0];
        EnumSet<Color> set = EnumConversions.toEnumSet(array, Color.class);
        assertTrue(set.isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetTargetNotEnum() {
        List<String> list = Arrays.asList("RED");
        EnumConversions.toEnumSet(list, String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetSourceNotCollectionOrArray() {
        EnumConversions.toEnumSet("RED", Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidStringValue() {
        List<String> list = Arrays.asList("YELLOW"); // not a constant of Color
        EnumConversions.toEnumSet(list, Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidNumberValue() {
        List<Integer> list = Arrays.asList(5); // out of range ordinal
        EnumConversions.toEnumSet(list, Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetUnsupportedElementType() {
        List<Boolean> list = Arrays.asList(Boolean.TRUE);
        EnumConversions.toEnumSet(list, Color.class);
    }

    @Test
    public void testToEnumSetNullElementsAreIgnored() {
        List<Object> list = Arrays.asList(null, null, "RED");
        EnumSet<Color> set = EnumConversions.toEnumSet(list, Color.class);
        assertEquals(EnumSet.of(Color.RED), set);
    }

    @Test
    public void testToEnumSetNumberConversionLazyEnumConstants() {
        // First element is a Number, forcing lazy loading of enum constants.
        List<Number> list = Arrays.asList(2, 0); // 2 -> BLUE, 0 -> RED
        EnumSet<Color> set = EnumConversions.toEnumSet(list, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetMixedArrayIncludingNulls() {
        Object[] array = new Object[]{null, "GREEN", 1, Color.RED};
        EnumSet<Color> set = EnumConversions.toEnumSet(array, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN, Color.BLUE), set);
    }
}
