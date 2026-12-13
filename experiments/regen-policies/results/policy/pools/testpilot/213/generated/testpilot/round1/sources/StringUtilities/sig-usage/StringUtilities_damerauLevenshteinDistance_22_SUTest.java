package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Identical strings should have distance 0
        assertEquals("Identical strings", 0,
                StringUtilities.damerauLevenshteinDistance("identical", "identical"));

        // Empty source vs non‑empty target
        assertEquals("Empty source", 5,
                StringUtilities.damerauLevenshteinDistance("", "hello"));

        // Non‑empty source vs empty target
        assertEquals("Empty target", 4,
                StringUtilities.damerauLevenshteinDistance("test", ""));

        // Simple transposition: "ab" -> "ba" should be 1
        assertEquals("Simple transposition", 1,
                StringUtilities.damerauLevenshteinDistance("ab", "ba"));

        // Example from documentation: "book" -> "back" should be 2
        assertEquals("Book to back", 2,
                StringUtilities.damerauLevenshteinDistance("book", "back"));

        // A more complex case with insert, delete and transposition
        // "ca" -> "abc" : insert 'b' and transposition of 'a' and 'c' => distance 2
        assertEquals("Complex case", 2,
                StringUtilities.damerauLevenshteinDistance("ca", "abc"));
    }
}
