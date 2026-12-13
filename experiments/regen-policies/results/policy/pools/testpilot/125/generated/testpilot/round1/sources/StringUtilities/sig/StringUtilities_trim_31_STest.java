package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trim_31_STest {

    @Test
    public void testTrim() {
        // null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // ordinary leading/trailing spaces
        assertEquals("trim(\"  abc  \") should return \"abc\"",
                "abc", StringUtilities.trim("  abc  "));

        // various whitespace characters
        assertEquals("trim(\"\\t\\nabc\\r\\n\") should return \"abc\"",
                "abc", StringUtilities.trim("\t\nabc\r\n"));

        // string consisting only of whitespace should become empty string
        assertEquals("trim(\"   \") should return empty string",
                "", StringUtilities.trim("   "));

        // empty string stays empty
        assertEquals("trim(\"\") should return empty string",
                "", StringUtilities.trim(""));
    }
}
