package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBTest {

    @Test
    public void testTrimLength() {
        // null should be treated as empty string
        assertEquals("trimLength(null) should be 0", 0, StringUtilities.trimLength(null));

        // empty string
        assertEquals("trimLength(\"\") should be 0", 0, StringUtilities.trimLength(""));

        // string with only whitespace
        assertEquals("trimLength(\"   \\t\\n\") should be 0", 0, StringUtilities.trimLength("   \t\n"));

        // string with leading and trailing whitespace
        assertEquals("trimLength(\"  abc  \") should be 3", 3, StringUtilities.trimLength("  abc  "));

        // string with no surrounding whitespace
        assertEquals("trimLength(\"xyz\") should be 3", 3, StringUtilities.trimLength("xyz"));

        // string with internal whitespace (should not be trimmed)
        assertEquals("trimLength(\"a b c\") should be 5", 5, StringUtilities.trimLength("a b c"));
    }
}
