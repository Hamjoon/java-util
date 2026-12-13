package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_STest {

    @Test
    public void testRegionMatches() {
        // Case‑sensitive comparison should fail
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 5,
                "world", 0, 5));

        // Case‑insensitive comparison should succeed
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 5,
                "world", 0, 5));

        // Zero‑length region always matches, even when the characters differ
        assertTrue(StringUtilities.regionMatches("abc", false, 1,
                "xyz", 2, 0));

        // Region that exceeds the bounds of the source CharSequence should throw
        try {
            StringUtilities.regionMatches("abc", false, 2,
                    "abc", 0, 2);
            fail("Expected IndexOutOfBoundsException for out‑of‑range thisStart/length");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Null source CharSequence should throw NullPointerException
        try {
            StringUtilities.regionMatches(null, false, 0,
                    "abc", 0, 1);
            fail("Expected NullPointerException for null source CharSequence");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
