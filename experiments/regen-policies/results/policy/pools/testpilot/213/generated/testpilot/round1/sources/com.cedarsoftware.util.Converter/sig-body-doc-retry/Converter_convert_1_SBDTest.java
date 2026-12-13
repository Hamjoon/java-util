package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert_1_SBDTest {

    @Test
    public void testConvert() {
        // 1. Convert a numeric String to Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Convert an Integer to its String representation
        String strResult = Converter.convert(456, String.class);
        assertEquals("456", strResult);

        // 3. Null source to a reference type should throw IllegalArgumentException
        try {
            Converter.convert(null, Object.class);
            fail("Expected IllegalArgumentException for null source to reference type");
        } catch (IllegalArgumentException e) {
            // expected – test passes
        }

        // 4. Null source to a primitive int should yield the default value 0
        int primitiveInt = Converter.convert(null, int.class);
        assertEquals(0, primitiveInt);

        // 5. Null source to a primitive boolean should yield the default value false
        boolean primitiveBool = Converter.convert(null, boolean.class);
        assertFalse(primitiveBool);
    }
}
