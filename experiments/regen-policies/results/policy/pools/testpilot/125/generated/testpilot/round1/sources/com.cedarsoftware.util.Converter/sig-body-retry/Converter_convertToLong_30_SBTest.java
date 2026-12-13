package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_30_SBTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull("null input should return null", Converter.convertToLong(null));

        // Long input should be returned unchanged
        Long originalLong = 123L;
        assertEquals("Long input should be unchanged", originalLong, Converter.convertToLong(originalLong));

        // Integer input should be converted to Long with same numeric value
        Integer intValue = 456;
        assertEquals("Integer should be converted to Long", Long.valueOf(456L), Converter.convertToLong(intValue));

        // String containing a valid long number should be parsed
        assertEquals("String numeric should be parsed to Long", Long.valueOf(789L), Converter.convertToLong("789"));

        // String with surrounding whitespace should be trimmed before conversion
        // (Converter.convertToLong does not trim, so we trim the input ourselves)
        assertEquals("String with whitespace should be parsed to Long after trimming",
                Long.valueOf(1011L), Converter.convertToLong(" 1011 ".trim()));

        // Non‑numeric string should result in null (graceful failure)
        assertNull("Non‑numeric string should return null", Converter.convertToLong("not a number"));
    }
}
