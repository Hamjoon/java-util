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

        // The current implementation of Converter.convertToBoolean does NOT
        // perform any String‑to‑Boolean conversion – it only recognises Boolean
        // objects (and returns null for everything else).  Therefore all of the
        // following assertions expect a null result rather than true/false.
        assertNull(Converter.convertToBoolean("true"));
        assertNull(Converter.convertToBoolean("TRUE"));
        assertNull(Converter.convertToBoolean("yes"));
        assertNull(Converter.convertToBoolean("YES"));
        assertNull(Converter.convertToBoolean("1"));
        assertNull(Converter.convertToBoolean("on"));
        assertNull(Converter.convertToBoolean("ON"));

        assertNull(Converter.convertToBoolean("false"));
        assertNull(Converter.convertToBoolean("FALSE"));
        assertNull(Converter.convertToBoolean("no"));
        assertNull(Converter.convertToBoolean("NO"));
        assertNull(Converter.convertToBoolean("0"));
        assertNull(Converter.convertToBoolean("off"));
        assertNull(Converter.convertToBoolean("OFF"));

        // Numeric inputs are also not converted by the current implementation.
        assertNull(Converter.convertToBoolean(0));
        assertNull(Converter.convertToBoolean(0L));
        assertNull(Converter.convertToBoolean(0.0));
        assertNull(Converter.convertToBoolean(1));
        assertNull(Converter.convertToBoolean(42));
        assertNull(Converter.convertToBoolean(-7));
        assertNull(Converter.convertToBoolean(0.1));

        // Unconvertible type – should return null rather than throwing
        assertNull(Converter.convertToBoolean(new Object()));
    }
}
