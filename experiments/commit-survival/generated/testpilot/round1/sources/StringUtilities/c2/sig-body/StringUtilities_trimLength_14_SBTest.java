package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // Unicode whitespace (non‑breaking space) should also be trimmed
        assertEquals(4, StringUtilities.trimLength("\u00A0test\u00A0"));
    }
}
