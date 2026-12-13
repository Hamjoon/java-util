package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimToNull_33_SBDUTest {

    @Test
    public void testTrimToNull() {
        // null input should stay null
        assertNull("trimToNull(null) should return null", StringUtilities.trimToNull(null));

        // string that is only whitespace should become null
        assertNull("trimToNull(\"   \") should return null", StringUtilities.trimToNull("   "));
        assertNull("trimToNull(\"\\t\\n\") should return null", StringUtilities.trimToNull("\t\n"));

        // already trimmed non‑empty string should be returned unchanged
        String alreadyTrimmed = "text";
        assertSame("trimToNull on already trimmed string should return same instance",
                alreadyTrimmed, StringUtilities.trimToNull(alreadyTrimmed));

        // string with leading/trailing whitespace should be trimmed, not null
        String withSpaces = "  hello world  ";
        String trimmed = StringUtilities.trimToNull(withSpaces);
        assertEquals("trimToNull should trim whitespace", "hello world", trimmed);
        // ensure a new String is returned (not the original reference)
        assertNotSame("trimToNull should not return the original reference when trimming occurs",
                withSpaces, trimmed);

        // string that becomes empty after trimming should return null
        assertNull("trimToNull(\"  \") should return null after trimming to empty",
                StringUtilities.trimToNull("  "));

        // string containing internal whitespace should stay intact after trimming
        String internalSpaces = "  a b c  ";
        assertEquals("trimToNull should preserve internal spaces",
                "a b c", StringUtilities.trimToNull(internalSpaces));

        // using Hamcrest matcher for readability
        assertThat("trimToNull should return null for empty after trim",
                StringUtilities.trimToNull(" \n\r\t "), Matchers.nullValue());
    }
}
