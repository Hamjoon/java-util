package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SBDTest {

    @Test
    public void testRegionMatches() {
        // 1. Exact match, case‑sensitive
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 5, "World", 0, 5));

        // 2. Same characters but different case, case‑sensitive (should fail)
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 5, "world", 0, 5));

        // 3. Same characters different case, case‑insensitive (should succeed)
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 5, "world", 0, 5));

        // 4. Length exceeds the remaining characters of the source (should fail)
        assertFalse(StringUtilities.regionMatches("abc", false, 1, "abc", 0, 3));

        // 5. Negative start index (should fail)
        assertFalse(StringUtilities.regionMatches("abc", false, -1, "abc", 0, 1));

        // 6. Non‑String CharSequence implementations (StringBuilder) – should behave like String
        CharSequence cs = new StringBuilder("abcdef");
        CharSequence sub = new StringBuilder("cde");
        assertTrue(StringUtilities.regionMatches(cs, false, 2, sub, 0, 3));

        // 7. Null source CharSequence – should throw (the implementation uses Convention.throwIfNull)
        try {
            StringUtilities.regionMatches(null, false, 0, "a", 0, 1);
            fail("Expected an exception when cs is null");
        } catch (RuntimeException e) {
            // Expected – could be NullPointerException or a custom unchecked exception
        }

        // 8. Null substring CharSequence – should throw
        try {
            StringUtilities.regionMatches("a", false, 0, null, 0, 1);
            fail("Expected an exception when substring is null");
        } catch (RuntimeException e) {
            // Expected – could be NullPointerException or a custom unchecked exception
        }
    }
}
