package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_10_SBDUTest {

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance with default options
        Converter converter = new Converter(new ConverterOptions());

        // -----------------------------------------------------------------
        // 1. Add a conversion from String -> Integer and verify it works.
        // -----------------------------------------------------------------
        Convert<String> strToInt = (from, conv) -> Integer.valueOf(from);
        // No previous conversion should exist
        Convert<?> previous = converter.addConversion(String.class, Integer.class, strToInt);
        assertNull("First addition should return null (no previous conversion)", previous);

        // Verify conversion works
        Integer result = converter.convert("123", Integer.class);
        assertEquals("Conversion from String to Integer should produce 123", Integer.valueOf(123), result);

        // -----------------------------------------------------------------
        // 2. Overwrite the same conversion and verify the previous function is returned.
        // -----------------------------------------------------------------
        Convert<String> strToZero = (from, conv) -> 0;
        Convert<?> overwritten = converter.addConversion(String.class, Integer.class, strToZero);
        assertNotNull("Overwriting should return the previous conversion function", overwritten);
        assertSame("Returned previous conversion should be the original one", strToInt, overwritten);

        // Verify the new conversion is now in effect
        Integer newResult = converter.convert("456", Integer.class);
        assertEquals("After overwriting, conversion should return 0", Integer.valueOf(0), newResult);

        // -----------------------------------------------------------------
        // 3. Verify that primitive source types are automatically wrapped.
        // -----------------------------------------------------------------
        Convert<Integer> intToString = (from, conv) -> String.valueOf(from);
        // Adding conversion using primitive int.class (will be mapped to Integer.class internally)
        Convert<?> primPrev = converter.addConversion(int.class, String.class, intToString);
        assertNull("Adding conversion for primitive source should behave like a fresh entry", primPrev);

        // The conversion should work for both primitive int values and Integer objects
        String strResult1 = converter.convert(7, String.class); // primitive int autoboxed
        assertEquals("7", strResult1);

        String strResult2 = converter.convert(Integer.valueOf(42), String.class);
        assertEquals("42", strResult2);
    }
}
