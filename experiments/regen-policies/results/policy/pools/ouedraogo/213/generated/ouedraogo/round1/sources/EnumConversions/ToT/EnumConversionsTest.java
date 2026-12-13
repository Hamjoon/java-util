package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    /** Simple enum used for all test scenarios */
    private enum TestEnum {
        ALPHA, BETA, GAMMA
    }

    /** Helper to obtain a dummy Converter – the toMap method does not use it, but the signature requires it. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * toMap tests
     * ---------------------------------------------------------------------- */

    @Test
    public void toMap_returnsMapWithEnumName() {
        Map<String, Object> result = EnumConversions.toMap(TestEnum.BETA, dummyConverter());

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key 'name'", result.containsKey("name"));
        assertEquals("Value must be the enum name", "BETA", result.get("name"));
    }

    @Test(expected = ClassCastException.class)
    public void toMap_throwsWhenSourceIsNotEnum() {
        // The method casts the source to Enum, so a non‑enum triggers ClassCastException
        EnumConversions.toMap("not-an-enum", dummyConverter());
    }

    /* ----------------------------------------------------------------------
     * toEnumSet happy‑path tests
     * ---------------------------------------------------------------------- */

    @Test
    public void toEnumSet_fromCollectionOfEnumInstances() {
        Collection<TestEnum> source = Arrays.asList(TestEnum.ALPHA, TestEnum.GAMMA);
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.ALPHA, TestEnum.GAMMA), result);
    }

    @Test
    public void toEnumSet_fromCollectionOfNames() {
        Collection<String> source = Arrays.asList("ALPHA", "BETA");
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.ALPHA, TestEnum.BETA), result);
    }

    @Test
    public void toEnumSet_fromCollectionOfOrdinals() {
        Collection<Number> source = Arrays.asList(0, 2); // 0 -> ALPHA, 2 -> GAMMA
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.ALPHA, TestEnum.GAMMA), result);
    }

    @Test
    public void toEnumSet_fromArrayMixedTypes() {
        Object[] source = new Object[] { TestEnum.BETA, "GAMMA", 0, null };
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.ALPHA, TestEnum.BETA, TestEnum.GAMMA), result);
    }

    @Test
    public void toEnumSet_emptyCollectionReturnsEmptySet() {
        Collection<String> source = Collections.emptyList();
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertTrue("Result should be empty", result.isEmpty());
    }

    @Test
    public void toEnumSet_ignoresNullElements() {
        List<Object> source = Arrays.asList(null, "ALPHA", null);
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.ALPHA), result);
    }

    /* ----------------------------------------------------------------------
     * toEnumSet error‑handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void toEnumSet_targetNotEnumThrows() {
        List<String> source = Arrays.asList("ALPHA");
        EnumConversions.toEnumSet(source, String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void toEnumSet_sourceNotCollectionOrArrayThrows() {
        EnumConversions.toEnumSet(42, TestEnum.class);
    }

    @Test
    public void toEnumSet_invalidStringNameThrows() {
        List<String> source = Arrays.asList("NON_EXISTENT");
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for unknown enum name");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("No enum constant"));
        }
    }

    @Test
    public void toEnumSet_invalidOrdinalThrows() {
        List<Number> source = Arrays.asList(-1, 3); // -1 and 3 are out of range for 3‑element enum
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for out‑of‑range ordinal");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage(),
                    e.getMessage().matches("Invalid ordinal value -1 for enum .+TestEnum.+"));
        }

        // second invalid case (greater than max)
        try {
            EnumConversions.toEnumSet(Collections.singletonList(3), TestEnum.class);
            fail("Expected IllegalArgumentException for out‑of‑range ordinal");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage(),
                    e.getMessage().matches("Invalid ordinal value 3 for enum .+TestEnum.+"));
        }
    }

    @Test
    public void toEnumSet_unconvertibleElementTypeThrows() {
        List<Object> source = Arrays.asList(new Object()); // Object is not convertible
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for unsupported element type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage(),
                    e.getMessage().contains("java.lang.Object found in source collection/array is not convertible to"));
        }
    }
}
