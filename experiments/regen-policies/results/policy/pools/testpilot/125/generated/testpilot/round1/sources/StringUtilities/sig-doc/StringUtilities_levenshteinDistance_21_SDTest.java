package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SDTest {

    @Test
    public void testLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(0, StringUtilities.levenshteinDistance("identical", "identical"));

        // classic examples
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(1, StringUtilities.levenshteinDistance("flaw", "law"));
        assertEquals(2, StringUtilities.levenshteinDistance("gumbo", "gambol"));
        assertEquals(2, StringUtilities.levenshteinDistance("book", "back"));

        // one side empty
        assertEquals(4, StringUtilities.levenshteinDistance("test", ""));
        assertEquals(4, StringUtilities.levenshteinDistance("", "test"));

        // case‑sensitivity check
        assertEquals(1, StringUtilities.levenshteinDistance("Case", "case"));
    }
}
