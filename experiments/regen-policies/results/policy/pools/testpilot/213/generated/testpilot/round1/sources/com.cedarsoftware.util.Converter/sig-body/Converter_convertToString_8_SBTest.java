package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_8_SBTest {

    @Test
    public void testConvertToString() {
        // null should stay null
        assertNull("Converting null should return null", Converter.convertToString(null));

        // primitive wrapper types should be converted using their standard toString()
        assertEquals("123", Converter.convertToString(123));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("45.67", Converter.convertToString(45.67));

        // an object with an overridden toString() should return that value
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customObj";
            }
        };
        assertEquals("customObj", Converter.convertToString(custom));
    }
}
