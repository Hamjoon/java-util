package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link Converter#convert(Object, Class)}.
 */
public class Converter_convert_1_STest {

    @Test
    public void testConvert() {
        // 1. Convert a numeric String to Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Convert an Integer to its String representation
        String strResult = Converter.convert(456, String.class);
        assertEquals("456", strResult);

        // 3. Convert a List<Integer> to an Integer array
        List<Integer> list = Arrays.asList(1, 2, 3);
        Integer[] arrayResult = Converter.convert(list, Integer[].class);
        assertArrayEquals(new Integer[]{1, 2, 3}, arrayResult);

        // 4. Convert a null reference – should return null for reference types
        String nullResult = Converter.convert(null, String.class);
        assertNull(nullResult);
    }
}
