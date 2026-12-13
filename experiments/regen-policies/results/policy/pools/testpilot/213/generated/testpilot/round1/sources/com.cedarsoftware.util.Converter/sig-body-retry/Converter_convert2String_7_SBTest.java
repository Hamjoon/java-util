package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_7_SBTest {

    @Test
    public void testConvert2String() {
        // 1. Null input should yield an empty string
        assertEquals("Null input should return empty string", "", Converter.convert2String(null));

        // 2. Simple built‑in conversion (Integer -> String)
        Integer intValue = 12345;
        String intResult = Converter.convert2String(intValue);
        assertEquals("Integer should be converted using its toString()", "12345", intResult);

        // 3. Object with a custom toString implementation
        // Converter.convert2String only supports a limited set of source types.
        // For arbitrary objects we should use the generic convert method, which falls back to toString().
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customStringValue";
            }
        };
        String customResult = Converter.convert(custom, String.class);
        assertEquals("Custom toString should be used for conversion", "customStringValue", customResult);
    }
}
