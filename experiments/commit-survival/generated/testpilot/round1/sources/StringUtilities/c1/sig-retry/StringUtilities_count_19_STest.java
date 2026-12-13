package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_STest {

    @Test
    public void testCount() {
        // Normal overlapping occurrences (the implementation counts overlapping matches)
        assertEquals(3, StringUtilities.count("abababa", "aba"));

        // Overlapping patterns should be counted (e.g., "aaaa" contains "aa" three times)
        assertEquals(3, StringUtilities.count("aaaa", "aa"));

        // Token longer than content – no match
        assertEquals(0, StringUtilities.count("abc", "abcd"));

        // Empty token – defined as 0 occurrences
        assertEquals(0, StringUtilities.count("abc", ""));

        // Null token – defined as 0 occurrences
        assertEquals(0, StringUtilities.count("abc", null));

        // Null content – defined as 0 occurrences
        assertEquals(0, StringUtilities.count(null, "a"));

        // Both arguments null – defined as 0 occurrences
        assertEquals(0, StringUtilities.count(null, null));

        // Token identical to content – exactly one occurrence
        assertEquals(1, StringUtilities.count("test", "test"));

        // Empty content – no occurrences regardless of token
        assertEquals(0, StringUtilities.count("", "a"));
    }
}
