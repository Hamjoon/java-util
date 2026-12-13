package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#trimToNull(String)}.
 */
public class StringUtilities_trimToNull_33_STest {

    @Test
    public void testTrimToNull() {
        // Null input should stay null
        assertNull("trimToNull(null) should return null", StringUtilities.trimToNull(null));

        // Empty string and whitespace‑only strings should become null
        assertNull("trimToNull(\"\") should return null", StringUtilities.trimToNull(""));
        assertNull("trimToNull(\"   \") should return null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n\\r\") should return null", StringUtilities.trimToNull("\t\n\r"));
        assertNull("trimToNull(\"  \\t  \\n  \") should return null", StringUtilities.trimToNull("  \t  \n  "));

        // Strings with non‑whitespace characters should be trimmed but not become null
        assertEquals("trimToNull(\"abc\") should return \"abc\"",
                "abc", StringUtilities.trimToNull("abc"));
        assertEquals("trimToNull(\"  abc\") should return \"abc\"",
                "abc", StringUtilities.trimToNull("  abc"));
        assertEquals("trimToNull(\"abc  \") should return \"abc\"",
                "abc", StringUtilities.trimToNull("abc  "));
        assertEquals("trimToNull(\"  abc  \") should return \"abc\"",
                "abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("trimToNull(\"\\t\\nabc\\r\\t\") should return \"abc\"",
                "abc", StringUtilities.trimToNull("\t\nabc\r\t"));

        // Verify that the returned string is a new instance when trimming occurs
        String original = "  xyz  ";
        String trimmed = StringUtilities.trimToNull(original);
        assertEquals("trimmed value should be \"xyz\"", "xyz", trimmed);
        assertNotSame("trimmed string should not be the same instance as the original when trimming", original, trimmed);
    }
}
