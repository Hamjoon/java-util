package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_3_SBTest {

    @Test
    public void testConvert() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Simple conversion: String -> Integer
        Integer intResult = converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), intResult);

        // Primitive target type: String -> int (should be auto‑boxed)
        int primitiveResult = converter.convert("7", int.class);
        assertEquals(7, primitiveResult);

        // Conversion in the opposite direction: Integer -> String
        String strResult = converter.convert(123, String.class);
        assertEquals("123", strResult);

        // Null toType must throw IllegalArgumentException
        try {
            converter.convert("any", null);
            fail("Expected IllegalArgumentException when toType is null");
        } catch (IllegalArgumentException e) {
            // The exact message may vary between library versions; we only verify the exception type.
            assertNotNull(e.getMessage());
        }
    }
}
