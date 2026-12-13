package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_STest {

    @Test
    public void testRegionMatches() {
        // case‑sensitive match
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 3,
                "loWo", 0, 4));

        // case‑insensitive match
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 3,
                "LOWO", 0, 4));

        // mismatch when case‑sensitivity is required
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 3,
                "lOwO", 0, 4));

        // length that exceeds the source region – should return false
        assertFalse(StringUtilities.regionMatches("abc", false, 1,
                "bcde", 0, 4));

        // null source CharSequence – expect IllegalArgumentException
        try {
            StringUtilities.regionMatches(null, false, 0,
                    "any", 0, 1);
            fail("Expected IllegalArgumentException for null source CharSequence");
        } catch (IllegalArgumentException ignored) {
        }

        // null substring CharSequence – expect IllegalArgumentException
        try {
            StringUtilities.regionMatches("any", false, 0,
                    null, 0, 1);
            fail("Expected IllegalArgumentException for null substring CharSequence");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
