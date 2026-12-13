package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_12_SBTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Empty CharSequence
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // Regular String
        assertEquals("Length of \"abc\" should be 3", 3, StringUtilities.length("abc"));

        // StringBuilder (implements CharSequence)
        StringBuilder sb = new StringBuilder("xyz");
        assertEquals("Length of StringBuilder \"xyz\" should be 3", 3, StringUtilities.length(sb));

        // Verify that the method does not modify the CharSequence
        assertThat(sb.toString(), Matchers.is("xyz"));
    }
}
