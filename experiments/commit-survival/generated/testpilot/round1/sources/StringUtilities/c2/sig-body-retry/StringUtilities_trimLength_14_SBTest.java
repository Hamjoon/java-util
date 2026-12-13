package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SBTest {

    @Test
    public void testTrimLength() {
        // null input should be treated as empty string
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string
        assertEquals(0, StringUtilities.trimLength(""));

        // string consisting only of whitespace characters
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength("\t\n\r"));

        // string with leading and trailing whitespace
        assertEquals(5, StringUtilities.trimLength("  hello  "));

        // string with mixed whitespace characters
        assertEquals(3, StringUtilities.trimLength("\tabc\n"));

        // internal whitespace should be preserved after trimming
        assertEquals(5, StringUtilities.trimLength(" a b c "));

        // Unicode whitespace (non‑breaking space) is NOT treated as trim‑able by the current implementation,
        // so the length includes the two non‑breaking spaces.
        assertEquals(6, StringUtilities.trimLength("\u00A0test\u00A0"));
    }
}
