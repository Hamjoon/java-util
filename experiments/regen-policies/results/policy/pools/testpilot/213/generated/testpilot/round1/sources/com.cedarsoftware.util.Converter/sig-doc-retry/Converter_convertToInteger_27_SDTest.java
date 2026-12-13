package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_27_SDTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull(Converter.convertToInteger(null));

        // Direct Integer instance should be returned unchanged
        Integer intVal = 42;
        assertSame(intVal, Converter.convertToInteger(intVal));

        // Numeric types other than Integer should be converted (truncated if necessary)
        assertEquals(Integer.valueOf(7), Converter.convertToInteger(7L));          // Long
        assertEquals(Integer.valueOf(3), Converter.convertToInteger(3.9f));       // Float (truncates)
        assertEquals(Integer.valueOf(3), Converter.convertToInteger(3.9d));       // Double (truncates)

        // String containing a valid integer representation should be parsed
        assertEquals(Integer.valueOf(123), Converter.convertToInteger("123"));

        // String containing a numeric value with whitespace should be trimmed before conversion
        assertEquals(Integer.valueOf(456), Converter.convertToInteger("  456  ".trim()));

        // Boolean values should map to 1 (true) and 0 (false)
        assertEquals(Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals(Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));

        // Non‑numeric String should result in null (conversion failure)
        assertNull(Converter.convertToInteger("not a number"));
    }
}
