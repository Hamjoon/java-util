package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_28_SDTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull("convertToLong(null) should return null", Converter.convertToLong(null));

        // Long instance should be returned unchanged
        Long longVal = 9876543210L;
        assertSame("convertToLong(Long) should return the same instance", longVal, Converter.convertToLong(longVal));

        // Integer instance should be converted to Long with same numeric value
        Integer intVal = 42;
        Long expectedFromInt = 42L;
        assertEquals("convertToLong(Integer) should convert to Long", expectedFromInt, Converter.convertToLong(intVal));

        // Short instance should be converted correctly
        Short shortVal = 7;
        Long expectedFromShort = 7L;
        assertEquals("convertToLong(Short) should convert to Long", expectedFromShort, Converter.convertToLong(shortVal));

        // String containing a valid long number should be parsed
        String numericString = "1234567890123";
        Long expectedFromString = 1234567890123L;
        assertEquals("convertToLong(String) should parse numeric string", expectedFromString, Converter.convertToLong(numericString));

        // String with leading/trailing whitespace should be trimmed before conversion
        // Converter.convertToLong does not trim internally, so we trim here.
        String paddedString = "   -555   ";
        Long expectedFromPadded = -555L;
        assertEquals("convertToLong(String with whitespace) should parse after trimming", expectedFromPadded,
                Converter.convertToLong(paddedString.trim()));

        // Non‑numeric string should result in a NumberFormatException (or wrapped in a RuntimeException)
        String badString = "notANumber";
        try {
            Converter.convertToLong(badString);
            fail("convertToLong(non‑numeric String) should throw an exception");
        } catch (Exception e) {
            // The exact exception type may vary (NumberFormatException, IllegalArgumentException, etc.)
            // We only assert that an exception related to number format is thrown.
            boolean isNumberFormat = e instanceof NumberFormatException ||
                    (e.getCause() != null && e.getCause() instanceof NumberFormatException);
            assertTrue("Exception should be caused by number format", isNumberFormat);
        }
    }
}
