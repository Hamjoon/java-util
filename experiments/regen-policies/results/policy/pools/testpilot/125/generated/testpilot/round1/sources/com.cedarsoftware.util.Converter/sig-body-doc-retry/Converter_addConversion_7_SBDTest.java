package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_7_SBDTest {

    @Test
    public void testAddConversion() {
        // --- 1. Add an initial conversion from String -> Integer ---
        Convert<String, Integer> firstConversion = (source, target, options) -> {
            // simple parsing conversion
            return Integer.parseInt(source);
        };
        // Register the conversion
        Converter.addConversion(String.class, Integer.class, firstConversion);

        // Verify that the conversion works as expected
        Integer parsed = Converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), parsed);

        // --- 2. Add a second conversion for the same source/target pair ---
        Convert<String, Integer> secondConversion = (source, target, options) -> {
            // deliberately return a constant value to prove the overwrite
            return -1;
        };
        // The method should return the previously registered conversion
        Convert<String, Integer> previous = Converter.addConversion(String.class, Integer.class, secondConversion);
        assertNotNull("addConversion must return the previous conversion when overwriting", previous);

        // The returned previous conversion should still behave like the original one
        Integer previousResult = previous.convert("99", Integer.class, (DefaultConverterOptions) null);
        assertEquals("The previous conversion should still parse the string", Integer.valueOf(99), previousResult);

        // After overwriting, the new conversion should be used
        Integer afterOverwrite = Converter.convert("123", Integer.class);
        assertEquals("The new conversion should return the constant -1", Integer.valueOf(-1), afterOverwrite);
    }
}
