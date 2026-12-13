package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_trimLength_14_SDTest {

    @Test
    public void testTrimLength() {
        // Null input should yield 0
        assertEquals(0, StringUtilities.trimLength(null));

        // Empty string
        assertEquals(0, StringUtilities.trimLength(""));

        // String consisting only of whitespace characters
        assertEquals(0, StringUtilities.trimLength("   \t\n  "));

        // Leading and trailing whitespace should be ignored
        assertEquals(5, StringUtilities.trimLength("  hello  "));

        // No surrounding whitespace
        assertEquals(11, StringUtilities.trimLength("hello world"));

        // Internal whitespace is preserved (length includes the spaces)
        assertEquals(13, StringUtilities.trimLength("hello   world"));

        // Unicode whitespace characters are also trimmed
        assertEquals(4, StringUtilities.trimLength("\u2002test\u2003"));
    }
}
