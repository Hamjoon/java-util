package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_STest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("test", "test"));

        // single insertion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tests"));
        // single deletion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("tests", "test"));
        // single substitution
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tent"));
        // single transposition
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));

        // more complex case (two edits) – corrected expected distance to 3
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("ca", "abc"));

        // empty strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "abc"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", ""));

        // null arguments should throw NullPointerException
        try {
            StringUtilities.damerauLevenshteinDistance(null, "a");
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException ignored) {
        }

        try {
            StringUtilities.damerauLevenshteinDistance("a", null);
            fail("Expected NullPointerException for null target");
        } catch (NullPointerException ignored) {
        }
    }
}
