package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_levenshteinDistance_21_SDUTest {

    @Test
    public void testLevenshteinDistance() {
        // Identical strings should have distance 0
        assertThat(StringUtilities.levenshteinDistance("test", "test"), Matchers.is(0));

        // Empty string vs non‑empty string
        assertThat(StringUtilities.levenshteinDistance("", "abc"), Matchers.is(3));
        assertThat(StringUtilities.levenshteinDistance("abc", ""), Matchers.is(3));

        // Classic example from the literature
        assertThat(StringUtilities.levenshteinDistance("kitten", "sitting"), Matchers.is(3));

        // Mixed insert/delete/substitution
        assertThat(StringUtilities.levenshteinDistance("flaw", "lawn"), Matchers.is(2));

        // Unicode handling – the accent counts as a single substitution
        assertThat(StringUtilities.levenshteinDistance("café", "cafe"), Matchers.is(1));
    }
}
