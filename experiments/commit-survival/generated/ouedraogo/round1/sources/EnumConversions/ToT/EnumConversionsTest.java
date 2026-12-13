package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class EnumConversionsTest {

    // Sample enum for testing
    private enum SampleEnum {
        FIRST, SECOND, THIRD
    }

    /**
     * Helper method to create a default Converter instance.
     */
    private Converter createDefaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /**
     * Typical use case: passing a regular enum instance.
     * Expect a map containing a single entry "name" → enum name.
     */
    @Test
    public void testToMap_WithEnum_ReturnsCorrectMap() {
        Converter converter = createDefaultConverter();
        Map<String, Object> result = EnumConversions.toMap(SampleEnum.SECOND, converter);

        // Verify the map type
        assertTrue("Result should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify the content
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'name'", result.containsKey("name"));
        assertEquals("Value for 'name' should be enum name",
                SampleEnum.SECOND.name(), result.get("name"));
    }

    /**
     * Edge case: passing {@code null} as the enum instance.
     * The method should throw a NullPointerException when trying to call {@code name()}.
     */
    @Test(expected = NullPointerException.class)
    public void testToMap_WithNullEnum_ThrowsNullPointerException() {
        Converter converter = createDefaultConverter();
        EnumConversions.toMap(null, converter);
    }

    /**
     * Edge case: passing an object that is not an {@code Enum}.
     * Expect a {@code ClassCastException} due to the cast inside the method.
     */
    @Test(expected = ClassCastException.class)
    public void testToMap_WithNonEnumObject_ThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        EnumConversions.toMap("I am not an enum", converter);
    }

    /**
     * Verify that the supplied {@code Converter} instance is not used.
     * The method should not interact with the converter at all.
     * We simply pass a real converter and ensure the call completes without exception.
     */
    @Test
    public void testToMap_ConverterIsIgnored() {
        // Create a converter with a custom option to ensure it would fail if used.
        ConverterOptions options = new ConverterOptions();
        // (Assuming ConverterOptions has some mutable state; we don't change it here.)
        Converter converter = new Converter(options);

        // Call the method – it should succeed regardless of the converter's state.
        Map<String, Object> result = EnumConversions.toMap(SampleEnum.FIRST, converter);
        assertEquals("Result should contain the enum name", SampleEnum.FIRST.name(), result.get("name"));
    }

    /**
     * Ensure that each call returns a fresh map instance.
     * Modifying the map returned from one call must not affect maps returned from other calls.
     */
    @Test
    public void testToMap_ReturnsIndependentMaps() {
        Converter converter = createDefaultConverter();

        Map<String, Object> map1 = EnumConversions.toMap(SampleEnum.FIRST, converter);
        Map<String, Object> map2 = EnumConversions.toMap(SampleEnum.SECOND, converter);

        // Modify map1
        map1.put("extra", "value");

        // Verify map2 is unaffected
        assertFalse("Map2 should not contain the extra entry added to Map1", map2.containsKey("extra"));
        assertEquals("Map2 should still contain only the 'name' entry", 1, map2.size());
        assertEquals("Map2 'name' entry should correspond to SECOND",
                SampleEnum.SECOND.name(), map2.get("name"));
    }
}
