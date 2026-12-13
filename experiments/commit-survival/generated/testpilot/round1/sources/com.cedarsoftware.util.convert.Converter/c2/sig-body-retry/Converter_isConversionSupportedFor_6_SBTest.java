package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_6_SBTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter now requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 1. Known supported conversion: String -> Integer
        assertTrue("String to Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Known supported conversion: Integer -> String
        assertTrue("Integer to String should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class));

        // 3. Primitive handling: int (primitive) -> Integer (wrapper)
        assertTrue("int primitive to Integer wrapper should be supported",
                converter.isConversionSupportedFor(int.class, Integer.class));

        // 4. Primitive handling: double (primitive) -> Double (wrapper)
        assertTrue("double primitive to Double wrapper should be supported",
                converter.isConversionSupportedFor(double.class, Double.class));

        // 5. Unsupported conversion: String -> java.util.Date (no default converter)
        assertFalse("String to Date should NOT be supported",
                converter.isConversionSupportedFor(String.class, java.util.Date.class));

        // 6. Unsupported conversion: java.util.List -> String (no direct converter)
        assertFalse("List to String should NOT be supported",
                converter.isConversionSupportedFor(java.util.List.class, String.class));

        // 7. Verify that null source or target throws NullPointerException
        try {
            converter.isConversionSupportedFor(null, String.class);
            fail("Calling with null source should throw NullPointerException");
        } catch (NullPointerException ignored) {
        }

        try {
            converter.isConversionSupportedFor(String.class, null);
            fail("Calling with null target should throw NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }
}
