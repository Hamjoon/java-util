package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBTest {

    @Test
    public void testTrimLength() {
        // null should be treated as empty string
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string
        assertEquals(0, StringUtilities.trimLength(""));

        // string with only whitespace
        assertEquals(0, StringUtilities.trimLength("   \t\n  "));

        // string with leading and trailing whitespace
        assertEquals(5, StringUtilities.trimLength("  hello  "));

        // string with internal whitespace (should be counted)
        // After trimming leading/trailing spaces, "hello  world" has length 12
        assertEquals(12, StringUtilities.trimLength("  hello  world  "));

        // string without any whitespace
        assertEquals(4, StringUtilities.trimLength("test"));
    }
}
