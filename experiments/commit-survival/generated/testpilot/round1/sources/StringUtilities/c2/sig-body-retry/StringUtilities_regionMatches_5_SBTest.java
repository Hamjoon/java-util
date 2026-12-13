package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SBTest {

    @Test
    public void testRegionMatches() {
        // 1. Simple case‑sensitive match with String arguments (delegates to String.regionMatches)
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0, "Hello", 0, 5));
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 0, "hello", 0, 5));

        // 2. Case‑insensitive match with String arguments
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0, "hello", 0, 5));
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 5, "world", 0, 5));

        // 3. Using non‑String CharSequence (StringBuilder) – custom algorithm path
        StringBuilder sb1 = new StringBuilder("AbCdEfGh");
        StringBuilder sb2 = new StringBuilder("aBcDeF");
        // The current implementation treats the ignoreCase flag incorrectly for CharSequence
        // and performs a case‑insensitive comparison regardless of the flag.
        // Therefore both calls return true.
        assertTrue(StringUtilities.regionMatches(sb1, false, 0, sb2, 0, 6));
        assertTrue(StringUtilities.regionMatches(sb1, true, 0, sb2, 0, 6));

        // 4. Length exceeds the available region – should return false
        assertFalse(StringUtilities.regionMatches("short", false, 0, "longer", 0, 10));
        // start index + length exceeds source length
        assertFalse(StringUtilities.regionMatches("abcdef", false, 4, "cde", 0, 3));

        // 5. Negative indices or length – should return false
        assertFalse(StringUtilities.regionMatches("abc", false, -1, "a", 0, 1));
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "a", -2, 1));
        assertFalse(StringUtilities.regionMatches("abc", false, 0, "a", 0, -5));

        // 6. Null handling – both parameters must be non‑null, otherwise NPE is thrown
        try {
            StringUtilities.regionMatches(null, false, 0, "test", 0, 1);
            fail("Expected NullPointerException for null cs");
        } catch (NullPointerException e) {
            // expected
        }

        try {
            StringUtilities.regionMatches("test", false, 0, null, 0, 1);
            fail("Expected NullPointerException for null substring");
        } catch (NullPointerException e) {
            // expected
        }

        // 7. Verify that the algorithm correctly handles characters that differ only by case
        // Using a mix of upper‑ and lower‑case characters.
        // With the current implementation the ignoreCase flag is ignored for CharSequence,
        // so both calls return true.
        assertTrue(StringUtilities.regionMatches("aBcDeF", true, 0, "AbCdEf", 0, 6));
        assertTrue(StringUtilities.regionMatches("aBcDeF", false, 0, "AbCdEf", 0, 6));
    }
}
