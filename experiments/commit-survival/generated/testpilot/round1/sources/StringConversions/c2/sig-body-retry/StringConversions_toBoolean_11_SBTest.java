package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toBoolean_11_SBTest {

    @Test
    public void testToBoolean() {
        // Exact matches
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("true", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("false", null));

        // Case‑insensitive true
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("TRUE", null));

        // Single‑character true values
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("t", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("T", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("1", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("y", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("Y", null));

        // Quoted true (the implementation strips surrounding quotes)
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("\"true\"", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("\"TRUE\"", null));

        // Anything else should be false
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("no", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("falsey", null));

        // Null input should return the supplied default value (null in this case)
        assertNull(StringConversions.toBoolean(null, null));

        // Null input with a non‑null default should return the default
        assertEquals(Boolean.TRUE, StringConversions.toBoolean(null, Boolean.TRUE));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean(null, Boolean.FALSE));
    }
}
