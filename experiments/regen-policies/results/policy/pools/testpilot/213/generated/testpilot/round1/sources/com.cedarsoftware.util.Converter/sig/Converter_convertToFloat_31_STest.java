package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_31_STest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // Float input should be returned unchanged (value equality)
        Float f = 5.5f;
        assertEquals(f, Converter.convertToFloat(f));

        // Double input should be converted to Float
        Double d = 10.0;
        assertEquals(10.0f, Converter.convertToFloat(d), 0.00001f);

        // Integer input should be converted to Float
        Integer i = 7;
        assertEquals(7.0f, Converter.convertToFloat(i), 0.00001f);

        // String representing a number should be parsed to Float
        assertEquals(3.14f, Converter.convertToFloat("3.14"), 0.00001f);

        // String "NaN" should result in Float.NaN
        assertTrue(Float.isNaN(Converter.convertToFloat("NaN")));

        // Unsupported type should throw IllegalArgumentException
        try {
            Converter.convertToFloat(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
