package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_removeLeadingAndTrailingQuotes_35_SBDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // Null input should return null
        assertNull(StringUtilities.removeLeadingAndTrailingQuotes(null));

        // Empty string should be returned unchanged
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes(""));

        // String without any quotes should be unchanged
        assertEquals("plain text", StringUtilities.removeLeadingAndTrailingQuotes("plain text"));

        // Single leading and trailing quote
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"text\""));

        // Multiple consecutive leading and trailing quotes
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"text\"\"\""));
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text\"\""));

        // Internal quotes must be preserved
        assertEquals("text with \"quotes\" inside", 
                StringUtilities.removeLeadingAndTrailingQuotes("\"text with \"quotes\" inside\""));

        // Only quotes (no other characters) should result in an empty string
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", StringUtilities.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // Leading quotes only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("\"\"text"));
        // Trailing quotes only
        assertEquals("text", StringUtilities.removeLeadingAndTrailingQuotes("text\"\""));

        // Mixed whitespace and quotes
        assertEquals("  spaced  ", StringUtilities.removeLeadingAndTrailingQuotes("\"  spaced  \""));
        assertEquals("  spaced  ", StringUtilities.removeLeadingAndTrailingQuotes("\"\"  spaced  \"\""));

        // Verify that the method does not trim other whitespace
        assertEquals("  leading space", StringUtilities.removeLeadingAndTrailingQuotes("\"  leading space\""));
        assertEquals("trailing space  ", StringUtilities.removeLeadingAndTrailingQuotes("\"trailing space  \""));
    }
}
