package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_trimLength_14_SDTest {

    @Test
    public void testTrimLength() {
        // null input should yield 0
        assertEquals("null input", 0, StringUtilities.trimLength(null));

        // empty string yields 0
        assertEquals("empty string", 0, StringUtilities.trimLength(""));

        // string with only whitespace yields 0
        assertEquals("only spaces", 0, StringUtilities.trimLength("   "));
        assertEquals("only tabs and newlines", 0, StringUtilities.trimLength("\t\n\r  \n"));

        // normal strings with surrounding whitespace
        assertEquals("single char", 1, StringUtilities.trimLength("a"));
        assertEquals("single char with spaces", 1, StringUtilities.trimLength("  a  "));
        assertEquals("multiple chars with mixed whitespace", 3, StringUtilities.trimLength("\t abc \n"));
        assertEquals("string with internal spaces", 5, StringUtilities.trimLength("  a b c  "));

        // verify that trimming does not affect internal whitespace
        assertEquals("internal spaces preserved", 5, StringUtilities.trimLength("  a b c  "));
    }
}
