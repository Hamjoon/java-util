package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SBDTest {

    @Test
    public void testRegionMatches() {
        // 1. Simple case‑sensitive match
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0,
                "Hello", 0, 5));

        // 2. Case‑sensitive mismatch
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 0,
                "hello", 0, 5));

        // 3. Case‑insensitive match
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0,
                "hello", 0, 5));

        // 4. Works with non‑String CharSequence implementations (StringBuilder)
        CharSequence cs = new StringBuilder("abcdefg");
        CharSequence sub = new StringBuilder("cde");
        assertTrue(StringUtilities.regionMatches(cs, false, 2, sub, 0, 3));

        // 5. Length longer than the source region – should return false
        assertFalse(StringUtilities.regionMatches("abc", false, 1,
                "def", 0, 3));

        // 6. Negative start index – should throw IllegalArgumentException
        try {
            StringUtilities.regionMatches("abc", false, -1,
                    "abc", 0, 2);
            fail("Expected IllegalArgumentException for negative start index");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 7. Null cs – should throw IllegalArgumentException (via Convention.throwIfNull)
        try {
            StringUtilities.regionMatches(null, false, 0, "abc", 0, 1);
            fail("Expected IllegalArgumentException for null cs");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 8. Null substring – should throw IllegalArgumentException
        try {
            StringUtilities.regionMatches("abc", false, 0, null, 0, 1);
            fail("Expected IllegalArgumentException for null substring");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
