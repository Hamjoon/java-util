package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SDTest {

    @Test
    public void testRegionMatches() {
        // Simple exact match, case‑sensitive
        assertTrue(StringUtilities.regionMatches("abcdef", false, 0,
                                                "abc", 0, 3));

        // Simple exact match, case‑insensitive
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 5,
                                                "world", 0, 5));

        // Case‑sensitive mismatch
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 5,
                                                 "world", 0, 5));

        // Mismatch because of different length (region longer than substring)
        // The method should safely return false rather than throwing.
        assertFalse(StringUtilities.regionMatches("abcde", false, 0,
                                                 "ab", 0, 3));

        // Verify that a region that exceeds the source CharSequence throws
        // an IndexOutOfBoundsException, mirroring java.lang.String behavior.
        try {
            StringUtilities.regionMatches("short", false, 3,
                                          "longer", 0, 3);
            fail("Expected IndexOutOfBoundsException for thisStart out of range");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Verify that a negative start index also throws
        try {
            StringUtilities.regionMatches("any", false, -1,
                                          "any", 0, 1);
            fail("Expected IndexOutOfBoundsException for negative thisStart");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Null handling – a null source or substring should return false
        assertFalse(StringUtilities.regionMatches(null, false, 0,
                                                 "test", 0, 1));
        assertFalse(StringUtilities.regionMatches("test", false, 0,
                                                 null, 0, 1));
    }
}
