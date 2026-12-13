package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_STest {

    @Test
    public void testTrimLength() {
        // Null input should be treated as empty and return length 0
        assertEquals(0, StringUtilities.trimLength(null));

        // Empty string returns 0
        assertEquals(0, StringUtilities.trimLength(""));

        // String consisting only of whitespace returns 0
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength("\t\n  \r"));

        // Normal strings with surrounding whitespace should return the length of the trimmed content
        assertEquals(5, StringUtilities.trimLength("  hello  "));
        assertEquals(3, StringUtilities.trimLength("\n\tabc \t"));
        assertEquals(11, StringUtilities.trimLength("   JavaTesting   "));

        // Strings with no leading/trailing whitespace return their full length
        assertEquals(4, StringUtilities.trimLength("test"));
    }
}
