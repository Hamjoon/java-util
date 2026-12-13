package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_STest {

    @Test
    public void testTrimLength() {
        // null should be treated as empty and return 0
        assertEquals("null input should return 0", 0, StringUtilities.trimLength(null));

        // empty string should return 0
        assertEquals("empty string should return 0", 0, StringUtilities.trimLength(""));

        // string consisting only of whitespace should return 0
        assertEquals("whitespace only should return 0", 0, StringUtilities.trimLength("   "));
        assertEquals("tab and newline only should return 0", 0, StringUtilities.trimLength("\t\n\r"));

        // string with leading and trailing whitespace should be trimmed before length is measured
        assertEquals("leading/trailing spaces trimmed", 3, StringUtilities.trimLength("  abc  "));
        // after trimming, the internal space remains, so the length is 11 ("Hello World")
        assertEquals("leading/trailing mixed whitespace trimmed", 11, StringUtilities.trimLength("\n\tHello World \t"));

        // string without surrounding whitespace should return its length unchanged
        assertEquals("no surrounding whitespace", 4, StringUtilities.trimLength("test"));
        assertEquals("internal whitespace preserved", 5, StringUtilities.trimLength("a b c"));
    }
}
