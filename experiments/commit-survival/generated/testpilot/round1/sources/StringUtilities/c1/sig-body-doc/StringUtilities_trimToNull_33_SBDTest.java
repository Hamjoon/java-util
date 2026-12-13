package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SBDTest {

    @Test
    public void testTrimToNull() {
        // Null input should stay null
        assertNull(StringUtilities.trimToNull(null));

        // Empty or whitespace‑only strings should become null
        assertNull(StringUtilities.trimToNull(""));
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull("\t\n\r "));

        // Strings with surrounding whitespace should be trimmed
        assertEquals("abc", StringUtilities.trimToNull(" abc "));
        assertEquals("a b", StringUtilities.trimToNull(" a b "));
        assertEquals("xyz", StringUtilities.trimToNull("\txyz\n"));
    }
}
