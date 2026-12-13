package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_34_STest {

    @Test
    public void testConvertToBoolean() {
        // Direct Boolean values
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // Numeric values – zero is false, any non‑zero number is true
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1L));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0L));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(2.5));   // non‑zero double → true
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0.0));

        // String values – case‑insensitive, only the canonical forms are recognised
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));

        // Whitespace is *not* trimmed – such inputs are not recognised and return null
        assertNull(Converter.convertToBoolean("  true  "));
        assertNull(Converter.convertToBoolean("\nfalse\t"));

        // Null input should return null (no NPE)
        assertNull(Converter.convertToBoolean(null));

        // Unrecognised strings also return null
        assertNull(Converter.convertToBoolean("maybe"));
        assertNull(Converter.convertToBoolean("yes"));
        assertNull(Converter.convertToBoolean("on"));
        assertNull(Converter.convertToBoolean("off"));
        assertNull(Converter.convertToBoolean("123abc"));
    }
}
