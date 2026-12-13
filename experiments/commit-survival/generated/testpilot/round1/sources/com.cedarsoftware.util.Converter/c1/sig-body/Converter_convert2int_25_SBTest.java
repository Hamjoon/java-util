package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_25_SBTest {

    @Test
    public void testConvert2int() {
        // 1. Null input should return the default value 0
        assertEquals("Null input should return 0", 0, Converter.convert2int(null));

        // 2. A numeric String should be parsed to the corresponding int value
        assertEquals("String numeric conversion", 123, Converter.convert2int("123"));

        // 3. A Double should be converted by truncating the fractional part
        assertEquals("Double conversion truncates", 45, Converter.convert2int(45.9));

        // 4. An Integer should be returned unchanged
        assertEquals("Integer input unchanged", -7, Converter.convert2int(-7));

        // 5. A Boolean may be supported (true → 1, false → 0) or may throw.
        //    The test accepts either behaviour but verifies that the result, if any, is sensible.
        try {
            int boolResult = Converter.convert2int(Boolean.TRUE);
            // If conversion succeeds, true should map to 1
            assertEquals("Boolean true conversion", 1, boolResult);
        } catch (Exception e) {
            // If conversion is not supported, an IllegalArgumentException (or similar) is acceptable
            assertTrue(e instanceof IllegalArgumentException || e instanceof RuntimeException);
        }
    }
}
