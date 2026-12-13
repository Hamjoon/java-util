package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class Converter_convert_1_SBDTest {

    @Test
    public void testConvert() {
        // 1. Convert a numeric String to Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Convert an Integer to String
        String strResult = Converter.convert(456, String.class);
        assertEquals("456", strResult);

        // 3. Convert a List<String> to an Object[] (supported by Converter)
        List<String> sourceList = Arrays.asList("alpha", "beta", "gamma");
        Object[] arrayResult = Converter.convert(sourceList, Object[].class);
        assertArrayEquals(new Object[]{"alpha", "beta", "gamma"}, arrayResult);

        // 4. Convert a String representing a boolean to Boolean
        Boolean boolResult = Converter.convert("true", Boolean.class);
        assertTrue(boolResult);

        // 5. Convert null to any reference type should yield null
        Object nullResult = Converter.convert(null, Object.class);
        assertNull(nullResult);
    }
}
