package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_trimLength_14_SDTest {

    @Test
    public void testTrimLength() {
        // Null input should return 0
        assertEquals(0, StringUtilities.trimLength(null));

        // Empty string should return 0
        assertEquals(0, StringUtilities.trimLength(""));

        // String consisting only of whitespace should return 0
        assertEquals(0, StringUtilities.trimLength("   \t\n"));

        // Leading and trailing whitespace should be ignored
        assertEquals(5, StringUtilities.trimLength("  hello  "));

        // No surrounding whitespace – length equals original length
        assertEquals(11, StringUtilities.trimLength("hello world"));

        // Internal whitespace is preserved; only surrounding whitespace is trimmed
        // The original string "hello   world" has a length of 13 (5 + 3 + 5)
        assertEquals(13, StringUtilities.trimLength("hello   world"));
    }
}
