package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_13_SDTest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals(0, StringUtilities.length(null));

        // Empty string
        assertEquals(0, StringUtilities.length(""));

        // Simple ASCII string
        assertEquals(3, StringUtilities.length("abc"));
        assertThat(StringUtilities.length("test"), Matchers.is(4));

        // String with whitespace
        assertEquals(5, StringUtilities.length("Hello"));

        // Unicode character outside BMP (surrogate pair) – counts as two char units
        assertEquals(2, StringUtilities.length("😀"));
    }
}
