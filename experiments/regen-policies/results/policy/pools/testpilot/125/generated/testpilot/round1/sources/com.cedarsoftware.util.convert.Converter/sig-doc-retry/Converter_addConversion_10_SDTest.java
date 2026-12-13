package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_10_SDTest {

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance with default options
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // First conversion: Integer -> String
        Convert<Integer, String> intToString = source -> "num:" + source;
        // No previous conversion should exist, so addConversion must return null
        Convert<?, ?> previous1 = converter.addConversion(Integer.class, String.class, intToString);
        assertNull("First addition should return null (no previous conversion)", previous1);

        // Verify that the conversion works as expected
        Object result1 = converter.convert(5, String.class);
        assertEquals("num:5", result1);

        // Second conversion for the same source/target pair (overwrites the first)
        Convert<Integer, String> intToStringAlt = source -> "value:" + source;
        Convert<?, ?> previous2 = converter.addConversion(Integer.class, String.class, intToStringAlt);
        // The previous conversion should be the one we added first
        assertSame("addConversion should return the previous conversion function", intToString, previous2);

        // Verify that the new conversion is now used
        Object result2 = converter.convert(5, String.class);
        assertEquals("value:5", result2);

        // Verify primitive handling: add conversion using primitive int.class
        Convert<Integer, String> intPrimitiveToString = source -> "prim:" + source;
        Convert<?, ?> previous3 = converter.addConversion(int.class, String.class, intPrimitiveToString);
        // No previous conversion for the primitive key, should be null
        assertNull("Adding conversion for primitive type should return null when none existed", previous3);

        // The same convert call should now pick up the primitive‑specific conversion
        Object result3 = converter.convert(7, String.class);
        assertEquals("prim:7", result3);
    }
}
