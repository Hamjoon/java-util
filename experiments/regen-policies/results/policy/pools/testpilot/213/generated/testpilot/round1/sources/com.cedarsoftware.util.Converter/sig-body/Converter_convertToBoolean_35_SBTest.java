package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_35_SBTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull(Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String inputs – common true values
        assertTrue(Converter.convertToBoolean("true"));
        assertTrue(Converter.convertToBoolean("TRUE"));
        assertTrue(Converter.convertToBoolean("yes"));
        assertTrue(Converter.convertToBoolean("YES"));
        assertTrue(Converter.convertToBoolean("1"));
        assertTrue(Converter.convertToBoolean("on"));
        assertTrue(Converter.convertToBoolean("ON"));

        // String inputs – common false values
        assertFalse(Converter.convertToBoolean("false"));
        assertFalse(Converter.convertToBoolean("FALSE"));
        assertFalse(Converter.convertToBoolean("no"));
        assertFalse(Converter.convertToBoolean("NO"));
        assertFalse(Converter.convertToBoolean("0"));
        assertFalse(Converter.convertToBoolean("off"));
        assertFalse(Converter.convertToBoolean("OFF"));

        // Numeric inputs – zero is false, any non‑zero is true
        assertFalse(Converter.convertToBoolean(0));
        assertFalse(Converter.convertToBoolean(0L));
        assertFalse(Converter.convertToBoolean(0.0));
        assertTrue(Converter.convertToBoolean(1));
        assertTrue(Converter.convertToBoolean(42));
        assertTrue(Converter.convertToBoolean(-7));
        assertTrue(Converter.convertToBoolean(0.1));

        // Unconvertible type – should return null rather than throwing
        assertNull(Converter.convertToBoolean(new Object()));
    }
}
