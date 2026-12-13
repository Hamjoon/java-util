package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    /** Simple enum used for testing */
    private enum Color {
        RED, GREEN, BLUE
    }

    /** Helper to create a dummy Converter – the EnumConversions methods do not use it. */
    private static Converter dummyConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /* ---------------------------------------------------------------------- */
    /* toMap tests                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToMapReturnsName() {
        Color from = Color.GREEN;
        Map<String, Object> result = EnumConversions.toMap(from, dummyConverter());

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key \"name\"", result.containsKey("name"));
        assertEquals("Value should be enum name", "GREEN", result.get("name"));
    }

    /* ---------------------------------------------------------------------- */
    /* toEnumSet – happy path tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToEnumSetFromEnumInstancesCollection() {
        List<Color> source = Arrays.asList(Color.RED, Color.BLUE);
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetFromStringNamesArray() {
        String[] source = new String[]{"RED", "GREEN"};
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.GREEN), set);
    }

    @Test
    public void testToEnumSetFromNumericOrdinalsCollection() {
        List<Integer> source = Arrays.asList(0, 2); // RED (0) and BLUE (2)
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        assertEquals(EnumSet.of(Color.RED, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetMixedTypesCollection() {
        List<Object> source = Arrays.asList(Color.GREEN, "RED", 2, null);
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        // Expected: GREEN (enum), RED (string), BLUE (ordinal 2)
        assertEquals(EnumSet.of(Color.RED, Color.GREEN, Color.BLUE), set);
    }

    @Test
    public void testToEnumSetIgnoresNullElements() {
        List<Object> source = Arrays.asList(null, null);
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        assertTrue("EnumSet should be empty when only nulls are supplied", set.isEmpty());
    }

    @Test
    public void testToEnumSetEmptyCollection() {
        List<Color> source = Collections.emptyList();
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        assertTrue(set.isEmpty());
    }

    @Test
    public void testToEnumSetEmptyArray() {
        Color[] source = new Color[0];
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        assertTrue(set.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* toEnumSet – error handling tests                                        */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidTargetThrows() {
        List<Color> source = Arrays.asList(Color.RED);
        // Pass a non‑enum class as target
        EnumConversions.toEnumSet(source, dummyConverter(), String.class);
    }

    @Test
    public void testToEnumSetInvalidStringThrows() {
        List<String> source = Arrays.asList("PURPLE");
        try {
            EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
            fail("Expected IllegalArgumentException for unknown enum name");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("No enum constant"));
        }
    }

    @Test
    public void testToEnumSetInvalidOrdinalThrows() {
        List<Integer> source = Arrays.asList(5); // Out of range for Color (size 3)
        try {
            EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
            fail("Expected IllegalArgumentException for out‑of‑range ordinal");
        } catch (IllegalArgumentException e) {
            String expected = "Invalid ordinal value 5 for enum";
            assertTrue("Exception message should mention invalid ordinal", e.getMessage().contains(expected));
        }
    }

    @Test
    public void testToEnumSetUnsupportedElementThrows() {
        List<Object> source = Arrays.asList(true); // Boolean is not convertible
        try {
            EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
            fail("Expected IllegalArgumentException for unsupported element type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("java.lang.Boolean"));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetSourceNotCollectionOrArrayThrows() {
        // Pass a plain object that is neither Collection nor array
        EnumConversions.toEnumSet("NOT_A_COLLECTION", dummyConverter(), Color.class);
    }

    /* ---------------------------------------------------------------------- */
    /* Additional internal behavior verification (optional)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToEnumSetNumericLazyLoadsEnumConstantsOnlyWhenNeeded() {
        // The source contains a single numeric value; we verify that the conversion works.
        List<Number> source = Collections.singletonList(1); // GREEN
        EnumSet<Color> set = EnumConversions.toEnumSet(source, dummyConverter(), Color.class);
        assertEquals(EnumSet.of(Color.GREEN), set);
    }
}
