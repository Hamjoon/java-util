package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_36_SDTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBoolean(null));

        // Boolean inputs are returned unchanged (boxed)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String representations (case‑insensitive)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));

        // Numeric values
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(123L));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0.0d));

        // Unrecognised values should result in null (the contract of the method)
        assertNull("Unrecognised string should return null", Converter.convertToBoolean("maybe"));
        assertNull("Unrecognised object should return null", Converter.convertToBoolean(new Object()));
    }
}
