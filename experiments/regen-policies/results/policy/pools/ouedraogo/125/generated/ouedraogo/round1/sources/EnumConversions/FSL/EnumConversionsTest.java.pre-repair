package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link EnumConversions}.
 */
public class EnumConversionsTest {

    private enum SampleEnum {
        ONE, TWO, THREE
    }

    // Helper to create a dummy Converter (its behaviour is not used by EnumConversions)
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapReturnsMapContainingEnumName() {
        SampleEnum value = SampleEnum.TWO;
        Map<String, Object> result = EnumConversions.toMap(value, dummyConverter());

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain key 'name'", result.containsKey("name"));
        assertEquals("Map value must be the enum name", "TWO", result.get("name"));
    }

    @Test
    public void testToEnumSetFromCollectionOfStrings() {
        Collection<String> source = Arrays.asList("ONE", "THREE", "ONE");
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);

        assertEquals("EnumSet should contain two distinct values", 2, set.size());
        assertTrue(set.contains(SampleEnum.ONE));
        assertTrue(set.contains(SampleEnum.THREE));
    }

    @Test
    public void testToEnumSetFromCollectionOfEnumInstances() {
        Collection<SampleEnum> source = Arrays.asList(SampleEnum.ONE, SampleEnum.TWO, SampleEnum.ONE);
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);

        assertEquals("EnumSet should contain two distinct values", 2, set.size());
        assertTrue(set.contains(SampleEnum.ONE));
        assertTrue(set.contains(SampleEnum.TWO));
    }

    @Test
    public void testToEnumSetFromArrayOfNumbers() {
        Number[] source = new Number[]{0, 2, 0};
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);

        assertEquals("EnumSet should contain two distinct values", 2, set.size());
        assertTrue(set.contains(SampleEnum.ONE));
        assertTrue(set.contains(SampleEnum.THREE));
    }

    @Test
    public void testToEnumSetMixedValidElementsAndNulls() {
        List<Object> source = new ArrayList<>();
        source.add(SampleEnum.ONE);   // enum instance
        source.add("TWO");            // string
        source.add(2);                // numeric ordinal
        source.add(null);             // null should be ignored
        source.add("ONE");            // duplicate string
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);

        assertEquals("EnumSet should contain three distinct values", 3, set.size());
        assertTrue(set.containsAll(Arrays.asList(SampleEnum.ONE, SampleEnum.TWO, SampleEnum.THREE)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidOrdinalThrowsException() {
        // ordinal 5 is out of range for SampleEnum (size 3)
        List<Number> source = Collections.singletonList(5);
        EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetInvalidElementTypeThrowsException() {
        List<Object> source = Collections.singletonList(Boolean.TRUE);
        EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetTargetNotEnumThrowsException() {
        List<String> source = Collections.singletonList("ONE");
        EnumConversions.toEnumSet(source, dummyConverter(), String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToEnumSetSourceNotCollectionOrArrayThrowsException() {
        Integer source = 42; // not a collection nor an array
        EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);
    }

    @Test
    public void testProcessArrayElementsHandlesEmptyArray() {
        SampleEnum[] empty = new SampleEnum[0];
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(empty, dummyConverter(), SampleEnum.class);
        assertTrue("EnumSet should be empty for empty array input", set.isEmpty());
    }

    @Test
    public void testProcessElementsIgnoresNullElementsOnly() {
        List<Object> source = Arrays.asList(null, null);
        EnumSet<SampleEnum> set = EnumConversions.toEnumSet(source, dummyConverter(), SampleEnum.class);
        assertTrue("EnumSet should be empty when all elements are null", set.isEmpty());
    }
}
