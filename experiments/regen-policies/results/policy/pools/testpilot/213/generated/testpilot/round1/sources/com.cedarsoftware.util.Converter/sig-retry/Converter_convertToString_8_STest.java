package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_8_STest {

    @Test
    public void testConvertToString() {
        // null should stay null
        assertNull("convertToString(null) should return null", Converter.convertToString(null));

        // a plain String should be returned unchanged
        assertEquals("convertToString(String) should return the same string",
                "hello world", Converter.convertToString("hello world"));

        // numeric wrapper should be converted to its textual representation
        assertEquals("convertToString(Integer) should return numeric string",
                "42", Converter.convertToString(Integer.valueOf(42)));

        // Boolean should be converted to \"true\"/\"false\"
        assertEquals("convertToString(Boolean) should return boolean string",
                "true", Converter.convertToString(Boolean.TRUE));

        // object array should be rendered as a JSON‑style array
        // (Converter does not support primitive arrays directly)
        Integer[] intArray = new Integer[]{1, 2, 3};
        assertEquals("convertToString(Integer[]) should return JSON‑style array",
                "[1,2,3]", Converter.convertToString(intArray));
    }
}
