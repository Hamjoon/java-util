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

        // Numeric values
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1L));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0L));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(2.5));   // any non‑zero number is true
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0.0));

        // String values (case‑insensitive)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("YES"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("on"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("NO"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("off"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));

        // Whitespace handling – should be trimmed before conversion
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("  true  "));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("\nfalse\t"));

        // Null input should return null (no NPE)
        assertNull(Converter.convertToBoolean(null));

        // Unrecognised string – also returns null
        assertNull(Converter.convertToBoolean("maybe"));
        assertNull(Converter.convertToBoolean("123abc"));
    }
}
