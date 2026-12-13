package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#length(String)}.
 */
public class StringUtilities_length_13_SDTest {

    @Test
    public void testLength() {
        // null input should be treated as length 0
        assertEquals("null should return 0", 0, StringUtilities.length(null));

        // empty string
        assertEquals("empty string should return 0", 0, StringUtilities.length(""));

        // regular ASCII string
        assertEquals("Hello should return 5", 5, StringUtilities.length("Hello"));

        // string with leading/trailing whitespace
        assertEquals(" string with spaces should return 3", 3, StringUtilities.length(" a "));

        // Unicode surrogate pair (emoji) – length counts UTF‑16 code units, not code points
        assertEquals("emoji should return 2 (surrogate pair)", 2, StringUtilities.length("😀"));
    }
}
