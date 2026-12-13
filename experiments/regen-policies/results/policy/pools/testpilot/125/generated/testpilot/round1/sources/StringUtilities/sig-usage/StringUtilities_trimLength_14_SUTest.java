package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SUTest {

    @Test
    public void testTrimLength() {
        // null input should be treated as empty
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string and whitespace‑only strings should yield length 0
        assertEquals(0, StringUtilities.trimLength(""));
        assertEquals(0, StringUtilities.trimLength("   "));
        assertEquals(0, StringUtilities.trimLength("\t\n  "));

        // strings without surrounding whitespace keep their original length
        assertEquals(3, StringUtilities.trimLength("abc"));
        assertEquals(5, StringUtilities.trimLength("a b c")); // internal spaces are not trimmed

        // leading and/or trailing whitespace is ignored
        assertEquals(3, StringUtilities.trimLength("  abc"));
        assertEquals(3, StringUtilities.trimLength("abc   "));
        assertEquals(3, StringUtilities.trimLength("  abc   "));

        // other whitespace characters (tab, newline) are also trimmed
        assertEquals(3, StringUtilities.trimLength("\n\tabc\n"));
    }
}
