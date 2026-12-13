package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convertToBoolean_35_STest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToBoolean(null));

        // Boolean values are returned unchanged
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // Strings – common true values (case‑insensitive, trimmed)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("  true  "));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("on"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));

        // Strings – common false values (case‑insensitive, trimmed)
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("  false  "));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("off"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));

        // Numbers – zero is false, any other number is true
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(-1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(42L));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(0.5));

        // Unrecognised strings should result in null (no conversion possible)
        assertNull("Unrecognised string should convert to null", Converter.convertToBoolean("maybe"));
    }
}
