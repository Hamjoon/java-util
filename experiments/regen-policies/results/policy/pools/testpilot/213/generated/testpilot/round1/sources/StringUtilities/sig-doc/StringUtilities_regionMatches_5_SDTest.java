package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SDTest {

    @Test
    public void testRegionMatches() {
        // Simple case‑sensitive match
        assertTrue(StringUtilities.regionMatches("abcdef", false, 2,
                                                "cde", 0, 3));

        // Case‑insensitive match – should succeed
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 5,
                                                "world", 0, 5));

        // Case‑sensitive match – should fail because of case difference
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 5,
                                                 "world", 0, 5));

        // Zero‑length region – by definition should always match (even if indices are at the end)
        assertTrue(StringUtilities.regionMatches("anystring", false, 4,
                                                "other", 2, 0));

        // Out‑of‑bounds start index on the source CharSequence – should return false
        assertFalse(StringUtilities.regionMatches("short", false, 4,
                                                 "longer", 0, 2));

        // Out‑of‑bounds length that exceeds source bounds – should return false
        assertFalse(StringUtilities.regionMatches("abc", false, 1,
                                                 "bc", 0, 3));
    }
}
