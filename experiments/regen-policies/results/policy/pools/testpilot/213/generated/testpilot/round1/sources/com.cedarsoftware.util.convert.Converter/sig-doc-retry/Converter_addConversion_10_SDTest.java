package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_10_SDTest {

    @Test
    public void testAddConversion() {
        // --- 1. Add a conversion from String -> Integer (length of the string) -----------------
        Convert<Integer> lengthConversion = (Object src) -> ((String) src).length();

        // The first addition should return null because no conversion existed before.
        Convert<?> previous = Converter.addConversion(String.class, Integer.class, lengthConversion);
        assertNull("First addition must return null (no previous conversion)", previous);

        // Verify that the conversion is actually used.
        Converter converter = Converter.getInstance();
        Object result = converter.convert("abc", Integer.class);
        assertEquals("Conversion should return the length of the string", 3, result);

        // --- 2. Overwrite the existing conversion with a different implementation ---------------
        Convert<Integer> constantConversion = (Object src) -> 42;

        // Adding a conversion for the same source/target pair must return the previous conversion.
        Convert<?> returned = Converter.addConversion(String.class, Integer.class, constantConversion);
        assertNotNull("Overwriting conversion must return the previous conversion", returned);
        assertSame("Returned conversion should be the one we added first", lengthConversion, returned);

        // Verify that the new conversion is now in effect.
        Object newResult = converter.convert("any string", Integer.class);
        assertEquals("New conversion should return the constant value 42", 42, newResult);

        // --- 3. Clean‑up: restore the original conversion (so other tests are not affected) -----
        // If the original conversion was null we simply remove the custom conversion by
        // re‑adding a null conversion (the library treats a null as removal).  Otherwise we
        // restore the saved conversion.
        if (previous == null) {
            // The library does not provide a direct remove, but adding a null conversion
            // effectively clears the entry.
            Converter.addConversion(String.class, Integer.class, null);
        } else {
            Converter.addConversion(String.class, Integer.class, previous);
        }
    }
}
