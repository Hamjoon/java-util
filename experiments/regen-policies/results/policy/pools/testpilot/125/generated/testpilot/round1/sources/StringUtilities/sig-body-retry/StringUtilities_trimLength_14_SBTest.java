package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBTest {

    @Test
    public void testTrimLength() {
        // null should be treated as empty string -> length 0
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string -> length 0
        assertEquals(0, StringUtilities.trimLength(""));

        // string with only whitespace -> trimmed to empty -> length 0
        assertEquals(0, StringUtilities.trimLength("   \t\n  "));

        // string with leading and trailing whitespace -> trimmed length equals inner content length
        assertEquals(5, StringUtilities.trimLength("  hello  "));

        // string with no surrounding whitespace -> length unchanged
        assertEquals(11, StringUtilities.trimLength("hello world"));

        // string with internal whitespace should be preserved (only outer whitespace trimmed)
        // After trimming outer spaces, the string becomes "a b c d" which has length 7
        assertEquals(7, StringUtilities.trimLength("  a b c d  "));
    }
}
