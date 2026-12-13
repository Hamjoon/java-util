package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    /** Simple enum used for all conversion tests. */
    private enum TestEnum { A, B, C }

    /** Helper to create a dummy Converter instance – the Converter is not used by EnumConversions. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  Tests for EnumConversions.toMap(Object, Converter)
     * ------------------------------------------------- */

    /** Basic conversion – the map must contain the enum name. */
    @Test
    public void testToMapBasic() {
        TestEnum source = TestEnum.B;
        Map<String, Object> result = EnumConversions.toMap(source, dummyConverter());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.containsKey("name"));
        assertEquals(source.name(), result.get("name"));
    }

    /** Passing a null source should raise a NullPointerException (the method casts without a null‑check). */
    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        EnumConversions.toMap(null, dummyConverter());
    }

    /** Passing an object that is not an Enum should raise a ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidFrom() {
        EnumConversions.toMap("not-an-enum", dummyConverter());
    }

    /* -------------------------------------------------
     *  Tests for EnumConversions.toEnumSet(Object, Class<?>)
     * ------------------------------------------------- */

    /** Collection of enum constants – should be copied verbatim. */
    @Test
    public void testToEnumSetFromEnumCollection() {
        Collection<TestEnum> source = Arrays.asList(TestEnum.A, TestEnum.C);
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.A, TestEnum.C), result);
    }

    /** Collection of enum names (String) – should be resolved via Enum.valueOf. */
    @Test
    public void testToEnumSetFromStringCollection() {
        Collection<String> source = Arrays.asList("A", "B");
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.A, TestEnum.B), result);
    }

    /** Collection of numeric ordinals – should map to the enum constant at that ordinal. */
    @Test
    public void testToEnumSetFromNumberCollection() {
        Collection<Integer> source = Arrays.asList(0, 2); // A and C
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.A, TestEnum.C), result);
    }

    /** Mixed collection (enum, String, Number, null) – nulls are ignored. */
    @Test
    public void testToEnumSetFromMixedCollection() {
        Collection<Object> source = Arrays.asList(TestEnum.B, "C", 0, null);
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.A, TestEnum.B, TestEnum.C), result);
    }

    /** Empty collection – should result in an empty EnumSet. */
    @Test
    public void testToEnumSetEmptyCollection() {
        Collection<TestEnum> source = Collections.emptyList();
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertTrue(result.isEmpty());
    }

    /** Array of enum constants – same semantics as collection. */
    @Test
    public void testToEnumSetFromEnumArray() {
        TestEnum[] source = new TestEnum[]{ TestEnum.C, TestEnum.A };
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.A, TestEnum.C), result);
    }

    /** Array of enum names (String). */
    @Test
    public void testToEnumSetFromStringArray() {
        String[] source = new String[]{ "B", "A" };
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.A, TestEnum.B), result);
    }

    /** Array of numeric ordinals. */
    @Test
    public void testToEnumSetFromNumberArray() {
        int[] source = new int[]{ 1, 2 }; // B and C
        EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);

        assertEquals(EnumSet.of(TestEnum.B, TestEnum.C), result);
    }

    /** Target class that is not an enum – should throw IllegalArgumentException. */
    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidTarget() {
        List<String> source = Arrays.asList("A");
        EnumConversions.toEnumSet(source, String.class);
    }

    /** Source that is neither Collection nor Array – should throw IllegalArgumentException. */
    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidSource() {
        EnumConversions.toEnumSet(12345, TestEnum.class);
    }

    /** Collection containing a String that does not match any enum constant – should throw IllegalArgumentException. */
    @Test
    public void testToEnumSetInvalidStringElement() {
        Collection<String> source = Arrays.asList("A", "INVALID");
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for invalid enum name");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("No enum constant"));
        }
    }

    /** Collection containing a numeric ordinal that is out of range – should throw IllegalArgumentException. */
    @Test
    public void testToEnumSetInvalidNumberElement() {
        Collection<Integer> source = Arrays.asList(0, 5); // 5 is out of range
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for out‑of‑range ordinal");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid ordinal value"));
        }
    }

    /** Collection containing an unsupported element type (e.g., Boolean) – should throw IllegalArgumentException. */
    @Test
    public void testToEnumSetUnsupportedElementType() {
        Collection<Object> source = Arrays.asList(true, TestEnum.A);
        try {
            EnumConversions.toEnumSet(source, TestEnum.class);
            fail("Expected IllegalArgumentException for unsupported element type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("found in source collection/array is not convertible"));
        }
    }
}
