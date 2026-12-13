package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBDUTest {

    @Test
    public void testTrimLength() {
        // null input should return 0
        assertEquals("trimLength(null) should be 0", 0, StringUtilities.trimLength(null));

        // empty string should return 0
        assertEquals("trimLength(\"\") should be 0", 0, StringUtilities.trimLength(""));

        // string consisting only of whitespace should return 0 after trim
        assertEquals("trimLength(\"   \\t\\n\") should be 0", 0, StringUtilities.trimLength("   \t\n"));

        // string with leading and trailing whitespace should return length of trimmed content
        assertEquals("trimLength(\"  abc  \") should be 3", 3, StringUtilities.trimLength("  abc  "));

        // string with internal whitespace should keep that whitespace after trim
        assertEquals("trimLength(\" a b \") should be 3", 3, StringUtilities.trimLength(" a b "));

        // string with no surrounding whitespace should return its length unchanged
        assertEquals("trimLength(\"xyz\") should be 3", 3, StringUtilities.trimLength("xyz"));
    }
}
