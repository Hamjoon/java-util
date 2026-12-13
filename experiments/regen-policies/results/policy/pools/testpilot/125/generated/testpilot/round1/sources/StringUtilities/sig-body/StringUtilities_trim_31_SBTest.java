package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trim_31_SBTest {

    @Test
    public void testTrim() {
        // Null input should return null
        assertNull("trim(null) should return null", StringUtilities.trim(null));

        // Empty string should stay empty
        assertEquals("trim(\"\") should return empty string", "", StringUtilities.trim(""));

        // String without surrounding whitespace should be unchanged
        String unchanged = "noSpaces";
        assertSame("trim on a string without surrounding whitespace should return the same instance",
                unchanged, StringUtilities.trim(unchanged));

        // Leading whitespace only
        assertEquals("trim(\"   leading\") should remove leading spaces",
                "leading", StringUtilities.trim("   leading"));

        // Trailing whitespace only
        assertEquals("trim(\"trailing   \") should remove trailing spaces",
                "trailing", StringUtilities.trim("trailing   "));

        // Both leading and trailing whitespace
        assertEquals("trim(\"  both  \") should remove both sides",
                "both", StringUtilities.trim("  both  "));

        // Mixed whitespace characters (tabs, newlines)
        String mixed = "\t\n  mixed whitespace \r\n";
        assertEquals("trim should handle tabs, newlines, and carriage returns",
                "mixed whitespace", StringUtilities.trim(mixed));

        // Internal whitespace should be preserved
        assertEquals("trim should not affect internal spaces",
                "a b c", StringUtilities.trim("  a b c  "));
    }
}
