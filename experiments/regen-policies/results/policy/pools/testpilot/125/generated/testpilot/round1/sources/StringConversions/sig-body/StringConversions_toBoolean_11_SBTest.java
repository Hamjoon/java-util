package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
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
        assertTrue(StringConversions.toBoolean("\"true\"", null));

        // case‑insensitive false (should be false)
        assertFalse(StringConversions.toBoolean("FALSE", null));

        // unknown strings evaluate to false
        assertFalse(StringConversions.toBoolean("nope", null));

        // null input should throw NullPointerException (cast to String fails)
        try {
            StringConversions.toBoolean(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }

        // non‑String input should throw ClassCastException (cast to String fails)
        try {
            StringConversions.toBoolean(123, null);
            fail("Expected ClassCastException for non‑String input");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
