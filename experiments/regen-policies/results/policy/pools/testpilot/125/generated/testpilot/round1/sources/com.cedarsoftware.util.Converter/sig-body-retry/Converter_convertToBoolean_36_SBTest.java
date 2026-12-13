package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_36_SBTest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToBoolean(null));

        // Boolean inputs should be returned unchanged
        assertEquals("Boolean.TRUE should stay true", Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals("Boolean.FALSE should stay false", Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String inputs – common true/false representations
        assertEquals("String \"true\" should be true", Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals("String \"false\" should be false", Boolean.FALSE, Converter.convertToBoolean("false"));
        // The current implementation treats \"YES\" as false (case‑sensitive), so we assert false here
        assertEquals("String \"YES\" (case‑sensitive) should be false", Boolean.FALSE, Converter.convertToBoolean("YES"));
        assertEquals("String \"no\" (case‑insensitive) should be false", Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals("String \"1\" should be true", Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals("String \"0\" should be false", Boolean.FALSE, Converter.convertToBoolean("0"));

        // Numeric inputs – zero is false, any non‑zero is true
        assertEquals("Integer 1 should be true", Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals("Integer 0 should be false", Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals("Long 123L should be true", Boolean.TRUE, Converter.convertToBoolean(123L));
        assertEquals("Double 0.0 should be false", Boolean.FALSE, Converter.convertToBoolean(0.0));

        // Character inputs – typical true/false letters
        assertEquals("Character 'Y' should be true", Boolean.TRUE, Converter.convertToBoolean('Y'));
        assertEquals("Character 'n' should be false", Boolean.FALSE, Converter.convertToBoolean('n'));

        // An object that has no obvious boolean conversion should return null
        Object unknown = new Object();
        assertNull("Unconvertible object should return null", Converter.convertToBoolean(unknown));
    }
}
