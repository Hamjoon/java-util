package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_34_SDTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull(Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String representations of truthy/falsy values
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE")); // case‑insensitive
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));

        // Numeric inputs – zero is false, any non‑zero is true
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(-1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(42L));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(0.5));

        // Objects that cannot be converted should yield null
        assertNull(Converter.convertToBoolean(new Object()));
    }
}
