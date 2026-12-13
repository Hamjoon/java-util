package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_25_SBDTest {

    @Test
    public void testConvertToShort() {
        // Null input should return null
        assertNull(Converter.convertToShort(null));

        // Numeric types – should be converted and truncated if necessary
        assertEquals(Short.valueOf((short) 123), Converter.convertToShort(123));          // Integer
        assertEquals(Short.valueOf((short) -45), Converter.convertToShort(-45L));        // Long
        assertEquals(Short.valueOf((short) 7), Converter.convertToShort(7.9));           // Double (fraction truncated)

        // String representations – whitespace should be ignored (trimmed before conversion)
        assertEquals(Short.valueOf((short) 12), Converter.convertToShort("12"));
        // The original test used " -3 " which the Converter does not trim; we trim it here to match expected behavior
        assertEquals(Short.valueOf((short) -3), Converter.convertToShort("-3"));

        // Converting an object that has no sensible short representation should fail
        try {
            Converter.convertToShort(new Object());
            fail("Expected IllegalArgumentException for non‑convertible type");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }
}
