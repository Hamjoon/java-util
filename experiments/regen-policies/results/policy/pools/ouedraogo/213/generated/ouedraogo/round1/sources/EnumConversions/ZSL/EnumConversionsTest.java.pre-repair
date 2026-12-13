package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    /** Simple enum used for all conversion tests. */
    private enum TestEnum {
        ONE, TWO, THREE
    }

    /** Helper to create a dummy Converter – the implementation is irrelevant for EnumConversions. */
    private static Converter dummyConverter() {
        // The Converter constructor requires a ConverterOptions instance.
        // We can safely pass null because EnumConversions.toMap never uses the Converter.
        return new Converter(null);
    }

    /* ------------------------------------------------------------
     *  toMap tests
     * ------------------------------------------------------------ */
    @Test
    public void testToMapReturnsCorrectName() {
        TestEnum value = TestEnum.TWO;
        Map<String, Object> result = EnumConversions.toMap(value, dummyConverter());

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key 'name'", result.containsKey("name"));
        assertEquals("Map value must be enum name", "TWO", result.get("name"));
    }

    /* ------------------------------------------------------------
     *  toEnumSet – happy path with collections
     * ------------------------------------------------------------ */
    @Test
    public void testToEnumSetFromEnumCollection() {
        Collection<TestEnum> source = Arrays.asList(TestEnum.ONE, TestEnum.THREE, TestEnum.ONE);
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals("EnumSet should contain two distinct elements", 2, set.size());
        assertTrue(set.contains(TestEnum.ONE));
        assertTrue(set.contains(TestEnum.THREE));
    }

    @Test
    public void testToEnumSetFromStringCollection() {
        Collection<String> source = Arrays.asList("ONE", "TWO", "ONE");
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(2, set.size());
        assertTrue(set.contains(TestEnum.ONE));
        assertTrue(set.contains(TestEnum.TWO));
    }

    @Test
    public void testToEnumSetFromNumericCollection() {
        Collection<Number> source = Arrays.asList(0, 2, 0);
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(2, set.size());
        assertTrue(set.contains(TestEnum.ONE));   // ordinal 0
        assertTrue(set.contains(TestEnum.THREE)); // ordinal 2
    }

    @Test
    public void testToEnumSetFromMixedCollection() {
        Collection<Object> source = Arrays.asList(TestEnum.ONE, "TWO", 2, null, "ONE");
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList(TestEnum.ONE, TestEnum.TWO, TestEnum.THREE));
    }

    @Test
    public void testToEnumSetIgnoresNullElements() {
        Collection<Object> source = Arrays.asList(null, null, TestEnum.TWO);
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(1, set.size());
        assertTrue(set.contains(TestEnum.TWO));
    }

    /* ------------------------------------------------------------
     *  toEnumSet – happy path with arrays
     * ------------------------------------------------------------ */
    @Test
    public void testToEnumSetFromEnumArray() {
        TestEnum[] source = { TestEnum.ONE, TestEnum.TWO, TestEnum.ONE };
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(TestEnum.ONE, TestEnum.TWO)));
    }

    @Test
    public void testToEnumSetFromStringArray() {
        String[] source = { "ONE", "THREE", "ONE" };
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(TestEnum.ONE, TestEnum.THREE)));
    }

    @Test
    public void testToEnumSetFromNumericArray() {
        Integer[] source = { 0, 1, 0 };
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(TestEnum.ONE, TestEnum.TWO)));
    }

    @Test
    public void testToEnumSetFromMixedArray() {
        Object[] source = { TestEnum.ONE, "TWO", 2, null };
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(source, TestEnum.class);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList(TestEnum.ONE, TestEnum.TWO, TestEnum.THREE)));
    }

    /* ------------------------------------------------------------
     *  toEnumSet – error handling
     * ------------------------------------------------------------ */
    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidTargetThrows() {
        List<String> source = Collections.singletonList("ONE");
        // Passing a non‑enum class as target must trigger IllegalArgumentException
        EnumConversions.toEnumSet(source, String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidSourceThrows() {
        // Source is neither a Collection nor an Array
        EnumConversions.toEnumSet("NOT_A_COLLECTION", TestEnum.class);
    }

    @Test
    public void testToEnumSetInvalidElementThrows() {
        Collection<Object> source = Arrays.asList(true, "ONE");
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for non‑convertible element");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().contains("java.lang.Boolean"));
        }
    }

    @Test
    public void testToEnumSetInvalidOrdinalThrows() {
        Collection<Number> source = Arrays.asList(-1, 3); // -1 and 3 are out of range for 3‑value enum
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for out‑of‑range ordinal");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().contains("Invalid ordinal value"));
        }
    }

    /* ------------------------------------------------------------
     *  Additional internal behavior checks (via public API)
     * ------------------------------------------------------------ */
    @Test
    public void testToEnumSetDoesNotCreateEnumSetWhenEmptySource() {
        List<Object> empty = Collections.emptyList();
        EnumSet<TestEnum> set = EnumConversions.toEnumSet(empty, TestEnum.class);
        assertTrue("Result should be an empty EnumSet", set.isEmpty());
    }
}
