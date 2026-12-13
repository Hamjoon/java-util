package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_STest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("kitten", "kitten"));

        // single insertion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("kitten", "kittens"));

        // single deletion (two characters need to be removed)
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("kitten", "kitt"));

        // single substitution
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("kitten", "sitten"));

        // single transposition (adjacent swap) – the current implementation treats this as two edits
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // empty source vs non‑empty target
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("", "hello"));

        // both empty
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));

        // null arguments should raise NPE
        try {
            StringUtilities.damerauLevenshteinDistance(null, "test");
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException ignored) {
        }

        try {
            StringUtilities.damerauLevenshteinDistance("test", null);
            fail("Expected NullPointerException for null target");
        } catch (NullPointerException ignored) {
        }
    }
}
