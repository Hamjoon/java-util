package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_STest {

    @Test
    public void testCount() {
        // Overlapping count – "aba" appears at indices 0, 2 and 4 in "abababa"
        assertEquals(3, StringUtilities.count("abababa", "aba"));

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
