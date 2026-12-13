package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_STest {

    @Test
    public void testTrimLength() {
        // null input should be treated as length 0
        assertEquals("null should return 0", 0, StringUtilities.trimLength(null));

        // empty string should return 0
        assertEquals("empty string should return 0", 0, StringUtilities.trimLength(""));

        // string containing only whitespace should return 0 after trim
        assertEquals("whitespace only should return 0", 0, StringUtilities.trimLength("   \t\n"));

        // string with leading and trailing whitespace should have length of trimmed content
        assertEquals("leading/trailing spaces", 3, StringUtilities.trimLength("  abc  "));
        // mixed whitespace: after trimming, "Hello World" length is 11
        assertEquals("mixed whitespace", 11, StringUtilities.trimLength("\n\tHello World \t"));

        // string with internal whitespace should keep those characters
        assertEquals("internal spaces preserved", 5, StringUtilities.trimLength("a b c"));
        assertEquals("internal tabs preserved", 7, StringUtilities.trimLength("a\tb\tc"));

        // string without any surrounding whitespace should return its length unchanged
        assertEquals("no surrounding whitespace", 4, StringUtilities.trimLength("test"));
    }
}
