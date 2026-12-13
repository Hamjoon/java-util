package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_36_SBDTest {

    @Test
    public void testConvertToBoolean() {
        // Null input should return null
        assertNull(Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // Numeric inputs – zero is false, any non‑zero is true
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Integer.valueOf(0)));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Integer.valueOf(1)));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Integer.valueOf(-5)));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Double.valueOf(0.1)));
    }
}
