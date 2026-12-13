package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_STest {

    @Test
    public void testRegionMatches() {
        // exact case‑sensitive match at the start of the string
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0,
                "Hello", 0, 5));

        // case‑insensitive match at the start of the string
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0,
                "hello", 0, 5));

        // case‑sensitive mismatch (different case)
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 0,
                "hello", 0, 5));

        // match in the middle of the string
        assertTrue(StringUtilities.regionMatches("abcdef", false, 2,
                "cde", 0, 3));

        // zero‑length region should always match
        assertTrue(StringUtilities.regionMatches("any", false, 1,
                "xyz", 2, 0));

        // null CharSequence for the source should throw IllegalArgumentException
        try {
            StringUtilities.regionMatches(null, false, 0,
                    "a", 0, 1);
            fail("Expected IllegalArgumentException when source CharSequence is null");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // null CharSequence for the substring should throw IllegalArgumentException
        try {
            StringUtilities.regionMatches("a", false, 0,
                    null, 0, 1);
            fail("Expected IllegalArgumentException when substring CharSequence is null");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
