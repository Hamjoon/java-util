package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_35_SBDTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull("null input should return null", Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals("Boolean.TRUE should be returned unchanged", Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals("Boolean.FALSE should be returned unchanged", Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String inputs (case‑insensitive)
        assertEquals("String \"true\" should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals("String \"TRUE\" should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals("String \"false\" should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals("String \"FALSE\" should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean("FALSE"));

        // Numeric inputs
        assertEquals("Integer 1 should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals("Integer 0 should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals("Long 1L should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean(1L));
        assertEquals("Long 0L should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean(0L));

        // Double inputs
        assertEquals("Double 1.0 should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean(1.0));
        assertEquals("Double 0.0 should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean(0.0));
    }
}
