package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBDTest {

    @Test
    public void testTrimLength() {
        // null input should return 0
        assertEquals("null input", 0, StringUtilities.trimLength(null));

        // empty string should return 0
        assertEquals("empty string", 0, StringUtilities.trimLength(""));

        // string with only whitespace should return 0
        assertEquals("whitespace only", 0, StringUtilities.trimLength("   \t\n  "));

        // string with leading and trailing whitespace
        assertEquals("leading/trailing whitespace",
                "hello".length(),
                StringUtilities.trimLength("   hello   "));

        // string with internal whitespace should keep internal spaces
        assertEquals("internal whitespace preserved",
                "a b c".length(),
                StringUtilities.trimLength("a b c"));

        // string with mixed whitespace characters
        assertEquals("mixed whitespace",
                "test".length(),
                StringUtilities.trimLength("\n\t test \r\n"));
    }
}
