package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_count_19_STest {

    @Test
    public void testCount() {
        // Basic non‑overlapping count
        assertEquals(2, StringUtilities.count("abababa", "aba"));

        // Token not present
        assertEquals(0, StringUtilities.count("hello", "world"));

        // Token longer than content
        assertEquals(0, StringUtilities.count("short", "longerToken"));

        // Empty token – defined as 0 occurrences
        assertEquals(0, StringUtilities.count("any", ""));

        // Null content should throw NPE
        try {
            StringUtilities.count(null, "a");
            fail("Expected NullPointerException for null content");
        } catch (NullPointerException ignored) {
        }

        // Null token should throw NPE
        try {
            StringUtilities.count("a", null);
            fail("Expected NullPointerException for null token");
        } catch (NullPointerException ignored) {
        }
    }
}
