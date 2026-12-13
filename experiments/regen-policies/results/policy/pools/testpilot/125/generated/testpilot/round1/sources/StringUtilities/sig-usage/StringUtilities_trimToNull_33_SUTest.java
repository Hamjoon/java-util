package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimToNull_33_SUTest {

    @Test
    public void testTrimToNull() {
        // null input should stay null
        assertNull(StringUtilities.trimToNull(null));

        // empty or whitespace‑only strings should become null
        assertNull(StringUtilities.trimToNull(""));
        assertNull(StringUtilities.trimToNull("   "));
        assertNull(StringUtilities.trimToNull("\t\n  "));

        // strings with surrounding whitespace should be trimmed
        assertEquals("text", StringUtilities.trimToNull("  text  "));

        // internal whitespace must be preserved
        assertEquals("a b", StringUtilities.trimToNull("  a b  "));

        // strings without any surrounding whitespace should be returned unchanged
        assertEquals("value", StringUtilities.trimToNull("value"));
    }
}
