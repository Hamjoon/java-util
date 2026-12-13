package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct simple conversion: String -> Integer (parsing)
        assertTrue("String should be convertible to Integer",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Inheritance conversion: ArrayList -> java.util.List (no actual conversion needed)
        assertTrue("ArrayList should be convertible to List (assignable)",
                converter.isConversionSupportedFor(java.util.ArrayList.class, java.util.List.class));

        // 3. Primitive to wrapper conversion: int -> Integer
        assertTrue("int primitive should be convertible to Integer wrapper",
                converter.isConversionSupportedFor(int.class, Integer.class));

        // 4. Wrapper to primitive conversion: Integer -> int
        assertTrue("Integer wrapper should be convertible to int primitive",
                converter.isConversionSupportedFor(Integer.class, int.class));

        // 5. Super‑type to sub‑type conversion is NOT supported (no automatic down‑cast)
        assertFalse("Number should NOT be convertible to Integer without explicit cast",
                converter.isConversionSupportedFor(Number.class, Integer.class));

        // 6. Completely unrelated types: String -> Thread (no conversion registered)
        assertFalse("String should NOT be convertible to Thread",
                converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
