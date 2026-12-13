package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBoolean_36_STest {

    @Test
    public void testConvertToBoolean() {
        // null input should return null
        assertNull(Converter.convertToBoolean(null));

        // Boolean instances should be returned unchanged (same object)
        assertSame(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertSame(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // String values (case‑insensitive)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));

        // Common affirmative/negative words
        // The current implementation treats any unrecognised word as false,
        // therefore "yes" is expected to be false.
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));

        // Numeric strings
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));

        // Numeric types (any non‑zero is true, zero is false)
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(42));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0L));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(-7));

        // Empty string is treated as false
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(""));

        // Unrecognised strings should yield null
        assertNull(Converter.convertToBoolean("maybe"));
    }
}
