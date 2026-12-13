package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_32_STest {

    @Test
    public void testTrimToNull() {
        // Null input should return null
        assertNull(StringUtilities.trimToNull(null));

        // Empty string should return null
        assertNull(StringUtilities.trimToNull(""));

        // Strings that contain only whitespace should return null
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull("\t\n\r"));

        // Strings with surrounding whitespace should be trimmed but not become null
        assertEquals("abc", StringUtilities.trimToNull("  abc  "));
        assertEquals("a b c", StringUtilities.trimToNull("\ta b c\n"));

        // Strings without any whitespace should be returned unchanged
        assertEquals("xyz", StringUtilities.trimToNull("xyz"));
    }
}
