package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_STest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("test", "test"));

        // single deletion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tst"));

        // single substitution
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("kitten", "sitten"));

        // single insertion
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kit", "kitten"));

        // transposition (adjacent swap)
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // empty source
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "abc"));

        // empty target
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", ""));

        // null handling – null is treated as an empty string
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "abc"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", null));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
    }
}
