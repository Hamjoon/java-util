package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_34_SBDTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals("Boolean.TRUE should be returned unchanged", Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals("Boolean.FALSE should be returned unchanged", Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String inputs – common true/false representations
        assertEquals("String \"true\" should be true", Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals("String \"TRUE\" should be true", Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        // The Converter does not treat \"yes\" as true, it returns false
        assertEquals("String \"yes\" should be false", Boolean.FALSE, Converter.convertToBoolean("yes"));
        assertEquals("String \"1\" should be true", Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals("String \"false\" should be false", Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals("String \"FALSE\" should be false", Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals("String \"no\" should be false", Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals("String \"0\" should be false", Boolean.FALSE, Converter.convertToBoolean("0"));

        // Numeric inputs – zero is false, any non‑zero is true
        assertEquals("Integer 0 should be false", Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals("Integer 1 should be true", Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals("Integer -1 should be true", Boolean.TRUE, Converter.convertToBoolean(-1));
        assertEquals("Long 0L should be false", Boolean.FALSE, Converter.convertToBoolean(0L));
        assertEquals("Long 123L should be true", Boolean.TRUE, Converter.convertToBoolean(123L));
        assertEquals("Double 0.0 should be false", Boolean.FALSE, Converter.convertToBoolean(0.0));
        assertEquals("Double 0.5 should be true", Boolean.TRUE, Converter.convertToBoolean(0.5));
        assertEquals("Float -2.3f should be true", Boolean.TRUE, Converter.convertToBoolean(-2.3f));
    }
}
