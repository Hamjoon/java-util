package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SDUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Identical strings – distance should be 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("same", "same"));

        // Simple insertion / deletion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("a", ""));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("", "a"));
        // Deleting or inserting a single character costs 1, not 2
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "a"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("a", "ab"));

        // Substitution (no transposition)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting")); // classic example

        // Transposition – should count as a single edit
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back")); // example from Javadoc

        // Mixed operations
        // "example" → "samples" requires three edits (delete 'x', replace leading 'e' with 's', append trailing 's')
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));
        // "flaw" → "lawn" can be done with two edits (delete 'f', insert 'n')
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("flaw", "lawn"));

        // Unicode characters
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("café", "cafe"));
    }
}
