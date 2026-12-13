package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_13_SBDTest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals(0, StringUtilities.length(null));

        // Empty string
        assertEquals(0, StringUtilities.length(""));

        // Regular ASCII string
        assertEquals(5, StringUtilities.length("Hello"));

        // String containing a surrogate pair (emoji). Java counts code units, so length is 2.
        assertEquals(2, StringUtilities.length("😀"));

        // String with leading/trailing whitespace
        assertEquals(3, StringUtilities.length(" a "));

        // Demonstrate Hamcrest matcher usage
        assertThat(StringUtilities.length("test"), Matchers.is(4));
    }
}
