package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    // ----------------------------------------------------------------------
    // Helper enum used for all tests
    // ----------------------------------------------------------------------
    private enum SampleEnum {
        A, B, C
    }

    // ----------------------------------------------------------------------
    // toMap tests
    // ----------------------------------------------------------------------
    @Test
    public void testToMapReturnsNameEntry() {
        // Arrange
        SampleEnum value = SampleEnum.B;
        Converter dummyConverter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> result = EnumConversions.toMap(value, dummyConverter);

        // Assert
        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key \"name\"", result.containsKey("name"));
        assertEquals("Value of \"name\" must be enum name", "B", result.get("name"));
    }

    @Test
    public void testToMapIgnoresConverterParameter() {
        // The method does not use the Converter instance at all.
        SampleEnum value = SampleEnum.C;
        Converter nullConverter = null; // allowed per signature

        Map<String, Object> result = EnumConversions.toMap(value, nullConverter);
        assertEquals("C", result.get("name"));
    }

    // ----------------------------------------------------------------------
    // toEnumSet – happy path (Collection source)
    // ----------------------------------------------------------------------
    @Test
    public void testToEnumSetFromEnumCollection() {
        List<SampleEnum> source = Arrays.asList(SampleEnum.A, SampleEnum.C);
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.C), set);
    }

    @Test
    public void testToEnumSetFromStringCollection() {
        List<String> source = Arrays.asList("A", "B");
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.B), set);
    }

    @Test
    public void testToEnumSetFromNumberCollection() {
        List<Integer> source = Arrays.asList(0, 2); // ordinals for A and C
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.C), set);
    }

    @Test
    public void testToEnumSetFromMixedCollection() {
        List<Object> source = Arrays.asList(SampleEnum.B, "C", 0, null);
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.B, SampleEnum.C), set);
    }

    @Test
    public void testToEnumSetFromEmptyCollection() {
        List<SampleEnum> source = Collections.emptyList();
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertTrue("Result should be empty", set.isEmpty());
    }

    // ----------------------------------------------------------------------
    // toEnumSet – happy path (Array source)
    // ----------------------------------------------------------------------
    @Test
    public void testToEnumSetFromEnumArray() {
        SampleEnum[] source = {SampleEnum.A, SampleEnum.B};
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.B), set);
    }

    @Test
    public void testToEnumSetFromStringArray() {
        String[] source = {"B", "C"};
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.B, SampleEnum.C), set);
    }

    @Test
    public void testToEnumSetFromNumberArray() {
        Integer[] source = {1, 2}; // ordinals for B and C
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.B, SampleEnum.C), set);
    }

    @Test
    public void testToEnumSetFromMixedArrayWithNulls() {
        Object[] source = {SampleEnum.A, "B", 2, null};
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.B, SampleEnum.C), set);
    }

    // ----------------------------------------------------------------------
    // toEnumSet – error handling
    // ----------------------------------------------------------------------
    @Test
    public void testToEnumSetTargetNotEnumThrows() {
        List<String> source = Arrays.asList("A");
        try {
            EnumConversions.toEnumSet(source, String.class);
            fail("Expected IllegalArgumentException because target type is not an enum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be an Enum"));
        }
    }

    @Test
    public void testToEnumSetSourceNotCollectionOrArrayThrows() {
        try {
            EnumConversions.toEnumSet(42, SampleEnum.class);
            fail("Expected IllegalArgumentException because source is not a Collection nor an Array");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Source must be a Collection or Array"));
        }
    }

    @Test
    public void testToEnumSetInvalidStringThrows() {
        List<String> source = Arrays.asList("NON_EXISTENT");
        try {
            EnumConversions.toEnumSet(source, SampleEnum.class);
            fail("Expected IllegalArgumentException for invalid enum name");
        } catch (IllegalArgumentException e) {
            // Enum.valueOf throws IllegalArgumentException with a message containing the enum type name
            assertTrue(e.getMessage().contains("No enum constant"));
        }
    }

    @Test
    public void testToEnumSetInvalidOrdinalThrows() {
        List<Integer> source = Arrays.asList(5); // ordinal out of range for SampleEnum (size 3)
        try {
            EnumConversions.toEnumSet(source, SampleEnum.class);
            fail("Expected IllegalArgumentException for out‑of‑range ordinal");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid ordinal value 5"));
        }
    }

    @Test
    public void testToEnumSetUnsupportedElementTypeThrows() {
        List<Object> source = Arrays.asList(new Date()); // Date is not convertible to SampleEnum
        try {
            EnumConversions.toEnumSet(source, SampleEnum.class);
            fail("Expected IllegalArgumentException for unsupported element type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("java.util.Date"));
            assertTrue(e.getMessage().contains("is not convertible"));
        }
    }

    // ----------------------------------------------------------------------
    // Additional edge cases
    // ----------------------------------------------------------------------
    @Test
    public void testToEnumSetAllNullElementsReturnsEmptySet() {
        List<Object> source = Arrays.asList(null, null);
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertTrue(set.isEmpty());
    }

    @Test
    public void testToEnumSetArrayWithPrimitiveInt() {
        // Primitive int[] is also an array; elements are boxed when retrieved via Array.get
        int[] source = {0, 1};
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, SampleEnum.class);
        assertEquals(EnumSet.of(SampleEnum.A, SampleEnum.B), set);
    }
}
