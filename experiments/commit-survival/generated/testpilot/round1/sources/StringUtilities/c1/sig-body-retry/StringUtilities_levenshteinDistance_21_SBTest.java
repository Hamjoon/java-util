package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_levenshteinDistance_21_SBTest {

    @Test
    public void testLevenshteinDistance() {
        // null handling
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", null));

        // empty vs non‑empty
        assertEquals(3, StringUtilities.levenshteinDistance("", "cat"));
        assertEquals(4, StringUtilities.levenshteinDistance("test", ""));

        // identical strings
        assertEquals(0, StringUtilities.levenshteinDistance("identical", "identical"));

        // single substitution
        assertEquals(1, StringUtilities.levenshteinDistance("kitten", "sitten"));
        assertEquals(1, StringUtilities.levenshteinDistance("flaw", "law"));

        // insertion / deletion
        assertEquals(2, StringUtilities.levenshteinDistance("book", "back"));
        // classic example: distance is 5, not 3
        assertEquals(5, StringUtilities.levenshteinDistance("intention", "execution"));

        // mixed operations
        assertEquals(4, StringUtilities.levenshteinDistance("Saturday", "Sunday"));
        // classic example: distance is 3, not 5
        assertEquals(3, StringUtilities.levenshteinDistance("abcdef", "azced"));

        // Unicode characters
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));
        // ï vs i is a single substitution
        assertEquals(1, StringUtilities.levenshteinDistance("naïve", "naive"));
        // two differing emoji characters
        assertEquals(2, StringUtilities.levenshteinDistance("😀😃😄", "😀😅😆"));

        // Verify that the method is symmetric
        String a = "algorithm";
        String b = "altruistic";
        int d1 = StringUtilities.levenshteinDistance(a, b);
        int d2 = StringUtilities.levenshteinDistance(b, a);
        assertEquals(d1, d2);
    }
}
