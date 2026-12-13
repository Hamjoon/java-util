package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SDUTest {

    @Test
    public void testTrimLength() {
        // null input should return 0
        assertEquals(0, StringUtilities.trimLength(null));

        // empty string
        assertEquals(0, StringUtilities.trimLength(""));

        // whitespace only (spaces, tabs, newlines)
        assertEquals(0, StringUtilities.trimLength("   \t\n"));

        // string without surrounding whitespace
        assertEquals(5, StringUtilities.trimLength("Hello"));

        // leading whitespace only
        assertEquals(5, StringUtilities.trimLength("   Hello"));

        // trailing whitespace only
        assertEquals(5, StringUtilities.trimLength("Hello   "));

        // both leading and trailing whitespace
        assertEquals(5, StringUtilities.trimLength("  Hello  "));

        // internal whitespace should be counted, only outer whitespace trimmed
        assertEquals(11, StringUtilities.trimLength("  Hello World  "));

        // string consisting solely of spaces should be trimmed to empty
        assertEquals(0, StringUtilities.trimLength("      "));
    }
}
