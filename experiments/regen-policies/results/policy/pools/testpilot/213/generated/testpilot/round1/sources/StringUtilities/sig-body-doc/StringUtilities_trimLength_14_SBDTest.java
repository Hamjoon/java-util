package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBDTest {

    @Test
    public void testTrimLength() {
        // Null input should return 0
        assertEquals("trimLength(null) should be 0", 0, StringUtilities.trimLength(null));

        // Empty string should return 0
        assertEquals("trimLength(\"\") should be 0", 0, StringUtilities.trimLength(""));

        // String with only whitespace should return 0 after trimming
        assertEquals("trimLength(\"   \") should be 0", 0, StringUtilities.trimLength("   "));

        // String with leading and trailing whitespace should return length of trimmed content
        assertEquals("trimLength(\"  abc  \") should be 3", 3, StringUtilities.trimLength("  abc  "));

        // String without any surrounding whitespace should return its length
        assertEquals("trimLength(\"xyz\") should be 3", 3, StringUtilities.trimLength("xyz"));

        // String with internal whitespace should keep internal spaces in length count
        assertEquals("trimLength(\" a b \") should be 3", 3, StringUtilities.trimLength(" a b "));
    }
}
