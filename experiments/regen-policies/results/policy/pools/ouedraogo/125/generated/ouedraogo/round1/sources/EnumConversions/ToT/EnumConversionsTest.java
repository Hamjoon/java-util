package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    /** Simple enum used for all test scenarios. */
    private enum Color {
        RED, GREEN, BLUE
    }

    /** A dummy Converter instance – the conversion logic does not depend on it. */
    private static final Converter DUMMY_CONVERTER = new Converter(null);

    /* -------------------------------------------------------------
     *  Tests for EnumConversions.toMap(...)
     * ------------------------------------------------------------- */
    @Test
    public void toMap_returnsMapWithNameEntry() {
        Map<String, Object> result = EnumConversions.toMap(Color.GREEN, DUMMY_CONVERTER);

        assertNotNull("Result map must not be null", result);
        assertTrue("Result map should be a CompactMap", result instanceof CompactMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key \"name\"", result.containsKey("name"));
        assertEquals("Enum name must be stored", "GREEN", result.get("name"));
    }

    /* -------------------------------------------------------------
     *  Tests for EnumConversions.toEnumSet(...)
     * ------------------------------------------------------------- */

    @Test
    public void toEnumSet_fromCollectionOfEnumInstances() {
        List<Color> source = Arrays.asList(Color.RED, Color.BLUE);
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void toEnumSet_fromCollectionOfNames() {
        List<String> source = Arrays.asList("RED", "GREEN");
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN), set);
    }

    @Test
    public void toEnumSet_fromCollectionOfOrdinals() {
        List<Integer> source = Arrays.asList(0, 2); // RED and BLUE
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void toEnumSet_fromMixedCollectionIncludingNulls() {
        List<Object> source = Arrays.asList(null, "BLUE", Color.GREEN, 1, null);
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        // 1 -> ordinal GREEN, "BLUE" -> BLUE, Color.GREEN -> GREEN
        assertEquals(EnumSet.of(Color.BLUE, Color.GREEN), set);
    }

    @Test
    public void toEnumSet_fromEmptyCollectionReturnsEmptySet() {
        List<Object> source = Collections.emptyList();
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        assertTrue("Result should be empty", set.isEmpty());
    }

    @Test
    public void toEnumSet_fromArrayOfEnumInstances() {
        Color[] source = {Color.RED, Color.GREEN};
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN), set);
    }

    @Test
    public void toEnumSet_fromPrimitiveIntArrayOrdinals() {
        int[] source = {0, 2}; // RED and BLUE
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test(expected = IllegalArgumentException.class)
    public void toEnumSet_sourceNotCollectionOrArrayThrows() {
        EnumConversions.toEnumSet("RED", DUMMY_CONVERTER, Color.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void toEnumSet_targetNotEnumThrows() {
        List<String> source = Arrays.asList("RED");
        EnumConversions.toEnumSet(source, DUMMY_CONVERTER, String.class);
    }

    @Test
    public void toEnumSet_invalidOrdinalThrowsWithMessage() {
        List<Integer> source = Collections.singletonList(5); // out of range
        try {
            EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
            fail("Expected IllegalArgumentException for invalid ordinal");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid ordinal value 5"));
            assertTrue(e.getMessage().contains(Color.class.getName()));
        }
    }

    @Test
    public void toEnumSet_negativeOrdinalThrowsWithMessage() {
        List<Integer> source = Collections.singletonList(-1);
        try {
            EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
            fail("Expected IllegalArgumentException for negative ordinal");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid ordinal value -1"));
        }
    }

    @Test
    public void toEnumSet_unconvertibleElementThrows() {
        List<Object> source = Arrays.asList(true); // Boolean cannot be converted
        try {
            EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
            fail("Expected IllegalArgumentException for unconvertible element");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains(Boolean.class.getName()));
            assertTrue(e.getMessage().contains(Color.class.getName()));
        }
    }

    /* -------------------------------------------------------------
     *  Additional sanity tests to ensure lazy enum constant handling
     * ------------------------------------------------------------- */
    @Test
    public void toEnumSet_numericFirstThenString() {
        // Process a numeric element first – forces lazy loading of enum constants.
        List<Object> source = Arrays.asList(2, "RED");
        EnumSet<Color> set = EnumConversions.toEnumSet(source, DUMMY_CONVERTER, Color.class);
        assertEquals(EnumSet.of(Color.BLUE, Color.RED), set);
    }
}
