package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_30_STest {

    @Test
    public void testConvertToFloat() {
        // null should return null
        assertNull(Converter.convertToFloat(null));

        // Float instance should be returned unchanged (value equality)
        Float originalFloat = 12.34f;
        assertEquals(originalFloat, Converter.convertToFloat(originalFloat));

        // Integer should be converted to Float
        Integer intValue = 42;
        assertEquals(Float.valueOf(42f), Converter.convertToFloat(intValue));

        // Double should be converted to Float (loss of precision is acceptable)
        Double doubleValue = 3.14159;
        assertEquals(Float.valueOf(doubleValue.floatValue()), Converter.convertToFloat(doubleValue));

        // Numeric string should be parsed to Float
        String numericString = "123.45";
        assertEquals(Float.valueOf(123.45f), Converter.convertToFloat(numericString));

        // Non‑convertible object should cause an IllegalArgumentException
        try {
            Converter.convertToFloat(new Object());
            fail("Expected IllegalArgumentException for non‑convertible input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
