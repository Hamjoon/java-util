package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_2_SDTest {

    /** Simple POJO used for a custom conversion test. */
    public static class Custom {
        final String value;
        Custom(String value) { this.value = value; }
    }

    @Test
    public void testConvert() {
        // Create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // 1. Standard conversion: String -> Integer
        Integer intResult = converter.convert("456", Integer.class);
        assertEquals(Integer.valueOf(456), intResult);

        // 2. Standard conversion: Integer -> String
        String strResult = converter.convert(789, String.class);
        assertEquals("789", strResult);

        // 3. Null handling for reference types: should return null
        Object nullResult = converter.convert(null, Object.class);
        assertNull(nullResult);

        // 4. Null handling for primitive types: should return default value (0 for int)
        int primitiveInt = converter.convert(null, int.class);
        assertEquals(0, primitiveInt);

        // 5. Custom conversion registration and usage
        // Register a conversion from String to our Custom class
        converter.addConversion(String.class, Custom.class,
                (from, conv) -> new Custom((String) from));

        Custom customResult = converter.convert("testValue", Custom.class);
        assertNotNull(customResult);
        assertEquals("testValue", customResult.value);
    }
}
