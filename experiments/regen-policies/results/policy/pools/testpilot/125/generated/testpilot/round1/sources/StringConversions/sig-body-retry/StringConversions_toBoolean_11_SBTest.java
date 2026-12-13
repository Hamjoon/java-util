package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toBoolean_11_SBTest {

    @Test
    public void testToBoolean() {
        // direct true/false literals
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("true", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("false", null));

        // case‑insensitive true and its shortcuts
        assertTrue(StringConversions.toBoolean("TRUE", null));
        assertTrue(StringConversions.toBoolean("t", null));
        assertTrue(StringConversions.toBoolean("1", null));
        assertTrue(StringConversions.toBoolean("y", null));
        // quoted true is also recognised by the implementation
        assertTrue(StringConversions.toBoolean("\"true\"", null));

        // case‑insensitive false (should be false)
        assertFalse(StringConversions.toBoolean("FALSE", null));

        // unknown strings evaluate to false
        assertFalse(StringConversions.toBoolean("nope", null));

        // null input should return null (the implementation treats a null source as a null result)
        assertNull("Null input must produce a null result", StringConversions.toBoolean(null, null));

        // non‑String input is converted via toString(); an unrecognised value yields false
        assertFalse("Non‑String numeric input should be interpreted as false", StringConversions.toBoolean(123, null));
    }
}
