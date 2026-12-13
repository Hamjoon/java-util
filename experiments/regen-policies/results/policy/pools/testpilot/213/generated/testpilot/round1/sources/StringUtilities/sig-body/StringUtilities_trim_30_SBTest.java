package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trim_30_SBTest {

    @Test
    public void testTrim() {
        // Null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // Empty string should remain empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // String without any surrounding whitespace should be unchanged
        assertEquals("trim(\"abc\") should return \"abc\"", "abc", StringUtilities.trim("abc"));

        // Leading and trailing spaces should be removed
        assertEquals("trim(\"  abc  \") should return \"abc\"", "abc", StringUtilities.trim("  abc  "));

        // Various whitespace characters (tabs, newlines, carriage returns) should be trimmed
        assertEquals("trim(\"\\t\\n abc \\r\\n\") should return \"abc\"",
                "abc", StringUtilities.trim("\t\n abc \r\n"));

        // Internal whitespace should be preserved
        assertEquals("trim(\"a b c\") should preserve internal spaces", "a b c", StringUtilities.trim("a b c"));

        // String consisting only of whitespace should become an empty string
        assertEquals("trim(\"   \\t\\n\") should return empty string", "", StringUtilities.trim("   \t\n"));
    }
}
