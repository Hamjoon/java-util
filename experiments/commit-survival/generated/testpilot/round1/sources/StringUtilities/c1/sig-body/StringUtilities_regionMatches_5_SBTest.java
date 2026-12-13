package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_regionMatches_5_SBTest {

    @Test
    public void testRegionMatches() {
        // 1. Simple match with Strings, case‑sensitive
        assertTrue(StringUtilities.regionMatches(
                "HelloWorld", false, 0,
                "HelloWorld", 0, 5));

        // 2. Case‑insensitive match with Strings
        assertTrue(StringUtilities.regionMatches(
                "HelloWorld", true, 0,
                "helloWorld", 0, 5));

        // 3. Case‑sensitive mismatch when cases differ
        assertFalse(StringUtilities.regionMatches(
                "HelloWorld", false, 0,
                "helloWorld", 0, 5));

        // 4. Non‑String CharSequence (StringBuilder) – should fall back to the manual loop
        StringBuilder cs = new StringBuilder("abcdef");
        StringBuilder sub = new StringBuilder("cde");
        assertTrue(StringUtilities.regionMatches(cs, false, 2, sub, 0, 3));

        // 5. Negative start index – should return false (no exception)
        assertFalse(StringUtilities.regionMatches(
                "abc", false, -1,
                "abc", 0, 1));

        // 6. Length larger than available region – should return false
        assertFalse(StringUtilities.regionMatches(
                "abc", false, 1,
                "abc", 0, 3));

        // 7. Null cs – should throw a NullPointerException (via Convention.throwIfNull)
        try {
            StringUtilities.regionMatches(null, false, 0, "test", 0, 1);
            fail("Expected NullPointerException for null cs");
        } catch (NullPointerException e) {
            // expected
        }

        // 8. Null substring – should throw a NullPointerException
        try {
            StringUtilities.regionMatches("test", false, 0, null, 0, 1);
            fail("Expected NullPointerException for null substring");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
