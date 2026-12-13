package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_34_SBTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String representations (case‑insensitive)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));

        // Numeric inputs
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1L));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1.0));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0L));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0.0));

        // Non‑standard values should result in null (as per Converter's default behavior)
        assertNull("Unrecognised string should convert to null", Converter.convertToBoolean("maybe"));
        assertNull("Unrecognised object should convert to null", Converter.convertToBoolean(new Object()));
    }
}
