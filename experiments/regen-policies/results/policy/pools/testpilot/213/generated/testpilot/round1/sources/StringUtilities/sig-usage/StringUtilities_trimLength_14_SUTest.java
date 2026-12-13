package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SUTest {

    @Test
    public void testTrimLength() {
        // null input should return 0
        assertEquals("trimLength(null) should be 0", 0, StringUtilities.trimLength(null));

        // empty string should return 0
        assertEquals("trimLength(\"\") should be 0", 0, StringUtilities.trimLength(""));

        // string containing only whitespace should return 0
        assertEquals("trimLength(\"   \") should be 0", 0, StringUtilities.trimLength("   "));
        assertEquals("trimLength(\"\\t\\n\\r\") should be 0", 0, StringUtilities.trimLength("\t\n\r"));

        // string with leading and trailing whitespace should return length of trimmed content
        assertEquals("trimLength(\" abc \") should be 3", 3, StringUtilities.trimLength(" abc "));
        assertEquals("trimLength(\"\\t\\nabc\\r\\n\") should be 3", 3, StringUtilities.trimLength("\t\nabc\r\n"));

        // string with internal whitespace should keep those characters
        assertEquals("trimLength(\"a b c\") should be 5", 5, StringUtilities.trimLength("a b c"));

        // string with no surrounding whitespace should return its length unchanged
        assertEquals("trimLength(\"hello\") should be 5", 5, StringUtilities.trimLength("hello"));
    }
}
