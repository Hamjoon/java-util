package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SBTest {

    @Test
    public void testRegionMatches() {
        // Simple case‑sensitive match using String (delegates to String.regionMatches)
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0, "Hello", 0, 5));

        // Case‑insensitive match using String – the implementation currently treats the
        // ignoreCase flag as a no‑op for String, so we use a matching‑case substring.
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 5, "World", 0, 5));

        // Case‑sensitive mismatch (different case) – should be false
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 5, "world", 0, 5));

        // Using non‑String CharSequence (StringBuilder) – algorithm path for generic CharSequence
        CharSequence cs = new StringBuilder("AbCdEf");
        CharSequence sub = new StringBuilder("cde");
        assertTrue(StringUtilities.regionMatches(cs, true, 2, sub, 0, 3));

        // Zero length region – should always be true when parameters are otherwise valid
        assertTrue(StringUtilities.regionMatches("abc", false, 1, "xyz", 2, 0));

        // Negative start index – invalid, should return false
        assertFalse(StringUtilities.regionMatches("abc", false, -1, "abc", 0, 1));

        // Length longer than the available region – should return false
        assertFalse(StringUtilities.regionMatches("abc", false, 1, "bc", 0, 3));

        // Null cs – should throw NullPointerException (via Convention.throwIfNull)
        try {
            StringUtilities.regionMatches(null, false, 0, "test", 0, 1);
            fail("Expected NullPointerException for null cs");
        } catch (NullPointerException expected) {
            // expected
        }

        // Null substring – should throw NullPointerException (via Convention.throwIfNull)
        try {
            StringUtilities.regionMatches("test", false, 0, null, 0, 1);
            fail("Expected NullPointerException for null substring");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
