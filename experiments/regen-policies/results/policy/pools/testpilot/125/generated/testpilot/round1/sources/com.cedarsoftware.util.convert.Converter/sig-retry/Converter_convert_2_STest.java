package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 */
public class Converter_convert_2_STest {

    @Test
    public void testConvert() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. String → Integer
        Integer intResult = converter.convert("456", Integer.class);
        assertEquals("String \"456\" should convert to Integer 456", Integer.valueOf(456), intResult);

        // 2. Integer → String
        String strResult = converter.convert(789, String.class);
        assertEquals("Integer 789 should convert to String \"789\"", "789", strResult);

        // 3. List<Integer> → int[]
        List<Integer> sourceList = Arrays.asList(1, 2, 3);
        int[] arrayResult = converter.convert(sourceList, int[].class);
        assertArrayEquals("List [1,2,3] should convert to int[] {1,2,3}",
                new int[]{1, 2, 3}, arrayResult);

        // 4. Boolean conversion from String
        Boolean boolResult = converter.convert("true", Boolean.class);
        assertTrue("String \"true\" should convert to Boolean true", boolResult);

        // 5. Null handling – converting null should yield null for reference types
        assertNull("Converting null to String should return null", converter.convert(null, String.class));
    }
}
