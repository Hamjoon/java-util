package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 */
public class Converter_convert_1_SBUTest {

    @Test
    public void testConvert() {
        // ----- static conversion tests (delegates to the default singleton instance) -----
        // String -> Long
        Long longResult = Converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // Double -> int (primitive)
        Integer intResult = Converter.convert(45.0, int.class);
        assertEquals(Integer.valueOf(45), intResult);

        // String -> Boolean
        Boolean boolResult = Converter.convert("true", Boolean.class);
        assertTrue(boolResult);

        // ----- instance based conversion tests (using a dedicated Converter) -----
        // The Converter class in this version only provides a no‑arg constructor.
        Converter instance = new Converter();

        // Array -> List
        String[] sourceArray = {"a", "b", "c"};
        List<String> listResult = instance.convert(sourceArray, List.class);
        assertEquals(3, listResult.size());
        assertThat(listResult, Matchers.contains("a", "b", "c"));

        // List -> Array
        List<Integer> sourceList = Arrays.asList(1, 2, 3);
        Integer[] arrayResult = instance.convert(sourceList, Integer[].class);
        assertArrayEquals(new Integer[]{1, 2, 3}, arrayResult);

        // ----- custom conversion test -----
        // Define a simple custom type
        class CustomType {
            final String value;
            CustomType(String v) { this.value = v; }
        }

        // Register a custom conversion from String to CustomType
        instance.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        // Verify the custom conversion works
        CustomType custom = instance.convert("custom-value", CustomType.class);
        assertNotNull(custom);
        assertEquals("custom-value", custom.value);
    }
}
