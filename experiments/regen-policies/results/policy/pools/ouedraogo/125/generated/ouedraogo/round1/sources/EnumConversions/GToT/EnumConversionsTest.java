package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class EnumConversionsTest {

    /** Simple enum used for all test scenarios */
    private enum SampleEnum { ALPHA, BETA, GAMMA }

    /** Helper to obtain a dummy Converter – the implementation is irrelevant for EnumConversions */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor in the library
        return new Converter(new ConverterOptions());
    }

    /* --------------------------------------------------------------
     *  Tests for toMap(...)
     * -------------------------------------------------------------- */

    @Test
    public void testToMap_basicEnum() {
        SampleEnum value = SampleEnum.BETA;
        Map<String, Object> map = EnumConversions.toMap(value, dummyConverter());

        assertNotNull("Result map must not be null", map);
        assertEquals("Map must contain exactly one entry", 1, map.size());
        assertTrue("Map must contain key 'name'", map.containsKey("name"));
        assertEquals("Name must match enum name", "BETA", map.get("name"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullArgument() {
        // The method casts the argument to Enum, so a null triggers NPE
        EnumConversions.toMap(null, dummyConverter());
    }

    /* --------------------------------------------------------------
     *  Tests for toEnumSet(...)
     * -------------------------------------------------------------- */

    @Test
    public void testToEnumSet_collectionOfEnums() {
        List<SampleEnum> src = Arrays.asList(SampleEnum.ALPHA, SampleEnum.GAMMA);
        EnumSet<SampleEnum> result = EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);

        assertEquals(EnumSet.of(SampleEnum.ALPHA, SampleEnum.GAMMA), result);
    }

    @Test
    public void testToEnumSet_collectionOfNames() {
        List<String> src = Arrays.asList("ALPHA", "BETA");
        EnumSet<SampleEnum> result = EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);

        assertEquals(EnumSet.of(SampleEnum.ALPHA, SampleEnum.BETA), result);
    }

    @Test
    public void testToEnumSet_collectionOfOrdinals() {
        List<Integer> src = Arrays.asList(0, 2); // 0 -> ALPHA, 2 -> GAMMA
        EnumSet<SampleEnum> result = EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);

        assertEquals(EnumSet.of(SampleEnum.ALPHA, SampleEnum.GAMMA), result);
    }

    @Test
    public void testToEnumSet_arrayMixedTypes() {
        Object[] src = new Object[] { SampleEnum.BETA, "GAMMA", 0, null };
        EnumSet<SampleEnum> result = EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);

        // Expected: ALPHA (ordinal 0), BETA (enum instance), GAMMA (name)
        assertEquals(EnumSet.of(SampleEnum.ALPHA, SampleEnum.BETA, SampleEnum.GAMMA), result);
    }

    @Test
    public void testToEnumSet_emptyCollection() {
        List<SampleEnum> src = Collections.emptyList();
        EnumSet<SampleEnum> result = EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);

        assertTrue("Result should be empty", result.isEmpty());
    }

    @Test
    public void testToEnumSet_emptyArray() {
        Object[] src = new Object[0];
        EnumSet<SampleEnum> result = EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);

        assertTrue("Result should be empty", result.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSet_targetNotEnum() {
        List<String> src = Arrays.asList("ALPHA");
        // Pass a non‑enum class as target
        EnumConversions.toEnumSet(src, dummyConverter(), String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSet_sourceNotCollectionOrArray() {
        // Pass an arbitrary object that is neither a Collection nor an array
        EnumConversions.toEnumSet(42, dummyConverter(), SampleEnum.class);
    }

    @Test
    public void testToEnumSet_nullElementsAreIgnored() {
        List<Object> src = Arrays.asList(null, SampleEnum.ALPHA, null, "BETA", null, 2);
        EnumSet<SampleEnum> result = EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);

        // Expected set: ALPHA (enum), BETA (name), GAMMA (ordinal 2)
        assertEquals(EnumSet.of(SampleEnum.ALPHA, SampleEnum.BETA, SampleEnum.GAMMA), result);
    }

    @Test
    public void testToEnumSet_invalidStringThrows() {
        List<String> src = Arrays.asList("ALPHA", "UNKNOWN");
        try {
            EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);
            fail("Expected IllegalArgumentException for unknown enum name");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("UNKNOWN"));
        }
    }

    @Test
    public void testToEnumSet_invalidOrdinalThrows() {
        List<Integer> src = Arrays.asList(0, 5); // 5 is out of range (only 0‑2 valid)
        try {
            EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);
            fail("Expected IllegalArgumentException for out‑of‑range ordinal");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid ordinal value 5"));
        }
    }

    @Test
    public void testToEnumSet_unconvertibleElementThrows() {
        List<Object> src = Arrays.asList(SampleEnum.ALPHA, new Date()); // Date cannot be converted
        try {
            EnumConversions.toEnumSet(src, dummyConverter(), SampleEnum.class);
            fail("Expected IllegalArgumentException for unconvertible element");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains(Date.class.getName()));
        }
    }
}
