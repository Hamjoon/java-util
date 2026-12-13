package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_convertToBoolean_34_SBDTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals("Boolean.TRUE should be returned unchanged", Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals("Boolean.FALSE should be returned unchanged", Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String inputs – case‑insensitive handling of common true/false values
        assertEquals("String \"true\" should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals("String \"TRUE\" should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals("String \"false\" should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals("String \"FALSE\" should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        // The current implementation does NOT treat \"yes\" as true, so we expect FALSE here
        assertEquals("String \"yes\" should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean("yes"));
        assertEquals("String \"no\" should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals("String \"1\" should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals("String \"0\" should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean("0"));

        // Numeric inputs – zero is false, any non‑zero is true
        assertEquals("Integer 1 should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals("Integer 0 should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals("Long -5 should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean(-5L));
        assertEquals("Double 0.0 should convert to Boolean.FALSE", Boolean.FALSE, Converter.convertToBoolean(0.0));
        assertEquals("Double 0.1 should convert to Boolean.TRUE", Boolean.TRUE, Converter.convertToBoolean(0.1));

        // Verify that unexpected strings return null (implementation dependent – adjust if needed)
        assertThat("Unrecognised string should yield null", Converter.convertToBoolean("maybe"), nullValue());

        // Verify that an object that cannot be converted returns null
        Object unknown = new Object();
        assertThat("Unknown object type should yield null", Converter.convertToBoolean(unknown), nullValue());
    }
}
