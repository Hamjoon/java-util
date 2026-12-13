package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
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

        // Quoted true
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("\"true\"", null));
        assertEquals(Boolean.TRUE, StringConversions.toBoolean("\"TRUE\"", null));

        // Anything else should be false
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("no", null));
        assertEquals(Boolean.FALSE, StringConversions.toBoolean("falsey", null));

        // Null input should result in a ClassCastException because of the cast to String
        try {
            StringConversions.toBoolean(null, null);
            fail("Expected ClassCastException for null input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
