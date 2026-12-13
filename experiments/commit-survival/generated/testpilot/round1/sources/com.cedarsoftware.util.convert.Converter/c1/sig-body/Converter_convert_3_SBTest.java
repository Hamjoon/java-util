package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_3_SBTest {

    @Test
    public void testConvert() {
        Converter converter = new Converter();

        // Simple conversion: String -> Integer
        Integer intResult = converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intResult);

        // Primitive target type: String -> int (should be auto‑boxed)
        int primitiveResult = converter.convert("7", int.class);
        assertEquals(7, primitiveResult);

        // Conversion in the opposite direction: Integer -> String
        String strResult = converter.convert(123, String.class);
        assertEquals("123", strResult);

        // Null toType must throw IllegalArgumentException with the expected message
        try {
            converter.convert("any", null);
            fail("Expected IllegalArgumentException when toType is null");
        } catch (IllegalArgumentException e) {
            assertEquals("toType cannot be null", e.getMessage());
        }
    }
}
